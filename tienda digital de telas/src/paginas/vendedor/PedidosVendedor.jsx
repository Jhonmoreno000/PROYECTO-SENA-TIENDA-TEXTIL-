import React, { useState, useEffect, useRef } from 'react';
import { Link } from 'react-router-dom';
import {
    ShoppingBag as FiShoppingBag,
    Clock as FiClock,
    CheckCircle2 as FiCheckCircle,
    Truck as FiTruck,
    Package as FiPackage,
    Scissors as FiScissors,
    MapPin as FiMapPin,
    Phone as FiPhone,
    Printer as FiPrinter,
    Eye as FiEye,
    X as FiX,
    Layers as FiLayers
} from 'lucide-react';
import LayoutPanel from '../../componentes/layouts/LayoutPanel';
import TarjetaMetrica from '../../componentes/dashboard/MetricCard';
import BackButton from '../../componentes/dashboard/BackButton';
import PaginaAnimada from '../../componentes/PaginaAnimada';
import enlacesVendedor from '../../datos/enlacesVendedor';
import { useAutenticacion } from '../../contextos/ContextoAutenticacion';
import { useMetricas } from '../../contextos/ContextoMetricas';
import { useWebSocket } from '../../contextos/ContextoWebSocket';
import { formatCurrency } from '../../utilidades/formateadores';
import { getApiUrl } from '../../config';

const TRANSPORTADORAS = [
    'Coordinadora Mercantil',
    'Servientrega Premier',
    'Inter Rapidísimo',
    'TCC Carga Textil',
    'Envia Colvanes'
];

