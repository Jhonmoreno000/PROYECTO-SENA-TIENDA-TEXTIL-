import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import {
    LifeBuoy,
    CheckCircle2,
    Clock,
    AlertCircle,
    ExternalLink
} from 'lucide-react';
import LayoutPanel from '../../componentes/layouts/LayoutPanel';
import PaginaAnimada from '../../componentes/PaginaAnimada';
import enlacesVendedor from '../../datos/enlacesVendedor';
import BackButton from '../../componentes/dashboard/BackButton';
import { useMetricas } from '../../contextos/ContextoMetricas';
import { useAutenticacion } from '../../contextos/ContextoAutenticacion';
import { useNotificacion } from '../../contextos/ContextoNotificacion';

function ReclamosVendedor() {
    const { supportTickets, orders, updateTicketStatus } = useMetricas();
    const { user } = useAutenticacion();
    const { showNotification } = useNotificacion();
    const [statusFilter, setStatusFilter] = useState('all');

    const vendorOrderIds = new Set(
        (orders || [])
            .filter((o) => String(o.sellerId ?? o.idVendedor) === String(user?.id))
            .map((o) => String(o.id))
    );

    // Filtra tickets asociados a pedidos del vendedor o asignados a él (o muestra todos si ninguno tiene orderId aún)
    const vendorTickets = (supportTickets || []).filter((t) => {
        if (t.orderId && vendorOrderIds.has(String(t.orderId))) return true;
        if (t.assignedTo && String(t.assignedTo) === String(user?.id)) return true;
        return vendorOrderIds.size === 0;
    });

    const filteredTickets = statusFilter === 'all'
        ? vendorTickets
        : vendorTickets.filter((t) => t.status === statusFilter);

    const handleChangeStatus = async (ticketId, nextStatus) => {
        try {
            await updateTicketStatus(ticketId, nextStatus);
            showNotification(`Ticket #${ticketId} actualizado a ${nextStatus}`, 'success');
        } catch {
            showNotification('No se pudo actualizar el estado del reclamo', 'error');
        }
    };

    return (
        <LayoutPanel title="Reclamos y Garantías de Clientes" links={enlacesVendedor}>
            <PaginaAnimada className="max-w-6xl mx-auto">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
                    <div>
                        <BackButton to="/vendedor" />
                        <h1 className="text-2xl font-black text-gray-900 dark:text-white tracking-tight mt-2">
                            Buzón de Reclamos y Devoluciones
                        </h1>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                            Atiende novedades de metraje, retrasos logísticos o solicitudes de garantía vinculadas a tus pedidos.
                        </p>
                    </div>
                    <div className="flex gap-2">
                        {[
                            { id: 'all', label: 'Todos' },
                            { id: 'open', label: 'Abiertos' },
                            { id: 'in_progress', label: 'En Revisión' },
                            { id: 'resolved', label: 'Resueltos' }
                        ].map((f) => (
                            <button
                                key={f.id}
                                type="button"
                                onClick={() => setStatusFilter(f.id)}
                                className={`px-3.5 py-2 rounded-xl text-xs font-bold transition-all ${
                                    statusFilter === f.id
                                        ? 'bg-primary-600 text-white shadow-sm'
                                        : 'bg-white dark:bg-slate-800 text-gray-600 dark:text-gray-300 border border-gray-200 dark:border-slate-700'
                                }`}
                            >
                                {f.label}
                            </button>
                        ))}
                    </div>
                </div>

                {filteredTickets.length === 0 ? (
                    <div className="card p-14 text-center bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800">
                        <LifeBuoy className="w-12 h-12 text-emerald-500 mx-auto mb-3" />
                        <h3 className="text-lg font-bold text-gray-900 dark:text-white">
                            Sin reclamos pendientes en este filtro
                        </h3>
                        <p className="text-xs text-gray-500 mt-1">
                            Todos los despachos y cortes de tu tienda operan sin incidencias abiertas.
                        </p>
                    </div>
                ) : (
                    <div className="space-y-4">
                        {filteredTickets.map((t) => (
                            <div
                                key={t.id}
                                className="card p-5 bg-white dark:bg-slate-900 border border-gray-100 dark:border-slate-800 flex flex-col md:flex-row justify-between gap-4"
                            >
                                <div className="space-y-1.5">
                                    <div className="flex flex-wrap items-center gap-2">
                                        <span className="font-mono text-xs font-black text-primary-600 dark:text-primary-400">
                                            Ticket #{t.id}
                                        </span>
                                        <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                                            t.status === 'resolved'
                                                ? 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/60 dark:text-emerald-300'
                                                : t.status === 'in_progress'
                                                    ? 'bg-amber-100 text-amber-700 dark:bg-amber-950/60 dark:text-amber-300'
                                                    : 'bg-rose-100 text-rose-700 dark:bg-rose-950/60 dark:text-rose-300'
                                        }`}>
                                            {t.status}
                                        </span>
                                        <span className="text-xs text-gray-500 font-medium">
                                            Cliente: <strong>{t.clientName || 'Cliente D&D'}</strong>
                                        </span>
                                        {t.orderId && (
                                            <Link
                                                to={`/cliente/seguimiento?id=${t.orderId}`}
                                                className="inline-flex items-center gap-1 text-xs font-bold text-primary-600 hover:underline"
                                            >
                                                Pedido #{String(t.orderId).padStart(4, '0')}
                                                <ExternalLink className="w-3 h-3" />
                                            </Link>
                                        )}
                                    </div>
                                    <h3 className="font-bold text-base text-gray-900 dark:text-white">
                                        {t.subject}
                                    </h3>
                                    <p className="text-xs text-gray-600 dark:text-gray-300 leading-relaxed">
                                        {t.description}
                                    </p>
                                </div>
                                <div className="flex md:flex-col justify-end gap-2 shrink-0">
                                    {t.status !== 'in_progress' && t.status !== 'resolved' && (
                                        <button
                                            type="button"
                                            onClick={() => handleChangeStatus(t.id, 'in_progress')}
                                            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-amber-50 dark:bg-amber-950/50 text-amber-700 dark:text-amber-300 font-bold text-xs hover:bg-amber-100"
                                        >
                                            <Clock className="w-3.5 h-3.5" /> Tomar en Revisión
                                        </button>
                                    )}
                                    {t.status !== 'resolved' && (
                                        <button
                                            type="button"
                                            onClick={() => handleChangeStatus(t.id, 'resolved')}
                                            className="inline-flex items-center gap-1.5 px-3.5 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-bold text-xs shadow-sm"
                                        >
                                            <CheckCircle2 className="w-3.5 h-3.5" /> Marcar Resuelto
                                        </button>
                                    )}
                                    {t.status === 'resolved' && (
                                        <span className="inline-flex items-center gap-1 text-xs font-bold text-emerald-600 dark:text-emerald-400">
                                            <AlertCircle className="w-3.5 h-3.5" /> Caso cerrado
                                        </span>
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </PaginaAnimada>
        </LayoutPanel>
    );
}

export default ReclamosVendedor;
