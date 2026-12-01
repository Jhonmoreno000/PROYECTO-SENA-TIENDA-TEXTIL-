# -*- coding: utf-8 -*-
"""Genera el Modelo Entidad-Relación conceptual (notación de Chen) de D&D Textil.

Uso:
    python generar_mer_chen.py            # escribe mer_chen.dot en la carpeta actual
    dot -Kneato ... (ver README de diagramas)  -> mer_chen.svg / mer_chen.png

Fuente: esquema en ejecución (34 tablas, 38 FK) verificado el 01/12/2026 sobre el commit d5175f2.
Solo incluye las entidades de negocio; las tablas de contenido del inicio, configuración,
auditoría y analítica ERP no tienen relaciones de negocio y se listan en el documento 08.
"""
import sys

# ---------------------------------------------------------------- estilos por módulo
MODULOS = {
    'usuarios':   ('#DCEBFA', 'Usuarios y marketplace'),
    'catalogo':   ('#E3F4E1', 'Catálogo'),
    'inventario': ('#FFF1D6', 'Inventario y bodega'),
    'ventas':     ('#F9E0E3', 'Ventas y pedidos'),
    'soporte':    ('#ECE4F7', 'Soporte'),
}

# entidad: (módulo, débil?, [atributos]); el primero es la clave (se subraya)
ENTIDADES = {
    'USUARIO':            ('usuarios', False, ['id', 'nombre', 'correo', 'rol', 'activo']),
    'CLIENTE':            ('usuarios', False, []),
    'VENDEDOR':           ('usuarios', False, ['tasa_comision']),
    'ADMINISTRADOR':      ('usuarios', False, []),
    'DIRECCION':          ('usuarios', False, ['id', 'ciudad', 'direccion', 'predeterminada']),
    'PERFIL_TIENDA':      ('usuarios', False, ['vendedor_id', 'nombre_tienda', 'slug_tienda', 'calificacion_promedio']),
    'ALERTA_VENDEDOR':    ('usuarios', False, ['id', 'tipo_alerta', 'mensaje', 'leida']),
    'ACTIVIDAD':          ('usuarios', False, ['id', 'accion', 'creado_en']),
    'CATEGORIA':          ('catalogo', False, ['id', 'nombre']),
    'PRODUCTO':           ('catalogo', False, ['id', 'nombre', 'precio', 'stock', 'estado_moderacion']),
    'IMAGEN_PRODUCTO':    ('catalogo', True,  ['id', 'url_imagen', 'orden']),
    'LOTE_INVENTARIO':    ('inventario', False, ['id', 'numero_lote', 'metros_actuales', 'proveedor']),
    'ROLLO_TEXTIL':       ('inventario', False, ['id', 'codigo_rollo', 'metraje_remanente', 'lote_tintoreria', 'estado']),
    'RETAZO':             ('inventario', False, ['id', 'codigo_retazo', 'largo_metros', 'precio_liquidacion', 'estado']),
    'EVENTO_MERMA':       ('inventario', False, ['id', 'metros_perdidos', 'motivo']),
    'PEDIDO':             ('ventas', False, ['id', 'estado', 'monto_total', 'estado_pago', 'numero_guia']),
    'ITEM_PEDIDO':        ('ventas', True,  ['id', 'cantidad', 'precio_por_metro', 'subtotal']),
    'EVENTO_SEGUIMIENTO': ('ventas', True,  ['id', 'estado', 'transportadora', 'creado_en']),
    'CUPON':              ('ventas', False, ['id', 'codigo', 'valor_descuento', 'expira_en']),
    'TICKET_SOPORTE':     ('soporte', False, ['id', 'asunto', 'estado', 'prioridad']),
    'REPORTE_ERROR':      ('soporte', False, ['id', 'titulo', 'severidad', 'estado']),
}

