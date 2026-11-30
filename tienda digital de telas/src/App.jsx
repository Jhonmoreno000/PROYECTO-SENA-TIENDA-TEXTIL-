import { lazy, Suspense } from 'react';
import { BrowserRouter as Router, Routes, Route, useLocation } from 'react-router-dom';
import { AppProviders } from './componentes/AppProviders';
import { ProtectedRoute, DesplazarArriba, SmoothScrollProvider, ErrorBoundary } from './componentes';
import CursorFoco from './componentes/CursorFoco';
import TruckLoader from './componentes/TruckLoader';
import BotonWhatsAppFlotante from './componentes/common/BotonWhatsAppFlotante';

// Páginas principales de carga inmediata (Eager)
import Inicio from './paginas/Inicio';
import Catalogo from './paginas/Catalogo';
import Retazos from './paginas/Retazos';
import DetalleProducto from './paginas/DetalleProducto';
import Carrito from './paginas/Carrito';


// Páginas públicas y de proceso de compra con carga diferida (Lazy Loading)
const Pago = lazy(() => import('./paginas/Pago'));
const ConfirmacionPedido = lazy(() => import('./paginas/ConfirmacionPedido'));
const About = lazy(() => import('./paginas/About'));
const IniciarSesion = lazy(() => import('./paginas/IniciarSesion'));
const Registro = lazy(() => import('./paginas/Registro'));
const BugReport = lazy(() => import('./paginas/BugReport'));
const Payment = lazy(() => import('./paginas/payment/Payment'));
const Contact = lazy(() => import('./paginas/Contact'));
const NoEncontrado = lazy(() => import('./paginas/NoEncontrado'));

// Paneles por rol (Lazy Loading)
const PanelCliente = lazy(() => import('./paginas/cliente/PanelCliente'));
const ClientOrderHistory = lazy(() => import('./paginas/cliente/Orders/HistorialPedidos'));
const SeguimientoPedido = lazy(() => import('./paginas/cliente/Orders/SeguimientoPedido'));
const Wishlist = lazy(() => import('./paginas/cliente/Collection/Wishlist'));
const ProjectCalculator = lazy(() => import('./paginas/cliente/Collection/ProjectCalculator'));
const NewReport = lazy(() => import('./paginas/cliente/Soporte/NewReport'));
const MyTickets = lazy(() => import('./paginas/cliente/Soporte/MyTickets'));
const Perfil = lazy(() => import('./paginas/cliente/Settings/Perfil'));
const AddressBook = lazy(() => import('./paginas/cliente/Settings/AddressBook'));

const PanelVendedor = lazy(() => import('./paginas/vendedor/PanelVendedor'));
const PedidosVendedor = lazy(() => import('./paginas/vendedor/PedidosVendedor'));
const StockAlerts = lazy(() => import('./paginas/vendedor/StockAlerts'));
const MiTiendaVendedor = lazy(() => import('./paginas/vendedor/MiTiendaVendedor'));
const AlertasOportunidad = lazy(() => import('./paginas/vendedor/AlertasOportunidad'));
const BodegaCorteVendedor = lazy(() => import('./paginas/vendedor/BodegaCorteVendedor'));
const ReclamosVendedor = lazy(() => import('./paginas/vendedor/ReclamosVendedor'));
const DirectorioTiendas = lazy(() => import('./paginas/DirectorioTiendas'));
const PerfilTiendaPublico = lazy(() => import('./paginas/PerfilTiendaPublico'));

