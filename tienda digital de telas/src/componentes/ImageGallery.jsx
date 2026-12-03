import React, { useState, useRef, useEffect } from 'react';
import gsap from 'gsap';
import { useGSAP } from '@gsap/react';
import { ZoomIn, X } from 'lucide-react';

function ImageGallery({ images, productName }) {
    const [selectedImage, setSelectedImage] = useState(0);
    const [isHovered, setIsHovered] = useState(false);
    const [touchZoomActive, setTouchZoomActive] = useState(false);
    const [isTouchingLens, setIsTouchingLens] = useState(false);
    const [mousePos, setMousePos] = useState({ x: 0, y: 0, percX: 50, percY: 50 });
    const mainImageRef = useRef(null);
    const containerRef = useRef(null);

    const magnifierSize = isTouchingLens ? 148 : 180;
    const zoomScale = 8;

    const updatePositionFromClient = (clientX, clientY) => {
        const el = containerRef.current;
        if (!el) return;
        const { left, top, width, height } = el.getBoundingClientRect();
        const x = Math.max(0, Math.min(width, clientX - left));
        const y = Math.max(0, Math.min(height, clientY - top));
        const percX = Math.max(0, Math.min(100, (x / width) * 100));
        const percY = Math.max(0, Math.min(100, (y / height) * 100));
        setMousePos({ x, y, percX, percY });
    };

    // Oculta la lupa al hacer scroll para evitar que quede flotando
    useEffect(() => {
        const handleScroll = () => {
            setIsHovered(false);
            setIsTouchingLens(false);
            setTouchZoomActive(false);
        };
        window.addEventListener('scroll', handleScroll, { passive: true });
        return () => window.removeEventListener('scroll', handleScroll);
    }, []);

    // Escritorio: solo responde a puntero de mouse (no a taps sintéticos de iOS/Android)
    const handlePointerEnter = (e) => {
        if (e.pointerType !== 'mouse') return;
        setIsHovered(true);
    };

    const handlePointerLeave = (e) => {
        if (e.pointerType !== 'mouse') return;
        setIsHovered(false);
    };

    const handlePointerMove = (e) => {
        if (e.pointerType !== 'mouse') return;
        updatePositionFromClient(e.clientX, e.clientY);
    };

    // Móvil / táctil: funciona únicamente cuando la lupa táctil está activa
    const handleTouchStart = (e) => {
        if (!touchZoomActive || e.touches.length !== 1) return;
        const touch = e.touches[0];
        setIsTouchingLens(true);
        updatePositionFromClient(touch.clientX, touch.clientY);
    };

    const handleTouchMove = (e) => {
        if (!touchZoomActive || e.touches.length !== 1) return;
        const touch = e.touches[0];
        setIsTouchingLens(true);
        updatePositionFromClient(touch.clientX, touch.clientY);
    };

    const handleTouchEnd = () => {
        setIsTouchingLens(false);
    };

    const toggleTouchZoom = (e) => {
        e.stopPropagation();
        setTouchZoomActive((prev) => {
            const next = !prev;
            if (next && containerRef.current) {
                const { width, height } = containerRef.current.getBoundingClientRect();
                setMousePos({ x: width / 2, y: height / 2, percX: 50, percY: 50 });
                setIsTouchingLens(true);
            } else {
                setIsTouchingLens(false);
            }
            return next;
        });
    };

    // Animación de crossfade al cambiar de imagen
    useGSAP(() => {
        if (mainImageRef.current) {
            gsap.fromTo(mainImageRef.current,
                { opacity: 0 },
                { opacity: 1, duration: 0.3, ease: "power2.out" }
            );
        }
    }, { dependencies: [selectedImage] });

    const showLens = isHovered || (touchZoomActive && isTouchingLens);
    const lensTop = isTouchingLens
        ? Math.max(8, mousePos.y - magnifierSize / 2 - 52)
        : mousePos.y - magnifierSize / 2;
    const lensLeft = mousePos.x - magnifierSize / 2;

    return (
        <div className="space-y-4">
            {/* Main Image Container — isolate evita que la lupa supere el z-index del encabezado sticky */}
            <div
                ref={containerRef}
                className="relative isolate aspect-square rounded-2xl overflow-hidden bg-gray-100 dark:bg-slate-800 cursor-crosshair group shadow-sm border border-gray-200 dark:border-slate-800 select-none"
                style={{
                    touchAction: touchZoomActive ? 'none' : 'pan-y',
                    WebkitTouchCallout: 'none',
                    WebkitUserSelect: 'none',
                }}
                onPointerEnter={handlePointerEnter}
                onPointerLeave={handlePointerLeave}
                onPointerMove={handlePointerMove}
                onTouchStart={handleTouchStart}
                onTouchMove={handleTouchMove}
                onTouchEnd={handleTouchEnd}
                onTouchCancel={handleTouchEnd}
                onContextMenu={(e) => {
                    if (touchZoomActive) e.preventDefault();
                }}
            >
                <img
                    ref={mainImageRef}
                    key={selectedImage}
                    src={images[selectedImage] || '/placeholder.webp'}
                    alt={`${productName} - Vista principal`}
                    draggable={false}
                    className="w-full h-full object-cover select-none pointer-events-none"
                    style={{ WebkitTouchCallout: 'none', WebkitUserSelect: 'none' }}
                />

                {/* LENTE DE AUMENTO (LUPA FÍSICA) — z-10 contenida dentro de isolate */}
                {showLens && (
                    <div
                        className="absolute rounded-full border-[3px] border-white/70 dark:border-white/30 shadow-[0_10px_40px_rgba(0,0,0,0.45)] pointer-events-none z-10 bg-no-repeat bg-white"
                        style={{
                            width: `${magnifierSize}px`,
                            height: `${magnifierSize}px`,
                            left: lensLeft,
                            top: lensTop,
                            backgroundImage: `url(${images[selectedImage] || '/placeholder.webp'})`,
                            backgroundSize: `${100 * zoomScale}%`,
                            backgroundPosition: `${mousePos.percX}% ${mousePos.percY}%`,
                        }}
                    >
                        <div className="absolute inset-0 rounded-full shadow-[inset_0_0_20px_rgba(0,0,0,0.2)]"></div>
                        <div className="absolute top-1 left-2 w-1/2 h-1/4 bg-white/20 rounded-full blur-[2px] rotate-[-45deg]"></div>
                    </div>
                )}

                {/* Indicador de escritorio (sin cambios en computador) */}
                {!isHovered && (
                    <div className="hidden lg:block absolute top-4 right-4 z-20 bg-white/70 dark:bg-black/60 backdrop-blur-md text-gray-800 dark:text-white px-4 py-1.5 rounded-full text-xs font-semibold uppercase tracking-wider border border-white/20 shadow-sm pointer-events-none transition-opacity duration-300">
                        Pasa el cursor para inspeccionar
                    </div>
                )}

                {/* Control táctil de lupa solo en móvil / tablet */}
                <button
                    type="button"
                    onClick={toggleTouchZoom}
                    className={`lg:hidden absolute bottom-3 right-3 z-20 flex items-center gap-1.5 px-3.5 py-2 rounded-full text-xs font-bold shadow-lg border transition-all active:scale-95 ${
                        touchZoomActive
                            ? 'bg-primary-600 text-white border-primary-500'
                            : 'bg-white/90 dark:bg-slate-900/90 text-gray-900 dark:text-white border-gray-200 dark:border-slate-700 backdrop-blur-md'
                    }`}
                    aria-pressed={touchZoomActive}
                >
                    {touchZoomActive ? (
                        <>
                            <X className="w-3.5 h-3.5" />
                            <span>Cerrar lupa</span>
                        </>
                    ) : (
                        <>
                            <ZoomIn className="w-3.5 h-3.5" />
                            <span>Activar lupa</span>
                        </>
                    )}
                </button>

                {/* Guía rápida cuando la lupa táctil está activa */}
                {touchZoomActive && (
                    <div className="lg:hidden absolute top-3 left-3 right-3 z-20 pointer-events-none flex justify-center">
                        <span className="bg-black/65 text-white text-[11px] font-medium px-3 py-1 rounded-full backdrop-blur-sm">
                            Desliza el dedo sobre la tela para hacer zoom
                        </span>
                    </div>
                )}
            </div>

            {/* Thumbnails */}
            <div className="grid grid-cols-4 gap-3">
                {images.length > 0 ? (
                    images.map((image, index) => (
                        <button
                            key={index}
                            onClick={() => {
                                setSelectedImage(index);
                                setIsHovered(false);
                                setTouchZoomActive(false);
                                setIsTouchingLens(false);
                            }}
                            className={`aspect-square rounded-xl overflow-hidden border-2 transition-all hover:scale-105 active:scale-95 ${selectedImage === index
                                ? 'border-primary-600 shadow-md ring-2 ring-primary-600/20'
                                : 'border-gray-200 dark:border-slate-700 hover:border-primary-400'
                                }`}
                        >
                            <img
                                src={image}
                                alt={`${productName} - Miniatura ${index + 1}`}
                                className="w-full h-full object-cover"
                            />
                        </button>
                    ))
                ) : (
                    <div className="aspect-square rounded-xl overflow-hidden border-2 border-gray-200 dark:border-slate-700">
                        <img src="/placeholder.webp" alt="Placeholder Miniatura" className="w-full h-full object-cover opacity-50" />
                    </div>
                )}
            </div>
        </div>
    );
}

export default ImageGallery;
