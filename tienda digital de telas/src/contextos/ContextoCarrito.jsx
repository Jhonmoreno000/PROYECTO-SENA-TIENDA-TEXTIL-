/**
 * ContextoCarrito.jsx — Contexto del Carrito de Compras
 * ===================================================
 * Este archivo gestiona el carrito de compras de la tienda.
 * Guarda los productos que el cliente seleccionó y permite
 * agregarlos, cambiar cantidades, quitarlos o vaciar el carrito.
 *
 * ¿Dónde se guardan los datos?
 *  Los productos del carrito se guardan en localStorage (memoria del navegador),
 *  así el cliente no pierde su carrito aunque recargue la página o cierre el navegador.
 *
 * ¿Cómo se usa?
 *  Cualquier componente puede acceder al carrito con:
 *  const { cartItems, addToCart, removeFromCart } = useCarrito();
 */

import React, { createContext, useContext, useCallback, useMemo, useEffect } from 'react';
import { useLocalStorage } from '../hooks/useLocalStorage'; // Guarda datos en el navegador automáticamente
import { useMetricas } from './ContextoMetricas';
import { useAutenticacion } from './ContextoAutenticacion';
import { getApiUrl } from '../config';

// Creamos el contexto del carrito para compartirlo con toda la app
const ContextoCarrito = createContext();

/**
 * useCarrito — Hook para acceder al carrito desde cualquier componente
 */
export function useCarrito() {
    const contextos = useContext(ContextoCarrito);
    if (!contextos) {
        throw new Error('useCarrito debe usarse dentro de un CartProvider');
    }
    return contextos;
}

/**
 * CartProvider — Proveedor del carrito
 * Envuelve la aplicación para que el carrito esté disponible en todas las pantallas.
 */
