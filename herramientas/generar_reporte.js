const fs = require("fs");
const path = require("path");
const {
  Document, Packer, Paragraph, TextRun, HeadingLevel, ImageRun, Table, TableRow, TableCell,
  WidthType, ShadingType, AlignmentType, TableOfContents, PageBreak, Footer, PageNumber,
  LevelFormat, BorderStyle,
} = require("docx");

const PROY = path.resolve(__dirname, "..");  // raiz del proyecto (requiere: npm install docx)
const CAPT = path.join(PROY, "docs", "capturas");
const SALIDA = path.join(PROY, "docs", "Reporte_Proyecto_Final_CalorCampo.docx");
const ANCHO = 9360; // ancho util en DXA (carta, margenes de 1")
const AZUL = "1F4E79";

// ------------------------------------------------------------------ helpers
function runs(texto, base = {}) {
  // **negrita** y `codigo`
  const partes = texto.split(/(\*\*[^*]+\*\*|`[^`]+`)/);
  return partes.filter(Boolean).map((t) => {
    if (t.startsWith("**")) return new TextRun({ ...base, text: t.slice(2, -2), bold: true });
    if (t.startsWith("`")) return new TextRun({ ...base, text: t.slice(1, -1), font: "Consolas", size: 20 });
    return new TextRun({ ...base, text: t });
  });
}
const P = (t, o = {}) => new Paragraph({ children: runs(t, o.run || {}), alignment: o.align || AlignmentType.JUSTIFIED, spacing: { after: 120, line: 288 }, ...(o.p || {}) });
const H1 = (t) => new Paragraph({ heading: HeadingLevel.HEADING_1, children: [new TextRun(t)], pageBreakBefore: true });
const H2 = (t) => new Paragraph({ heading: HeadingLevel.HEADING_2, children: [new TextRun(t)] });
const H3 = (t) => new Paragraph({ heading: HeadingLevel.HEADING_3, children: [new TextRun(t)] });
const B = (t, nivel = 0) => new Paragraph({ numbering: { reference: "vinetas", level: nivel }, children: runs(t), spacing: { after: 60, line: 276 } });
const N = (t, ref = "numeros") => new Paragraph({ numbering: { reference: ref, level: 0 }, children: runs(t), spacing: { after: 60, line: 276 } });
const PH = (t) => new TextRun({ text: t, highlight: "yellow" });

function codigo(lineas) {
  return lineas.map((l, i) => new Paragraph({
    children: [new TextRun({ text: l || " ", font: "Consolas", size: 18 })],
    shading: { type: ShadingType.CLEAR, fill: "F2F2F2", color: "auto" },
    spacing: { after: 0, line: 240 },
    indent: { left: 200, right: 200 },
    border: i === 0 ? { top: { style: BorderStyle.SINGLE, size: 4, color: "BFBFBF", space: 4 } }
      : i === lineas.length - 1 ? { bottom: { style: BorderStyle.SINGLE, size: 4, color: "BFBFBF", space: 4 } } : undefined,
  })).concat([new Paragraph({ children: [], spacing: { after: 80 } })]);
}

function celda(texto, ancho, cabecera = false, fill) {
  return new TableCell({
    width: { size: ancho, type: WidthType.DXA },
    shading: cabecera ? { type: ShadingType.CLEAR, fill: AZUL, color: "auto" } : fill ? { type: ShadingType.CLEAR, fill, color: "auto" } : undefined,
    margins: { top: 60, bottom: 60, left: 100, right: 100 },
    children: [new Paragraph({ children: runs(texto, cabecera ? { bold: true, color: "FFFFFF", size: 19 } : { size: 19 }), spacing: { after: 0, line: 252 } })],
  });
}

function tabla(cabeceras, filas, proporciones) {
  const total = proporciones.reduce((a, b) => a + b, 0);
  const anchos = proporciones.map((p) => Math.floor((p / total) * ANCHO));
  anchos[anchos.length - 1] += ANCHO - anchos.reduce((a, b) => a + b, 0);
  return [new Table({
    width: { size: ANCHO, type: WidthType.DXA },
    columnWidths: anchos,
    rows: [new TableRow({ tableHeader: true, children: cabeceras.map((c, i) => celda(c, anchos[i], true)) })]
      .concat(filas.map((f, r) => new TableRow({ cantSplit: true, children: f.map((c, i) => celda(String(c), anchos[i], false, r % 2 ? "EEF3F8" : undefined)) }))),
  }), new Paragraph({ children: [], spacing: { after: 120 } })];
}

let numFigura = 0;
let numTabla = 0;
function tituloTabla(t) {
  numTabla++;
  return new Paragraph({ children: [new TextRun({ text: `Tabla ${numTabla}. `, bold: true, size: 19, color: AZUL }), new TextRun({ text: t, size: 19, italics: true })], spacing: { before: 120, after: 60 }, keepNext: true });
}

function tamPng(ruta) {
  const b = fs.readFileSync(ruta);
  return { w: b.readUInt32BE(16), h: b.readUInt32BE(20), data: b };
}

function figura(archivo, pie) {
  numFigura++;
  const img = tamPng(path.join(CAPT, archivo));
  const maxW = 600, maxH = 760;
  let w = Math.min(maxW, img.w);
  let h = Math.round((img.h * w) / img.w);
  if (h > maxH) { w = Math.round((w * maxH) / h); h = maxH; }
  return [
    new Paragraph({ alignment: AlignmentType.CENTER, keepNext: true, spacing: { before: 120, after: 60 },
      children: [new ImageRun({ type: "png", data: img.data, transformation: { width: w, height: h },
        altText: { title: pie, description: pie, name: archivo } })] }),
    new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 200 },
      children: [new TextRun({ text: `Figura ${numFigura}. `, bold: true, size: 19, color: AZUL }), new TextRun({ text: pie, size: 19, italics: true })] }),
  ];
}