const ResumenAdmin = lazy(() => import('./paginas/admin/ResumenAdmin'));
const SeguimientoPedidosAdmin = lazy(() => import('./paginas/admin/SeguimientoPedidosAdmin'));
const GestionUsuarios = lazy(() => import('./paginas/admin/GestionUsuarios'));
const MetricasVendedor = lazy(() => import('./paginas/admin/MetricasVendedor'));
const MetricasCliente = lazy(() => import('./paginas/admin/MetricasCliente'));
const ConfiguracionSistema = lazy(() => import('./paginas/admin/ConfiguracionSistema'));
const GestionarCarrusel = lazy(() => import('./paginas/admin/GestionarCarrusel'));
const GestionarInicio = lazy(() => import('./paginas/admin/GestionarInicio'));
const ReportesAdmin = lazy(() => import('./paginas/admin/ReportesAdmin'));
const ProductosAdmin = lazy(() => import('./paginas/admin/ProductosAdmin'));
const ActividadAdmin = lazy(() => import('./paginas/admin/ActividadAdmin'));
const ControlLotes = lazy(() => import('./paginas/admin/Inventario/ControlLotes'));
const CalculadoraMerma = lazy(() => import('./paginas/admin/Inventario/CalculadoraMerma'));
const ConfiguracionStock = lazy(() => import('./paginas/admin/Inventario/ConfiguracionStock'));
const HistorialMovimientos = lazy(() => import('./paginas/admin/Inventario/HistorialMovimientos'));
const ColaAprobacion = lazy(() => import('./paginas/admin/Moderacion/ColaAprobacion'));
const RendimientoVendedores = lazy(() => import('./paginas/admin/Moderacion/RendimientoVendedores'));
const MapaVentas = lazy(() => import('./paginas/admin/Analiticas/MapaVentas'));
const RankingRotacion = lazy(() => import('./paginas/admin/Analiticas/RankingRotacion'));
const AnalisisDevoluciones = lazy(() => import('./paginas/admin/Analiticas/AnalisisDevoluciones'));
const ProyeccionIngresos = lazy(() => import('./paginas/admin/Analiticas/ProyeccionIngresos'));
const GestionTickets = lazy(() => import('./paginas/admin/Soporte/GestionTickets'));
const CreacionCupones = lazy(() => import('./paginas/admin/Soporte/CreacionCupones'));
const FacturasAdmin = lazy(() => import('./paginas/admin/FacturasAdmin'));

function DashboardFallback() {
    return (
        <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-slate-900">
            <TruckLoader text="Cargando panel..." />
        </div>
    );
}

