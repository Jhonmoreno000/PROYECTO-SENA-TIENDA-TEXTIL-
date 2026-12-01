# Manual de Identidad Visual — D&D Textil

> **Guía de Marca Oficial**  
> **Versión:** 1.0 (Noviembre 2026), con anexo del 17/11/2026 sobre el estado de la tienda  
> **Proyecto:** D&D Textil — Tienda digital de telas  
> **Programa de formación:** Tecnología en Análisis y Desarrollo de Software (ADSO) — SENA · Medellín, Colombia  
> **Archivo PDF Oficial:** [Manual_de_identidad_visual_DD_Textil.pdf](./Manual_de_identidad_visual_DD_Textil.pdf)

El logo, los colores y la tipografía de la tienda digital de telas, y la razón detrás de cada decisión.

---

## Tabla de Contenido

1. [La marca](#01--la-marca)
2. [El logo](#02--el-logo)
   - [El porqué del logo](#el-porqué-del-logo)
   - [Isotipo y versiones](#isotipo-y-versiones)
3. [Color](#03--color)
   - [Tres colores, un papel cada uno](#tres-colores-un-papel-cada-uno)
   - [Escalas completas](#escalas-completas)
4. [Tipografía](#04--tipografía)
5. [Aplicación en la tienda](#05--aplicación)
6. [Estado en la versión actual](#06--estado-en-la-versión-actual)

---

## 01 · La Marca

### Telas por metro, sin sorpresas

D&D Textil es una tienda digital de telas que vende por metraje continuo. Conecta la bodega y la mesa de corte con talleres de confección, diseñadores y compradores particulares, desde el distrito textil de Medellín.

| Pilar | Descripción |
| :--- | :--- |
| **01 · Calidez** | Las telas se tocan y se sienten. La marca usa un naranja cálido y un trato cercano para llevar esa sensación a la pantalla. |
| **02 · Precisión** | Cada metro, cada lote de tintorería y cada corte se controlan. El diseño es limpio y ordenado para transmitir exactitud. |
| **03 · Confianza** | Pagos seguros, facturas y seguimiento del pedido. El azul pizarra oscuro aporta seriedad a los momentos de compra. |

### Personalidad

Cercana, clara y experta. La marca habla como un vendedor de telas que conoce su oficio: explica sin tecnicismos innecesarios y no exagera.

### A quién le hablamos

* Talleres de confección y marcas de moda que compran por volumen.
* Diseñadores, sastres, tapiceros y estudiantes que compran desde un metro.
* Vendedores textiles que publican su inventario en la plataforma.

### Tono de voz

Se trata al cliente de «tú», con frases cortas y verbos de acción.

| Así sí | Así no |
| :--- | :--- |
| «Calcula cuánta tela necesitas para tu cortina.» | «Utilice el módulo de cómputo de metraje.» |
| «Quedan 12 m de este lote.» | «¡¡Últimas unidades, corre!!» |
| «Tu pedido ya está en corte.» | «Estado: PROCESANDO_ORDEN.» |

---

## 02 · El Logo

### El porqué del logo

El logo es tipográfico: el nombre escrito con carácter propio. Tiene dos partes que siempre van juntas, y un isotipo para los espacios pequeños.

1. **«D&D» en degradado (Símbolo de marca):** Letras gruesas y muy juntas (`Inter Black`, peso 900) que dan solidez y se leen bien incluso en un celular. El «&» une las dos D en un solo bloque: la marca se ve como una pieza continua, igual que la tela que se vende sin empates.
2. **«Textil» en gris (Descriptor):** Dice a qué se dedica la marca. Va pequeño y en gris para no competir con el símbolo: primero se reconoce «D&D» y después se entiende el oficio.

#### Por qué el degradado naranja

Pasa por tres tonos de la misma familia (`#F97316` → `#EA580C` → `#FB923C`) en diagonal de 135°. Ese cambio de tono recuerda el brillo de una tela al doblarse y los baños de tintorería. En la web el degradado se mueve despacio, como un tejido con luz.

#### Por qué es tipográfico

* Es texto, no imagen: carga al instante y nunca se pixela.
* Se adapta solo al modo claro y al modo oscuro.
* Si el administrador cambia los colores de la tienda, el logo cambia con ellos.

---

### Isotipo y versiones

#### El isotipo

Es el ícono propuesto para la pestaña del navegador y la app.

> **Estado actual:** esta «D» sobre pizarra todavía no está en el repositorio. La tienda usa `public/icono/dd-textil-icon.svg` («D&D» naranja sobre blanco con borde crema) en la pestaña y en `manifest.json`, y la app Android conserva el ícono por defecto de Capacitor. Ver la sección 06.

* **La «D» en línea naranja**, de trazo continuo y esquinas suaves, como un hilo o una costura.
* **El punto central** evoca el eje de un rollo de tela visto de frente.
* **El fondo pizarra (`#0F172A`)** da contraste y seriedad.

#### Versiones del logo

* **Principal, sobre fondo claro:** «D&D» en degradado naranja y «Textil» en gris oscuro sobre blanco (`#FFFFFF`).
* **Sobre fondo oscuro:** «D&D» en degradado naranja y «Textil» pasa a gris claro sobre pizarra (`#0F172A`).
* **Sobre crema (`naranja 50`):** «D&D» en degradado naranja y «Textil» en gris oscuro sobre `#FFF7ED`.
* **Una tinta:** Versión monocromática en `#0F172A` para impresión en blanco y negro.

#### Reglas de uso

| Regla | Especificación |
| :--- | :--- |
| **Área de respeto** | Dejar libre alrededor, como mínimo, la mitad de la altura de la «D». |
| **Tamaño mínimo** | Logo: 80 px de ancho en pantalla o 20 mm impreso. Isotipo: 24 px u 8 mm. |
| **Fondos** | Blanco, crema o pizarra oscuro. Sobre fotos, solo en zonas lisas. |

#### Usos incorrectos

* No deformarlo.
* No aplicar otros colores ajenos a la paleta.
* No colocarlo sobre fondos sin contraste (como naranja sólido).
* No girarlo ni inclinarlo.

---

## 03 · Color

### Tres colores, un papel cada uno

La paleta es corta a propósito: las telas ya traen el color. La interfaz se queda en blanco, pizarra y un solo acento naranja para que las fotos del producto sean las protagonistas.

| Color | Valores | Por qué se eligió | Dónde se usa |
| :--- | :--- | :--- | :--- |
| **Naranja D&D** | `#F97316` · `RGB 249, 115, 22` · `primary-500` | Es cálido y creativo, como el oficio textil, y recuerda los tonos terracota de los tintes y las telas de la portada. Además diferencia a la marca del azul que usa la mayoría de las tiendas en línea. | El logo, la palabra destacada de los títulos, enlaces activos, etiquetas de oferta y gráficas. |
| **Pizarra profundo** | `#0F172A` · `RGB 15, 23, 42` · `secondary-900` | Es un azul casi negro: serio como el negro, pero menos duro. Transmite la confianza que necesita una compra con pago en línea y equilibra la energía del naranja. | El botón principal, los títulos, el fondo del modo oscuro, el isotipo y la barra de la app. |
| **Blanco** | `#FFFFFF` · fondo base | Funciona como la mesa de corte: una superficie limpia donde el color real de cada tela se aprecia sin distorsión. | Fondos, tarjetas de producto y formularios. |

#### Proporción recomendada

* **60 %** blanco y neutros
* **30 %** pizarra
* **10 %** naranja *(el naranja es un acento; si se usa en todo, deja de llamar la atención)*.

---

### Escalas completas

Cada color tiene diez tonos, del `50` (más claro) al `900` (más oscuro). Son los valores definidos en `tailwind.config.js`.

#### Naranja · `primary` y `accent`

| 50 | 100 | 200 | 300 | 400 | 500 ★ | 600 | 700 | 800 | 900 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `#FFF7ED` | `#FFEDD5` | `#FED7AA` | `#FDBA74` | `#FB923C` | `#F97316` | `#EA580C` | `#C2410C` | `#9A3412` | `#7C2D12` |

* **50–100:** fondos suaves y avisos.
* **400–600:** logo, acentos y degradados.
* **700:** texto naranja sobre blanco.
* **800–900:** texto sobre fondos naranja claros.

#### Pizarra · `secondary`

| 50 | 100 | 200 | 300 | 400 | 500 | 600 | 700 | 800 | 900 ★ |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| `#F8FAFC` | `#F1F5F9` | `#E2E8F0` | `#CBD5E1` | `#94A3B8` | `#64748B` | `#475569` | `#334155` | `#1E293B` | `#0F172A` |

* **50–200:** fondos y bordes.
* **400–600:** texto secundario e íconos.
* **700–800:** tarjetas y bordes del modo oscuro.
* **900:** botón principal y fondo oscuro.

#### Modo claro y modo oscuro

| Elemento | Claro | Oscuro |
| :--- | :--- | :--- |
| **Fondo principal** | `#FFFFFF` | `#0F172A` |
| **Fondo secundario** | `#F9FAFB` | `#1E293B` |
| **Texto principal** | `#111827` | `#F1F5F9` |
| **Texto secundario** | `#6B7280` | `#CBD5E1` |
| **Bordes** | `#E5E7EB` | `#334155` |

#### Legibilidad (contraste WCAG)

El mínimo recomendado para texto normal es **4,5 : 1**.

| Combinación | Contraste | Uso |
| :--- | :--- | :--- |
| Texto `#111827` sobre blanco | `17,7 : 1` | Todo texto |
| Naranja 700 (`#C2410C`) sobre blanco | `5,2 : 1` | Texto normal |
| Naranja 500 (`#F97316`) sobre pizarra 900 (`#0F172A`) | `6,4 : 1` | Texto normal |
| Naranja 500 (`#F97316`) sobre blanco | `2,8 : 1` | Solo títulos grandes e íconos |
| Blanco sobre naranja 500 (`#F97316`) | `2,8 : 1` | Evitar en texto pequeño |

---

## 04 · Tipografía

### Dos fuentes, dos trabajos

#### 1. Outfit (`font-display` · pesos 600 a 800)

* **Uso:** Títulos.
* **Por qué Outfit:** Es geométrica y de formas redondas, amable sin ser infantil. Da a los títulos un aire de marca de moda actual y combina con las curvas de la «D» del isotipo.

#### 2. Inter (`font-sans` · pesos 400 a 700; 900 solo en el logo)

* **Uso:** Texto e interfaz.
* **Por qué Inter:** Está diseñada para pantallas. Sus números son muy claros, y eso importa en una tienda donde se leen precios, metros y cantidades todo el tiempo.

### Jerarquía

| Nivel | Fuente | Tamaño | Peso | Ejemplo |
| :--- | :--- | :--- | :--- | :--- |
| **Título principal** | Outfit | 48–60 px | 700 | Telas de calidad |
| **Título de sección** | Outfit | 30–36 px | 700 | Productos destacados |
| **Texto** | Inter | 16 px | 400 | Descubre nuestra colección de telas importadas y nacionales. |
| **Botones y etiquetas** | Inter | 12–14 px | 700, mayúsculas espaciadas | EXPLORAR COLECCIÓN |

---

## 05 · Aplicación

### La marca en la tienda

* **Página de inicio:** Fondo claro, título en `Outfit` con la frase clave en naranja, botón principal en pizarra y fotos de telas en tonos cálidos.
* **Botones:** La acción principal va en pizarra (`EXPLORAR COLECCIÓN →`) y la secundaria en contorno (`CONOCER MÁS`). Una sola acción principal por pantalla.
* **Etiquetas:** Pastillas redondeadas para estados comerciales (`Envío gratis +200.000` en crema naranja, `Nuevo` en pizarra y ofertas en naranja). La página 8 del PDF muestra «+100K» y «−40 % retazo»: son ejemplos anteriores; ver la sección 06.

### Formas y movimiento

* **Esquinas redondeadas:** 16 px en tarjetas y 14 de 64 en el isotipo; suaves como la tela.
* **Sombras ligeras:** Nunca duras.
* **Animaciones cortas (0,3 a 0,5 s):** Los elementos aparecen y suben con suavidad, sin rebotes bruscos.
* **Fotografía:** Telas reales con luz natural y tonos tierra que combinan con el naranja.

### Resumen de identidad

| Elemento | Síntesis |
| :--- | :--- |
| **Logo** | «D&D» en Inter Black con degradado naranja y «Textil» en gris. |
| **Color** | Naranja `#F97316`, pizarra `#0F172A` y blanco, en proporción 10 / 30 / 60. |
| **Tipografía** | Outfit para los títulos e Inter para el texto y los números. |

---

## 06 · Estado en la Versión Actual

Revisión del 17/11/2026 con la aplicación en ejecución, actualizada el 30/11/2026 (colores y retazos). Esta sección es también la página 9 del PDF; el PDF conserva el texto del 17/11/2026.

| Tema | Qué pasa hoy | Cómo ajustarlo |
| :--- | :--- | :--- |
| **Colores** | Desde el 30/11/2026 la configuración inicial (`system_config`) guarda primario `#D97706` (ámbar), secundario `#1E3A8A` (azul) y acento `#0F172A` (pizarra). La tienda ya no se ve violeta, pero el ámbar y el azul no son los de esta guía. Las capturas del manual de usuario se tomaron antes, con los colores violeta anteriores. | Cambiar los tres valores a `#F97316`, `#0F172A` y `#EA580C` en `BASE DE DATOS/01_esquema_espanol.sql` (inserción de `system_config`) y en `SembradorDatosPrueba.java`, o entrar como administrador a **Configuración**, pulsar **Restaurar Valores de Fábrica** y **Guardar Configuración**. |
| **Isotipo** | La «D» sobre pizarra de las páginas 4 y 8 es la propuesta de esta guía. El repositorio usa `dd-textil-icon.svg` («D&D» naranja sobre blanco) y la app Android tiene el ícono por defecto de Capacitor. | Exportar el isotipo a `public/icono` y a `android/app/src/main/res/mipmap-*`, y actualizar `manifest.json`. |
| **Inter Black** | El logo usa `font-black` (900), pero `index.html` pide Inter de 300 a 800 a Google Fonts, así que se ve en 800. | Agregar `900` a la URL de la fuente. |
| **Etiquetas** | La franja y la portada dicen envío gratis desde $200.000. La etiqueta «RETAZO −40 %» ya aparece en las tarjetas de `/retazos` y en la sección de retazos del inicio. | Usar «Envío gratis +200.000» en los ejemplos. |
| **Ya se cumple** | Outfit en títulos, Inter en texto, escalas de `tailwind.config.js` (las de las tablas de la sección 03 coinciden), modo oscuro sobre pizarra `#0F172A` y `theme-color` `#0F172A` en `index.html` y `manifest.json`. | — |