// ------------------------------------------------------------------ portada
const portada = [
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 600, after: 80 }, children: [new TextRun({ text: "UNIVERSIDAD POLITÉCNICA DE CHIAPAS", bold: true, size: 32, color: AZUL })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 600 }, children: [new TextRun({ text: "IT2iD", size: 24 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Asignatura: Estructura de Datos", size: 24 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 800 }, children: [new TextRun({ text: "Proyecto Final", size: 24 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 120 }, children: [new TextRun({ text: "Calor Extremo y Agua para el Campo", bold: true, size: 48, color: AZUL })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 120 }, children: [new TextRun({ text: "Sistema de análisis agroclimático de Chiapas con datos de NASA POWER", size: 26 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 900 }, children: [new TextRun({ text: "NASA Space Apps Challenge 2026 · Reto “Field Shift: Adapting Farms with NASA Data”", size: 22, italics: true })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 80 }, children: [new TextRun({ text: "Integrantes del equipo:", bold: true, size: 24 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 300 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [new TextRun({ text: "Docente: ", bold: true }), PH("[Nombre del docente]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 600 }, children: [new TextRun({ text: "Grupo: ", bold: true }), PH("[Grupo]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Tuxtla Gutiérrez, Chiapas · Diciembre de 2026", size: 22 })] }),
  new Paragraph({ children: [new PageBreak()] }),
  new Paragraph({ children: [new TextRun({ text: "Índice", bold: true, size: 32, color: AZUL })], spacing: { after: 200 } }),
  new TableOfContents("Índice", { hyperlink: true, headingStyleRange: "1-2" }),
];

// ------------------------------------------------------------------ 1. introduccion
const intro = [
  H1("1. Introducción"),
  H2("1.1 Contexto de la aplicación"),
  P("El NASA Space Apps Challenge es un hackatón internacional en el que equipos de todo el mundo resuelven retos propuestos por la NASA usando sus datos abiertos. En la edición 2026, con sede también en Tuxtla Gutiérrez, uno de los retos fue **“Field Shift: Adapting Farms with NASA Data”**, que pide crear una herramienta de apoyo a la toma de decisiones para agricultores que enfrentan temperaturas cambiantes, lluvias poco predecibles, escasez de agua y clima extremo. Entre los datos que el reto sugiere está **NASA POWER**, el conjunto que usa este proyecto."),
  P("Chiapas es uno de los principales productores de **café** (Soconusco, Sierra Mariscal, Frailesca) y de **maíz** (la Frailesca es conocida como el granero del estado). Ambos cultivos dependen de la lluvia de temporal y son sensibles al calor: el café pierde floración con temperaturas altas y la milpa se estresa cuando falta agua en etapas críticas. El año agrícola tiene momentos de riesgo bien conocidos: la **temporada seca** de enero a abril, las **olas de calor** de abril y mayo y la **canícula**, una pausa de lluvias a mitad de la temporada húmeda (julio–agosto)."),
  P("**Calor Extremo y Agua para el Campo** es una aplicación de consola en Java que carga datos climáticos diarios reales de la NASA para 17 municipios agrícolas de Chiapas y, a partir de ellos, detecta olas de calor y rachas de días secos, prioriza a los municipios en mayor riesgo y sugiere cuándo conviene regar o sembrar. Cada módulo de la aplicación está construido sobre una estructura de datos distinta, elegida por la naturaleza del dato y por la pregunta que responde."),
  H2("1.2 Naturaleza de los datos del dataset"),
  P("NASA POWER (Prediction Of Worldwide Energy Resources) publica series de tiempo diarias para cualquier coordenada del planeta. Sus valores provienen del reanálisis meteorológico **MERRA-2** y del sistema satelital **CERES**, y se entregan como promedio de una celda de malla de 0.5° × 0.625° (aproximadamente 55 × 65 km). Se descargaron cinco variables de la comunidad agrícola (AG):"),
  tituloTabla("Variables descargadas de NASA POWER."),
  ...tabla(["Parámetro NASA", "Significado", "Unidad", "Uso en la app"], [
    ["T2M_MAX", "Temperatura máxima a 2 m", "°C", "Días calurosos, olas de calor, ordenamiento"],
    ["T2M_MIN", "Temperatura mínima a 2 m", "°C", "Consulta y contexto del día"],
    ["PRECTOTCORR", "Precipitación corregida", "mm/día", "Días secos, rachas, ventana de 7 días"],
    ["ALLSKY_SFC_SW_DWN", "Radiación solar en superficie", "MJ/m²/día", "Contexto de evaporación"],
    ["RH2M", "Humedad relativa a 2 m", "%", "Contexto del día"],
  ], [2.2, 3, 1.3, 3.5]),
  P("Cada registro corresponde a **un municipio en un día** e incluye además el nombre del municipio, su región socioeconómica, el cultivo principal y sus coordenadas. El periodo cubre del **1 de enero al 31 de octubre de 2026** (temporada seca, olas de calor y canícula) y suma **5,151 registros** (17 municipios × 303 días)."),
  H2("1.3 Del dato a los módulos de la aplicación"),
  P("Cada registro del dataset tiene tres características: una **fecha** (los datos forman series de tiempo diarias), **valores numéricos** que indican qué tan grave es el día (temperatura y lluvia) y una **localización** con jerarquía (región → municipio). A partir de ellas se definieron las siete opciones del menú de la aplicación; cada opción responde una pregunta concreta y usa la estructura de datos que mejor se ajusta a esa forma del dato:"),
  tituloTabla("Opciones del menú: del dato a la estructura de datos."),
  ...tabla(["Opción del menú", "Característica del dato", "Pregunta que responde", "Estructura y justificación"], [
    ["1. Registro histórico", "5,151 registros con fecha y valores numéricos", "¿Cuáles fueron los días más calurosos? ¿Qué pasó el 15 de abril?", "**Arreglo**: acceso por índice para ordenar (QuickSort, MergeSort) y buscar en O(log n)"],
    ["2. Alertas recientes", "Eventos (calor, sequía, lluvia) que ocurren en el tiempo", "¿Cuál es la alerta más reciente?", "**Pila**: lo último que pasó queda en la cima (LIFO)"],
    ["3. Rachas", "Días consecutivos secos o calurosos, de largo desconocido", "¿Cuánto duró la sequía?", "**Lista enlazada**: crece un día a la vez sin tamaño fijo"],
    ["4. Ventana de 7 días y reportes", "Datos que llegan día tras día; reportes que llegan en orden", "¿Llovió lo suficiente esta semana? ¿A quién atiendo primero?", "**Cola**: el primero en entrar es el primero en salir (FIFO)"],
    ["5. Municipios en riesgo", "Severidad comparable entre municipios", "¿Qué municipio está en mayor riesgo?", "**Cola con prioridad**: sale primero el más crítico"],
    ["6. Jerarquía geográfica", "Localización con jerarquía región → municipio", "Promedios por región; listado alfabético de zonas", "**Árbol BST**: orden alfabético (In-Order) y totales de abajo hacia arriba (Post-Order)"],
    ["7. Diccionario de localización", "Cada registro pertenece a un municipio", "Dame todos los datos de Tonalá", "**HashMap**: consulta por municipio en O(1)"],
  ], [2.2, 2.6, 2.6, 3.2]),
  P("La sección 3 desarrolla cada módulo, la sección 4 compara su eficiencia y la sección 7 muestra la ejecución de cada opción con los datos reales."),
];

