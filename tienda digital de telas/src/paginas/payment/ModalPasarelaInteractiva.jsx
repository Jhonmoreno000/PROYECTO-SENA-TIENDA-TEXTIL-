import React, { useState, useEffect, useRef, useId } from 'react';
import {
    ShieldCheck,
    Lock,
    CheckCircle2,
    Loader2,
    Smartphone,
    Building2,
    CreditCard,
    DollarSign,
    X,
    Copy,
    Check,
    Wallet,
    Banknote,
    Info,
} from 'lucide-react';
import { formatCurrency } from '../../utilidades/formateadores';
import { LogoPasarelaPorId } from './LogosPasarelas';

const CONFIG_PASARELAS = {
    wompi: {
        nombre: 'Wompi Bancolombia',
        etiqueta: 'Grupo Bancolombia',
        subtitulo: 'Sandbox API v1 • Cifrado SHA-256',
        prefijoTx: 'WOMPI-SBX-',
        metodosInternos: [
            { id: 'nequi_wompi', label: 'Nequi Push', desc: 'Notificación al celular', icon: Smartphone },
            { id: 'bancolombia_transfer', label: 'Botón Bancolombia', desc: 'Ahorros o Corriente', icon: Building2 },
            { id: 'pse_wompi', label: 'PSE Todos los Bancos', desc: 'Débito inmediato ACH', icon: DollarSign },
            { id: 'card_wompi', label: 'Tarjeta Crédito / Débito', desc: 'Visa, Mastercard, Amex', icon: CreditCard },
        ],
    },
    mercadopago: {
        nombre: 'Mercado Pago Checkout Pro',
        etiqueta: 'Compra Protegida',
        subtitulo: 'API Sandbox Developers • Cuotas y PSE',
        prefijoTx: 'MP-COL-',
        metodosInternos: [
            { id: 'mp_wallet', label: 'Dinero en Mercado Pago', desc: 'Aprobación instantánea', icon: Wallet },
            { id: 'mp_card', label: 'Tarjeta hasta 12 cuotas', desc: 'Visa, Mastercard, Codensa', icon: CreditCard },
            { id: 'mp_pse', label: 'Transferencia PSE', desc: 'Todos los bancos en Colombia', icon: Building2 },
            { id: 'mp_efecty', label: 'Efecty sin comisión', desc: 'Con código de convenio', icon: Banknote },
        ],
    },
    epayco: {
        nombre: 'ePayco / PayU Colombia',
        etiqueta: 'Efectivo & Multicaja',
        subtitulo: 'Pasarela Nacional • Gana, Efecty y PSE',
        prefijoTx: 'EPAYCO-CO-',
        metodosInternos: [
            { id: 'efecty_pin', label: 'Efecty / Baloto', desc: 'Convenio 110452 sin costo extra', icon: Banknote },
            { id: 'gana_antioquia', label: 'Gana (Antioquia) / SuRed', desc: 'Puntos físicos en Medellín', icon: Building2 },
            { id: 'epayco_pse', label: 'PSE / Daviplata', desc: 'Confirmación en línea', icon: Smartphone },
            { id: 'epayco_card', label: 'Tarjetas / SafetyPay', desc: 'Nacionales e internacionales', icon: CreditCard },
        ],
    },
};

