import React, { useRef } from 'react';
import { Link } from 'react-router-dom';
import gsap from 'gsap';
import { useGSAP } from '@gsap/react';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { ArrowRight } from 'lucide-react';
import Counter from './Counter';
import { useMetricas } from '../contextos/ContextoMetricas';
import { formatCurrency } from '../utilidades/formateadores';

gsap.registerPlugin(ScrollTrigger);

export default function Portada() {
    const { systemConfig } = useMetricas();
    const freeShippingThreshold = Number(systemConfig?.freeShippingThreshold || 200000);
    const containerRef = useRef(null);
    const imageRef = useRef(null);
    const textRef = useRef(null);
    const badgeRef = useRef(null);
    const patternRef = useRef(null);

    useGSAP(() => {
        // 1. Línea de tiempo maestra para la entrada inicial optimizada
        const tl = gsap.timeline({ defaults: { ease: "power3.out", force3D: true } });

        // Animación de la Imagen (Clip Path Reveal + Zoom interior)
        tl.fromTo(imageRef.current, 
            { clipPath: "inset(100% 0% 0% 0%)", scale: 1.04 },
            { clipPath: "inset(0% 0% 0% 0%)", scale: 1, duration: 0.65, ease: "expo.out", force3D: true }
        );

        if (textRef.current) {
            const texts = textRef.current.children;
            tl.fromTo(texts,
                {
                    y: 18,
                    opacity: 0
                },
                {
                    y: 0,
                    opacity: 1,
                    duration: 0.38,
                    stagger: 0.035,
                    ease: "power3.out",
                    force3D: true,
                    clearProps: "transform"
                },
                "-=0.45"
            );
        }

        // Animación de entrada para el badge flotante
        if (badgeRef.current) {
            tl.fromTo(badgeRef.current,
                { y: 16, opacity: 0, scale: 0.95 },
                { y: 0, opacity: 1, scale: 1, duration: 0.32, ease: "back.out(1.2)", force3D: true, clearProps: "transform" },
                "-=0.25"
            );
        }

        gsap.to(imageRef.current, {
            y: "15%",
            ease: "none",
            scrollTrigger: {
                trigger: containerRef.current,
                start: "top top",
                end: "bottom top",
                scrub: 1
            }
        });

        if (badgeRef.current) {
            gsap.to(badgeRef.current, {
                y: "-50%",
                ease: "none",
                scrollTrigger: {
                    trigger: containerRef.current,
                    start: "top top",
                    end: "bottom top",
                    scrub: 1
                }
            });
        }

        if (patternRef.current) {
            gsap.to(patternRef.current, {
                y: 200,
                ease: "none",
                scrollTrigger: {
                    trigger: containerRef.current,
                    start: "top top",
                    end: "bottom top",
                    scrub: 1
                }
            });
        }
    }, { scope: containerRef }); // Scope limita el alcance de las selecciones

    return (
        <section ref={containerRef} className="relative min-h-0 lg:min-h-[800px] flex items-center overflow-hidden bg-gradient-to-br from-orange-50 via-white to-orange-100 dark:from-gray-900 dark:via-black dark:to-gray-900 pt-2 sm:pt-6 lg:pt-0">
            
            {/* ===== CAPA DE PARALLAX: Patrón de fondo geométrico ===== */}
            <div 
                ref={patternRef} 
                className="absolute inset-0 opacity-10 dark:opacity-5 pointer-events-none w-full h-[120%] will-change-transform"
            >
                <div className="absolute inset-0" style={{
                    backgroundImage: `url("data:image/svg+xml,%3Csvg width='60' height='60' viewBox='0 0 60 60' xmlns='http://www.w3.org/2000/svg'%3E%3Cg fill='none' fill-rule='evenodd'%3E%3Cg fill='%23000000' fill-opacity='1'%3E%3Cpath d='M36 34v-4h-2v4h-4v2h4v4h2v-4h4v-2h-4zm0-30V0h-2v4h-4v2h4v4h2V6h4V4h-4zM6 34v-4H4v4H0v2h4v4h2v-4h4v-2H6zM6 4V0H4v4H0v2h4v4h2V6h4V4H6z'/%3E%3C/g%3E%3C/g%3E%3C/svg%3E")`,
                }}></div>
            </div>

            <div className="section-container relative z-10 w-full grid lg:grid-cols-2 gap-8 sm:gap-12 lg:gap-20 items-center">
                
                {/* Contenedor de Textos (primero en móvil para ver título y CTA sin scroll) */}
                <div ref={textRef} className="text-left order-1 pt-2 lg:pt-0 min-w-0">
                    <h1 className="text-3xl sm:text-5xl lg:text-7xl font-display font-bold mb-4 sm:mb-6 lg:mb-8 leading-tight text-gray-900 dark:text-white">
                        <span>Telas de </span><br className="hidden lg:block"/>
                        <span className="text-gradient inline-block ml-0 lg:ml-2 pb-1 sm:pb-2">Alta Gama y Calidad</span>
                    </h1>
                    <p className="text-base sm:text-lg text-gray-500 dark:text-gray-300 mb-6 sm:mb-10 lg:mb-12 max-w-xl leading-relaxed">
                        Descubre nuestra exclusiva colección de telas importadas y nacionales.
                        Diseños atemporales y calidad excepcional para proyectos que exigen la perfección.
                    </p>
                    
                    <div className="flex flex-col sm:flex-row gap-3 sm:gap-4 mb-8 sm:mb-12 lg:mb-16">
                        <Link 
                            to="/catalogo" 
                            className="group relative flex items-center justify-center gap-2 py-3.5 sm:py-4 px-6 sm:px-8 text-xs sm:text-sm uppercase tracking-widest font-semibold text-white bg-gray-900 dark:bg-white dark:text-gray-900 overflow-hidden rounded-sm"
                        >
                            <span className="relative z-10 flex items-center gap-2">
                                Explorar Colección <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
                            </span>
                            <div className="absolute inset-0 bg-orange-600 translate-y-[100%] group-hover:translate-y-0 transition-transform duration-500 ease-out z-0"></div>
                        </Link>
                        
                        <Link 
                            to="/nosotros" 
                            className="flex items-center justify-center py-3.5 sm:py-4 px-6 sm:px-8 text-xs sm:text-sm uppercase tracking-widest font-semibold text-gray-900 dark:text-white border border-gray-300 dark:border-gray-700 hover:border-gray-900 dark:hover:border-white transition-colors duration-300 rounded-sm"
                        >
                            Conocer Más
                        </Link>
                    </div>

                    <div className="grid grid-cols-3 gap-4 sm:gap-8 max-w-md pt-6 sm:pt-8 border-t border-gray-200 dark:border-gray-800">
                        {[{ val: 500, suf: "+", label: "Productos" },
                          { val: 100, suf: "%", label: "Calidad" },
                          { val: 24, suf: "/7", label: "Soporte" }].map((stat, idx) => (
                            <div key={idx} className="text-left">
                                <div className="text-xl sm:text-2xl lg:text-3xl font-light text-gray-900 dark:text-white mb-1">
                                    <Counter value={stat.val} suffix={stat.suf} delay={0.15 + (idx * 0.1)} />
                                </div>
                                <div className="text-[10px] sm:text-xs uppercase tracking-widest text-gray-500 dark:text-gray-400">{stat.label}</div>
                            </div>
                        ))}
                    </div>
                </div>

                {/* Contenedor de Imagen (Clip-Path UI y Glassmorphism) */}
                <div className="order-2 h-[36vh] sm:h-[46vh] lg:h-[75vh] min-h-[260px] w-full relative overflow-hidden rounded-bl-[2rem] rounded-tr-[2rem] lg:rounded-bl-[4rem] lg:rounded-tr-[4rem] shadow-2xl shadow-gray-200/50">
                    <img 
                        ref={imageRef}
                        src="/images/hero-telas-premium.webp" 
                        alt="Telas de Lujo"
                        className="w-full h-full object-cover origin-center will-change-transform"
                        style={{ clipPath: "inset(100% 0% 0% 0%)" }}
                    />
                    
                    {/* Badge Envío Gratis (Minimalista con bordes finos) */}
                    <div 
                        ref={badgeRef}
                        className="absolute bottom-3 left-3 right-3 sm:right-auto sm:bottom-8 sm:left-8 bg-white/90 backdrop-blur-md px-4 py-2.5 sm:px-6 sm:py-4 flex items-center justify-center sm:justify-start gap-3 sm:gap-4 rounded-full border border-white/40 shadow-[0_8px_30px_rgb(0,0,0,0.06)] will-change-transform"
                    >
                        <div className="relative flex h-2 w-2 shrink-0">
                            <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-orange-400 opacity-75"></span>
                            <span className="relative inline-flex rounded-full h-2 w-2 bg-orange-500"></span>
                        </div>
                        <span className="text-[11px] sm:text-xs font-semibold text-gray-900 uppercase tracking-wider sm:tracking-widest truncate">
                            Envío Gratis +{formatCurrency(freeShippingThreshold)}
                        </span>
                    </div>
                </div>
            </div>
        </section>
    );
}