# relación: (nombre, entidad A, card A, entidad B, card B, [atributos], identificadora?, lógica sin FK?)
RELACIONES = [
    ('TIENE',            'USUARIO', '1', 'DIRECCION', 'N', [], False, False),
    ('GENERA',           'USUARIO', '1', 'ACTIVIDAD', 'N', [], False, False),
    ('POSEE',            'VENDEDOR', '1', 'PERFIL_TIENDA', '1', [], False, False),
    ('PUBLICA',          'VENDEDOR', '1', 'PRODUCTO', 'N', [], False, False),
    ('RECIBE',           'VENDEDOR', '1', 'ALERTA_VENDEDOR', 'N', [], False, False),
    ('SOBRE',            'PRODUCTO', '1', 'ALERTA_VENDEDOR', 'N', [], False, False),
    ('CLASIFICA',        'CATEGORIA', '1', 'PRODUCTO', 'N', [], False, False),
    ('MUESTRA',          'PRODUCTO', '1', 'IMAGEN_PRODUCTO', 'N', [], True, False),
    ('RESEÑA',           'CLIENTE', 'N', 'PRODUCTO', 'M', ['calificacion', 'comentario'], False, False),
    ('CALIFICA',         'CLIENTE', 'N', 'VENDEDOR', 'M', ['calificacion', 'comentario'], False, False),
    ('AGREGA AL\nCARRITO', 'CLIENTE', 'N', 'PRODUCTO', 'M', ['cantidad', 'tipo_item'], False, False),
    ('REALIZA',          'CLIENTE', '1', 'PEDIDO', 'N', [], False, False),
    ('DESPACHA',         'VENDEDOR', '1', 'PEDIDO', 'N', [], False, False),
    ('CONTIENE',         'PEDIDO', '1', 'ITEM_PEDIDO', 'N', [], True, False),
    ('REFIERE',          'ITEM_PEDIDO', 'N', 'PRODUCTO', '1', [], False, False),
    ('SE CORTA DE',      'ITEM_PEDIDO', 'N', 'ROLLO_TEXTIL', '1', [], False, False),
    ('REGISTRA',         'PEDIDO', '1', 'EVENTO_SEGUIMIENTO', 'N', [], True, False),
    ('COMPRA',           'PEDIDO', '1', 'RETAZO', 'N', [], False, False),
    ('DESCUENTA',        'CUPON', '1', 'PEDIDO', 'N', [], False, True),
    ('APLICA A',         'CUPON', 'N', 'CATEGORIA', 'M', [], False, False),
    ('INGRESA EN',       'PRODUCTO', '1', 'LOTE_INVENTARIO', 'N', [], False, False),
    ('SE ALMACENA EN',   'PRODUCTO', '1', 'ROLLO_TEXTIL', 'N', [], False, False),
    ('ORIGINA',          'ROLLO_TEXTIL', '1', 'RETAZO', 'N', [], False, False),
    ('SE LIQUIDA EN',    'PRODUCTO', '1', 'RETAZO', 'N', [], False, False),
    ('PIERDE',           'PRODUCTO', '1', 'EVENTO_MERMA', 'N', [], False, False),
    ('REPORTA',          'USUARIO', '1', 'EVENTO_MERMA', 'N', [], False, False),
    ('ABRE',             'USUARIO', '1', 'TICKET_SOPORTE', 'N', [], False, False),
    ('ATIENDE',          'ADMINISTRADOR', '1', 'TICKET_SOPORTE', 'N', [], False, False),
    ('MOTIVA',           'PEDIDO', '1', 'TICKET_SOPORTE', 'N', [], False, False),
    ('AFECTA',           'PRODUCTO', '1', 'REPORTE_ERROR', 'N', [], False, False),
    ('ASUME',            'ADMINISTRADOR', '1', 'REPORTE_ERROR', 'N', [], False, False),
    ('NOTIFICA A',       'VENDEDOR', '1', 'REPORTE_ERROR', 'N', [], False, False),
]

FONT = 'Helvetica'


def esc(s):
    return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')