// ------------------------------------------------------------------ 2. diseno
const diseno = [
  H1("2. Diseño de la aplicación"),
  H2("2.1 Organización del código"),
  tituloTabla("Paquetes del proyecto (carpeta src/calorcampo)."),
  ...tabla(["Paquete", "Clases", "Responsabilidad"], [
    ["calorcampo", "Main", "Carga el CSV y muestra el menú principal"],
    ["modelo", "RegistroClima, Alerta, ReporteAgricultor, RiesgoMunicipio", "Objetos de datos (equivalente a la clase Sismo del ejemplo)"],
    ["datos", "CargadorCSV, BaseDatos", "Lectura del CSV al arreglo y construcción del HashMap"],
    ["algoritmos", "Ordenamiento, Busqueda", "QuickSort, MergeSort, búsqueda binaria y lineal, implementados a mano"],
    ["estructuras", "Pila, ListaEnlazada, ArbolBST", "Estructuras implementadas a mano con nodos"],
    ["modulos", "ModuloArreglo … ModuloHash", "Un módulo del menú por cada estructura"],
    ["util", "Consola", "Lectura validada del teclado y títulos"],
  ], [1.6, 4.2, 4.2]),
  H2("2.2 Clase principal de datos"),
  P("Cada línea del CSV se convierte en un objeto `RegistroClima`, análogo a la clase `Sismo` sugerida en el documento del proyecto:"),
  ...codigo([
    "public class RegistroClima {",
    "    String municipio, region, cultivo;",
    "    double latitud, longitud;",
    "    LocalDate fecha;",
    "    double tempMax, tempMin;      // °C",
    "    double precipitacion;         // mm/día",
    "    double radiacion;             // MJ/m²/día",
    "    double humedad;               // %",
    "    boolean esDiaSeco() { return precipitacion < 1.0; }",
    "}",
  ]),
  H2("2.3 Definiciones agroclimáticas"),
  P("Las alertas y recomendaciones de la aplicación se basan en las siguientes reglas. Son una herramienta de apoyo: no sustituyen el criterio del productor ni de técnicos agrícolas."),
  B("**Día seco:** precipitación menor a 1 mm."),
  B("**Día caluroso:** temperatura máxima mayor o igual al **percentil 90** del propio municipio. Se usa un umbral relativo porque 33 °C es normal en Palenque pero extremo en Comitán."),
  B("**Ola de calor:** 3 o más días calurosos consecutivos."),
  B("**Racha seca:** días secos consecutivos; se genera una alerta cada 10 días de racha."),
  B("**Lluvia intensa:** 50 mm o más en un día."),
  B("**Índice de riesgo (0–100, últimos 14 días):** 40·(días secos/14) + 35·(días calurosos/14) + 25·déficit de lluvia, donde el déficit es 1 − lluvia de 14 días / lluvia normal de 14 días (mínimo 0). Nivel ALTO ≥ 60, MEDIO ≥ 35, BAJO < 35."),
];