function AppRoutes() {
    const location = useLocation();

    return (
        <ErrorBoundary resetKey={location.pathname}>
        <Suspense fallback={<DashboardFallback />}>
            <Routes location={location} key={location.pathname}>
                {/* Rutas Públicas y Flujo de Compra */}
                <Route path="/" element={<Inicio />} />
                <Route path="/catalogo" element={<Catalogo />} />
                <Route path="/retazos" element={<Retazos />} />
                <Route path="/tiendas" element={<DirectorioTiendas />} />
                <Route path="/tienda/:id" element={<PerfilTiendaPublico />} />
                <Route path="/producto/:id" element={<DetalleProducto />} />
                <Route path="/carrito" element={<Carrito />} />
                <Route path="/favoritos" element={<Wishlist />} />
                <Route path="/wishlist" element={<Wishlist />} />
                <Route path="/cliente/favoritos" element={<Wishlist />} />
                <Route path="/nosotros" element={<About />} />
                <Route path="/contacto" element={<Contact />} />
                <Route path="/login" element={<IniciarSesion />} />
                <Route path="/registro" element={<Registro />} />
                <Route path="/reportar-fallo" element={<BugReport />} />
                <Route
                    path="/checkout"
                    element={
                        <ProtectedRoute roles="cliente" strict={true}>
                            <Pago />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/pago"
                    element={
                        <ProtectedRoute roles="cliente" strict={true}>
                            <Payment />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/confirmacion"
                    element={
                        <ProtectedRoute roles="cliente" strict={true}>
                            <ConfirmacionPedido />
                        </ProtectedRoute>
                    }
                />

                {/* Panel de Cliente */}
                <Route
                    path="/cliente"
                    element={
                        <ProtectedRoute roles="cliente">
                            <PanelCliente />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/perfil"
                    element={
                        <ProtectedRoute roles="cliente">
                            <Perfil />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/pedidos"
                    element={
                        <ProtectedRoute roles="cliente">
                            <ClientOrderHistory />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/pedidos/rastreo"
                    element={
                        <ProtectedRoute roles={['cliente', 'vendedor', 'admin']}>
                            <SeguimientoPedido />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/seguimiento"
                    element={
                        <ProtectedRoute roles={['cliente', 'vendedor', 'admin']}>
                            <SeguimientoPedido />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/coleccion"
                    element={<Wishlist />}
                />
                <Route
                    path="/cliente/coleccion/calculadora"
                    element={
                        <ProtectedRoute roles={['cliente', 'vendedor', 'admin']}>
                            <ProjectCalculator />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/soporte/nuevo"
                    element={
                        <ProtectedRoute roles={['cliente', 'vendedor', 'admin']}>
                            <NewReport />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/soporte/tickets"
                    element={
                        <ProtectedRoute roles={['cliente', 'vendedor', 'admin']}>
                            <MyTickets />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/configuracion"
                    element={
                        <ProtectedRoute roles="cliente">
                            <Perfil />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/cliente/configuracion/direcciones"
                    element={
                        <ProtectedRoute roles="cliente">
                            <AddressBook />
                        </ProtectedRoute>
                    }
                />

                {/* Panel de Vendedor */}
                <Route
                    path="/vendedor"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <PanelVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/productos"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <PanelVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/pedidos"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <PedidosVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/bodega"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <BodegaCorteVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/corte"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <BodegaCorteVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/reclamos"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <ReclamosVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/stock"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <StockAlerts />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/mi-tienda"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <MiTiendaVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/alertas"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <AlertasOportunidad />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/vendedor/configuracion"
                    element={
                        <ProtectedRoute roles={['vendedor', 'admin']}>
                            <Perfil />
                        </ProtectedRoute>
                    }
                />

                {/* Panel de Administrador */}
                <Route
                    path="/admin"
                    element={
                        <ProtectedRoute roles="admin">
                            <ResumenAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/pedidos"
                    element={
                        <ProtectedRoute roles="admin">
                            <SeguimientoPedidosAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/usuarios"
                    element={
                        <ProtectedRoute roles="admin">
                            <GestionUsuarios />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/vendedores"
                    element={
                        <ProtectedRoute roles="admin">
                            <MetricasVendedor />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/clientes"
                    element={
                        <ProtectedRoute roles="admin">
                            <MetricasCliente />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/productos"
                    element={
                        <ProtectedRoute roles="admin">
                            <ProductosAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/carrusel"
                    element={
                        <ProtectedRoute roles="admin">
                            <GestionarCarrusel />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/home"
                    element={
                        <ProtectedRoute roles="admin">
                            <GestionarInicio />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/facturas"
                    element={
                        <ProtectedRoute roles="admin">
                            <FacturasAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/reportes"
                    element={
                        <ProtectedRoute roles="admin">
                            <ReportesAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/actividad"
                    element={
                        <ProtectedRoute roles="admin">
                            <ActividadAdmin />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/inventario/lotes"
                    element={
                        <ProtectedRoute roles="admin">
                            <ControlLotes />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/inventario/merma"
                    element={
                        <ProtectedRoute roles="admin">
                            <CalculadoraMerma />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/inventario/alertas"
                    element={
                        <ProtectedRoute roles="admin">
                            <ConfiguracionStock />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/inventario/historial"
                    element={
                        <ProtectedRoute roles="admin">
                            <HistorialMovimientos />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/moderacion/aprobacion"
                    element={
                        <ProtectedRoute roles="admin">
                            <ColaAprobacion />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/moderacion/vendedores"
                    element={
                        <ProtectedRoute roles="admin">
                            <RendimientoVendedores />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/analytics/mapa-ventas"
                    element={
                        <ProtectedRoute roles="admin">
                            <MapaVentas />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/analytics/rotacion"
                    element={
                        <ProtectedRoute roles="admin">
                            <RankingRotacion />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/analytics/devoluciones"
                    element={
                        <ProtectedRoute roles="admin">
                            <AnalisisDevoluciones />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/analytics/proyeccion"
                    element={
                        <ProtectedRoute roles="admin">
                            <ProyeccionIngresos />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/soporte/tickets"
                    element={
                        <ProtectedRoute roles="admin">
                            <GestionTickets />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/soporte/cupones"
                    element={
                        <ProtectedRoute roles="admin">
                            <CreacionCupones />
                        </ProtectedRoute>
                    }
                />
                <Route
                    path="/admin/configuracion"
                    element={
                        <ProtectedRoute roles="admin">
                            <ConfiguracionSistema />
                        </ProtectedRoute>
                    }
                />

                {/* Ruta 404 para cualquier URL no existente */}
                <Route path="*" element={<NoEncontrado />} />
            </Routes>
        </Suspense>
        </ErrorBoundary>
    );
}

function App() {
    return (
        <AppProviders>
            <Router>
                <DesplazarArriba />
                <CursorFoco />
                <SmoothScrollProvider>
                    <AppRoutes />
                    <BotonWhatsAppFlotante />
                </SmoothScrollProvider>
            </Router>
        </AppProviders>
    );
}

export default App;