def main(out):
    L = []
    w = L.append
    w('graph MER {')
    w('  graph [layout=neato, overlap=prism, overlap_scaling=-6, sep="+14", splines=true, '
      'outputorder=edgesfirst, pad=0.4, bgcolor="white", fontname="%s", '
      'label=<<B>D&amp;D Textil — Modelo Entidad-Relación conceptual (notación de Chen)</B><BR/>'
      '<FONT POINT-SIZE="11">Fuente: esquema PostgreSQL en ejecución, 34 tablas / 38 FK, commit d5175f2 (01/12/2026). '
      'Doble borde = entidad débil o relación identificadora · línea punteada = relación lógica sin FK · '
      'atributo subrayado = clave</FONT>>, labelloc=t, fontsize=20];' % FONT)
    w('  node [fontname="%s", fontsize=11];' % FONT)
    w('  edge [fontname="%s", fontsize=11, color="#555555", len=1.25];' % FONT)

    for ent, (mod, debil, attrs) in ENTIDADES.items():
        color = MODULOS[mod][0]
        per = 2 if debil else 1
        w('  "%s" [shape=box, style="filled,bold", fillcolor="%s", peripheries=%d, fontsize=13, '
          'label=<<B>%s</B>>, margin="0.18,0.10"];' % (ent, color, per, esc(ent)))
        for i, a in enumerate(attrs):
            nid = '%s.%s' % (ent, a)
            es_clave = i == 0 and ent not in ('CLIENTE', 'VENDEDOR', 'ADMINISTRADOR')
            lab = '<U>%s</U>' % esc(a) if es_clave else esc(a)
            w('  "%s" [shape=ellipse, label=<%s>, fontsize=10, style=filled, fillcolor="white", '
              'color="#888888", height=0.3, margin="0.04,0.02"];' % (nid, lab))
            w('  "%s" -- "%s" [len=0.75, color="#999999"];' % (ent, nid))

    # especialización de USUARIO por rol (disjunta y total)
    w('  "ISA" [shape=triangle, label="ES UN\\n(rol)", fontsize=9, style=filled, fillcolor="#FFFFFF", '
      'width=0.9, height=0.8, fixedsize=true];')
    w('  "USUARIO" -- "ISA" [penwidth=2.2, len=0.9];')
    for sub in ('CLIENTE', 'VENDEDOR', 'ADMINISTRADOR'):
        w('  "ISA" -- "%s" [len=1.0];' % sub)

    for idx, (nom, a, ca, b, cb, attrs, ident, logica) in enumerate(RELACIONES):
        rid = 'R%02d' % idx
        per = 2 if ident else 1
        style = 'filled,dashed' if logica else 'filled'
        w('  "%s" [shape=diamond, style="%s", fillcolor="#FFFFFF", peripheries=%d, label="%s", '
          'fontsize=9, margin="0.02,0.02"];' % (rid, style, per, nom.replace('\n', '\\n')))
        estilo_e = ', style=dashed' if logica else ''
        w('  "%s" -- "%s" [headlabel="", label="%s", fontcolor="#B3261E"%s];' % (a, rid, ca, estilo_e))
        w('  "%s" -- "%s" [label="%s", fontcolor="#B3261E"%s];' % (rid, b, cb, estilo_e))
        for at in attrs:
            nid = '%s.%s' % (rid, at)
            w('  "%s" [shape=ellipse, label="%s", fontsize=10, style=filled, fillcolor="white", '
              'color="#888888", height=0.3, margin="0.04,0.02"];' % (nid, at))
            w('  "%s" -- "%s" [len=0.6, color="#999999"];' % (rid, nid))

    # leyenda de módulos
    filas = ''.join('<TR><TD BGCOLOR="%s" WIDTH="18"> </TD><TD ALIGN="LEFT">%s</TD></TR>' % (c, esc(n))
                    for c, n in MODULOS.values())
    w('  "leyenda" [shape=plaintext, label=<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="3" CELLPADDING="3">'
      '<TR><TD COLSPAN="2"><B>Módulos</B></TD></TR>%s'
      '<TR><TD COLSPAN="2" ALIGN="LEFT"><FONT COLOR="#B3261E">1, N, M</FONT> = cardinalidad</TD></TR>'
      '</TABLE>>];' % filas)
    w('}')
    open(out, 'w', encoding='utf-8').write('\n'.join(L) + '\n')


if __name__ == '__main__':
    main(sys.argv[1] if len(sys.argv) > 1 else 'mer_chen.dot')