// ------------------------------------------------------------------ 3. estructuras
function estructura(titulo, que, como, porque, complejidad) {
  return [
    H2(titulo),
    P(`**Qué hace:** ${que}`),
    P(`**Implementación:** ${como}`),
    P(`**Justificación:** ${porque}`),
    P(`**Complejidad:** ${complejidad}`),
  ];
}
const estructuras = [
  H1("3. Aplicación de las estructuras de datos"),
  P("Las estructuras Pila, Lista enlazada y Árbol BST se programaron a mano con nodos, y los algoritmos de ordenamiento y búsqueda también. Para la Cola se usó `ArrayDeque`, como indica el documento del proyecto, y para la Cola con prioridad y el Diccionario se usaron `PriorityQueue` y `HashMap` de Java."),
  ...estructura("A. Registro histórico – Arreglo con ordenamiento y búsqueda",
    "almacena los 5,151 registros en un arreglo `RegistroClima[]`. Permite ver los días más calurosos o más lluviosos, buscar todos los registros de una fecha y filtrar días con temperatura mayor a X °C o días secos de un mes.",
    "el CSV se lee a un arreglo de tamaño exacto. **QuickSort** (pivote mediana de tres y partición en tres partes) ordena por temperatura máxima o por precipitación de mayor a menor. **MergeSort** ordena por fecha; como es estable, primero se ordena por municipio y luego por fecha, y cada día queda en orden alfabético. Sobre el arreglo ordenado, la **búsqueda binaria** encuentra el primer registro de la fecha pedida. La **búsqueda lineal** recorre todo el arreglo para los filtros.",
    "el arreglo da acceso por índice en O(1), que es lo que necesitan los algoritmos de ordenamiento y la búsqueda binaria. Se ordena una copia para conservar el orden original del CSV.",
    "QuickSort O(n log n) en promedio; MergeSort O(n log n) siempre, con O(n) de memoria extra; búsqueda binaria O(log n); búsqueda lineal O(n)."),
  ...estructura("B. Alertas recientes – Pila (Stack)",
    "recorre los datos de cada municipio día por día y genera alertas de ola de calor, racha seca y lluvia intensa (159 en total). Las muestra de la más reciente a la más antigua, permite atender (pop) la de la cima y registrar alertas manuales (push).",
    "`Pila<T>` genérica con nodos enlazados: `push`, `pop`, `peek` y un iterador que recorre de la cima al fondo. Las alertas se ordenan por fecha con MergeSort y se apilan en ese orden, de modo que la última en entrar es la más reciente.",
    "en un panel de alertas lo que más importa es lo último que pasó. La política LIFO hace que la alerta más reciente siempre esté en la cima sin tener que buscarla.",
    "push, pop y peek O(1); mostrar las N más recientes O(N)."),
  ...estructura("C. Rachas de días secos y de calor – Lista enlazada",
    "detecta las rachas de días secos o calurosos de un municipio, muestra su inicio, fin y duración, recorre día por día la racha más larga y arma un ranking de la racha seca más larga de cada municipio (Tonalá: 63 días).",
    "`ListaEnlazada<T>` con referencias a cabeza y cola. Cada racha es una `ListaEnlazada<RegistroClima>` que crece con `agregarAlFinal` mientras los días cumplen la condición; todas las rachas de un municipio forman a su vez una lista enlazada de rachas.",
    "una racha es una secuencia de largo desconocido que crece un día a la vez y se recorre de principio a fin. La lista enlazada agrega al final en O(1) sin redimensionar ni copiar, a diferencia de un arreglo de tamaño fijo.",
    "agregar al final O(1); recorrer una racha O(k); detectar todas las rachas de un municipio O(n)."),
  ...estructura("D. Ventana de 7 días y reportes de agricultores – Cola (Queue)",
    "(1) recorre la serie de un municipio con una **ventana deslizante de 7 días** y recomienda REGAR, SEMBRAR, EXCESO DE LLUVIA o NORMAL según la lluvia acumulada y la temperatura promedio; (2) simula la recepción de **reportes de daño** de agricultores, cada uno con número de reporte, que se atienden en orden de llegada.",
    "`ArrayDeque` de Java. En la ventana, cada día nuevo entra con `offer` y, cuando hay más de 7, el más viejo sale con `poll`; la lluvia acumulada se actualiza sumando el que entra y restando el que sale. Los reportes se encolan con `offer` y se atienden con `poll`; al atender uno se muestran los datos de la NASA de su municipio.",
    "la ventana deslizante es FIFO por naturaleza: el dato más antiguo es siempre el primero en salir. En los reportes, FIFO garantiza una atención justa y secuencial.",
    "offer y poll O(1); cada paso de la ventana O(1), en lugar de volver a sumar 7 días."),
  ...estructura("E. Municipios en riesgo – Cola con prioridad (Priority Queue)",
    "para una fecha calcula el índice de riesgo de los 17 municipios con los 14 días previos y los atiende del más crítico al menos crítico (al 30 de abril de 2026: Comitán y Palenque en nivel ALTO).",
    "`PriorityQueue<RiesgoMunicipio>` con un comparador de mayor a menor índice. La búsqueda binaria localiza el último día de la ventana en la lista de cada municipio. El ranking se obtiene vaciando una copia de la cola, para no perder los datos.",
    "lo importante no es el orden de llegada sino la urgencia. El montículo binario siempre entrega el elemento de mayor prioridad sin ordenar toda la colección cada vez que se atiende a alguien.",
    "offer y poll O(log n); peek O(1)."),
  ...estructura("F. Jerarquía geográfica – Árbol binario de búsqueda (BST)",
    "organiza los datos en la jerarquía **región → municipio** (11 regiones, 17 municipios). El recorrido **In-Order** da el listado alfabético de zonas; el **Post-Order** calcula los promedios desde el municipio hacia la región; también muestra la **rama** de una región y el dibujo del árbol con el recorrido Pre-Order.",
    "`ArbolBST<V>` con clave texto (orden alfabético sin distinguir mayúsculas). El árbol de regiones guarda en cada nodo un objeto con su propio BST de municipios. Los recorridos reciben un visitante que se ejecuta en cada nodo.",
    "el BST mantiene las zonas ordenadas sin ordenar en cada consulta, y el Post-Order visita a los hijos antes que al padre, que es exactamente lo que se necesita para agregar estadísticas de municipio a región.",
    "búsqueda e inserción O(h), donde h es la altura del árbol; recorridos O(n)."),
  ...estructura("G. Diccionario de localización – HashMap",
    "consulta al instante todos los registros de un municipio, el registro de un municipio en una fecha exacta y una recomendación para el agricultor con el último dato disponible. También compara el tiempo contra una búsqueda lineal.",
    "`HashMap<String, ArrayList<RegistroClima>>` con clave = nombre del municipio normalizado (minúsculas y sin acentos, así “Tonalá”, “tonala” y “TONALA” dan lo mismo) y valor = lista cronológica de sus registros. Un segundo `HashMap<String, RegistroClima>` usa la clave “municipio|fecha”. Otro HashMap guarda el umbral de calor (percentil 90) de cada municipio.",
    "la consulta más frecuente del sistema es por localización. Con el HashMap basta calcular el hash de la clave para llegar a la lista, sin recorrer los 5,151 registros.",
    "get y put O(1) en promedio."),
];