export function CartProvider({ children }) {
    const { systemConfig } = useMetricas();
    const { user } = useAutenticacion();
    // Lista de productos en el carrito (se guarda automáticamente en el navegador)
    const [cartItems, setCartItems] = useLocalStorage('cart', []);
    // Cupón de descuento aplicado actualmente (si hay alguno)
    const [appliedCoupon, setAppliedCoupon] = useLocalStorage('applied_coupon', null);

    // Sincroniza carrito desde PostgreSQL (/api/carrito) cuando inicia sesión un cliente y el carrito local está vacío
    useEffect(() => {
        const esCliente = user?.id && (user.role === 'cliente' || user.rol === 'cliente' || user.role === 'client');
        if (!esCliente) return;
        let cancelado = false;
        fetch(getApiUrl(`/api/carrito?userId=${user.id}`))
            .then(r => r.ok ? r.json() : null)
            .then(remotos => {
                if (cancelado || !Array.isArray(remotos) || remotos.length === 0) return;
                setCartItems(prev => {
                    if (Array.isArray(prev) && prev.length > 0) return prev;
                    return remotos.map(it => ({
                        id: String(it.productId ?? it.idProducto ?? it.id),
                        cartItemId: it.id,
                        name: it.productName ?? it.nombreProducto ?? it.name ?? 'Tela Textil',
                        price: Number(it.price ?? it.precio ?? 0),
                        image: it.imageUrl ?? it.urlImagen ?? '',
                        quantity: Number(it.quantity ?? it.cantidad ?? 1),
                        stock: 100
                    }));
                });
            })
            .catch(() => {});
        return () => { cancelado = true; };
    }, [user?.id, user?.role, user?.rol, setCartItems]);

    /**
     * addToCart — Agrega un producto al carrito
     * Si el producto ya está en el carrito, solo aumenta la cantidad.
     * Si es nuevo, lo agrega al final de la lista.
     * @param {Object} product  - Objeto del producto a agregar
     * @param {number} quantity - Cantidad de metros a agregar (por defecto 1)
     */
    const getProductQuantity = useCallback((productId) => {
        const items = Array.isArray(cartItems) ? cartItems : [];
        const item = items.find((item) => item.id === productId);
        return item ? Number(item.quantity) || 0 : 0;
    }, [cartItems]);

    const addToCart = useCallback((product, quantity = 1) => {
        const maxStock = Number(product.stock ?? product.existencias ?? 99);
        const qty = Number(quantity) || 1;
        if (maxStock <= 0) return false;

        const currentQty = Number(getProductQuantity(product.id)) || 0;
        if (currentQty + qty > maxStock) return false;

        setCartItems((prevItems) => {
            const items = Array.isArray(prevItems) ? prevItems : [];
            const existingItem = items.find((item) => item.id === product.id);
            if (existingItem) {
                return items.map((item) =>
                    item.id === product.id
                        ? { ...item, quantity: (Number(item.quantity) || 0) + qty }
                        : item
                );
            }
            return [...items, { ...product, quantity: qty }];
        });
        if (user?.id && (user.role === 'cliente' || user.rol === 'cliente')) {
            fetch(getApiUrl('/api/carrito'), {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ userId: Number(user.id), productId: Number(product.id), quantity: qty })
            }).catch(() => {});
        }
        return true;
    }, [getProductQuantity, setCartItems, user]);

    /**
     * removeFromCart — Quita un producto del carrito completamente
     * @param {string|number} productId - ID del producto a eliminar
     */
    const removeFromCart = useCallback((productId) => {
        setCartItems((prevItems) => {
            const items = Array.isArray(prevItems) ? prevItems : [];
            return items.filter((item) => item.id !== productId);
        });
    }, [setCartItems]);

    /**
     * updateQuantity — Cambia la cantidad de un producto en el carrito
     * Si la nueva cantidad es 0 o menor, el producto se elimina del carrito.
     * @param {string|number} productId - ID del producto a modificar
     * @param {number} newQuantity      - Nueva cantidad deseada
     */
    const updateQuantity = useCallback((productId, newQuantity) => {
        const parsedQuantity = Number(newQuantity);
        if (isNaN(parsedQuantity) || parsedQuantity <= 0) {
            removeFromCart(productId);
            return;
        }

        setCartItems((prevItems) => {
            const items = Array.isArray(prevItems) ? prevItems : [];
            return items.map((item) => {
                if (item.id !== productId) return item;
                const maxStock = Number(item.stock ?? item.existencias ?? 99);
                const limitedQuantity = maxStock > 0 ? Math.min(parsedQuantity, maxStock) : parsedQuantity;
                return { ...item, quantity: limitedQuantity };
            });
        });
    }, [removeFromCart, setCartItems]);

    /**
     * clearCart — Vacía el carrito por completo y quita el cupón aplicado
     * Se llama después de completar una compra.
     */
    const clearCart = useCallback(() => {
        setCartItems([]);
        setAppliedCoupon(null);
    }, [setCartItems, setAppliedCoupon]);

    useEffect(() => {
        const handleLogout = () => clearCart();
        window.addEventListener('auth-logout', handleLogout);
        return () => window.removeEventListener('auth-logout', handleLogout);
    }, [clearCart]);

    /**
     * getCartTotal — Calcula el precio total del carrito
     * Suma (precio × cantidad) de todos los productos.
     * @returns {number} Total en pesos colombianos
     */
    const getCartTotal = useCallback(() => {
        const items = Array.isArray(cartItems) ? cartItems : [];
        return items.reduce((total, item) => total + Number(item.price ?? item.precio ?? 0) * (Number(item.quantity) || 0), 0);
    }, [cartItems]);

    /**
     * getCartItemCount — Cuenta cuántos artículos hay en el carrito (suma de cantidades)
     * @returns {number} Total de unidades/metros en el carrito
     */
    const getCartItemCount = useCallback(() => {
        const items = Array.isArray(cartItems) ? cartItems : [];
        return items.reduce((count, item) => count + (Number(item.quantity) || 0), 0);
    }, [cartItems]);

    /**
     * getOrderCalculations — Calcula descuento, envío, IVA y total
     * @param {Object} [coupon] - Cupón a usar (por defecto appliedCoupon)
     * @returns {{ subtotal, discount, afterDiscount, shipping, tax, total }}
     */
    const getOrderCalculations = useCallback((coupon = appliedCoupon) => {
        const subtotal = getCartTotal();
        let discount = 0;
        if (coupon) {
            const isPercentage = (coupon.discountType === 'percentage' || coupon.tipoDescuento === 'porcentaje');
            const discountVal = Number(coupon.discountValue ?? coupon.valorDescuento ?? 0);
            discount = isPercentage
                ? subtotal * (discountVal / 100)
                : discountVal;
            discount = Math.min(discount, subtotal);
        }
        const afterDiscount = subtotal - discount;
        const freeShippingThreshold = Number(systemConfig?.freeShippingThreshold ?? 200000);
        const shippingCost = Number(systemConfig?.shippingCost ?? 15000);
        const taxRate = Number(systemConfig?.taxRate ?? 0.19);
        const shipping = afterDiscount >= freeShippingThreshold ? 0 : shippingCost;
        const tax = afterDiscount * taxRate;
        const total = afterDiscount + shipping + tax;
        return { subtotal, discount, afterDiscount, shipping, tax, total };
    }, [appliedCoupon, getCartTotal, systemConfig]);

    /**
     * isInCart — Verifica si un producto ya está en el carrito
     * @param {string|number} productId - ID del producto a verificar
     * @returns {boolean} true si está en el carrito, false si no
     */
    const isInCart = useCallback((productId) => {
        const items = Array.isArray(cartItems) ? cartItems : [];
        return items.some((item) => item.id === productId);
    }, [cartItems]);

    // Datos y funciones disponibles para todos los componentes que usen useCarrito()
    const value = useMemo(() => ({
        cartItems,           // Lista de productos en el carrito
        appliedCoupon,       // Cupón de descuento activo (o null)
        setAppliedCoupon,    // Función para aplicar/quitar un cupón
        addToCart,           // Agregar un producto
        updateQuantity,      // Cambiar la cantidad de un producto
        removeFromCart,      // Quitar un producto
        clearCart,           // Vaciar todo el carrito
        getCartTotal,        // Calcular el total
        getCartItemCount,    // Contar artículos totales
        getOrderCalculations,// Calcular descuento, envío, IVA, total
        isInCart,            // Saber si un producto ya está en el carrito
        getProductQuantity,  // Saber la cantidad de un producto específico
    }), [
        cartItems,
        appliedCoupon,
        setAppliedCoupon,
        addToCart,
        updateQuantity,
        removeFromCart,
        clearCart,
        getCartTotal,
        getCartItemCount,
        getOrderCalculations,
        isInCart,
        getProductQuantity,
    ]);

    return <ContextoCarrito.Provider value={value}>{children}</ContextoCarrito.Provider>;
}
