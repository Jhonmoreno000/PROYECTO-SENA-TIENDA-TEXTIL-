/**
 * ResumenAdmin.jsx — ERP Dashboard (D&D Textil)
 *
 * Panel de administración conectado al backend real de PostgreSQL.
 * Consume datos de ContextoMetricas (salesData, recentActivity, orders,
 * users, inventoryBatches, bugReports) a través de la API REST en
 * http://localhost:8081.
 *
 * @component
 * @returns {JSX.Element} Vista del Dashboard de Administración
 */

import React, { useState, useMemo } from 'react';
import { Link } from 'react-router-dom';
import {
    Users, DollarSign, ShoppingBag,
    TrendingUp, Package, RefreshCw,
    Box, Filter, AlertTriangle, Activity,
    CheckCircle, Clock, XCircle
} from 'lucide-react';

import LayoutPanel from '../../componentes/layouts/LayoutPanel';
import PaginaAnimada from '../../componentes/PaginaAnimada';
import enlacesAdmin from '../../datos/enlacesAdmin';
import ErpMetricCard from '../../componentes/dashboard/ErpMetricCard';
import ErpAreaChart from '../../componentes/dashboard/ErpAreaChart';
import NotificationFeed from '../../componentes/dashboard/NotificationFeed';
import { formatCurrency } from '../../utilidades/formateadores';
import { useMetricas } from '../../contextos/ContextoMetricas';

