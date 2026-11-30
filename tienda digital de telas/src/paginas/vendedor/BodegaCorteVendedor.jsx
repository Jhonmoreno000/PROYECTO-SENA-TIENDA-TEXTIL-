import React, { useState, useEffect, useCallback } from 'react';
import {
    Layers,
    Scissors,
    QrCode,
    AlertTriangle,
    Plus,
    RefreshCw,
    CheckCircle2,
    Tag,
    MapPin,
    Sparkles
} from 'lucide-react';
import LayoutPanel from '../../componentes/layouts/LayoutPanel';
import PaginaAnimada from '../../componentes/PaginaAnimada';
import enlacesVendedor from '../../datos/enlacesVendedor';
import BackButton from '../../componentes/dashboard/BackButton';
import { useAutenticacion } from '../../contextos/ContextoAutenticacion';
import { useProductos } from '../../contextos/ContextoProducto';
import { useMetricas } from '../../contextos/ContextoMetricas';
import { useNotificacion } from '../../contextos/ContextoNotificacion';
import { apiFetch } from '../../servicios/apiClient';
import { formatCurrency } from '../../utilidades/formateadores';

function BodegaCorteVendedor() {
    const { user } = useAutenticacion();
    const { products } = useProductos();
    const { batches, wasteEvents, refreshData } = useMetricas();
    const { showNotification } = useNotificacion();

    const [activeTab, setActiveTab] = useState('rollos');
    const [rolls, setRolls] = useState([]);
    const [loadingRolls, setLoadingRolls] = useState(false);

    // Formularios de registro
    const [rollForm, setRollForm] = useState({
        productId: '',
        rollCode: '',
        dyeLot: '',
        initialMeters: '50',
        warehouseLocation: 'Estante A-1'
    });
    const [batchForm, setBatchForm] = useState({
        productId: '',
        batchNumber: '',
        supplier: 'Textiles Coltejer Medellín',
        initialMeters: '100',
        costPerMeter: '18500',
        notes: ''
    });
    const [cutForm, setCutForm] = useState({
        rollCode: '',
        meters: '3.5'
    });
    const [cutResult, setCutResult] = useState(null);
    const [wasteForm, setWasteForm] = useState({
        productId: '',
        batchId: '',
        meters: '0.8',
        reason: 'cutting_error',
        description: ''
    });
    const [submitting, setSubmitting] = useState(false);

    // Productos propios del vendedor autenticado
    const vendorProducts = products.filter(
        (p) => String(p.sellerId ?? p.idVendedor) === String(user?.id)
    );
    const vendorProductIds = new Set(vendorProducts.map((p) => Number(p.id)));

    const cargarRollos = useCallback(async () => {
        setLoadingRolls(true);
        try {
            const data = await apiFetch('/api/inventario/rollos');
            if (Array.isArray(data)) {
                setRolls(data);
            }
        } catch {
            // Mantiene el estado actual si falla
        } finally {
            setLoadingRolls(false);
        }
    }, []);

    useEffect(() => {
        cargarRollos();
    }, [cargarRollos]);

    useEffect(() => {
        if (vendorProducts.length > 0 && !rollForm.productId) {
            const firstId = String(vendorProducts[0].id);
            setRollForm((prev) => ({ ...prev, productId: firstId }));
            setBatchForm((prev) => ({ ...prev, productId: firstId }));
            setWasteForm((prev) => ({ ...prev, productId: firstId }));
        }
    }, [vendorProducts, rollForm.productId]);

    // Rollos que pertenecen a productos del vendedor (o todos si el catálogo del vendedor está vacío)
    const vendorRolls = rolls.filter((r) =>
        vendorProductIds.size === 0 || vendorProductIds.has(Number(r.productId ?? r.productoId))
    );

    const vendorBatches = (batches || []).filter(
        (b) =>
            String(b.sellerId ?? b.idVendedor) === String(user?.id) ||
            vendorProductIds.has(Number(b.productId ?? b.idProducto))
    );

    const vendorWaste = (wasteEvents || []).filter(
        (w) =>
            String(w.sellerId ?? w.idVendedor) === String(user?.id) ||
            vendorProductIds.has(Number(w.productId ?? w.idProducto))
    );

    const handleImprimirEtiqueta = (roll) => {
        const codigo = encodeURIComponent(roll.rollCode || roll.codigoRollo || 'ROL-001');
        const tela = encodeURIComponent(roll.productName || roll.nombreProducto || 'Tela Textil');
        const lote = encodeURIComponent(roll.dyeLot || roll.loteTintoreria || 'LOT-2026');
        const metros = encodeURIComponent(roll.remainingMeters ?? roll.metrajeRemanente ?? 0);
        const estado = encodeURIComponent(roll.status || roll.estado || 'disponible');
        const ubicacion = encodeURIComponent(roll.warehouseLocation || roll.ubicacionBodega || 'Bodega Textil');
        window.open(
            `/api/inventario/etiqueta?formato=html&codigo=${codigo}&tela=${tela}&lote=${lote}&metros=${metros}&estado=${estado}&ubicacion=${ubicacion}`,
            '_blank',
            'noopener,noreferrer'
        );
    };

    const handleRegistrarRollo = async (e) => {
        e.preventDefault();
        if (!rollForm.productId || !rollForm.rollCode.trim()) {
            showNotification('Completa el producto y el código del rollo físico', 'warning');
            return;
        }
        setSubmitting(true);
        try {
            const prod = vendorProducts.find((p) => String(p.id) === String(rollForm.productId));
            const meters = Number(rollForm.initialMeters) || 50;
            await apiFetch('/api/inventario/rollos', {
                method: 'POST',
                body: JSON.stringify({
                    productId: Number(rollForm.productId),
                    productName: prod?.name || 'Tela Textil',
                    rollCode: rollForm.rollCode.trim().toUpperCase(),
                    dyeLot: (rollForm.dyeLot || `TINT-${Date.now().toString().slice(-4)}`).trim().toUpperCase(),
                    initialMeters: meters,
                    remainingMeters: meters,
                    status: 'disponible',
                    warehouseLocation: rollForm.warehouseLocation.trim() || 'Estante A-1'
                })
            });
            showNotification('Rollo físico registrado en PostgreSQL con etiqueta QR lista', 'success');
            setRollForm((prev) => ({ ...prev, rollCode: '', dyeLot: '' }));
            await cargarRollos();
            await refreshData();
        } catch (err) {
            showNotification(err.message || 'No se pudo registrar el rollo', 'error');
        } finally {
            setSubmitting(false);
        }
    };

    const handleRegistrarLote = async (e) => {
        e.preventDefault();
        if (!batchForm.productId || !batchForm.batchNumber.trim()) {
            showNotification('Selecciona el producto y escribe el código de lote', 'warning');
            return;
        }
        setSubmitting(true);
        try {
            const prod = vendorProducts.find((p) => String(p.id) === String(batchForm.productId));
            const meters = Number(batchForm.initialMeters) || 100;
            await apiFetch('/api/inventario/lotes', {
                method: 'POST',
                body: JSON.stringify({
                    id: batchForm.batchNumber.trim().toUpperCase(),
                    productId: Number(batchForm.productId),
                    batchNumber: batchForm.batchNumber.trim().toUpperCase(),
                    fabricType: prod?.name || 'Tela Textil',
                    supplier: batchForm.supplier.trim() || 'Textiles Medellín',
                    initialMeters: meters,
                    currentMeters: meters,
                    costPerMeter: Number(batchForm.costPerMeter) || 18000,
                    status: 'active',
                    notes: batchForm.notes.trim()
                })
            });
            showNotification('Lote de tintorería registrado en tu bodega', 'success');
            setBatchForm((prev) => ({ ...prev, batchNumber: '', notes: '' }));
            await refreshData();
        } catch (err) {
            showNotification(err.message || 'No se pudo registrar el lote', 'error');
        } finally {
            setSubmitting(false);
        }
    };

    const handleEjecutarCorte = async (e) => {
        e.preventDefault();
        const targetRoll = vendorRolls.find(
            (r) => String(r.rollCode || r.codigoRollo) === String(cutForm.rollCode)
        );
        if (!targetRoll) {
            showNotification('Selecciona un rollo físico disponible para ejecutar el corte', 'warning');
            return;
        }
        setSubmitting(true);
        try {
            const prod = vendorProducts.find(
                (p) => Number(p.id) === Number(targetRoll.productId ?? targetRoll.productoId)
            );
            const res = await apiFetch('/api/inventario/corte', {
                method: 'POST',
                body: JSON.stringify({
                    rollCode: targetRoll.rollCode || targetRoll.codigoRollo,
                    meters: Number(cutForm.meters),
                    basePrice: Number(prod?.price || 25000)
                })
            });
            setCutResult({
                ...res,
                rollCode: targetRoll.rollCode || targetRoll.codigoRollo,
                productName: targetRoll.productName || targetRoll.nombreProducto || prod?.name || 'Tela',
                dyeLot: targetRoll.dyeLot || targetRoll.loteTintoreria || 'LOT-2026',
                warehouseLocation: targetRoll.warehouseLocation || targetRoll.ubicacionBodega || 'Bodega',
                cutMeters: Number(cutForm.meters)
            });
            showNotification('Corte continuo Best-Fit ejecutado y registrado en PostgreSQL', 'success');
            await cargarRollos();
            await refreshData();
        } catch (err) {
            showNotification(err.message || 'No se pudo ejecutar el corte en el rollo seleccionado', 'error');
        } finally {
            setSubmitting(false);
        }
    };

    const handleRegistrarMerma = async (e) => {
        e.preventDefault();
        if (!wasteForm.productId || Number(wasteForm.meters) <= 0) {
            showNotification('Selecciona el producto e ingresa los metros perdidos', 'warning');
            return;
        }
        setSubmitting(true);
        try {
            const prod = vendorProducts.find((p) => String(p.id) === String(wasteForm.productId));
            const metersLost = Number(wasteForm.meters);
            const unitCost = Number(prod?.price || 22000) * 0.65;
            await apiFetch('/api/inventario/mermas', {
                method: 'POST',
                body: JSON.stringify({
                    productId: Number(wasteForm.productId),
                    batchId: wasteForm.batchId || (vendorBatches[0]?.id ?? null),
                    meters: metersLost,
                    reason: wasteForm.reason,
                    description: wasteForm.description.trim() || 'Registro operativo en mesa de corte',
                    costImpact: Math.round(metersLost * unitCost),
                    responsible: user?.name || 'Operador de Corte'
                })
            });
            showNotification('Evento de merma registrado en la bitácora del taller', 'success');
            setWasteForm((prev) => ({ ...prev, description: '' }));
            await refreshData();
        } catch (err) {
            showNotification(err.message || 'No se pudo registrar la merma', 'error');
        } finally {
            setSubmitting(false);
        }
    };

    const remnantsCount = vendorRolls.filter(
        (r) => (r.status || r.estado) === 'retazo_liquidado'
    ).length;

    return (
        <LayoutPanel title="Bodega, Rollos y Mesa de Corte" links={enlacesVendedor}>
            <PaginaAnimada className="max-w-7xl mx-auto">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
                    <div>
                        <BackButton to="/vendedor" />
                        <h1 className="text-2xl font-black text-gray-900 dark:text-white tracking-tight mt-2">
                            Bodega Textil, Mesa de Corte Best-Fit y Etiquetas QR
                        </h1>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Trazabilidad física por rollo, lote de tintorería, corte continuo, etiquetas térmicas 100×50 mm y control de mermas.
                        </p>
                    </div>
                    <button
                        type="button"
                        onClick={() => { cargarRollos(); refreshData(); }}
                        className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-white dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-xs font-bold text-gray-700 dark:text-gray-200 hover:border-primary-400 shadow-sm"
                    >
                        <RefreshCw className={`w-4 h-4 ${loadingRolls ? 'animate-spin text-primary-500' : ''}`} />
                        Sincronizar Bodega
                    </button>
                </div>

                {/* Resumen rápido */}
                <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
                    <div className="card p-4 bg-white/90 dark:bg-slate-900/90 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase tracking-wider text-gray-400">Rollos Físicos</p>
                        <p className="text-2xl font-black text-gray-900 dark:text-white mt-1">{vendorRolls.length}</p>
                        <p className="text-[11px] text-emerald-600 dark:text-emerald-400 font-semibold mt-0.5">
                            Con código QR individual
                        </p>
                    </div>
                    <div className="card p-4 bg-white/90 dark:bg-slate-900/90 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase tracking-wider text-gray-400">Lotes de Tintorería</p>
                        <p className="text-2xl font-black text-primary-600 dark:text-primary-400 mt-1">{vendorBatches.length}</p>
                        <p className="text-[11px] text-gray-500 font-semibold mt-0.5">
                            Garantía de tono uniforme
                        </p>
                    </div>
                    <div className="card p-4 bg-white/90 dark:bg-slate-900/90 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase tracking-wider text-gray-400">Retazos Liquidados (-40%)</p>
                        <p className="text-2xl font-black text-amber-600 dark:text-amber-400 mt-1">{remnantsCount}</p>
                        <p className="text-[11px] text-amber-700 dark:text-amber-300 font-semibold mt-0.5">
                            Sobrantes &lt; 1.0 m en catálogo
                        </p>
                    </div>
                    <div className="card p-4 bg-white/90 dark:bg-slate-900/90 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase tracking-wider text-gray-400">Eventos de Merma</p>
                        <p className="text-2xl font-black text-rose-600 dark:text-rose-400 mt-1">{vendorWaste.length}</p>
                        <p className="text-[11px] text-gray-500 font-semibold mt-0.5">
                            Auditados en tiempo real
                        </p>
                    </div>
                </div>

                {/* Navegación de pestañas */}
                <div className="flex flex-wrap gap-2 mb-6">
                    {[
                        { id: 'rollos', label: 'Rollos Físicos y Etiquetas QR', icon: Layers },
                        { id: 'corte', label: 'Mesa de Corte Best-Fit', icon: Scissors },
                        { id: 'lotes', label: 'Lotes de Tintorería', icon: Tag },
                        { id: 'mermas', label: 'Registro de Mermas', icon: AlertTriangle }
                    ].map((tab) => {
                        const Icon = tab.icon;
                        return (
                            <button
                                key={tab.id}
                                type="button"
                                onClick={() => setActiveTab(tab.id)}
                                className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all ${
                                    activeTab === tab.id
                                        ? 'bg-primary-600 text-white shadow-md shadow-primary-500/20'
                                        : 'bg-white dark:bg-slate-800 text-gray-600 dark:text-gray-300 border border-gray-200 dark:border-slate-700 hover:border-primary-300'
                                }`}
                            >
                                <Icon className="w-4 h-4" />
                                {tab.label}
                            </button>
                        );
                    })}
                </div>

                {/* PESTAÑA 1: ROLLOS FÍSICOS Y ETIQUETAS QR */}
                {activeTab === 'rollos' && (
                    <div className="grid lg:grid-cols-3 gap-6">
                        <form
                            onSubmit={handleRegistrarRollo}
                            className="card p-6 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 space-y-4 h-fit"
                        >
                            <h2 className="text-base font-black text-gray-900 dark:text-white flex items-center gap-2">
                                <Plus className="w-4 h-4 text-primary-600" /> Registrar Nuevo Rollo Físico
                            </h2>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Tela del Catálogo
                                </label>
                                <select
                                    value={rollForm.productId}
                                    onChange={(e) => setRollForm({ ...rollForm, productId: e.target.value })}
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-medium text-gray-900 dark:text-white"
                                    required
                                >
                                    {vendorProducts.map((p) => (
                                        <option key={p.id} value={p.id}>
                                            {p.name} ({formatCurrency(p.price)}/m)
                                        </option>
                                    ))}
                                </select>
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Código Único del Rollo
                                </label>
                                <input
                                    type="text"
                                    value={rollForm.rollCode}
                                    onChange={(e) => setRollForm({ ...rollForm, rollCode: e.target.value })}
                                    placeholder="Ej: ROL-LINO-045"
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-mono text-gray-900 dark:text-white"
                                    required
                                />
                            </div>
                            <div className="grid grid-cols-2 gap-3">
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Lote Tintorería
                                    </label>
                                    <input
                                        type="text"
                                        value={rollForm.dyeLot}
                                        onChange={(e) => setRollForm({ ...rollForm, dyeLot: e.target.value })}
                                        placeholder="TINT-2026-A"
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-mono text-gray-900 dark:text-white"
                                    />
                                </div>
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Metraje Inicial (m)
                                    </label>
                                    <input
                                        type="number"
                                        step="0.5"
                                        min="1"
                                        value={rollForm.initialMeters}
                                        onChange={(e) => setRollForm({ ...rollForm, initialMeters: e.target.value })}
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-bold text-gray-900 dark:text-white"
                                        required
                                    />
                                </div>
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Ubicación en Bodega
                                </label>
                                <input
                                    type="text"
                                    value={rollForm.warehouseLocation}
                                    onChange={(e) => setRollForm({ ...rollForm, warehouseLocation: e.target.value })}
                                    placeholder="Pasillo 2 · Estante B"
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                />
                            </div>
                            <button
                                type="submit"
                                disabled={submitting}
                                className="w-full py-2.5 rounded-xl bg-primary-600 hover:bg-primary-700 text-white font-bold text-xs uppercase tracking-wider shadow-md transition-all"
                            >
                                Guardar Rollo en Bodega
                            </button>
                        </form>

                        <div className="lg:col-span-2 card overflow-hidden bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                            <div className="p-5 border-b border-gray-100 dark:border-slate-800 flex justify-between items-center">
                                <h3 className="font-bold text-gray-900 dark:text-white text-sm">
                                    Inventario de Rollos Físicos y Retazos
                                </h3>
                                <span className="text-xs font-semibold text-gray-500">
                                    {vendorRolls.length} rollos registrados
                                </span>
                            </div>
                            <div
                                className="overflow-x-auto"
                                tabIndex={0}
                                role="region"
                                aria-label="Tabla de rollos físicos en bodega"
                            >
                                <table className="w-full text-left border-collapse">
                                    <thead>
                                        <tr className="border-b border-gray-100 dark:border-slate-800 text-[11px] font-bold uppercase text-gray-400 bg-gray-50/50 dark:bg-slate-800/40">
                                            <th className="p-3.5">Código Rollo</th>
                                            <th className="p-3.5">Tela / Tintorería</th>
                                            <th className="p-3.5">Remanente</th>
                                            <th className="p-3.5">Estado</th>
                                            <th className="p-3.5 text-right">Etiqueta QR</th>
                                        </tr>
                                    </thead>
                                    <tbody className="divide-y divide-gray-100 dark:divide-slate-800 text-xs">
                                        {vendorRolls.map((roll) => {
                                            const st = roll.status || roll.estado || 'disponible';
                                            const isRemnant = st === 'retazo_liquidado';
                                            return (
                                                <tr key={roll.id || roll.rollCode} className="hover:bg-gray-50/80 dark:hover:bg-slate-800/40">
                                                    <td className="p-3.5 font-mono font-bold text-gray-900 dark:text-white">
                                                        {roll.rollCode || roll.codigoRollo}
                                                        <span className="block text-[10px] font-sans text-gray-400">
                                                            <MapPin className="w-3 h-3 inline mr-0.5" />
                                                            {roll.warehouseLocation || roll.ubicacionBodega || 'Bodega'}
                                                        </span>
                                                    </td>
                                                    <td className="p-3.5">
                                                        <p className="font-bold text-gray-900 dark:text-white">
                                                            {roll.productName || roll.nombreProducto || 'Tela Textil'}
                                                        </p>
                                                        <p className="text-[11px] font-mono text-gray-500">
                                                            Lote: {roll.dyeLot || roll.loteTintoreria || 'N/A'}
                                                        </p>
                                                    </td>
                                                    <td className="p-3.5">
                                                        <span className="font-black text-sm text-gray-900 dark:text-white">
                                                            {Number(roll.remainingMeters ?? roll.metrajeRemanente ?? 0).toFixed(2)} m
                                                        </span>
                                                        <span className="block text-[10px] text-gray-400">
                                                            de {Number(roll.initialMeters ?? roll.metrajeInicial ?? 0).toFixed(1)} m
                                                        </span>
                                                    </td>
                                                    <td className="p-3.5">
                                                        <span className={`px-2.5 py-1 rounded-full text-[10px] font-bold uppercase ${
                                                            isRemnant
                                                                ? 'bg-amber-100 text-amber-800 dark:bg-amber-950/60 dark:text-amber-300'
                                                                : st === 'agotado'
                                                                    ? 'bg-rose-100 text-rose-700 dark:bg-rose-950/60 dark:text-rose-300'
                                                                    : 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/60 dark:text-emerald-300'
                                                        }`}>
                                                            {isRemnant ? 'Retazo -40%' : st}
                                                        </span>
                                                    </td>
                                                    <td className="p-3.5 text-right">
                                                        <button
                                                            type="button"
                                                            onClick={() => handleImprimirEtiqueta(roll)}
                                                            className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-primary-50 dark:bg-primary-950/50 text-primary-700 dark:text-primary-300 hover:bg-primary-100 font-bold text-xs transition-all"
                                                        >
                                                            <QrCode className="w-3.5 h-3.5" /> Imprimir QR
                                                        </button>
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                )}

                {/* PESTAÑA 2: MESA DE CORTE CONTINUO BEST-FIT */}
                {activeTab === 'corte' && (
                    <div className="grid lg:grid-cols-2 gap-6">
                        <form
                            onSubmit={handleEjecutarCorte}
                            className="card p-6 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 space-y-4"
                        >
                            <div className="flex items-center justify-between">
                                <h2 className="text-base font-black text-gray-900 dark:text-white flex items-center gap-2">
                                    <Scissors className="w-5 h-5 text-primary-600" /> Ejecutar Corte Continuo Best-Fit
                                </h2>
                                <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase bg-primary-100 dark:bg-primary-950/60 text-primary-700 dark:text-primary-300">
                                    ServicioCorteTextil Java
                                </span>
                            </div>
                            <p className="text-xs text-gray-500 dark:text-gray-400 leading-relaxed">
                                Valida que el metraje solicitado salga de un único rollo continuo del mismo lote de tintorería. Si el sobrante queda por debajo de 1.00 m, el motor Java lo reclasifica automáticamente como <strong>retazo_liquidado (-40%)</strong>.
                            </p>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Seleccionar Rollo Físico Disponible
                                </label>
                                <select
                                    value={cutForm.rollCode}
                                    onChange={(e) => setCutForm({ ...cutForm, rollCode: e.target.value })}
                                    className="w-full px-3 py-2.5 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-medium text-gray-900 dark:text-white"
                                    required
                                >
                                    <option value="">-- Selecciona un rollo --</option>
                                    {vendorRolls
                                        .filter((r) => Number(r.remainingMeters ?? r.metrajeRemanente ?? 0) > 0)
                                        .map((r) => (
                                            <option key={r.id || r.rollCode} value={r.rollCode || r.codigoRollo}>
                                                {r.rollCode || r.codigoRollo} · {r.productName || r.nombreProducto} ({Number(r.remainingMeters ?? r.metrajeRemanente ?? 0).toFixed(2)} m disponibles · Lote {r.dyeLot || r.loteTintoreria})
                                            </option>
                                        ))}
                                </select>
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Metros Continuos a Cortar (m)
                                </label>
                                <input
                                    type="number"
                                    step="0.1"
                                    min="0.5"
                                    value={cutForm.meters}
                                    onChange={(e) => setCutForm({ ...cutForm, meters: e.target.value })}
                                    className="w-full px-3 py-2.5 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-bold text-gray-900 dark:text-white"
                                    required
                                />
                            </div>
                            <button
                                type="submit"
                                disabled={submitting}
                                className="w-full py-3 rounded-xl bg-primary-600 hover:bg-primary-700 text-white font-bold text-xs uppercase tracking-wider shadow-md transition-all"
                            >
                                Ejecutar Corte y Actualizar Remanente
                            </button>
                        </form>

                        <div className="card p-6 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 flex flex-col justify-between">
                            <div>
                                <h3 className="text-base font-black text-gray-900 dark:text-white mb-2 flex items-center gap-2">
                                    <Sparkles className="w-5 h-5 text-emerald-500" /> Resultado de Telemetría de Corte
                                </h3>
                                {!cutResult ? (
                                    <div className="p-8 rounded-2xl border border-dashed border-gray-200 dark:border-slate-700 text-center text-xs text-gray-500 mt-4">
                                        Selecciona un rollo y ejecuta un corte para ver la liquidación escalonada, el metraje remanente y generar la etiqueta térmica QR actualizada.
                                    </div>
                                ) : (
                                    <div className="space-y-4 mt-4">
                                        <div className="p-4 rounded-2xl bg-emerald-50/70 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-800">
                                            <div className="flex items-center gap-2 text-emerald-700 dark:text-emerald-300 font-bold text-sm">
                                                <CheckCircle2 className="w-5 h-5" /> Corte Registrado en PostgreSQL
                                            </div>
                                            <p className="text-xs text-gray-600 dark:text-gray-300 mt-1">
                                                Rollo <strong>{cutResult.rollCode}</strong> ({cutResult.productName}) · Corte aplicado: <strong>{cutResult.cutMeters} m</strong>
                                            </p>
                                        </div>
                                        <div className="grid grid-cols-3 gap-3">
                                            <div className="p-3 rounded-xl bg-gray-50 dark:bg-slate-800">
                                                <p className="text-[10px] font-bold uppercase text-gray-400">Nuevo Remanente</p>
                                                <p className="text-lg font-black text-gray-900 dark:text-white">
                                                    {Number(cutResult.remainingMeters ?? 0).toFixed(2)} m
                                                </p>
                                            </div>
                                            <div className="p-3 rounded-xl bg-gray-50 dark:bg-slate-800">
                                                <p className="text-[10px] font-bold uppercase text-gray-400">Estado Final</p>
                                                <p className="text-xs font-black uppercase text-primary-600 dark:text-primary-400 mt-1">
                                                    {cutResult.status}
                                                </p>
                                            </div>
                                            <div className="p-3 rounded-xl bg-gray-50 dark:bg-slate-800">
                                                <p className="text-[10px] font-bold uppercase text-gray-400">Valor Corte</p>
                                                <p className="text-sm font-black text-emerald-600 dark:text-emerald-400 mt-1">
                                                    {formatCurrency(cutResult.totalPrice || 0)}
                                                </p>
                                            </div>
                                        </div>
                                        <button
                                            type="button"
                                            onClick={() =>
                                                handleImprimirEtiqueta({
                                                    rollCode: cutResult.rollCode,
                                                    productName: cutResult.productName,
                                                    dyeLot: cutResult.dyeLot,
                                                    remainingMeters: cutResult.remainingMeters,
                                                    status: cutResult.status,
                                                    warehouseLocation: cutResult.warehouseLocation
                                                })
                                            }
                                            className="w-full py-2.5 rounded-xl bg-slate-900 dark:bg-white text-white dark:text-slate-900 font-bold text-xs uppercase tracking-wider flex items-center justify-center gap-2"
                                        >
                                            <QrCode className="w-4 h-4" /> Imprimir Etiqueta Térmica QR 100×50 mm
                                        </button>
                                    </div>
                                )}
                            </div>
                        </div>
                    </div>
                )}

                {/* PESTAÑA 3: LOTES DE TINTORERÍA */}
                {activeTab === 'lotes' && (
                    <div className="grid lg:grid-cols-3 gap-6">
                        <form
                            onSubmit={handleRegistrarLote}
                            className="card p-6 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 space-y-4 h-fit"
                        >
                            <h2 className="text-base font-black text-gray-900 dark:text-white flex items-center gap-2">
                                <Plus className="w-4 h-4 text-primary-600" /> Registrar Lote de Tintorería
                            </h2>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Producto Asociado
                                </label>
                                <select
                                    value={batchForm.productId}
                                    onChange={(e) => setBatchForm({ ...batchForm, productId: e.target.value })}
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                    required
                                >
                                    {vendorProducts.map((p) => (
                                        <option key={p.id} value={p.id}>{p.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Código de Lote
                                </label>
                                <input
                                    type="text"
                                    value={batchForm.batchNumber}
                                    onChange={(e) => setBatchForm({ ...batchForm, batchNumber: e.target.value })}
                                    placeholder="LOT-2026-099"
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-mono text-gray-900 dark:text-white"
                                    required
                                />
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Proveedor / Textilera
                                </label>
                                <input
                                    type="text"
                                    value={batchForm.supplier}
                                    onChange={(e) => setBatchForm({ ...batchForm, supplier: e.target.value })}
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                />
                            </div>
                            <div className="grid grid-cols-2 gap-3">
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Metros Recibidos
                                    </label>
                                    <input
                                        type="number"
                                        min="1"
                                        value={batchForm.initialMeters}
                                        onChange={(e) => setBatchForm({ ...batchForm, initialMeters: e.target.value })}
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-bold text-gray-900 dark:text-white"
                                    />
                                </div>
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Costo/m (COP)
                                    </label>
                                    <input
                                        type="number"
                                        min="1000"
                                        value={batchForm.costPerMeter}
                                        onChange={(e) => setBatchForm({ ...batchForm, costPerMeter: e.target.value })}
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-bold text-gray-900 dark:text-white"
                                    />
                                </div>
                            </div>
                            <button
                                type="submit"
                                disabled={submitting}
                                className="w-full py-2.5 rounded-xl bg-primary-600 hover:bg-primary-700 text-white font-bold text-xs uppercase tracking-wider shadow-md"
                            >
                                Registrar Lote
                            </button>
                        </form>

                        <div className="lg:col-span-2 card overflow-hidden bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                            <div
                                className="overflow-x-auto"
                                tabIndex={0}
                                role="region"
                                aria-label="Tabla de lotes de tintorería"
                            >
                                <table className="w-full text-left border-collapse">
                                    <thead>
                                        <tr className="border-b border-gray-100 dark:border-slate-800 text-[11px] font-bold uppercase text-gray-400 bg-gray-50/50 dark:bg-slate-800/40">
                                            <th className="p-3.5">Lote</th>
                                            <th className="p-3.5">Tela</th>
                                            <th className="p-3.5">Proveedor</th>
                                            <th className="p-3.5">Metros Actuales</th>
                                            <th className="p-3.5">Costo/m</th>
                                        </tr>
                                    </thead>
                                    <tbody className="divide-y divide-gray-100 dark:divide-slate-800 text-xs">
                                        {vendorBatches.map((b) => (
                                            <tr key={b.id || b.batchNumber}>
                                                <td className="p-3.5 font-mono font-bold text-gray-900 dark:text-white">
                                                    {b.batchNumber || b.id}
                                                </td>
                                                <td className="p-3.5 font-bold text-gray-800 dark:text-gray-200">
                                                    {b.fabricType || b.productName}
                                                </td>
                                                <td className="p-3.5 text-gray-500">{b.supplier}</td>
                                                <td className="p-3.5 font-black text-primary-600 dark:text-primary-400">
                                                    {b.currentMeters} m / {b.initialMeters} m
                                                </td>
                                                <td className="p-3.5 font-semibold text-gray-700 dark:text-gray-300">
                                                    {formatCurrency(b.costPerMeter || 0)}
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                )}

                {/* PESTAÑA 4: REGISTRO DE MERMAS */}
                {activeTab === 'mermas' && (
                    <div className="grid lg:grid-cols-3 gap-6">
                        <form
                            onSubmit={handleRegistrarMerma}
                            className="card p-6 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 space-y-4 h-fit"
                        >
                            <h2 className="text-base font-black text-gray-900 dark:text-white flex items-center gap-2">
                                <AlertTriangle className="w-4 h-4 text-rose-500" /> Reportar Merma Operativa
                            </h2>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Tela Afectada
                                </label>
                                <select
                                    value={wasteForm.productId}
                                    onChange={(e) => setWasteForm({ ...wasteForm, productId: e.target.value })}
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                    required
                                >
                                    {vendorProducts.map((p) => (
                                        <option key={p.id} value={p.id}>{p.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div className="grid grid-cols-2 gap-3">
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Metros Perdidos
                                    </label>
                                    <input
                                        type="number"
                                        step="0.1"
                                        min="0.1"
                                        value={wasteForm.meters}
                                        onChange={(e) => setWasteForm({ ...wasteForm, meters: e.target.value })}
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm font-bold text-gray-900 dark:text-white"
                                        required
                                    />
                                </div>
                                <div>
                                    <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                        Causa
                                    </label>
                                    <select
                                        value={wasteForm.reason}
                                        onChange={(e) => setWasteForm({ ...wasteForm, reason: e.target.value })}
                                        className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                    >
                                        <option value="cutting_error">Error de corte</option>
                                        <option value="factory_defect">Defecto de fábrica</option>
                                        <option value="end_of_roll">Fin de rollo</option>
                                        <option value="damaged">Daño en almacén</option>
                                    </select>
                                </div>
                            </div>
                            <div>
                                <label className="block text-xs font-bold text-gray-600 dark:text-gray-300 mb-1">
                                    Observación Técnica
                                </label>
                                <textarea
                                    rows={2}
                                    value={wasteForm.description}
                                    onChange={(e) => setWasteForm({ ...wasteForm, description: e.target.value })}
                                    placeholder="Detalle del tramo descartado..."
                                    className="w-full px-3 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-sm text-gray-900 dark:text-white"
                                />
                            </div>
                            <button
                                type="submit"
                                disabled={submitting}
                                className="w-full py-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white font-bold text-xs uppercase tracking-wider shadow-md"
                            >
                                Registrar Evento de Merma
                            </button>
                        </form>

                        <div className="lg:col-span-2 card overflow-hidden bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                            <div
                                className="overflow-x-auto"
                                tabIndex={0}
                                role="region"
                                aria-label="Tabla de eventos de merma"
                            >
                                <table className="w-full text-left border-collapse">
                                    <thead>
                                        <tr className="border-b border-gray-100 dark:border-slate-800 text-[11px] font-bold uppercase text-gray-400 bg-gray-50/50 dark:bg-slate-800/40">
                                            <th className="p-3.5">Fecha</th>
                                            <th className="p-3.5">Tela / Lote</th>
                                            <th className="p-3.5">Causa</th>
                                            <th className="p-3.5">Metros</th>
                                            <th className="p-3.5">Impacto</th>
                                        </tr>
                                    </thead>
                                    <tbody className="divide-y divide-gray-100 dark:divide-slate-800 text-xs">
                                        {vendorWaste.map((w) => (
                                            <tr key={w.id}>
                                                <td className="p-3.5 text-gray-500">
                                                    {w.date ? new Date(w.date).toLocaleDateString('es-CO') : 'Reciente'}
                                                </td>
                                                <td className="p-3.5 font-bold text-gray-900 dark:text-white">
                                                    {w.productName || 'Tela'}
                                                    {w.batchId && (
                                                        <span className="block text-[10px] font-mono text-gray-400">
                                                            Lote: {w.batchId}
                                                        </span>
                                                    )}
                                                </td>
                                                <td className="p-3.5">
                                                    <span className="font-semibold text-rose-600 dark:text-rose-400">
                                                        {w.reason}
                                                    </span>
                                                    {w.description && (
                                                        <span className="block text-[11px] text-gray-500">
                                                            {w.description}
                                                        </span>
                                                    )}
                                                </td>
                                                <td className="p-3.5 font-black text-gray-900 dark:text-white">
                                                    {Number(w.meters || 0).toFixed(2)} m
                                                </td>
                                                <td className="p-3.5 font-bold text-rose-600 dark:text-rose-400">
                                                    {formatCurrency(w.costImpact || 0)}
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                )}
            </PaginaAnimada>
        </LayoutPanel>
    );
}

export default BodegaCorteVendedor;