// ------------------------------------------------------------------ 4. eficiencia
const eficiencia = [
  H1("4. Reporte de eficiencia (Big O)"),
  tituloTabla("Complejidad de las operaciones principales (n = 5,151 registros)."),
  ...tabla(["Módulo", "Operación", "Complejidad", "Medición real"], [
    ["Arreglo", "QuickSort por temperatura máxima", "O(n log n)", "56,923 comparaciones"],
    ["Arreglo", "QuickSort por precipitación", "O(n log n)", "49,249 comparaciones"],
    ["Arreglo", "MergeSort por fecha", "O(n log n)", "46,048 comparaciones"],
    ["Arreglo", "Búsqueda binaria de una fecha", "O(log n)", "12 elementos revisados"],
    ["Arreglo", "Búsqueda lineal (TMax > X)", "O(n)", "5,151 elementos revisados"],
    ["Pila", "push / pop / peek", "O(1)", "—"],
    ["Lista enlazada", "Agregar día a una racha", "O(1)", "—"],
    ["Cola", "Avanzar la ventana de 7 días", "O(1)", "—"],
    ["Cola con prioridad", "Insertar / atender municipio", "O(log n)", "—"],
    ["Árbol BST", "Buscar una región", "O(h)", "3 comparaciones (Frailesca)"],
    ["HashMap", "Registros de un municipio", "O(1)", "≈0.05–0.1 ms vs ≈0.2–0.5 ms lineal"],
  ], [2, 3.6, 1.6, 2.8]),
  P("Como referencia, n·log₂n ≈ 63,515 para n = 5,151. Los tiempos en milisegundos cambian en cada ejecución; las comparaciones y los elementos revisados no."),
  H2("4.1 ¿Por qué un Diccionario (HashMap) para las búsquedas?"),
  P("La consulta “dame todos los datos de este municipio” es la más usada del sistema: la usan la ventana de 7 días, las rachas, la cola con prioridad, los reportes y el árbol. Sin un diccionario, cada consulta obliga a recorrer los 5,151 registros del arreglo (O(n)). Con el HashMap, la clave se convierte en un índice mediante su función hash y se llega directo a la lista del municipio en O(1) promedio. En la medición de la sección 7.8 (última figura), la búsqueda lineal revisó los 5,151 registros, mientras que el HashMap hizo un solo cálculo de hash y fue varias veces más rápido. La diferencia crece con el tamaño del dataset: si se agregaran todos los municipios de Chiapas o varios años de datos, la búsqueda lineal crecería en proporción y el HashMap seguiría prácticamente igual."),
  H2("4.2 ¿Por qué un Arreglo ordenado para fechas y temperaturas?"),
  P("Un arreglo ordenado permite la **búsqueda binaria**: en cada paso descarta la mitad de los elementos. Para encontrar los registros del 15 de abril se revisaron **12 elementos en lugar de 5,151** (log₂ 5,151 ≈ 12.3). Además, con el arreglo ordenado por temperatura o lluvia, los N días más extremos son simplemente los primeros N elementos, sin volver a recorrer todo."),
  P("Durante las pruebas se observó un caso interesante: la primera versión de QuickSort usaba una partición de dos partes (Lomuto) y, al ordenar por precipitación, hacía **221,701 comparaciones**, más del triple de n·log₂n. La causa es la naturaleza del dato: **490 registros (9.5%) tienen exactamente 0.0 mm** de lluvia. Con una partición de dos partes, ese bloque de valores idénticos se va separando de uno en uno, lo que cuesta del orden de 490²/2 ≈ 120,000 comparaciones solo para ese bloque. Al cambiar a una **partición en tres partes** (menores, iguales y mayores al pivote), todos los empates quedan en su lugar en una sola pasada y las comparaciones bajaron a **49,249**. Este resultado muestra que elegir el algoritmo correcto depende de conocer los datos."),
  P("Se usó **MergeSort** para las fechas porque es **estable**: respeta el orden previo de los elementos iguales. Eso permite ordenar primero por municipio y después por fecha para que cada día quede en orden alfabético."),
  H2("4.3 Altura del Árbol BST"),
  P("El árbol de regiones tiene 11 nodos y altura 7, mientras que un árbol perfectamente balanceado tendría altura 4. Esto ocurre porque las regiones se insertan en el orden en que aparecen en el CSV. Un BST no se balancea solo, y en el peor caso (claves insertadas ya ordenadas) se degenera en una lista con búsquedas O(n). Con pocas regiones el efecto es mínimo, pero para un dataset mayor convendría un árbol auto-balanceado (AVL o rojo-negro, como el `TreeMap` de Java)."),
  H2("4.4 Cola con prioridad contra ordenar cada vez"),
  P("Para atender siempre al municipio más crítico se podría reordenar la lista completa cada vez (O(n log n) por consulta). El montículo de la `PriorityQueue` entrega el máximo en O(log n) y permite insertar nuevos municipios sin reordenar todo, por lo que es la estructura adecuada cuando las prioridades se recalculan o llegan nuevos elementos."),
];