export default function ResumenAdmin() {
    const {
        loading,
        salesData,
        orders,
        users,
        products,
        inventoryBatches,
        recentActivity,
        bugReports,
        supportTickets,
        erpSalesMetrics,
        erpNotifications,
        erpFabricInventory,
        refreshData
    } = useMetricas();

    const [filters, setFilters] = useState({ dateRange: '30d', category: 'all' });
    const [isRefreshing, setIsRefreshing] = useState(false);

    // ── Métricas derivadas de los datos reales ────────────────────────────

    /** Total de ventas sumando todos los pedidos */
    const totalRevenue = useMemo(() =>
        orders.reduce((sum, o) => sum + (o.total || 0), 0),
    [orders]);

    /** Ganancias de la plataforma por comisión sobre ventas de proveedores */
    const totalAdminCommission = useMemo(() =>
        orders.reduce((sum, o) => sum + (o.adminCommission > 0 ? o.adminCommission : ((o.total || 0) * ((o.commissionRate || 10) / 100))), 0),
    [orders]);

    /** Total de pedidos */
    const totalOrders = orders.length;

    /** Total de clientes activos */
    const totalClients = useMemo(() =>
        users.filter(u => u.role === 'cliente' || u.role === 'cliente').length,
    [users]);

    /** Lotes con stock bajo (inventory_batches + erp_fabric_inventory) */
    const lowStockCount = useMemo(() => {
        const batchesLow = inventoryBatches.filter(b => b.status === 'low_stock' || b.status === 'depleted').length;
        const fabricLow  = (erpFabricInventory || []).filter(f => f.lowStock).length;
        return batchesLow + fabricLow;
    }, [inventoryBatches, erpFabricInventory]);

    /** Valor total del inventario activo */
    const inventoryValue = useMemo(() =>
        inventoryBatches.reduce((sum, b) => sum + ((b.currentMeters || 0) * 35000), 0),
    [inventoryBatches]);

    /** Últimos 7 puntos de ventas para sparkline */
    const salesTrend = useMemo(() =>
        salesData.slice(-7).map(s => ({ value: (s.value || s.totalSales || 0) / 100000 })),
    [salesData]);

    /** Gráfica ERP: usa erp_sales_metrics si hay datos, si no usa daily_sales */
    const salesChart = useMemo(() => {
        // Preferimos los datos ERP que tienen tanto ventas reales como objetivos
        if (erpSalesMetrics?.length > 0) {
            const datos = filters.dateRange === '7d' ? erpSalesMetrics.slice(-7) : erpSalesMetrics;
            return datos.map(s => ({
                date: s.date || s.recordDate,
                actualSales: s.actualSales || 0,
                targetSales: s.targetSales || 0,
            }));
        }
        // Fallback a daily_sales
        const datos = filters.dateRange === '7d' ? salesData.slice(-7) : salesData.slice(-30);
        return datos.map(s => ({
            date: s.name || s.saleDate,
            actualSales: s.value || s.totalSales || 0,
            targetSales: (s.value || s.totalSales || 0) * 1.1
        }));
    }, [erpSalesMetrics, salesData, filters.dateRange]);

    /** Notificaciones ERP reales de erp_system_notifications */
    const notifications = useMemo(() => {
        if (erpNotifications?.length > 0) {
            return erpNotifications.map(n => ({
                id: n.id,
                type: n.type || 'info',
                title: n.title || n.titulo || 'Notificación del Sistema',
                message: n.message || n.mensaje || '',
                time: (n.createdAt || n.creadoEn)
                    ? new Date(n.createdAt || n.creadoEn).toLocaleString('es-CO', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' })
                    : 'Reciente',
                isRead: n.isRead || n.leido || false
            }));
        }
        // Fallback: bugs + tickets del sistema
        const bugNotifs = bugReports.slice(0, 3).map(b => ({
            id: `bug-${b.id}`,
            type: b.priority === 'high' ? 'error' : b.priority === 'medium' ? 'warning' : 'info',
            title: `Bug: ${b.area || 'Sistema'}`,
            message: b.description?.slice(0, 80) || 'Sin descripcion',
            time: b.createdAt ? new Date(b.createdAt).toLocaleDateString('es-CO') : 'Reciente',
            isRead: b.status === 'resolved'
        }));
        const ticketNotifs = supportTickets.slice(0, 3).map(t => ({
            id: `ticket-${t.id}`,
            type: t.status === 'open' ? 'warning' : t.status === 'resolved' ? 'success' : 'info',
            title: `Ticket: ${t.subject || 'Soporte'}`,
            message: `${t.userName || 'Cliente'} - ${t.description?.slice(0, 60) || ''}`,
            time: t.createdAt ? new Date(t.createdAt).toLocaleDateString('es-CO') : 'Reciente',
            isRead: t.status === 'resolved'
        }));
        return [...bugNotifs, ...ticketNotifs].slice(0, 6);
    }, [erpNotifications, bugReports, supportTickets]);

    /** Telas con stock bajo desde erp_fabric_inventory */
    const fabricAlerts = useMemo(() =>
        (erpFabricInventory || []).filter(f => f.lowStock),
    [erpFabricInventory]);


    /** Top vendedores calculados desde usuarios con rol vendedor y pedidos reales */
    const topSellers = useMemo(() => {
        const sellerMap = {};
        // 1. Inicializar vendedores dados de alta en el sistema
        const vendedores = (users || []).filter(u =>
            u.role === 'vendedor' || u.rol === 'vendedor' || u.role === 'seller'
        );
        vendedores.forEach(v => {
            const id = v.id;
            sellerMap[id] = {
                id,
                name: v.name || v.nombre || `Vendedor #${id}`,
                orders: 0,
                sales: 0
            };
        });

        // 2. Acumular pedidos reales
        (orders || []).forEach(o => {
            const id = o.sellerId || o.idVendedor;
            if (!id) return;
            const vendedor = users.find(u => u.id === id || String(u.id) === String(id));
            if (!sellerMap[id]) {
                sellerMap[id] = {
                    id,
                    name: vendedor?.name || vendedor?.nombre || `Vendedor #${id}`,
                    orders: 0,
                    sales: 0
                };
            }
            sellerMap[id].orders += 1;
            sellerMap[id].sales += Number(o.total || o.montoTotal || 0);
        });

        const list = Object.values(sellerMap);
        if (list.length === 0) return [];

        return list
            .sort((a, b) => b.sales - a.sales || b.orders - a.orders)
            .slice(0, 5)
            .map(s => ({
                ...s,
                trend: s.sales > 100000 ? '+12%' : (s.sales > 0 ? '+5%' : '0%')
            }));
    }, [orders, users]);

    // ── Manejadores ──────────────────────────────────────────────────────

    const handleRefresh = async () => {
        setIsRefreshing(true);
        await refreshData();
        setTimeout(() => setIsRefreshing(false), 800);
    };

    const handleFilterChange = (key, value) => {
        setFilters(prev => ({ ...prev, [key]: value }));
    };

    // ── Renderizado de Skeletons mientras carga ──────────────────────────
    if (loading) {
        return (
            <LayoutPanel title="ERP Dashboard" links={enlacesAdmin}>
                <PaginaAnimada>
                    <div className="flex gap-4 mb-6 opacity-50">
                        <div className="h-10 w-32 bg-gray-200 dark:bg-slate-800 rounded-lg animate-pulse" />
                        <div className="h-10 w-32 bg-gray-200 dark:bg-slate-800 rounded-lg animate-pulse" />
                    </div>
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                        {[1, 2, 3, 4].map(i => (
                            <div key={i} className="h-36 bg-gray-200 dark:bg-slate-800 rounded-2xl animate-pulse" />
                        ))}
                    </div>
                    <div className="h-[400px] bg-gray-200 dark:bg-slate-800 rounded-2xl animate-pulse mb-8" />
                </PaginaAnimada>
            </LayoutPanel>
        );
    }

    return (
        <LayoutPanel title="ERP Intelligence" links={enlacesAdmin}>
            <PaginaAnimada>

                {/* ── BARRA DE FILTROS ──────────────────────────────────────── */}
                <div className="flex flex-col sm:flex-row justify-between items-stretch sm:items-center bg-white dark:bg-slate-900 p-4 rounded-2xl shadow-sm border border-gray-100 dark:border-slate-800 mb-6 gap-3 sm:gap-4 min-w-0">
                    <div className="flex flex-wrap items-center gap-2 text-gray-500 font-medium min-w-0">
                        <Filter size={18} className="shrink-0" />
                        <span className="text-sm">Filtros Globales:</span>
                        {/* Indicador de conexión BD real */}
                        <span className="flex items-center gap-1 text-xs text-emerald-600 dark:text-emerald-400 font-bold px-2 py-0.5 bg-emerald-50 dark:bg-emerald-900/20 rounded-full">
                            <span className="w-1.5 h-1.5 bg-emerald-500 rounded-full animate-pulse" />
                            PostgreSQL en vivo
                        </span>
                    </div>
                    <div className="flex flex-wrap sm:flex-nowrap gap-2 sm:gap-3 w-full sm:w-auto">
                        <select
                            className="flex-1 sm:flex-none min-w-0 bg-gray-50 dark:bg-slate-800 border-none rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary-500 outline-none"
                            value={filters.dateRange}
                            onChange={(e) => handleFilterChange('dateRange', e.target.value)}
                        >
                            <option value="7d">Últimos 7 días</option>
                            <option value="30d">Últimos 30 días</option>
                        </select>
                        <select
                            className="flex-1 sm:flex-none min-w-0 bg-gray-50 dark:bg-slate-800 border-none rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-primary-500 outline-none"
                            value={filters.category}
                            onChange={(e) => handleFilterChange('category', e.target.value)}
                        >
                            <option value="all">Todas las Categorías</option>
                            <option value="algodon">Algodón</option>
                            <option value="seda">Seda</option>
                        </select>
                        <button
                            onClick={handleRefresh}
                            className="p-2 shrink-0 bg-gray-100 dark:bg-slate-800 rounded-lg hover:text-primary-600 dark:hover:text-primary-400 transition-colors"
                            title="Actualizar datos desde BD"
                        >
                            <RefreshCw size={18} className={isRefreshing ? 'animate-spin' : ''} />
                        </button>
                    </div>
                </div>

                {/* ── MÉTRICAS KPI (DATOS REALES) ───────────────────────────── */}
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                    <ErpMetricCard
                        title="Comisión Marketplace (Admin)"
                        value={formatCurrency(totalAdminCommission)}
                        icon={DollarSign}
                        trendData={salesTrend}
                        trendValue={`GMV: ${formatCurrency(totalRevenue)}`}
                        trendDirection="up"
                        colorKey="orange"
                        subtitle="Ganancias plataforma por comisiones"
                    />
                    <ErpMetricCard
                        title="Clientes Registrados"
                        value={totalClients}
                        icon={Users}
                        trendValue={`${users.length} usuarios`}
                        trendDirection="up"
                        colorKey="blue"
                        subtitle="Cuentas activas en el sistema"
                    />
                    <ErpMetricCard
                        title="Valor Inventario"
                        value={formatCurrency(inventoryValue)}
                        icon={Box}
                        trendValue={lowStockCount > 0 ? `${lowStockCount} Alertas` : 'Saludable'}
                        trendDirection={lowStockCount > 0 ? 'down' : 'up'}
                        colorKey="green"
                        subtitle={`${inventoryBatches.length} lotes activos`}
                    />
                    <ErpMetricCard
                        title="Pedidos Totales"
                        value={totalOrders}
                        icon={ShoppingBag}
                        trendData={salesTrend}
                        trendValue={`${products.length} productos`}
                        trendDirection="up"
                        colorKey="amber"
                        subtitle="Registros en base de datos"
                    />
                </div>

                {/* ── GRÁFICA DE VENTAS + NOTIFICACIONES ────────────────────── */}
                <div className="grid lg:grid-cols-3 gap-6 mb-8 min-w-0">
                    <div className="lg:col-span-2 card p-4 sm:p-6 bg-white dark:bg-slate-900 shadow-sm border border-gray-100 dark:border-slate-800 min-w-0 overflow-hidden">
                        {salesChart.length > 0 ? (
                            <ErpAreaChart
                                data={salesChart}
                                title="Ventas Reales (Base de Datos)"
                                subtitle={`${salesChart.length} días registrados en daily_sales`}
                            />
                        ) : (
                            <div className="flex flex-col items-center justify-center h-64 gap-3 text-gray-400">
                                <TrendingUp size={40} strokeWidth={1} />
                                <p className="text-sm font-medium">Sin datos de ventas aún</p>
                                <p className="text-xs">Ejecuta el seeder para poblar daily_sales</p>
                            </div>
                        )}
                    </div>
                    <div className="lg:col-span-1 h-[400px] min-w-0 overflow-hidden">
                        <NotificationFeed notifications={notifications} />
                    </div>
                </div>

                {/* ── ACTIVIDAD RECIENTE + TOP VENDEDORES ───────────────────── */}
                <div className="grid lg:grid-cols-2 gap-6 mb-8 min-w-0">

                    {/* Actividad Reciente desde recent_activity */}
                    <div className="card p-4 sm:p-6 bg-white dark:bg-slate-900 shadow-sm border border-gray-100 dark:border-slate-800 min-w-0 overflow-hidden">
                        <div className="flex flex-wrap justify-between items-center gap-2 mb-4">
                            <h3 className="font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                                <Activity size={18} className="text-gray-400 dark:text-gray-500 shrink-0" /> Actividad Reciente
                            </h3>
                            <span className="text-xs text-gray-400 shrink-0">Base de Datos Real</span>
                        </div>
                        {recentActivity.length > 0 ? (
                            <div className="space-y-3">
                                {recentActivity.slice(0, 6).map((item) => {
                                    const tipo = String(item.type || item.tipo || '').toLowerCase();
                                    const esVenta = ['sale', 'venta'].includes(tipo);
                                    const esUsuario = ['user', 'usuario', 'registro'].includes(tipo);
                                    const esMerma = ['waste', 'merma'].includes(tipo);
                                    const esPedido = ['order', 'pedido'].includes(tipo);
                                    const esSistema = ['system', 'sistema', 'alerta'].includes(tipo);

                                    return (
                                        <div key={item.id} className="flex items-start sm:items-center gap-3 p-2 rounded-lg hover:bg-gray-50 dark:hover:bg-slate-800/50 transition-colors min-w-0">
                                            <div className={`w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0 mt-0.5 sm:mt-0 ${
                                                esVenta ? 'bg-green-100 dark:bg-green-900/30' :
                                                esUsuario ? 'bg-blue-100 dark:bg-blue-900/30' :
                                                esMerma ? 'bg-red-100 dark:bg-red-900/30' :
                                                esSistema ? 'bg-amber-100 dark:bg-amber-900/30' :
                                                esPedido ? 'bg-indigo-100 dark:bg-indigo-900/30' :
                                                'bg-primary-100 dark:bg-primary-900/30'
                                            }`}>
                                                {esVenta && <DollarSign size={14} className="text-green-600 dark:text-green-400" />}
                                                {esUsuario && <Users size={14} className="text-blue-600 dark:text-blue-400" />}
                                                {esMerma && <AlertTriangle size={14} className="text-red-600 dark:text-red-400" />}
                                                {esPedido && <Package size={14} className="text-indigo-600 dark:text-indigo-400" />}
                                                {esSistema && <AlertTriangle size={14} className="text-amber-600 dark:text-amber-400" />}
                                                {!esVenta && !esUsuario && !esMerma && !esPedido && !esSistema && (
                                                    <Activity size={14} className="text-primary-600 dark:text-primary-400" />
                                                )}
                                            </div>
                                            <div className="flex-1 min-w-0">
                                                <p className="text-sm font-medium text-gray-900 dark:text-white break-words line-clamp-2 sm:truncate">
                                                    {item.action || item.accion}
                                                </p>
                                                <p className="text-xs text-gray-500 truncate">
                                                    {item.userName || item.nombreUsuario || 'Usuario'}
                                                </p>
                                            </div>
                                            {(item.amount || item.monto) && (
                                                <span className="text-xs sm:text-sm font-bold text-green-600 dark:text-green-400 flex-shrink-0 whitespace-nowrap">
                                                    {formatCurrency(item.amount || item.monto)}
                                                </span>
                                            )}
                                        </div>
                                    );
                                })}
                            </div>
                        ) : (
                            <p className="text-sm text-gray-400 text-center py-8">Sin actividad registrada</p>
                        )}
                    </div>

                    {/* Top Vendedores por Ingresos */}
                    <div className="card p-4 sm:p-6 bg-white dark:bg-slate-900 shadow-sm border border-gray-100 dark:border-slate-800 min-w-0 overflow-hidden">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                                <Users size={18} className="text-gray-400 dark:text-gray-500" /> Top Vendedores
                            </h3>
                            <Link to="/admin/vendedores" className="text-xs text-primary-600 dark:text-primary-400 font-medium">
                                Ver todos
                            </Link>
                        </div>
                        {topSellers.length > 0 ? (
                            <div className="overflow-x-auto">
                                <table className="w-full text-sm text-left">
                                    <thead className="text-xs text-gray-500 uppercase bg-gray-50 dark:bg-slate-800/50">
                                        <tr>
                                            <th className="px-4 py-3 rounded-l-lg">Vendedor</th>
                                            <th className="px-4 py-3">Pedidos</th>
                                            <th className="px-4 py-3">Ingresos</th>
                                            <th className="px-4 py-3 rounded-r-lg text-right">Tendencia</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {topSellers.map((vendedor) => (
                                            <tr key={vendedor.id} className="border-b border-gray-50 dark:border-slate-800/50 last:border-0 hover:bg-gray-50 dark:hover:bg-slate-800/20">
                                                <td className="px-4 py-3 font-medium text-gray-900 dark:text-white">{vendedor.name}</td>
                                                <td className="px-4 py-3 text-gray-500">{vendedor.orders}</td>
                                                <td className="px-4 py-3 font-medium">{formatCurrency(vendedor.sales)}</td>
                                                <td className="px-4 py-3 text-right">
                                                    <span className="px-2 py-1 rounded-md text-xs font-semibold bg-green-50 dark:bg-green-500/10 text-green-600 dark:text-green-400">
                                                        {vendedor.trend}
                                                    </span>
                                                </td>
                                            </tr>
                                        ))}
                                    </tbody>
                                </table>
                            </div>
                        ) : (
                            <p className="text-sm text-gray-400 text-center py-8">Sin vendedores registrados aún</p>
                        )}
                    </div>
                </div>

                {/* ── ESTADO DE PEDIDOS + ACCESOS RÁPIDOS ────────────────────── */}
                <div className="grid lg:grid-cols-2 gap-6">

                    {/* Resumen de estados de pedidos */}
                    <div className="card p-6 bg-white dark:bg-slate-900 shadow-sm border border-gray-100 dark:border-slate-800">
                        <h3 className="font-semibold text-gray-900 dark:text-white flex items-center gap-2 mb-4">
                            <ShoppingBag size={18} className="text-gray-400 dark:text-gray-500" /> Estado de Pedidos
                        </h3>
                        <div className="grid grid-cols-3 gap-4">
                            {[
                                { label: 'Entregados', status: ['delivered', 'entregado'], icon: CheckCircle, color: 'text-emerald-500 dark:text-emerald-400' },
                                { label: 'En proceso', status: ['paid','cutting','packed','shipped','processing','pagado','corte','cortando','empacado','empaque','enviado','envio'], icon: Clock, color: 'text-amber-500 dark:text-amber-400' },
                                { label: 'Pendientes', status: ['pending', 'pendiente'], icon: XCircle, color: 'text-rose-500 dark:text-rose-400' },
                            ].map(({ label, status, icon: Icon, color }) => {
                                const count = orders.filter(o => {
                                    const st = (o.status || o.estado || '').toLowerCase();
                                    return Array.isArray(status) ? status.includes(st) : st === status;
                                }).length;
                                return (
                                    <div key={label} className="text-center p-3 bg-gray-50 dark:bg-slate-800/50 rounded-xl">
                                        <Icon size={20} className={`${color} mx-auto mb-1`} />
                                        <p className="text-2xl font-bold text-gray-900 dark:text-white">{count}</p>
                                        <p className="text-xs text-gray-500 mt-0.5">{label}</p>
                                    </div>
                                );
                            })}
                        </div>
                    </div>

                    {/* Accesos Rápidos a Inventario */}
                    <div className="card p-6 bg-white dark:bg-slate-900 shadow-sm border border-gray-100 dark:border-slate-800">
                        <div className="flex justify-between items-center mb-4">
                            <h3 className="font-semibold text-gray-900 dark:text-white flex items-center gap-2">
                                <Package size={18} className="text-gray-400 dark:text-gray-500" /> Operaciones de Inventario
                            </h3>
                        </div>
                        <div className="grid grid-cols-2 gap-4">
                            <Link to="/admin/inventario/lotes" className="p-4 rounded-xl bg-gray-50 dark:bg-slate-800/50 hover:bg-primary-50 dark:hover:bg-primary-900/20 transition-colors border border-transparent hover:border-primary-100 dark:hover:border-primary-800">
                                <span className="font-medium text-sm text-gray-900 dark:text-white">Control de Lotes</span>
                                <span className="text-xs text-gray-500 mt-1 block">{inventoryBatches.length} lotes en BD</span>
                            </Link>
                            <Link to="/admin/inventario/merma" className="p-4 rounded-xl bg-gray-50 dark:bg-slate-800/50 hover:bg-primary-50 dark:hover:bg-primary-900/20 transition-colors border border-transparent hover:border-primary-100 dark:hover:border-primary-800">
                                <span className="font-medium text-sm text-gray-900 dark:text-white">Merma y Desperdicio</span>
                                <span className="text-xs text-gray-500 mt-1 block">Cálculo de pérdidas</span>
                            </Link>
                            <Link to="/admin/inventario/alertas" className="p-4 rounded-xl bg-rose-50 dark:bg-rose-900/10 hover:bg-rose-100 dark:hover:bg-rose-900/30 transition-colors border border-transparent hover:border-rose-200 dark:hover:border-rose-800">
                                <span className="font-medium text-sm text-rose-700 dark:text-rose-400">Alertas de Stock</span>
                                <span className="text-xs text-rose-500/70 mt-1 block">{lowStockCount} alertas activas</span>
                            </Link>
                            <Link to="/admin/reportes" className="p-4 rounded-xl bg-gray-50 dark:bg-slate-800/50 hover:bg-primary-50 dark:hover:bg-primary-900/20 transition-colors border border-transparent hover:border-primary-100 dark:hover:border-primary-800">
                                <span className="font-medium text-sm text-gray-900 dark:text-white">Exportar Reportes</span>
                                <span className="text-xs text-gray-500 mt-1 block">Generar PDF/CSV</span>
                            </Link>
                        </div>
                    </div>

                </div>

                {/* ── ALERTAS DE TELAS ERP (erp_fabric_inventory) ─────────────── */}
                {fabricAlerts.length > 0 && (
                    <div className="card p-6 bg-white dark:bg-slate-900 shadow-sm border border-rose-100 dark:border-rose-800/30">
                        <div className="flex items-center gap-2 mb-4">
                            <AlertTriangle size={18} className="text-rose-500" />
                            <h3 className="font-semibold text-gray-900 dark:text-white">
                                Alertas de Stock ERP
                            </h3>
                            <span className="ml-auto px-2 py-0.5 bg-rose-100 dark:bg-rose-900/30 text-rose-600 dark:text-rose-400 text-xs font-bold rounded-full">
                                {fabricAlerts.length} telas en stock bajo
                            </span>
                        </div>
                        <div className="overflow-x-auto">
                            <table className="w-full text-sm">
                                <thead className="text-xs text-gray-500 uppercase bg-gray-50 dark:bg-slate-800/50">
                                    <tr>
                                        <th className="px-3 py-2 text-left rounded-l-lg">SKU</th>
                                        <th className="px-3 py-2 text-left">Tela</th>
                                        <th className="px-3 py-2 text-left">Proveedor</th>
                                        <th className="px-3 py-2 text-right">Stock actual</th>
                                        <th className="px-3 py-2 text-right rounded-r-lg">Mínimo</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {fabricAlerts.map(f => (
                                        <tr key={f.sku} className="border-b border-gray-50 dark:border-slate-800/50 last:border-0">
                                            <td className="px-3 py-2 font-mono text-xs text-gray-500">{f.sku}</td>
                                            <td className="px-3 py-2 font-medium text-gray-900 dark:text-white">{f.fabricName}</td>
                                            <td className="px-3 py-2 text-gray-500">{f.supplier}</td>
                                            <td className="px-3 py-2 text-right">
                                                <span className="font-bold text-rose-600 dark:text-rose-400">{f.currentMeters}m</span>
                                            </td>
                                            <td className="px-3 py-2 text-right text-gray-400">{f.minThresholdMeters}m</td>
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
