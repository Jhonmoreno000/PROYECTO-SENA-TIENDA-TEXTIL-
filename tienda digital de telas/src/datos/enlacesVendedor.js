import { Package, ShoppingBag, TrendingUp, Settings, LifeBuoy } from 'lucide-react';

const enlacesVendedor = [
    {
        label: 'Resumen',
        path: '/vendedor',
        icon: TrendingUp
    },
    {
        label: 'Inventario y Bodega',
        icon: Package,
        children: [
            { label: 'Mis Productos', path: '/vendedor/productos' },
            { label: 'Lotes, Rollos y Corte QR', path: '/vendedor/bodega' },
            { label: 'Alertas de Stock', path: '/vendedor/stock' },
        ]
    },
    {
        label: 'Ventas y Logística',
        icon: ShoppingBag,
        children: [
            { label: 'Gestión y Seguimiento', path: '/vendedor/pedidos' },
        ]
    },
    {
        label: 'Soporte y Reclamos',
        icon: LifeBuoy,
        children: [
            { label: 'Reclamos de Clientes', path: '/vendedor/reclamos' },
            { label: 'Reportar Novedad', path: '/cliente/soporte/nuevo' },
        ]
    },
    {
        label: 'Configuración',
        icon: Settings,
        path: '/vendedor/configuracion'
    }
];

export default enlacesVendedor;