function ModalPasarelaInteractiva({
    isOpen,
    gateway = 'wompi',
    orderInfo,
    onClose,
    onSuccess,
}) {
    const config = CONFIG_PASARELAS[gateway] || CONFIG_PASARELAS.wompi;
    const dialogRef = useRef(null);
    const titleId = useId();
    const [metodoElegido, setMetodoElegido] = useState(config.metodosInternos[0].id);
    const [celularNequi, setCelularNequi] = useState(orderInfo?.customerInfo?.phone || '3027058951');
    const [bancoPse, setBancoPse] = useState('Bancolombia');
    const [etapa, setEtapa] = useState('seleccion'); // 'seleccion' | 'procesando' | 'aprobado'
    const [copiado, setCopiado] = useState(false);
    const [txId, setTxId] = useState('');

    // Reinicia el estado interno al abrir la pasarela
    useEffect(() => {
        if (isOpen) {
            const cfg = CONFIG_PASARELAS[gateway] || CONFIG_PASARELAS.wompi;
            setMetodoElegido(cfg.metodosInternos[0].id);
            setCelularNequi(orderInfo?.customerInfo?.phone || '3027058951');
            setEtapa('seleccion');
            setTxId(`${cfg.prefijoTx}${Math.floor(100000 + Math.random() * 900000)}`);
        }
    }, [isOpen, gateway, orderInfo?.customerInfo?.phone]);

    // Control nativo del elemento <dialog> (top-layer, focus trap, Esc y closedby)
    useEffect(() => {
        const dialog = dialogRef.current;
        if (!dialog) return;

        if (isOpen && orderInfo) {
            dialog.setAttribute('closedby', etapa === 'seleccion' ? 'any' : 'none');
            if (!dialog.open) {
                dialog.showModal();
            }
        } else if (dialog.open) {
            dialog.close();
        }
    }, [isOpen, orderInfo, etapa]);

    // Fallback light-dismiss para navegadores sin soporte de <dialog closedby> (Safari)
    useEffect(() => {
        const dialog = dialogRef.current;
        if (!dialog || !isOpen || !orderInfo) return;
        if (typeof HTMLDialogElement !== 'undefined' && 'closedBy' in HTMLDialogElement.prototype) {
            return;
        }

        const esFuera = (e) => {
            const rect = dialog.getBoundingClientRect();
            return (
                e.clientX < rect.left ||
                e.clientX > rect.right ||
                e.clientY < rect.top ||
                e.clientY > rect.bottom
            );
        };

        let presionadoFuera = false;
        const onPointerDown = (e) => {
            presionadoFuera = esFuera(e);
        };
        const onPointerUp = (e) => {
            if (etapa === 'seleccion' && presionadoFuera && esFuera(e)) {
                dialog.close();
            }
            presionadoFuera = false;
        };

        dialog.addEventListener('pointerdown', onPointerDown);
        dialog.addEventListener('pointerup', onPointerUp);
        return () => {
            dialog.removeEventListener('pointerdown', onPointerDown);
            dialog.removeEventListener('pointerup', onPointerUp);
        };
    }, [isOpen, orderInfo, etapa]);

    if (!isOpen || !orderInfo) return null;

    const manejarCancel = (e) => {
        if (etapa !== 'seleccion') {
            e.preventDefault();
        }
    };

    const manejarClose = () => {
        const dialog = dialogRef.current;
        if (dialog) {
            dialog.returnValue = '';
        }
        if (etapa === 'seleccion' && onClose) {
            onClose();
        }
    };

    const copiarTexto = (texto) => {
        navigator.clipboard?.writeText(texto);
        setCopiado(true);
        setTimeout(() => setCopiado(false), 2000);
    };

    const confirmarPagoSandbox = () => {
        setEtapa('procesando');
        const metodoObj = config.metodosInternos.find((m) => m.id === metodoElegido);
        const etiquetaMetodo = `${config.nombre} (${metodoObj?.label || 'Online'})`;

        setTimeout(() => {
            setEtapa('aprobado');
            setTimeout(() => {
                if (dialogRef.current?.open) {
                    dialogRef.current.close();
                }
                onSuccess({
                    transactionId: txId,
                    reference: orderInfo.reference,
                    paymentMethod: etiquetaMetodo,
                    status: 'APPROVED',
                });
            }, 1100);
        }, 1400);
    };

    return (
        <dialog
            ref={dialogRef}
            aria-labelledby={titleId}
            onCancel={manejarCancel}
            onClose={manejarClose}
            className="modal-pasarela-dialog bg-transparent p-0 m-auto w-[calc(100%-2rem)] max-w-lg max-h-[calc(100dvh-2rem)] rounded-3xl overflow-y-auto border-0 shadow-none text-slate-900 dark:text-slate-100"
        >
            <div className="w-full bg-white/90 dark:bg-slate-900/90 backdrop-blur-2xl rounded-3xl shadow-[0_25px_70px_-15px_rgba(15,23,42,0.5)] border border-slate-200/90 dark:border-white/15 overflow-hidden">
                {/* Línea superior de acento de marca (10% teoría del color) */}
                <div className="h-1 w-full bg-gradient-to-r from-primary-500 via-primary-600 to-amber-500" />

                {/* Encabezado Glassmorphism alineado con el estándar de Payment.jsx */}
                <div className="px-6 pt-5 pb-4 bg-white/60 dark:bg-slate-900/60 border-b border-slate-200/80 dark:border-white/10 flex items-start justify-between gap-4">
                    <div className="min-w-0 flex-1 space-y-1.5">
                        <div className="flex flex-wrap items-center gap-2.5">
                            <LogoPasarelaPorId gateway={gateway} className="h-6" />
                            <span className="text-[10px] font-bold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-primary-50/90 dark:bg-primary-950/60 text-primary-700 dark:text-primary-300 border border-primary-200/80 dark:border-primary-500/30">
                                {config.etiqueta}
                            </span>
                        </div>
                        <h1
                            id={titleId}
                            className="text-lg font-display font-extrabold tracking-tight text-slate-900 dark:text-white leading-tight"
                        >
                            {config.nombre}
                        </h1>
                        <p className="text-xs text-slate-500 dark:text-slate-400 flex items-center gap-1.5">
                            <Lock className="w-3.5 h-3.5 text-emerald-600 dark:text-emerald-400 shrink-0" />
                            <span className="truncate">{config.subtitulo}</span>
                        </p>
                    </div>
                    <button
                        type="button"
                        aria-label="Cerrar pasarela de pago"
                        onClick={() => dialogRef.current?.close()}
                        disabled={etapa !== 'seleccion'}
                        className="w-9 h-9 rounded-xl bg-slate-100/90 dark:bg-white/10 hover:bg-slate-200/90 dark:hover:bg-white/15 border border-slate-200/80 dark:border-white/10 text-slate-600 dark:text-slate-300 flex items-center justify-center shrink-0 transition-colors disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
                    >
                        <X className="w-4 h-4" />
                    </button>
                </div>

                {/* Resumen del comercio y monto (60/30 neutro + acento marca) */}
                <div className="px-6 py-4 bg-slate-50/85 dark:bg-slate-800/50 border-b border-slate-200/80 dark:border-white/10 flex items-center justify-between gap-4 backdrop-blur-md">
                    <div className="min-w-0">
                        <p className="inline-flex items-center gap-1 text-[10px] font-bold uppercase tracking-wider text-emerald-700 dark:text-emerald-400">
                            <ShieldCheck className="w-3.5 h-3.5 shrink-0" />
                            <span>Comercio Verificado</span>
                        </p>
                        <p className="text-sm font-bold text-slate-900 dark:text-white mt-0.5 truncate">
                            D&amp;D Textil Medellín
                        </p>
                        <div className="mt-1">
                            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-md bg-primary-50/90 dark:bg-primary-950/50 border border-primary-200/80 dark:border-primary-500/25 font-mono text-[11px] font-semibold text-primary-700 dark:text-primary-300 max-w-full truncate">
                                Ref: {orderInfo.reference}
                            </span>
                        </div>
                    </div>
                    <div className="text-right shrink-0">
                        <p className="text-[11px] font-medium text-slate-500 dark:text-slate-400">
                            Total a pagar
                        </p>
                        <p className="text-xl font-display font-black text-slate-900 dark:text-white whitespace-nowrap tabular-nums">
                            {formatCurrency(orderInfo.total)}
                        </p>
                    </div>
                </div>

                {/* Cuerpo del modal */}
                <div className="p-6">
                    {etapa === 'seleccion' && (
                        <div className="space-y-5">
                            <div>
                                <p className="text-[11px] font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400 mb-3">
                                    Selecciona el medio dentro de {config.nombre}:
                                </p>
                                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                                    {config.metodosInternos.map((m, idx) => {
                                        const Icon = m.icon;
                                        const activo = metodoElegido === m.id;
                                        return (
                                            <button
                                                key={m.id}
                                                type="button"
                                                autoFocus={idx === 0}
                                                aria-pressed={activo}
                                                onClick={() => setMetodoElegido(m.id)}
                                                className={`relative flex items-start gap-3 p-3.5 rounded-2xl border text-left transition-all duration-200 cursor-pointer backdrop-blur-sm ${
                                                    activo
                                                        ? 'border-primary-500 dark:border-primary-400 bg-primary-50/55 dark:bg-primary-950/35 shadow-sm ring-2 ring-primary-500/20'
                                                        : 'border-slate-200/85 dark:border-white/10 hover:border-slate-300 dark:hover:border-white/20 bg-white/75 dark:bg-slate-800/45 hover:bg-white dark:hover:bg-slate-800/75'
                                                }`}
                                            >
                                                <div
                                                    className={`w-9 h-9 rounded-xl border flex items-center justify-center shrink-0 transition-colors ${
                                                        activo
                                                            ? 'bg-primary-600 border-primary-500 text-white shadow-sm shadow-primary-600/25'
                                                            : 'bg-slate-100/90 dark:bg-slate-800 border-slate-200/80 dark:border-white/10 text-primary-600 dark:text-primary-400'
                                                    }`}
                                                >
                                                    <Icon className="w-4 h-4" />
                                                </div>
                                                <div className="min-w-0 pr-4">
                                                    <p className="text-xs font-bold text-slate-900 dark:text-white leading-snug">
                                                        {m.label}
                                                    </p>
                                                    <p className="text-[11px] text-slate-500 dark:text-slate-400 truncate mt-0.5">
                                                        {m.desc}
                                                    </p>
                                                </div>
                                                {activo && (
                                                    <span className="absolute top-2.5 right-2.5 w-4 h-4 rounded-full bg-primary-600 text-white flex items-center justify-center">
                                                        <Check className="w-2.5 h-2.5 stroke-[3]" />
                                                    </span>
                                                )}
                                            </button>
                                        );
                                    })}
                                </div>
                            </div>

                            {/* Campos contextuales rápidos según opción */}
                            {(metodoElegido.includes('nequi') || metodoElegido.includes('mp_wallet')) && (
                                <div className="p-4 rounded-2xl bg-slate-50/80 dark:bg-slate-800/45 border border-slate-200/80 dark:border-white/10 space-y-2.5 backdrop-blur-sm">
                                    <label
                                        htmlFor="modal-nequi-phone"
                                        className="block text-xs font-semibold text-slate-700 dark:text-slate-200"
                                    >
                                        Celular vinculado para notificación Push / OTP:
                                    </label>
                                    <input
                                        id="modal-nequi-phone"
                                        type="tel"
                                        value={celularNequi}
                                        onChange={(e) => setCelularNequi(e.target.value)}
                                        placeholder="302 705 8951"
                                        className="w-full px-3.5 py-2.5 rounded-xl bg-white/90 dark:bg-slate-900/80 border border-slate-200 dark:border-slate-700 text-sm font-mono text-slate-900 dark:text-white placeholder:text-slate-400 outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-500/15 transition-all"
                                    />
                                    <p className="text-[11px] text-slate-500 dark:text-slate-400 flex items-start gap-1.5 leading-relaxed">
                                        <Info className="w-3.5 h-3.5 text-primary-500 shrink-0 mt-0.5" />
                                        <span>
                                            Modo Sandbox activo: la aprobación se simula instantáneamente sin descontar saldo real.
                                        </span>
                                    </p>
                                </div>
                            )}

                            {(metodoElegido.includes('pse') || metodoElegido.includes('bancolombia')) && (
                                <div className="p-4 rounded-2xl bg-slate-50/80 dark:bg-slate-800/45 border border-slate-200/80 dark:border-white/10 space-y-2.5 backdrop-blur-sm">
                                    <label
                                        htmlFor="modal-pse-bank"
                                        className="block text-xs font-semibold text-slate-700 dark:text-slate-200"
                                    >
                                        Entidad financiera (Sandbox ACH Colombia):
                                    </label>
                                    <select
                                        id="modal-pse-bank"
                                        value={bancoPse}
                                        onChange={(e) => setBancoPse(e.target.value)}
                                        className="w-full px-3.5 py-2.5 rounded-xl bg-white/90 dark:bg-slate-900/80 border border-slate-200 dark:border-slate-700 text-sm text-slate-900 dark:text-white outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-500/15 transition-all"
                                    >
                                        <option value="Bancolombia">Bancolombia</option>
                                        <option value="Nequi">Nequi</option>
                                        <option value="Davivienda">Banco Davivienda</option>
                                        <option value="Daviplata">Daviplata</option>
                                        <option value="Banco de Bogotá">Banco de Bogotá</option>
                                        <option value="BBVA Colombia">BBVA Colombia</option>
                                        <option value="Nu Colombia">Nu Colombia</option>
                                        <option value="Lulo Bank">Lulo Bank</option>
                                    </select>
                                </div>
                            )}

                            {(metodoElegido.includes('efecty') || metodoElegido.includes('gana')) && (
                                <div className="p-4 rounded-2xl bg-amber-50/85 dark:bg-amber-950/30 border border-amber-200/90 dark:border-amber-700/50 flex items-center justify-between gap-3 backdrop-blur-sm">
                                    <div className="min-w-0">
                                        <p className="text-xs font-bold text-amber-900 dark:text-amber-300">
                                            Convenio Efectivo #110452 • Ref: {orderInfo.reference}
                                        </p>
                                        <p className="text-[11px] text-amber-800/85 dark:text-amber-400/90 mt-0.5">
                                            Puedes aprobar el pago en modo prueba ahora mismo o copiar el convenio.
                                        </p>
                                    </div>
                                    <button
                                        type="button"
                                        onClick={() => copiarTexto(`Convenio 110452 - Ref: ${orderInfo.reference}`)}
                                        className="px-3 py-1.5 rounded-xl bg-white/90 dark:bg-slate-900/80 hover:bg-white border border-amber-300 dark:border-amber-600/50 text-xs font-bold text-amber-800 dark:text-amber-300 inline-flex items-center gap-1.5 shrink-0 cursor-pointer transition-colors"
                                    >
                                        {copiado ? <Check className="w-3.5 h-3.5 text-emerald-600" /> : <Copy className="w-3.5 h-3.5" />}
                                        <span>{copiado ? 'Copiado' : 'Copiar'}</span>
                                    </button>
                                </div>
                            )}

                            {/* Botón CTA primario de marca (10% acento naranja) y firma SHA-256 */}
                            <div className="pt-1 space-y-3">
                                <button
                                    type="button"
                                    onClick={confirmarPagoSandbox}
                                    className="w-full py-3.5 px-6 rounded-2xl bg-primary-600 hover:bg-primary-700 active:scale-[0.99] text-white font-bold text-sm shadow-lg shadow-primary-600/25 hover:shadow-xl hover:shadow-primary-600/35 transition-all flex items-center justify-center gap-2 cursor-pointer"
                                >
                                    <ShieldCheck className="w-5 h-5 shrink-0" />
                                    <span className="truncate">
                                        Aprobar y Pagar {formatCurrency(orderInfo.total)} ({config.nombre})
                                    </span>
                                </button>
                                <p className="text-[11px] text-center text-slate-500 dark:text-slate-400 font-mono truncate flex items-center justify-center gap-1.5">
                                    <Lock className="w-3 h-3 text-emerald-600 dark:text-emerald-400 shrink-0" />
                                    <span className="truncate">
                                        Firma SHA-256: {orderInfo.integritySignature?.slice(0, 36)}...
                                    </span>
                                </p>
                            </div>
                        </div>
                    )}

                    {etapa === 'procesando' && (
                        <div className="py-10 text-center space-y-4">
                            <div className="w-16 h-16 rounded-2xl bg-primary-50/90 dark:bg-primary-950/40 border border-primary-200/80 dark:border-primary-500/25 flex items-center justify-center mx-auto">
                                <Loader2 className="w-9 h-9 text-primary-600 dark:text-primary-400 animate-spin" />
                            </div>
                            <h2 className="text-lg font-display font-bold text-slate-900 dark:text-white">
                                Validando transacción con {config.nombre}...
                            </h2>
                            <p className="text-xs text-slate-500 dark:text-slate-400 max-w-xs mx-auto leading-relaxed">
                                Verificando firma de integridad SHA-256 y registrando el pedido{' '}
                                <span className="font-mono font-semibold text-primary-600 dark:text-primary-400">
                                    #{orderInfo.reference}
                                </span>
                            </p>
                        </div>
                    )}

                    {etapa === 'aprobado' && (
                        <div className="py-8 text-center space-y-3">
                            <div className="w-16 h-16 rounded-2xl bg-emerald-50 dark:bg-emerald-950/40 border border-emerald-200/80 dark:border-emerald-500/30 text-emerald-600 dark:text-emerald-400 flex items-center justify-center mx-auto">
                                <CheckCircle2 className="w-9 h-9" />
                            </div>
                            <h2 className="text-xl font-display font-bold text-slate-900 dark:text-white">
                                ¡Transacción Aprobada!
                            </h2>
                            <p className="text-xs font-mono text-slate-500 dark:text-slate-400">
                                ID Transacción: {txId}
                            </p>
                            <p className="text-xs text-emerald-600 dark:text-emerald-400 font-semibold">
                                Redirigiendo a tu comprobante de pedido...
                            </p>
                        </div>
                    )}
                </div>
            </div>
        </dialog>
    );
}

export default ModalPasarelaInteractiva;