function PedidosVendedor() {
    const { user } = useAutenticacion();
    const { getOrdersBySeller, updateOrderStatus } = useMetricas();
    const { conectado } = useWebSocket();
    const [statusFilter, setStatusFilter] = useState('all');
    const [rollosDisponibles, setRollosDisponibles] = useState([]);
    const [selectedOrder, setSelectedOrder] = useState(null);
    const [modalAction, setModalAction] = useState(null);
    const [formState, setFormState] = useState({
        carrier: 'Coordinadora Mercantil',
        trackingNumber: '',
        rollCode: '',
        notes: ''
    });
    const dialogRef = useRef(null);

    const sellerOrders = (getOrdersBySeller(user?.id) || []).map(order => ({
        ...order,
        clientName: order.client || order.clientName || order.nombreCliente || 'Cliente',
        date: order.date || order.orderDate || order.fecha || '',
        itemCount: Array.isArray(order.lineItems) && order.lineItems.length > 0
            ? order.lineItems.length
            : (Array.isArray(order.items) ? order.items.length : (Number(order.items) || 1)),
    }));

    useEffect(() => {
        fetch(getApiUrl('/api/inventario/rollos'))
            .then(r => r.ok ? r.json() : [])
            .then(data => {
                if (Array.isArray(data)) setRollosDisponibles(data);
            })
            .catch(() => {});
    }, []);

    // Fallback de light-dismiss para navegadores sin soporte nativo de closedby="any"
    useEffect(() => {
        const dialog = dialogRef.current;
        if (!dialog || ('closedBy' in HTMLDialogElement.prototype)) return;
        const handleBackdropClick = (event) => {
            if (event.target !== dialog) return;
            const rect = dialog.getBoundingClientRect();
            const inside = (
                rect.top <= event.clientY &&
                event.clientY <= rect.top + rect.height &&
                rect.left <= event.clientX &&
                event.clientX <= rect.left + rect.width
            );
            if (!inside) dialog.close();
        };
        dialog.addEventListener('click', handleBackdropClick);
        return () => dialog.removeEventListener('click', handleBackdropClick);
    }, [modalAction]);

    const filteredOrders = statusFilter === 'all'
        ? sellerOrders
        : sellerOrders.filter(o => o.status === statusFilter);

    const openTransitionModal = (order, nextStatus, titleLabel) => {
        const defaultRoll = rollosDisponibles.find(r =>
            Array.isArray(order.productIds) && order.productIds.includes(Number(r.productId ?? r.idProducto))
        )?.rollCode || rollosDisponibles[0]?.rollCode || 'ROL-001';

        setFormState({
            carrier: order.carrier || order.transportadora || 'Coordinadora Mercantil',
            trackingNumber: order.trackingNumber || order.numeroGuia || `CRD-7845${String(order.id).padStart(4, '0')}`,
            rollCode: defaultRoll,
            notes: order.notes || ''
        });
        setModalAction({ order, nextStatus, titleLabel });
        setTimeout(() => {
            if (dialogRef.current && !dialogRef.current.open) {
                dialogRef.current.showModal();
            }
        }, 0);
    };

    const closeTransitionModal = () => {
        if (dialogRef.current?.open) dialogRef.current.close();
        setModalAction(null);
    };

    const handleConfirmTransition = async (e) => {
        e.preventDefault();
        if (!modalAction) return;
        const { order, nextStatus } = modalAction;
        await updateOrderStatus(order.id, nextStatus, {
            carrier: formState.carrier,
            trackingNumber: formState.trackingNumber,
            rollCode: formState.rollCode,
            notes: formState.notes
        });
        closeTransitionModal();
    };

    const handlePrintThermalLabel = (order) => {
        const lastRollEvent = [...(order.trackingEvents || [])].reverse().find(ev => ev.rollCode || ev.codigoRollo);
        const rollCode = lastRollEvent?.rollCode || lastRollEvent?.codigoRollo || 'ROL-001';
        const tela = Array.isArray(order.productNames) && order.productNames.length > 0
            ? order.productNames[0]
            : (order.lineItems?.[0]?.name || 'Tela Textil D&D');
        const metros = order.totalMeters > 0 ? order.totalMeters : (order.lineItems?.[0]?.quantity || 5);
        const url = getApiUrl(`/api/inventario/etiqueta?formato=html&codigo=${encodeURIComponent(rollCode)}&tela=${encodeURIComponent(tela)}&metros=${encodeURIComponent(metros)}`);
        window.open(url, '_blank', 'noopener,noreferrer');
    };

    const getStatusBadge = (status) => {
        const statusConfig = {
            pending: { bg: 'bg-gray-100 text-gray-800 dark:bg-slate-800 dark:text-gray-300', label: 'Pendiente Pago' },
            paid: { bg: 'bg-amber-100 text-amber-800 dark:bg-amber-900/30 dark:text-amber-300', label: 'Pagado' },
            confirmed: { bg: 'bg-amber-100 text-amber-800 dark:bg-amber-900/30 dark:text-amber-300', label: 'Confirmado' },
            cutting: { bg: 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-300', label: 'En Corte' },
            packed: { bg: 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-300', label: 'Empacado QR' },
            shipped: { bg: 'bg-indigo-100 text-indigo-800 dark:bg-indigo-900/30 dark:text-indigo-300', label: 'Enviado' },
            delivered: { bg: 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/30 dark:text-emerald-300', label: 'Entregado' },
            cancelled: { bg: 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-300', label: 'Cancelado' },
        };
        const config = statusConfig[status] || statusConfig.pending;
        return (
            <span className={`px-3 py-1 rounded-full text-xs font-bold ${config.bg}`}>
                {config.label}
            </span>
        );
    };

    const stats = {
        total: sellerOrders.length,
        paid: sellerOrders.filter(o => o.status === 'paid' || o.status === 'confirmed').length,
        inProcess: sellerOrders.filter(o => o.status === 'cutting' || o.status === 'packed').length,
        shipped: sellerOrders.filter(o => o.status === 'shipped').length,
        delivered: sellerOrders.filter(o => o.status === 'delivered').length,
    };

    return (
        <LayoutPanel title="Gestión y Seguimiento de Pedidos" links={enlacesVendedor}>
            <PaginaAnimada>
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 mb-6">
                    <BackButton to="/vendedor" label="Volver a Resumen" />
                    <div className="flex flex-wrap items-center gap-3">
                        <span className={`inline-flex items-center gap-2 px-3 py-1.5 rounded-full text-xs font-bold border ${
                            conectado
                                ? 'bg-emerald-50 text-emerald-700 border-emerald-200 dark:bg-emerald-950/30 dark:text-emerald-300 dark:border-emerald-800'
                                : 'bg-amber-50 text-amber-700 border-amber-200 dark:bg-amber-950/30 dark:text-amber-300'
                        }`}>
                            <span className={`w-2 h-2 rounded-full ${conectado ? 'bg-emerald-500 animate-pulse' : 'bg-amber-500'}`} />
                            {conectado ? 'Trazabilidad WebSocket en Vivo' : 'Modo Sincronización HTTP'}
                        </span>
                        <Link
                            to="/vendedor/bodega"
                            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-slate-900 text-white dark:bg-amber-600 font-bold text-xs hover:opacity-90 transition-all shadow-sm"
                        >
                            <FiLayers className="w-4 h-4" /> Ir a Bodega, Rollos y Mesa de Corte
                        </Link>
                    </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4 mb-8">
                    <TarjetaMetrica title="Total Pedidos" value={stats.total} icon={FiShoppingBag} color="blue" />
                    <TarjetaMetrica title="Por Cortar" value={stats.paid} icon={FiClock} color="yellow" />
                    <TarjetaMetrica title="Corte / Empaque" value={stats.inProcess} icon={FiScissors} color="orange" />
                    <TarjetaMetrica title="En Tránsito" value={stats.shipped} icon={FiTruck} color="purple" />
                    <TarjetaMetrica title="Entregados" value={stats.delivered} icon={FiCheckCircle} color="green" />
                </div>

                <div className="card p-6 mb-6">
                    <div className="flex flex-wrap gap-2">
                        {[
                            { key: 'all', label: `Todos (${sellerOrders.length})` },
                            { key: 'paid', label: `Pagados (${stats.paid})` },
                            { key: 'cutting', label: 'En Corte' },
                            { key: 'packed', label: 'Empacados' },
                            { key: 'shipped', label: `Enviados (${stats.shipped})` },
                            { key: 'delivered', label: `Entregados (${stats.delivered})` },
                        ].map(tab => (
                            <button
                                key={tab.key}
                                onClick={() => setStatusFilter(tab.key)}
                                className={`px-4 py-2 rounded-xl font-bold text-xs transition-all ${
                                    statusFilter === tab.key
                                        ? 'bg-primary-600 text-white shadow-sm'
                                        : 'bg-gray-100 text-gray-700 hover:bg-gray-200 dark:bg-slate-800 dark:text-gray-300'
                                }`}
                            >
                                {tab.label}
                            </button>
                        ))}
                    </div>
                </div>

                <div className="card overflow-hidden">
                    <div className="p-6 border-b border-gray-200 dark:border-slate-700 flex items-center justify-between">
                        <div>
                            <h2 className="text-lg font-black text-gray-900 dark:text-white">
                                Despachos, Cortes y Guías ({filteredOrders.length})
                            </h2>
                            <p className="text-xs text-gray-500 dark:text-gray-400">
                                Cada cambio de estado registra rollo, transportadora y guía en PostgreSQL y notifica en tiempo real al cliente.
                            </p>
                        </div>
                    </div>

                    {filteredOrders.length === 0 ? (
                        <div className="text-center py-12">
                            <FiShoppingBag className="w-14 h-14 text-gray-300 mx-auto mb-3" />
                            <p className="text-gray-500 font-medium">No hay pedidos en este estado.</p>
                        </div>
                    ) : (
                        <div tabIndex={0} role="region" aria-label="Tabla de pedidos del vendedor" className="overflow-x-auto">
                            <table className="w-full">
                                <thead className="bg-gray-50 dark:bg-slate-800/80 border-b border-gray-200 dark:border-slate-700">
                                    <tr>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Pedido</th>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Cliente y Destino</th>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Telas y Metraje</th>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Guía / Transporte</th>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Total / Neto</th>
                                        <th className="text-left py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Estado</th>
                                        <th className="text-right py-3.5 px-4 text-xs font-bold uppercase text-gray-500">Acciones Operativas</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-gray-100 dark:divide-slate-800">
                                    {filteredOrders.map(order => (
                                        <tr key={order.id} className="hover:bg-gray-50/80 dark:hover:bg-slate-800/40 transition-colors">
                                            <th scope="row" className="py-4 px-4 text-left font-mono font-black text-sm text-primary-600 dark:text-primary-400">
                                                #{String(order.id).padStart(4, '0')}
                                                <span className="block text-[11px] font-normal text-gray-400">
                                                    {order.date ? new Date(order.date).toLocaleDateString('es-CO') : ''}
                                                </span>
                                            </th>
                                            <td className="py-4 px-4">
                                                <p className="font-bold text-sm text-gray-900 dark:text-white">{order.clientName}</p>
                                                <p className="text-xs text-gray-500 flex items-center gap-1 mt-0.5">
                                                    <FiMapPin className="w-3 h-3 text-primary-500 shrink-0" />
                                                    <span className="truncate max-w-[200px]">
                                                        {order.shippingAddress || 'Dirección registrada'} {order.shippingCity ? `(${order.shippingCity})` : ''}
                                                    </span>
                                                </p>
                                                {order.clientPhone && (
                                                    <p className="text-[11px] text-gray-400 flex items-center gap-1">
                                                        <FiPhone className="w-3 h-3" /> {order.clientPhone}
                                                    </p>
                                                )}
                                            </td>
                                            <td className="py-4 px-4">
                                                {Array.isArray(order.lineItems) && order.lineItems.length > 0 ? (
                                                    <div className="space-y-1">
                                                        {order.lineItems.map((it, i) => (
                                                            <div key={i} className="text-xs font-semibold text-gray-800 dark:text-gray-200">
                                                                • {it.name || 'Tela'} — <span className="text-primary-600 dark:text-amber-400 font-bold">{it.quantity} m</span>
                                                            </div>
                                                        ))}
                                                    </div>
                                                ) : (
                                                    <span className="text-xs text-gray-600 dark:text-gray-300 font-semibold">
                                                        {(order.productNames || []).join(', ') || `${order.itemCount} artículo(s)`}
                                                        {order.totalMeters > 0 ? ` (${order.totalMeters} m)` : ''}
                                                    </span>
                                                )}
                                            </td>
                                            <td className="py-4 px-4">
                                                {order.trackingNumber ? (
                                                    <div>
                                                        <span className="font-mono text-xs font-bold text-gray-900 dark:text-white block">
                                                            {order.trackingNumber}
                                                        </span>
                                                        <span className="text-[11px] text-gray-500">
                                                            {order.carrier || 'Transportadora asignada'}
                                                        </span>
                                                    </div>
                                                ) : (
                                                    <span className="text-xs text-gray-400 italic">Sin guía aún</span>
                                                )}
                                            </td>
                                            <td className="py-4 px-4">
                                                <p className="font-black text-sm text-gray-900 dark:text-white">
                                                    {formatCurrency(order.total)}
                                                </p>
                                                <p className="text-[11px] text-emerald-600 dark:text-emerald-400 font-bold">
                                                    Neto: {formatCurrency(order.sellerNetEarnings || order.total * 0.9)}
                                                </p>
                                            </td>
                                            <td className="py-4 px-4">
                                                {getStatusBadge(order.status)}
                                            </td>
                                            <td className="py-4 px-4">
                                                <div className="flex flex-wrap gap-1.5 justify-end">
                                                    {(order.status === 'paid' || order.status === 'confirmed' || order.status === 'pending') && (
                                                        <button
                                                            onClick={() => openTransitionModal(order, 'cutting', 'Iniciar Corte Continuo en Bodega')}
                                                            className="px-3 py-1.5 bg-amber-600 text-white rounded-lg text-xs font-bold hover:bg-amber-700 transition-colors flex items-center gap-1"
                                                        >
                                                            <FiScissors className="w-3.5 h-3.5" /> Iniciar Corte
                                                        </button>
                                                    )}
                                                    {order.status === 'cutting' && (
                                                        <button
                                                            onClick={() => openTransitionModal(order, 'packed', 'Confirmar Empaque y Etiqueta QR')}
                                                            className="px-3 py-1.5 bg-blue-600 text-white rounded-lg text-xs font-bold hover:bg-blue-700 transition-colors flex items-center gap-1"
                                                        >
                                                            <FiPackage className="w-3.5 h-3.5" /> Marcar Empacado
                                                        </button>
                                                    )}
                                                    {order.status === 'packed' && (
                                                        <button
                                                            onClick={() => openTransitionModal(order, 'shipped', 'Despachar con Transportadora y Guía')}
                                                            className="px-3 py-1.5 bg-indigo-600 text-white rounded-lg text-xs font-bold hover:bg-indigo-700 transition-colors flex items-center gap-1"
                                                        >
                                                            <FiTruck className="w-3.5 h-3.5" /> Despachar Guía
                                                        </button>
                                                    )}
                                                    {order.status === 'shipped' && (
                                                        <button
                                                            onClick={() => openTransitionModal(order, 'delivered', 'Confirmar Entrega al Cliente')}
                                                            className="px-3 py-1.5 bg-emerald-600 text-white rounded-lg text-xs font-bold hover:bg-emerald-700 transition-colors flex items-center gap-1"
                                                        >
                                                            <FiCheckCircle className="w-3.5 h-3.5" /> Entregado
                                                        </button>
                                                    )}
                                                    <button
                                                        onClick={() => handlePrintThermalLabel(order)}
                                                        title="Imprimir Etiqueta Térmica QR 100x50mm"
                                                        className="p-2 rounded-lg bg-gray-100 hover:bg-gray-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-gray-700 dark:text-gray-200 transition-colors"
                                                    >
                                                        <FiPrinter className="w-4 h-4" />
                                                    </button>
                                                    <button
                                                        onClick={() => setSelectedOrder(selectedOrder?.id === order.id ? null : order)}
                                                        title="Ver línea de tiempo y detalle"
                                                        className="p-2 rounded-lg bg-gray-100 hover:bg-gray-200 dark:bg-slate-800 dark:hover:bg-slate-700 text-gray-700 dark:text-gray-200 transition-colors"
                                                    >
                                                        <FiEye className="w-4 h-4" />
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                </div>

                {/* Panel desplegable de bitácora real del pedido seleccionado */}
                {selectedOrder && (
                    <div className="card p-6 mt-6 border-2 border-primary-500/30">
                        <div className="flex items-center justify-between mb-4">
                            <div>
                                <h3 className="text-base font-black text-gray-900 dark:text-white">
                                    Bitácora Real en PostgreSQL — Pedido #{String(selectedOrder.id).padStart(4, '0')}
                                </h3>
                                <p className="text-xs text-gray-500">
                                    Cliente: {selectedOrder.clientName} · Destino: {selectedOrder.shippingAddress} ({selectedOrder.shippingCity})
                                </p>
                            </div>
                            <button
                                onClick={() => setSelectedOrder(null)}
                                className="p-1.5 rounded-lg text-gray-400 hover:text-gray-700"
                                aria-label="Cerrar bitácora"
                            >
                                <FiX className="w-5 h-5" />
                            </button>
                        </div>
                        <div className="space-y-3">
                            {(selectedOrder.trackingEvents || []).length === 0 ? (
                                <p className="text-xs text-gray-500">Sin eventos registrados aún.</p>
                            ) : (
                                selectedOrder.trackingEvents.map((ev, i) => (
                                    <div key={i} className="p-3.5 rounded-xl bg-gray-50 dark:bg-slate-800/60 border border-gray-200 dark:border-slate-700 flex flex-col sm:flex-row sm:items-center justify-between gap-2">
                                        <div>
                                            <p className="text-xs font-black text-gray-900 dark:text-white">
                                                {ev.title || ev.titulo}
                                                {ev.rollCode && (
                                                    <span className="ml-2 px-2 py-0.5 rounded bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300 font-mono text-[11px]">
                                                        Rollo: {ev.rollCode}
                                                    </span>
                                                )}
                                                {ev.trackingNumber && (
                                                    <span className="ml-2 px-2 py-0.5 rounded bg-blue-100 text-blue-800 dark:bg-blue-900/40 dark:text-blue-300 font-mono text-[11px]">
                                                        Guía: {ev.trackingNumber}
                                                    </span>
                                                )}
                                            </p>
                                            <p className="text-xs text-gray-600 dark:text-gray-300 mt-0.5">
                                                {ev.description || ev.descripcion}
                                            </p>
                                        </div>
                                        <div className="text-right text-[11px] text-gray-400 font-mono shrink-0">
                                            <div>{ev.responsible || ev.responsable}</div>
                                            <div>{ev.timestamp ? new Date(ev.timestamp).toLocaleString('es-CO') : ''}</div>
                                        </div>
                                    </div>
                                ))
                            )}
                        </div>
                    </div>
                )}

                {/* Modal nativo <dialog> para registrar corte, rollo, transportadora y guía */}
                <dialog
                    ref={dialogRef}
                    closedby="any"
                    aria-labelledby="modal-seguimiento-titulo"
                    onClose={() => setModalAction(null)}
                    className="w-full max-w-lg rounded-2xl p-0 bg-white dark:bg-slate-900 text-gray-900 dark:text-white shadow-2xl border border-gray-200 dark:border-slate-700 backdrop:bg-slate-950/60 backdrop:backdrop-blur-sm"
                >
                    {modalAction && (
                        <form onSubmit={handleConfirmTransition} className="p-6 space-y-4">
                            <div className="flex items-center justify-between border-b border-gray-100 dark:border-slate-800 pb-3">
                                <h1 id="modal-seguimiento-titulo" className="text-lg font-black">
                                    {modalAction.titleLabel} — Pedido #{modalAction.order.id}
                                </h1>
                                <button
                                    type="button"
                                    onClick={closeTransitionModal}
                                    aria-label="Cerrar modal"
                                    className="p-1.5 rounded-lg text-gray-400 hover:text-gray-700 dark:hover:text-gray-200"
                                >
                                    <FiX className="w-5 h-5" />
                                </button>
                            </div>

                            <div>
                                <label className="block text-xs font-bold uppercase text-gray-500 mb-1">
                                    Rollo Físico Asignado (`rollos_textil`)
                                </label>
                                <select
                                    value={formState.rollCode}
                                    onChange={e => setFormState(s => ({ ...s, rollCode: e.target.value }))}
                                    className="w-full px-3.5 py-2.5 rounded-xl border border-gray-200 dark:border-slate-700 bg-gray-50 dark:bg-slate-800 text-sm font-semibold"
                                >
                                    {rollosDisponibles.map(r => (
                                        <option key={r.rollCode || r.codigoRollo} value={r.rollCode || r.codigoRollo}>
                                            {r.rollCode || r.codigoRollo} — {r.productName || r.nombreProducto || 'Rollo'} ({r.remainingMeters ?? r.metrajeRemanente}m disp.)
                                        </option>
                                    ))}
                                    {rollosDisponibles.length === 0 && <option value="ROL-001">ROL-001 (Bodega Principal)</option>}
                                </select>
                            </div>

                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                                <div>
                                    <label className="block text-xs font-bold uppercase text-gray-500 mb-1">
                                        Transportadora Oficial
                                    </label>
                                    <select
                                        value={formState.carrier}
                                        onChange={e => setFormState(s => ({ ...s, carrier: e.target.value }))}
                                        className="w-full px-3.5 py-2.5 rounded-xl border border-gray-200 dark:border-slate-700 bg-gray-50 dark:bg-slate-800 text-sm font-semibold"
                                    >
                                        {TRANSPORTADORAS.map(t => (
                                            <option key={t} value={t}>{t}</option>
                                        ))}
                                    </select>
                                </div>
                                <div>
                                    <label className="block text-xs font-bold uppercase text-gray-500 mb-1">
                                        Número de Guía Real
                                    </label>
                                    <input
                                        type="text"
                                        required
                                        autofocus="true"
                                        value={formState.trackingNumber}
                                        onChange={e => setFormState(s => ({ ...s, trackingNumber: e.target.value }))}
                                        placeholder="Ej: CRD-7845120091"
                                        className="w-full px-3.5 py-2.5 rounded-xl border border-gray-200 dark:border-slate-700 bg-gray-50 dark:bg-slate-800 text-sm font-mono font-bold"
                                    />
                                </div>
                            </div>

                            <div>
                                <label className="block text-xs font-bold uppercase text-gray-500 mb-1">
                                    Observación Técnica / Bitácora para el Cliente
                                </label>
                                <textarea
                                    rows={3}
                                    value={formState.notes}
                                    onChange={e => setFormState(s => ({ ...s, notes: e.target.value }))}
                                    placeholder="Ej: Corte continuo verificado sin empalmes, empacado en tubo rígido..."
                                    className="w-full px-3.5 py-2.5 rounded-xl border border-gray-200 dark:border-slate-700 bg-gray-50 dark:bg-slate-800 text-sm"
                                />
                            </div>

                            <div className="flex justify-end gap-2 pt-2">
                                <button
                                    type="button"
                                    onClick={closeTransitionModal}
                                    className="px-4 py-2.5 rounded-xl bg-gray-100 dark:bg-slate-800 text-gray-700 dark:text-gray-300 text-xs font-bold"
                                >
                                    Cancelar
                                </button>
                                <button
                                    type="submit"
                                    className="px-5 py-2.5 rounded-xl bg-primary-600 hover:bg-primary-700 text-white text-xs font-black shadow-md"
                                >
                                    Guardar y Notificar en Vivo
                                </button>
                            </div>
                        </form>
                    )}
                </dialog>
            </PaginaAnimada>
        </LayoutPanel>
    );
}

export default PedidosVendedor;