// ------------------------------------------------------------------ 5. dataset
const dataset = [
  H1("5. DataSet utilizado"),
  H2("5.1 Archivos entregados"),
  B("`datos/clima_chiapas_nasa_power.csv`: archivo que carga la aplicación (5,151 registros, 11 columnas)."),
  B("`datos/nasa_power_original/*.csv`: los 17 archivos tal como los entrega la NASA, uno por municipio."),
  B("`herramientas/descargar_nasa_power.py`: script que descarga los datos de la API y los une en un solo CSV."),
  H2("5.2 Obtención de los datos"),
  P("Los datos se descargaron de la API pública de NASA POWER (power.larc.nasa.gov), servicio de datos diarios por punto, comunidad agrícola (AG), del 01/01/2026 al 31/10/2026, en formato CSV:"),
  ...codigo([
    "https://power.larc.nasa.gov/api/temporal/daily/point",
    "   ?parameters=T2M_MAX,T2M_MIN,PRECTOTCORR,ALLSKY_SFC_SW_DWN,RH2M",
    "   &community=AG&latitude=16.089&longitude=-93.752",
    "   &start=20260101&end=20261031&format=CSV",
  ]),
  P("Se eligieron municipios de las principales regiones cafetaleras y maiceras y se verificó que cada uno cayera en una **celda distinta** de la malla de la NASA; al principio tres pares de municipios compartían celda y tenían datos idénticos, por lo que se sustituyeron. La NASA marca con −999 los valores que no pudo calcular: el **7 de septiembre de 2026** el satélite CERES no reportó radiación, así que ese día se descartó para todos los municipios (304 − 1 = 303 días)."),
  tituloTabla("Municipios incluidos en el dataset."),
  ...tabla(["Municipio", "Región", "Cultivo", "Latitud", "Longitud"], [
    ["Tapachula", "Soconusco", "Café", "14.905", "-92.263"],
    ["Cacahoatán", "Soconusco", "Café", "14.993", "-92.165"],
    ["Suchiate", "Soconusco", "Maíz", "14.670", "-92.150"],
    ["Motozintla", "Sierra Mariscal", "Café", "15.367", "-92.248"],
    ["Amatenango de la Frontera", "Sierra Mariscal", "Café", "15.433", "-92.117"],
    ["Villaflores", "Frailesca", "Maíz", "16.233", "-93.267"],
    ["Ángel Albino Corzo", "Frailesca", "Café", "15.870", "-92.720"],
    ["Chiapa de Corzo", "Metropolitana", "Maíz", "16.707", "-93.012"],
    ["Tuxtla Gutiérrez", "Metropolitana", "Maíz", "16.753", "-93.116"],
    ["San Cristóbal de las Casas", "Altos", "Maíz", "16.737", "-92.638"],
    ["Comitán", "Meseta Comiteca", "Maíz", "16.251", "-92.134"],
    ["Cintalapa", "Valles Zoque", "Maíz", "16.697", "-93.720"],
    ["Ocosingo", "Selva Lacandona", "Maíz", "16.907", "-92.094"],
    ["Palenque", "Maya", "Maíz", "17.509", "-91.982"],
    ["Yajalón", "Tulijá Tseltal Chol", "Café", "17.173", "-92.333"],
    ["Tonalá", "Istmo Costa", "Maíz", "16.089", "-93.752"],
    ["Pijijiapan", "Istmo Costa", "Maíz", "15.686", "-93.209"],
  ], [3.2, 2.6, 1.2, 1.5, 1.5]),
  H2("5.3 Estructura del CSV"),
  P("Primeras líneas del archivo que carga la aplicación:"),
  ...codigo([
    "municipio,region,cultivo,latitud,longitud,fecha,temp_max_c,temp_min_c,",
    "    precipitacion_mm,radiacion_mj_m2,humedad_pct",
    "Tapachula,Soconusco,Cafe,14.905,-92.263,2026-01-01,29.22,21.52,0.34,19.38,76.96",
    "Tapachula,Soconusco,Cafe,14.905,-92.263,2026-01-02,27.94,22.41,0.1,18.87,76.41",
    "Tapachula,Soconusco,Cafe,14.905,-92.263,2026-01-03,27.79,22.17,0.21,19.78,74.85",
  ]),
];

