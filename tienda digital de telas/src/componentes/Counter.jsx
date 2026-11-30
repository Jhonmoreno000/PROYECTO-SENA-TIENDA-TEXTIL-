import React, { useEffect, useRef } from 'react';
import gsap from 'gsap';

// Contador animado que arranca apenas el número es visible en pantalla.
// Usa IntersectionObserver nativo (no depende de ScrollTrigger ni del smooth scroll),
// así los contadores visibles al cargar la página suben al instante.
function Counter({ value, suffix = "", delay = 0, duration = 1 }) {
    const ref = useRef(null);
    const numericValue = typeof value === 'string' ? parseFloat(value) : value;

    useEffect(() => {
        const el = ref.current;
        if (!el) return undefined;

        const format = (v) => {
            const shown = numericValue % 1 === 0 ? Math.round(v) : Number(v.toFixed(1));
            return shown.toLocaleString('es-CO') + suffix;
        };

        // Sin animación si el usuario prefiere movimiento reducido
        if (window.matchMedia?.('(prefers-reduced-motion: reduce)').matches) {
            el.textContent = format(numericValue);
            return undefined;
        }

        let tween = null;
        const start = () => {
            const obj = { val: 0 };
            tween = gsap.to(obj, {
                val: numericValue,
                duration,
                delay,
                ease: "power2.out",
                onUpdate: () => { el.textContent = format(obj.val); }
            });
        };

        const observer = new IntersectionObserver((entries) => {
            if (entries.some((entry) => entry.isIntersecting)) {
                observer.disconnect();
                start();
            }
        }, { threshold: 0.1 });
        observer.observe(el);

        return () => {
            observer.disconnect();
            if (tween) tween.kill();
        };
    }, [numericValue, suffix, delay, duration]);

    return (
        <span ref={ref} className="tabular-nums inline-block">
            0{suffix}
        </span>
    );
}

export default Counter;
