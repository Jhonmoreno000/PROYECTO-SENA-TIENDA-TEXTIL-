import React, { useState, useEffect, useCallback } from 'react';
import {
    Truck,
    ShieldCheck,
    Search,
    RefreshCw,
    Clock,
    Layers,
    ChevronDown,
    ChevronUp,
    UserCheck,
    Store
} from 'lucide-react';
import LayoutPanel from '../../componentes/layouts/LayoutPanel';
import PaginaAnimada from '../../componentes/PaginaAnimada';
import enlacesAdmin from '../../datos/enlacesAdmin';
import BackButton from '../../componentes/dashboard/BackButton';
import { useMetricas } from '../../contextos/ContextoMetricas';
import { useWebSocket } from '../../contextos/ContextoWebSocket';
import { apiFetch } from '../../servicios/apiClient';
import { formatCurrency } from '../../utilidades/formateadores';

function SeguimientoPedidosAdmin() {
    const { orders, refreshData } = useMetricas();
    const { ultimoEvento, conectado } = useWebSocket();

    const [activeTab, setActiveTab] = useState('pedidos');
    const [searchQuery, setSearchQuery] = useState('');
    const [statusFilter, setStatusFilter] = useState('all');
    const [expandedOrderId, setExpandedOrderId] = useState(null);
    const [auditLogs, setAuditLogs] = useState([]);
    const [loadingAudit, setLoadingAudit] = useState(false);

    const cargarAuditoria = useCallback(async () => {
        setLoadingAudit(true);
        try {
            const data = await apiFetch('/api/auditoria');
            if (Array.isArray(data)) {
                setAuditLogs(data);
            }
        } catch {
            // Mantiene el estado actual
        } finally {
            setLoadingAudit(false);
        }
    }, []);

    useEffect(() => {
        cargarAuditoria();
    }, [cargarAuditoria, ultimoEvento]);

    const filteredOrders = (orders || []).filter((o) => {
        const matchesStatus = statusFilter === 'all' || String(o.status || '').toLowerCase() === statusFilter;
        const q = searchQuery.trim().toLowerCase();
        if (!q) return matchesStatus;
        const text = [
            o.id,
            o.client,
            o.sellerStore,
            o.sellerName,
            o.trackingNumber,
            o.carrier,
            o.shippingCity
        ]
            .filter(Boolean)
            .join(' ')
            .toLowerCase();
        return matchesStatus && text.includes(q);
    });

    const totalRevenue = (orders || []).reduce((acc, o) => acc + Number(o.total || 0), 0);
    const totalCommission = (orders || []).reduce((acc, o) => acc + Number(o.commissionAmount || 0), 0);
    const inTransitCount = (orders || []).filter((o) =>
        ['cutting', 'en_corte', 'packed', 'empacado', 'shipped', 'enviado'].includes(String(o.status || '').toLowerCase())
    ).length;

    return (
        <LayoutPanel title="Seguimiento Global de Pedidos y Auditoría" links={enlacesAdmin}>
            <PaginaAnimada className="max-w-7xl mx-auto">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
                    <div>
                        <BackButton to="/admin" />
                        <h1 className="text-2xl font-black text-gray-900 dark:text-white tracking-tight mt-2">
                            Supervisión Logística Global y Bitácora Forense
                        </h1>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Monitoreo de solo lectura sobre despachos multivendedor, rollos cortados, guías de transporte y tabla auditoria_sistema.
                        </p>
                    </div>
                    <div className="flex items-center gap-3">
                        <span className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-emerald-50 dark:bg-emerald-950/40 border border-emerald-200 dark:border-emerald-800 text-xs font-bold text-emerald-700 dark:text-emerald-300">
                            <span className="h-2 w-2 rounded-full bg-emerald-500 animate-ping" />
                            {conectado ? 'WebSocket Activo' : 'PostgreSQL En Línea'}
                        </span>
                        <button
                            type="button"
                            onClick={() => { refreshData(); cargarAuditoria(); }}
                            className="inline-flex items-center gap-2 px-3.5 py-2 rounded-xl bg-white dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-xs font-bold text-gray-700 dark:text-gray-200 shadow-sm"
                        >
                            <RefreshCw className={`w-4 h-4 ${loadingAudit ? 'animate-spin text-primary-500' : ''}`} />
                            Actualizar
                        </button>
                    </div>
                </div>

                {/* KPIs */}
                <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
                    <div className="card p-4 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase text-gray-400">Pedidos Auditados</p>
                        <p className="text-2xl font-black text-gray-900 dark:text-white mt-1">{orders.length}</p>
                    </div>
                    <div className="card p-4 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase text-gray-400">En Corte / Ruta</p>
                        <p className="text-2xl font-black text-primary-600 dark:text-primary-400 mt-1">{inTransitCount}</p>
                    </div>
                    <div className="card p-4 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase text-gray-400">GMV Liquidado</p>
                        <p className="text-xl font-black text-emerald-600 dark:text-emerald-400 mt-1">
                            {formatCurrency(totalRevenue)}
                        </p>
                    </div>
                    <div className="card p-4 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <p className="text-xs font-bold uppercase text-gray-400">Comisión D&D + Eventos Forenses</p>
                        <p className="text-xl font-black text-amber-600 dark:text-amber-400 mt-1">
                            {formatCurrency(totalCommission)} · {auditLogs.length} logs
                        </p>
                    </div>
                </div>

                {/* Pestañas */}
                <div className="flex flex-wrap gap-2 mb-6">
                    <button
                        type="button"
                        onClick={() => setActiveTab('pedidos')}
                        className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all ${
                            activeTab === 'pedidos'
                                ? 'bg-primary-600 text-white shadow-md'
                                : 'bg-white dark:bg-slate-800 text-gray-600 dark:text-gray-300 border border-gray-200 dark:border-slate-700'
                        }`}
                    >
                        <Truck className="w-4 h-4" /> Seguimiento Global de Pedidos ({orders.length})
                    </button>
                    <button
                        type="button"
                        onClick={() => setActiveTab('auditoria')}
                        className={`inline-flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all ${
                            activeTab === 'auditoria'
                                ? 'bg-primary-600 text-white shadow-md'
                                : 'bg-white dark:bg-slate-800 text-gray-600 dark:text-gray-300 border border-gray-200 dark:border-slate-700'
                        }`}
                    >
                        <ShieldCheck className="w-4 h-4" /> Bitácora Forense del Sistema ({auditLogs.length})
                    </button>
                </div>

                {activeTab === 'pedidos' ? (
                    <div className="space-y-4">
                        <div className="card p-4 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 flex flex-col md:flex-row gap-3">
                            <div className="relative flex-1">
                                <Search className="w-4 h-4 text-gray-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
                                <input
                                    type="text"
                                    value={searchQuery}
                                    onChange={(e) => setSearchQuery(e.target.value)}
                                    placeholder="Buscar por pedido, cliente, tienda vendedora, guía o transportadora..."
                                    className="w-full pl-10 pr-4 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-xs font-medium text-gray-900 dark:text-white"
                                />
                            </div>
                            <select
                                value={statusFilter}
                                onChange={(e) => setStatusFilter(e.target.value)}
                                className="px-3.5 py-2 rounded-xl bg-gray-50 dark:bg-slate-800 border border-gray-200 dark:border-slate-700 text-xs font-bold text-gray-700 dark:text-gray-200"
                            >
                                <option value="all">Todos los estados</option>
                                <option value="paid">Pagados</option>
                                <option value="cutting">En Corte</option>
                                <option value="packed">Empacados</option>
                                <option value="shipped">Enviados</option>
                                <option value="delivered">Entregados</option>
                            </select>
                        </div>

                        <div className="card overflow-hidden bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                            <div
                                className="overflow-x-auto"
                                tabIndex={0}
                                role="region"
                                aria-label="Tabla global de seguimiento de pedidos del marketplace"
                            >
                                <table className="w-full text-left border-collapse">
                                    <thead>
                                        <tr className="border-b border-gray-100 dark:border-slate-800 text-[11px] font-bold uppercase text-gray-400 bg-gray-50/50 dark:bg-slate-800/40">
                                            <th className="p-3.5">Pedido</th>
                                            <th className="p-3.5">Tienda Vendedora</th>
                                            <th className="p-3.5">Cliente / Destino</th>
                                            <th className="p-3.5">Transportadora y Guía</th>
                                            <th className="p-3.5">Total / Comisión</th>
                                            <th className="p-3.5">Estado</th>
                                            <th className="p-3.5 text-right">Trazabilidad</th>
                                        </tr>
                                    </thead>
                                    <tbody className="divide-y divide-gray-100 dark:divide-slate-800 text-xs">
                                        {filteredOrders.map((order) => {
                                            const isExpanded = expandedOrderId === order.id;
                                            const events = Array.isArray(order.trackingEvents) ? order.trackingEvents : [];
                                            return (
                                                <React.Fragment key={order.id}>
                                                    <tr className="hover:bg-gray-50/70 dark:hover:bg-slate-800/40">
                                                        <td className="p-3.5 font-mono font-black text-gray-900 dark:text-white">
                                                            #{String(order.id).padStart(4, '0')}
                                                            <span className="block text-[10px] font-sans text-gray-400">
                                                                {order.date ? new Date(order.date).toLocaleDateString('es-CO') : ''}
                                                            </span>
                                                        </td>
                                                        <td className="p-3.5">
                                                            <span className="inline-flex items-center gap-1 font-bold text-gray-900 dark:text-white">
                                                                <Store className="w-3.5 h-3.5 text-primary-500" />
                                                                {order.sellerStore || order.sellerName || 'D&D Textil'}
                                                            </span>
                                                        </td>
                                                        <td className="p-3.5">
                                                            <p className="font-bold text-gray-900 dark:text-white">{order.client}</p>
                                                            <p className="text-[11px] text-gray-500">
                                                                {order.shippingCity || order.shippingAddress || 'Medellín'}
                                                            </p>
                                                        </td>
                                                        <td className="p-3.5">
                                                            <p className="font-bold text-gray-800 dark:text-gray-200">
                                                                {order.carrier || 'Por despachar'}
                                                            </p>
                                                            <p className="text-[11px] font-mono text-primary-600 dark:text-primary-400">
                                                                {order.trackingNumber || 'Sin guía aún'}
                                                            </p>
                                                        </td>
                                                        <td className="p-3.5">
                                                            <p className="font-black text-gray-900 dark:text-white">
                                                                {formatCurrency(order.total)}
                                                            </p>
                                                            <p className="text-[10px] text-emerald-600 dark:text-emerald-400 font-bold">
                                                                Comisión: {formatCurrency(order.commissionAmount || 0)}
                                                            </p>
                                                        </td>
                                                        <td className="p-3.5">
                                                            <span className="px-2.5 py-1 rounded-full text-[10px] font-bold uppercase bg-primary-100 dark:bg-primary-950/60 text-primary-700 dark:text-primary-300">
                                                                {order.status}
                                                            </span>
                                                        </td>
                                                        <td className="p-3.5 text-right">
                                                            <button
                                                                type="button"
                                                                onClick={() => setExpandedOrderId(isExpanded ? null : order.id)}
                                                                className="inline-flex items-center gap-1 px-3 py-1.5 rounded-lg bg-gray-100 dark:bg-slate-800 text-gray-700 dark:text-gray-200 font-bold text-xs"
                                                            >
                                                                <Clock className="w-3.5 h-3.5 text-primary-500" />
                                                                {events.length} hitos
                                                                {isExpanded ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
                                                            </button>
                                                        </td>
                                                    </tr>
                                                    {isExpanded && (
                                                        <tr className="bg-gray-50/70 dark:bg-slate-800/30">
                                                            <td colSpan={7} className="p-4">
                                                                <div className="grid md:grid-cols-2 gap-4">
                                                                    <div>
                                                                        <h4 className="text-xs font-bold uppercase text-gray-500 mb-2">
                                                                            Telas Cortadas / Solicitadas
                                                                        </h4>
                                                                        <div className="space-y-1.5">
                                                                            {(order.lineItems || []).map((item, idx) => (
                                                                                <div
                                                                                    key={idx}
                                                                                    className="flex justify-between items-center p-2 rounded-lg bg-white dark:bg-slate-900 border border-gray-200 dark:border-slate-700"
                                                                                >
                                                                                    <span className="font-bold text-gray-800 dark:text-gray-200">
                                                                                        {item.name || item.nombre}
                                                                                    </span>
                                                                                    <span className="font-mono font-bold text-primary-600 dark:text-primary-400">
                                                                                        {item.meters ?? item.quantity} m · {formatCurrency(item.subtotal || 0)}
                                                                                    </span>
                                                                                </div>
                                                                            ))}
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <h4 className="text-xs font-bold uppercase text-gray-500 mb-2">
                                                                            Línea de Tiempo Real (eventos_seguimiento_pedido)
                                                                        </h4>
                                                                        <div className="space-y-2">
                                                                            {events.map((evt, idx) => (
                                                                                <div
                                                                                    key={evt.id || idx}
                                                                                    className="p-2.5 rounded-xl bg-white dark:bg-slate-900 border border-gray-200 dark:border-slate-700"
                                                                                >
                                                                                    <div className="flex justify-between items-center">
                                                                                        <span className="font-bold text-gray-900 dark:text-white">
                                                                                            {evt.title || evt.titulo}
                                                                                        </span>
                                                                                        <span className="text-[10px] font-mono text-gray-400">
                                                                                            {evt.createdAt ? new Date(evt.createdAt).toLocaleString('es-CO') : ''}
                                                                                        </span>
                                                                                    </div>
                                                                                    {evt.notes && (
                                                                                        <p className="text-[11px] text-gray-600 dark:text-gray-300 mt-0.5">
                                                                                            {evt.notes}
                                                                                        </p>
                                                                                    )}
                                                                                    <div className="flex flex-wrap gap-2 mt-1">
                                                                                        {evt.responsible && (
                                                                                            <span className="inline-flex items-center gap-1 text-[10px] font-bold text-emerald-600">
                                                                                                <UserCheck className="w-3 h-3" /> {evt.responsible}
                                                                                            </span>
                                                                                        )}
                                                                                        {evt.rollCode && (
                                                                                            <span className="inline-flex items-center gap-1 text-[10px] font-mono font-bold text-amber-600">
                                                                                                <Layers className="w-3 h-3" /> {evt.rollCode}
                                                                                            </span>
                                                                                        )}
                                                                                    </div>
                                                                                </div>
                                                                            ))}
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </td>
                                                        </tr>
                                                    )}
                                                </React.Fragment>
                                            );
                                        })}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                ) : (
                    <div className="card overflow-hidden bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <div className="p-5 border-b border-gray-100 dark:border-slate-800 flex justify-between items-center">
                            <div>
                                <h3 className="font-bold text-gray-900 dark:text-white text-sm">
                                    Bitácora Forense del Sistema (tabla auditoria_sistema)
                                </h3>
                                <p className="text-xs text-gray-500">
                                    Registro inmutable de transiciones de estado, bloqueos antifraude y operaciones críticas en PostgreSQL.
                                </p>
                            </div>
                            <span className="text-xs font-mono font-bold text-primary-600">
                                {auditLogs.length} registros
                            </span>
                        </div>
                        <div
                            className="overflow-x-auto"
                            tabIndex={0}
                            role="region"
                            aria-label="Tabla de auditoría forense del sistema"
                        >
                            <table className="w-full text-left border-collapse">
                                <thead>
                                    <tr className="border-b border-gray-100 dark:border-slate-800 text-[11px] font-bold uppercase text-gray-400 bg-gray-50/50 dark:bg-slate-800/40">
                                        <th className="p-3.5">ID</th>
                                        <th className="p-3.5">Fecha / Hora</th>
                                        <th className="p-3.5">Actor / Rol</th>
                                        <th className="p-3.5">Acción</th>
                                        <th className="p-3.5">Recurso</th>
                                        <th className="p-3.5">Detalle Técnico</th>
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-gray-100 dark:divide-slate-800 text-xs">
                                    {auditLogs.map((log) => (
                                        <tr key={log.id} className="hover:bg-gray-50/70 dark:hover:bg-slate-800/40">
                                            <td className="p-3.5 font-mono font-bold text-gray-500">#{log.id}</td>
                                            <td className="p-3.5 font-mono text-[11px] text-gray-500">
                                                {log.createdAt ? new Date(log.createdAt).toLocaleString('es-CO') : ''}
                                            </td>
                                            <td className="p-3.5">
                                                <span className="font-bold text-gray-900 dark:text-white">
                                                    {log.userName || 'Sistema'}
                                                </span>
                                                <span className="ml-2 px-2 py-0.5 rounded-full text-[10px] font-bold uppercase bg-gray-100 dark:bg-slate-800 text-gray-600 dark:text-gray-300">
                                                    {log.role}
                                                </span>
                                            </td>
                                            <td className="p-3.5 font-mono font-bold text-primary-600 dark:text-primary-400">
                                                {log.action}
                                            </td>
                                            <td className="p-3.5 font-mono text-gray-700 dark:text-gray-300">
                                                {log.resource}
                                            </td>
                                            <td className="p-3.5 text-gray-600 dark:text-gray-300 max-w-md">
                                                {log.details}
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    </div>
                )}
            </PaginaAnimada>
        </LayoutPanel>
    );
}

export default SeguimientoPedidosAdmin;