// ------------------------------------------------------------------ 6. manual
const manual = [
  H1("6. Manual de operación"),
  H2("6.1 Requisitos y ejecución"),
  B("Java JDK 11 o superior."),
  B("**Windows:** doble clic en `ejecutar.bat`; compila el proyecto y abre el menú."),
  B("**IDE (NetBeans, IntelliJ, VS Code):** abrir la carpeta del proyecto, marcar `src` como carpeta de fuentes y ejecutar `calorcampo.Main` con la raíz del proyecto como directorio de trabajo."),
  B("**Línea de comandos:** `javac -d out` con todos los archivos de `src` y luego `java -cp out calorcampo.Main datos/clima_chiapas_nasa_power.csv`."),
  P("Al iniciar, el programa carga el CSV, muestra cuántos registros y municipios leyó y presenta el menú principal (Figura 3). En todos los menús se elige la opción con su número; 0 regresa al menú anterior. Cuando se pide un municipio se puede escribir su número de la lista o su nombre, con o sin acentos. Si un valor aparece entre corchetes, como [15], basta presionar ENTER para usarlo."),
  H2("6.2 Búsquedas y ordenamientos (opción 1 – Arreglo)"),
  N("**Ver la base de datos:** muestra los registros en páginas de 20. ENTER avanza, `a` regresa, un número salta a esa página y `q` sale.", "n1"),
  N("**Días más calurosos / más lluviosos:** se indica cuántos días mostrar; se ordena con QuickSort y se reportan las comparaciones y el tiempo.", "n1"),
  N("**Buscar una fecha:** se ordena con MergeSort y se escribe la fecha en formato AAAA-MM-DD; la búsqueda binaria muestra los 17 municipios de ese día.", "n1"),
  N("**Temperatura mayor a X / días secos de un mes:** búsqueda lineal con el valor o el municipio y mes indicados.", "n1"),
  H2("6.3 Historial de alertas (opción 2 – Pila)"),
  B("**1** muestra las N alertas más recientes sin sacarlas; **2** atiende (pop) la de la cima y muestra la nueva cima; **3** filtra por municipio; **4** registra una alerta manual (push); **5** regenera la pila desde los datos."),
  H2("6.4 Rachas (opción 3 – Lista enlazada)"),
  B("**1 y 2** listan las rachas secas o calurosas de un municipio con una duración mínima; **3** recorre día por día la racha seca más larga; **4** muestra el ranking de la racha seca más larga por municipio."),
  H2("6.5 Procesamiento de reportes y ventana de 7 días (opción 4 – Cola)"),
  B("**1** pide municipio y rango de fechas y muestra, día por día, la lluvia acumulada de 7 días y la recomendación."),
  B("**2** registra un reporte (productor, municipio, cultivo y daño) y le asigna número; **3** atiende el primero en la fila con los datos de la NASA de su municipio; **4** lista los reportes en espera; **5** carga cinco reportes de ejemplo marcados como simulados."),
  H2("6.6 Municipios en riesgo (opción 5 – Cola con prioridad)"),
  B("**1** calcula el riesgo para una fecha; **2** atiende el municipio más urgente con su acción sugerida; **3** muestra el ranking completo en el orden en que salen de la cola."),
  H2("6.7 Jerarquía geográfica (opción 6 – Árbol BST)"),
  B("**1** In-Order: listado alfabético de regiones y municipios; **2** Post-Order: cálculo de promedios del municipio a la región; **3** rama de una región (escribir su nombre); **4** dibujo del árbol y recorrido Pre-Order."),
  H2("6.8 Referencia de localización (opción 7 – HashMap)"),
  B("**1** escribe el nombre de un municipio y muestra su resumen y sus últimos 7 días; **2** consulta un municipio en una fecha exacta; **3** da la recomendación para el agricultor; **4** lista las claves del diccionario; **5** compara HashMap contra búsqueda lineal."),
];

// ------------------------------------------------------------------ 7. evidencias
const evidencias = [
  H1("7. Evidencias de ejecución"),
  P("Esta sección muestra la base de datos generada a partir de los archivos de la NASA y la salida real del programa al ejecutar cada opción del menú. Lo que escribió el usuario aparece después de cada indicación (por ejemplo, “Opción: 2”)."),
  H2("7.1 Base de datos generada y carga de datos"),
  P("El script `descargar_nasa_power.py` descarga un archivo por municipio desde NASA POWER (Figura 1), quita el encabezado, convierte el día del año en fecha, descarta los valores faltantes (−999) y agrega municipio, región, cultivo y coordenadas. El resultado es el CSV que carga la aplicación (Figura 2). Al iniciar, el programa lee ese CSV a un arreglo y construye el HashMap (Figuras 3 y 4)."),
  ...figura("02c_csv_nasa_original.png", "Archivo original descargado de NASA POWER (Tonalá)."),
  ...figura("02b_csv_generado.png", "Base de datos generada: CSV unido de 17 municipios que carga la aplicación."),
  ...figura("01_carga_y_menu.png", "Carga del CSV en el programa y menú principal."),
  ...figura("02_base_datos.png", "Base de datos cargada en el arreglo: primera página de los 5,151 registros."),
  H2("7.2 Arreglo: ordenamiento y búsqueda"),
  ...figura("03_quicksort_calor.png", "QuickSort: los 15 días más calurosos."),
  ...figura("04_binaria_fecha.png", "MergeSort por fecha y búsqueda binaria del 15 de abril de 2026."),
  ...figura("05_lineal_temp.png", "Búsqueda lineal: días con temperatura máxima mayor a 39 °C."),
  H2("7.3 Pila: alertas recientes"),
  ...figura("06_pila_recientes.png", "Las 10 alertas más recientes, de la cima hacia el fondo."),
  ...figura("07_pila_pop.png", "Atención (pop) de la alerta en la cima."),
  H2("7.4 Lista enlazada: rachas"),
  ...figura("08_lista_rachas.png", "Rachas secas de 7 días o más en Tonalá."),
  ...figura("09_lista_ranking.png", "Ranking de la racha seca más larga por municipio."),
  H2("7.5 Cola: ventana de 7 días y reportes"),
  ...figura("10_cola_ventana.png", "Ventana deslizante de 7 días en Tonalá durante mayo de 2026."),
  ...figura("11a_cola_atender.png", "Atención del primer reporte en la fila (FIFO)."),
  ...figura("11b_cola_espera.png", "Reportes que quedan en espera, del frente al final."),
  H2("7.6 Cola con prioridad: municipios en riesgo"),
  ...figura("12_prioridad_ranking.png", "Ranking de riesgo al 30 de abril de 2026."),
  H2("7.7 Árbol BST: jerarquía región → municipio"),
  ...figura("13_arbol_inorder.png", "Recorrido In-Order: listado alfabético de zonas."),
  ...figura("14_arbol_postorder.png", "Recorrido Post-Order: promedios del municipio hacia la región."),
  ...figura("15_arbol_rama.png", "Rama de la región Soconusco."),
  ...figura("16_arbol_forma.png", "Forma del árbol de regiones y recorrido Pre-Order."),
  H2("7.8 HashMap: diccionario de localización"),
  ...figura("17_hash_municipio.png", "Consulta O(1) de Tonalá escribiendo el nombre con acento."),
  ...figura("18_hash_comparacion.png", "Comparación entre HashMap y búsqueda lineal."),
];

// ------------------------------------------------------------------ 8. conclusiones
const conclusiones = [
  H1("8. Conclusiones"),
  P("El proyecto mostró que la elección de una estructura de datos no es arbitraria: depende de la forma del dato y de la pregunta que se quiere responder. El mismo conjunto de 5,151 registros de la NASA se organizó de siete maneras distintas, y cada una hizo eficiente una tarea diferente."),
  B("El **arreglo** fue la base: su acceso por índice permitió ordenar con QuickSort y MergeSort y buscar con búsqueda binaria en 12 pasos en lugar de 5,151."),
  B("La **pila** resolvió de forma natural el panel de alertas, donde lo más reciente es lo más importante."),
  B("La **lista enlazada** fue la representación adecuada para las rachas, porque crecen sin un tamaño conocido de antemano."),
  B("La **cola** modeló tanto la ventana deslizante de 7 días como la atención justa de reportes; en ambos casos el primero en entrar es el primero en salir."),
  B("La **cola con prioridad** permitió atender primero al municipio más crítico sin reordenar todo cada vez."),
  B("El **árbol BST** representó la jerarquía región → municipio y sus recorridos dieron el listado alfabético (In-Order) y los promedios por región (Post-Order)."),
  B("El **HashMap** convirtió la consulta más frecuente, “los datos de este municipio”, en una operación O(1)."),
  P("También aprendimos que conocer los datos cambia la decisión: la partición de QuickSort tuvo que modificarse porque los días sin lluvia generaban muchos valores repetidos, y la altura del BST dependió del orden de inserción. Medir comparaciones y tiempos ayudó a confirmar en la práctica lo que el análisis Big O predice."),
  P("Los resultados además tienen sentido para el campo chiapaneco: Tonalá acumuló 63 días seguidos sin lluvia al inicio del año, Palenque registró 41.4 °C en mayo y, al 30 de abril, Comitán y Palenque aparecieron en riesgo alto. Como limitaciones, los datos de NASA POWER son promedios de celdas de unos 55 × 65 km y no sustituyen a una estación local, las reglas de recomendación son sencillas y los reportes de agricultores son simulados. Como trabajo futuro se podría agregar más años de datos, una interfaz gráfica y un árbol auto-balanceado."),
  H2("Referencias"),
  B("NASA Langley Research Center. POWER Project – Daily API. https://power.larc.nasa.gov"),
  B("NASA Space Apps Challenge 2026. Field Shift: Adapting Farms with NASA Data. https://www.spaceappschallenge.org/2026/challenges/adapting-farms-with-nasa-data/"),
  B("Universidad Politécnica de Chiapas. Proyecto Final – Estructura de Datos (documento de la asignatura)."),
  B("Oracle. Java SE Documentation: ArrayDeque, PriorityQueue y HashMap. https://docs.oracle.com/en/java/javase/"),
];

// ------------------------------------------------------------------ documento
const doc = new Document({
  creator: "Equipo Calor Extremo y Agua para el Campo",
  title: "Reporte Proyecto Final - Calor Extremo y Agua para el Campo",
  styles: {
    default: { document: { run: { font: "Arial", size: 22 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { font: "Arial", size: 32, bold: true, color: AZUL }, paragraph: { spacing: { before: 240, after: 160 }, keepNext: true, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { font: "Arial", size: 26, bold: true, color: AZUL }, paragraph: { spacing: { before: 240, after: 100 }, keepNext: true, outlineLevel: 1 } },
      { id: "Heading3", name: "Heading 3", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { font: "Arial", size: 23, bold: true }, paragraph: { spacing: { before: 160, after: 80 }, keepNext: true, outlineLevel: 2 } },
    ],
  },
  numbering: {
    config: [
      { reference: "vinetas", levels: [
        { level: 0, format: LevelFormat.BULLET, text: "•", alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 540, hanging: 270 } } } },
        { level: 1, format: LevelFormat.BULLET, text: "–", alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 1080, hanging: 270 } } } }] },
      { reference: "numeros", levels: [{ level: 0, format: LevelFormat.DECIMAL, text: "%1.", alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 540, hanging: 300 } } } }] },
      { reference: "n1", levels: [{ level: 0, format: LevelFormat.DECIMAL, text: "%1.", alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 540, hanging: 300 } } } }] },
    ],
  },
  features: { updateFields: true },
  sections: [{
    properties: { page: { size: { width: 12240, height: 15840 }, margin: { top: 1440, bottom: 1440, left: 1440, right: 1440 } }, titlePage: true },
    footers: {
      default: new Footer({ children: [new Paragraph({ alignment: AlignmentType.CENTER, children: [
        new TextRun({ text: "Calor Extremo y Agua para el Campo · Estructura de Datos · Página ", size: 16, color: "808080" }),
        new TextRun({ children: [PageNumber.CURRENT], size: 16, color: "808080" })] })] }),
      first: new Footer({ children: [new Paragraph({ children: [] })] }),
    },
    children: [...portada, ...intro, ...diseno, ...estructuras, ...eficiencia, ...dataset, ...manual, ...evidencias, ...conclusiones],
  }],
});

Packer.toBuffer(doc).then((buf) => {
  fs.writeFileSync(SALIDA, buf);
  console.log("OK", SALIDA, numFigura, "figuras", numTabla, "tablas");
});
