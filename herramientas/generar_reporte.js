// Genera el reporte del proyecto en Word. Uso: npm install docx && node herramientas/generar_reporte.js
// Despues: powershell -File herramientas/exportar_pdf.ps1 -docx <ruta.docx> -pdf <ruta.pdf>
const fs = require("fs");
const path = require("path");
const {
  Document, Packer, Paragraph, TextRun, HeadingLevel, ImageRun, Table, TableRow, TableCell,
  WidthType, ShadingType, AlignmentType, TableOfContents, PageBreak, Footer, PageNumber, LevelFormat,
} = require("docx");

const PROY = path.resolve(__dirname, "..");
const CAPT = path.join(PROY, "docs", "capturas");
const SALIDA = path.join(PROY, "docs", "Reporte_Proyecto_Final_CalorCampo.docx");
const ANCHO = 9360; // ancho util en DXA (carta, margenes de 1")
const AZUL = "1F4E79";

// ------------------------------------------------------------------ helpers
function runs(texto, base = {}) {
  return texto.split(/(\*\*[^*]+\*\*|`[^`]+`)/).filter(Boolean).map((t) => {
    if (t.startsWith("**")) return new TextRun({ ...base, text: t.slice(2, -2), bold: true });
    if (t.startsWith("`")) return new TextRun({ ...base, text: t.slice(1, -1), font: "Consolas", size: 20 });
    return new TextRun({ ...base, text: t });
  });
}
const P = (t) => new Paragraph({ children: runs(t), alignment: AlignmentType.JUSTIFIED, spacing: { after: 120, line: 288 } });
const H1 = (t, nuevaPagina = false) => new Paragraph({ heading: HeadingLevel.HEADING_1, children: [new TextRun(t)], pageBreakBefore: nuevaPagina });
const H2 = (t) => new Paragraph({ heading: HeadingLevel.HEADING_2, children: [new TextRun(t)] });
const B = (t) => new Paragraph({ numbering: { reference: "vinetas", level: 0 }, children: runs(t), spacing: { after: 60, line: 276 } });
const PH = (t) => new TextRun({ text: t, highlight: "yellow" });

function celda(texto, ancho, cabecera, fill) {
  return new TableCell({
    width: { size: ancho, type: WidthType.DXA },
    shading: cabecera ? { type: ShadingType.CLEAR, fill: AZUL, color: "auto" } : fill ? { type: ShadingType.CLEAR, fill, color: "auto" } : undefined,
    margins: { top: 50, bottom: 50, left: 90, right: 90 },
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
let numTabla = 0;
function tituloTabla(t) {
  numTabla++;
  return new Paragraph({ children: [new TextRun({ text: `Tabla ${numTabla}. `, bold: true, size: 19, color: AZUL }), new TextRun({ text: t, size: 19, italics: true })], spacing: { before: 120, after: 60 }, keepNext: true });
}
let numFigura = 0;
function figura(archivo, pie) {
  numFigura++;
  const b = fs.readFileSync(path.join(CAPT, archivo));
  const iw = b.readUInt32BE(16), ih = b.readUInt32BE(20);
  let w = Math.min(560, iw), h = Math.round((ih * w) / iw);
  if (h > 390) { w = Math.round((w * 390) / h); h = 390; }
  return [
    new Paragraph({ alignment: AlignmentType.CENTER, keepNext: true, spacing: { before: 120, after: 60 },
      children: [new ImageRun({ type: "png", data: b, transformation: { width: w, height: h }, altText: { title: pie, description: pie, name: archivo } })] }),
    new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 160 },
      children: [new TextRun({ text: `Figura ${numFigura}. `, bold: true, size: 19, color: AZUL }), new TextRun({ text: pie, size: 19, italics: true })] }),
  ];
}
const centro = (t, o = {}) => new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: o.after ?? 40, before: o.before ?? 0 }, children: [new TextRun({ text: t, ...o.run })] });

// ------------------------------------------------------------------ portada e indice
const portada = [
  centro("UNIVERSIDAD POLITÉCNICA DE CHIAPAS", { before: 600, after: 80, run: { bold: true, size: 32, color: AZUL } }),
  centro("IT2iD", { after: 600, run: { size: 24 } }),
  centro("Asignatura: Estructura de Datos", { run: { size: 24 } }),
  centro("Proyecto Final", { after: 800, run: { size: 24 } }),
  centro("Calor Extremo y Agua para el Campo", { after: 120, run: { bold: true, size: 48, color: AZUL } }),
  centro("Sistema de análisis agroclimático de Chiapas con datos de NASA POWER", { after: 120, run: { size: 26 } }),
  centro("NASA Space Apps Challenge 2026 · Reto “Field Shift: Adapting Farms with NASA Data”", { after: 900, run: { size: 22, italics: true } }),
  centro("Integrantes del equipo:", { after: 80, run: { bold: true, size: 24 } }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 300 }, children: [PH("[Nombre completo – Matrícula]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [new TextRun({ text: "Docente: ", bold: true }), PH("[Nombre del docente]")] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 600 }, children: [new TextRun({ text: "Grupo: ", bold: true }), PH("[Grupo]")] }),
  centro("Tuxtla Gutiérrez, Chiapas · Diciembre de 2026", { run: { size: 22 } }),
  new Paragraph({ children: [new PageBreak()] }),
  new Paragraph({ children: [new TextRun({ text: "Índice", bold: true, size: 32, color: AZUL })], spacing: { after: 200 } }),
  new TableOfContents("Índice", { hyperlink: true, headingStyleRange: "1-2" }),
];

// ------------------------------------------------------------------ 1. introduccion
const intro = [
  H1("1. Introducción", true),
  H2("1.1 Contexto de la aplicación"),
  P("En el NASA Space Apps Challenge 2026, con sede también en Tuxtla Gutiérrez, el reto **“Field Shift: Adapting Farms with NASA Data”** pide una herramienta que ayude a los agricultores a enfrentar el calor, las lluvias irregulares y la escasez de agua usando datos de la NASA, entre ellos **NASA POWER**."),
  P("En Chiapas, el **café** y el **maíz** dependen de la lluvia y sufren con el calor, sobre todo en la temporada seca (enero–abril), las olas de calor (abril–mayo) y la canícula (julio–agosto). **Calor Extremo y Agua para el Campo** es una aplicación de consola en Java que carga datos climáticos reales de la NASA de 17 municipios agrícolas de Chiapas, detecta olas de calor y rachas secas, prioriza los municipios en riesgo y sugiere cuándo regar o sembrar."),
  H2("1.2 Naturaleza de los datos"),
  P("NASA POWER publica datos **diarios por coordenada**, calculados con el reanálisis MERRA-2 y el satélite CERES en celdas de 0.5° × 0.625°. Se descargaron cinco variables del 1 de enero al 31 de octubre de 2026 para 17 municipios: **5,151 registros**, cada uno es un municipio en un día."),
  tituloTabla("Variables del dataset."),
  ...tabla(["Variable NASA", "Significado", "Unidad"], [
    ["T2M_MAX / T2M_MIN", "Temperatura máxima / mínima a 2 m", "°C"],
    ["PRECTOTCORR", "Precipitación (lluvia)", "mm/día"],
    ["ALLSKY_SFC_SW_DWN", "Radiación solar en superficie", "MJ/m²/día"],
    ["RH2M", "Humedad relativa", "%"],
  ], [3, 5, 2]),
  H2("1.3 Del dato a los módulos de la aplicación"),
  P("Cada registro tiene una **fecha** (series de tiempo), **valores numéricos** que dicen qué tan grave es el día y una **localización** con jerarquía región → municipio. De esas características salen las siete opciones del menú, cada una con la estructura que mejor se ajusta:"),
  tituloTabla("Opciones del menú y estructura de datos de cada una."),
  ...tabla(["Opción del menú", "Pregunta que responde", "Estructura"], [
    ["1. Registro histórico", "¿Cuáles fueron los días más calurosos? ¿Qué pasó el 15 de abril?", "Arreglo + ordenamiento y búsqueda"],
    ["2. Alertas recientes", "¿Cuál es la alerta más reciente?", "Pila"],
    ["3. Rachas", "¿Cuánto duró la sequía?", "Lista enlazada"],
    ["4. Ventana de 7 días y reportes", "¿Llovió lo suficiente esta semana? ¿A quién atiendo primero?", "Cola"],
    ["5. Municipios en riesgo", "¿Qué municipio está en mayor riesgo?", "Cola con prioridad"],
    ["6. Jerarquía geográfica", "Listado alfabético y promedios por región", "Árbol BST"],
    ["7. Diccionario de localización", "Dame todos los datos de Tonalá", "HashMap"],
  ], [3, 4.6, 2.4]),
];

// ------------------------------------------------------------------ 2. estructuras
const estructuras = [
  H1("2. Estructuras de datos utilizadas"),
  P("La pila, la lista enlazada, el árbol BST, QuickSort, MergeSort y la búsqueda binaria se programaron a mano. La cola usa `ArrayDeque`, como indica el proyecto, y se usaron `PriorityQueue` y `HashMap` de Java."),
  tituloTabla("Uso y justificación de cada estructura."),
  ...tabla(["Estructura", "Uso en la aplicación", "Justificación"], [
    ["**Arreglo**", "Guarda los 5,151 registros. QuickSort ordena por temperatura o lluvia; MergeSort por fecha; búsqueda binaria por fecha y lineal para filtros (TMax > X).", "Acceso por índice en O(1), necesario para ordenar y para la búsqueda binaria."],
    ["**Pila**", "159 alertas de ola de calor, racha seca y lluvia intensa; la cima es la más reciente.", "LIFO: lo último que pasó es lo primero que se muestra. push/pop en O(1)."],
    ["**Lista enlazada**", "Cada racha de días secos o calurosos es una lista de días (Tonalá: 63 días sin lluvia).", "La racha crece un día a la vez sin tamaño fijo; agregar al final cuesta O(1)."],
    ["**Cola**", "Ventana deslizante de 7 días para recomendar regar o sembrar, y reportes de agricultores.", "FIFO: sale el día más viejo y se atiende al primero que llegó."],
    ["**Cola con prioridad**", "Índice de riesgo de 14 días por municipio; se atiende primero el más crítico.", "Entrega el de mayor riesgo en O(log n) sin reordenar todo."],
    ["**Árbol BST**", "Región → municipio. In-Order: listado alfabético; Post-Order: promedios del municipio a la región.", "Mantiene el orden y el Post-Order calcula hijos antes que el padre."],
    ["**HashMap**", "Municipio → sus registros, y municipio|fecha → registro.", "La consulta más usada, en O(1) sin recorrer todo el arreglo."],
  ], [1.8, 4.4, 3.8]),
  P("**Reglas usadas:** día seco = lluvia < 1 mm; día caluroso = temperatura máxima ≥ percentil 90 del municipio; ola de calor = 3 días calurosos seguidos; riesgo (0–100) = 40·secos/14 + 35·calurosos/14 + 25·déficit de lluvia."),
];

// ------------------------------------------------------------------ 3. eficiencia
const eficiencia = [
  H1("3. Reporte de eficiencia (Big O)"),
  tituloTabla("Mediciones con n = 5,151 registros (n·log₂n ≈ 63,515)."),
  ...tabla(["Operación", "Complejidad", "Medición real"], [
    ["QuickSort por temperatura máxima", "O(n log n)", "56,923 comparaciones"],
    ["QuickSort por lluvia", "O(n log n)", "49,249 comparaciones"],
    ["MergeSort por fecha", "O(n log n)", "46,048 comparaciones"],
    ["Búsqueda binaria de una fecha", "O(log n)", "12 elementos revisados"],
    ["Búsqueda lineal", "O(n)", "5,151 elementos revisados"],
    ["HashMap: registros de un municipio", "O(1)", "≈0.05 ms contra ≈0.23 ms lineal"],
  ], [4.4, 2, 3.6]),
  P("**¿Por qué un Diccionario (HashMap) para las búsquedas?** Casi todos los módulos piden “los datos de este municipio”. Sin el HashMap habría que recorrer los 5,151 registros cada vez (O(n)); con él se calcula el hash de la clave y se llega directo a la lista en O(1). Si el dataset creciera, la búsqueda lineal crecería con él y el HashMap no."),
  P("**¿Por qué un Arreglo ordenado?** Ordenado por fecha, la búsqueda binaria encuentra un día en 12 pasos en lugar de 5,151; ordenado por temperatura o lluvia, los días más extremos son los primeros N elementos."),
  P("**Lo que aprendimos:** la primera versión de QuickSort hacía **221,701 comparaciones** al ordenar por lluvia, porque 490 registros tienen exactamente 0.0 mm y la partición en dos partes los separaba de uno en uno. Con una **partición en tres partes** (menores, iguales y mayores) bajó a **49,249**. También el árbol de regiones quedó con altura 7 (balanceado sería 4) porque un BST depende del orden de inserción."),
];

// ------------------------------------------------------------------ 4. dataset
const dataset = [
  H1("4. DataSet utilizado"),
  B("`datos/clima_chiapas_nasa_power.csv`: archivo que carga la app (5,151 registros)."),
  B("`datos/nasa_power_original/`: los 17 archivos tal como los entrega la NASA."),
  B("Fuente: API de NASA POWER (power.larc.nasa.gov), datos diarios, comunidad agrícola, 01/01/2026 – 31/10/2026."),
  P("Columnas: municipio, región, cultivo, latitud, longitud, fecha, temp_max_c, temp_min_c, precipitacion_mm, radiacion_mj_m2 y humedad_pct. Municipios: Tapachula, Cacahoatán, Suchiate, Motozintla, Amatenango de la Frontera, Villaflores, Ángel Albino Corzo, Chiapa de Corzo, Tuxtla Gutiérrez, San Cristóbal de las Casas, Comitán, Cintalapa, Ocosingo, Palenque, Yajalón, Tonalá y Pijijiapan. El 7 de septiembre la NASA no reportó radiación (−999), por lo que ese día se descartó."),
];

// ------------------------------------------------------------------ 5. manual
const manual = [
  H1("5. Manual de operación"),
  P("Requiere Java 11 o superior. En Windows, doble clic en `ejecutar.bat`; en un IDE, ejecutar `calorcampo.Main` desde la carpeta del proyecto. Se elige cada opción con su número, 0 regresa, y los municipios se pueden escribir por número o por nombre."),
  tituloTabla("Cómo usar cada opción del menú."),
  ...tabla(["Opción", "Qué hacer"], [
    ["1. Arreglo", "Ver la base de datos por páginas, los días más calurosos o lluviosos (QuickSort), buscar una fecha AAAA-MM-DD (MergeSort + búsqueda binaria) o filtrar por temperatura o días secos."],
    ["2. Pila", "Ver las N alertas más recientes, atender la de la cima (pop), filtrar por municipio o registrar una alerta (push)."],
    ["3. Lista enlazada", "Ver las rachas secas o calurosas de un municipio, recorrer la más larga día por día o el ranking por municipio."],
    ["4. Cola", "Ventana de 7 días de un municipio con la recomendación diaria; registrar, atender y listar reportes de agricultores."],
    ["5. Cola con prioridad", "Calcular el riesgo para una fecha, atender al municipio más urgente o ver el ranking."],
    ["6. Árbol BST", "Recorrido In-Order, Post-Order con promedios, rama de una región o dibujo del árbol."],
    ["7. HashMap", "Consultar un municipio o una fecha exacta, ver la recomendación para el agricultor y comparar con la búsqueda lineal."],
  ], [2.2, 7.8]),
];

// ------------------------------------------------------------------ 6. evidencias
const evidencias = [
  H1("6. Evidencias de ejecución"),
  P("Salida real del programa con los datos del dataset; lo que escribió el usuario aparece después de cada indicación (por ejemplo, “Opción: 2”)."),
  ...figura("02b_csv_generado.png", "Base de datos generada: CSV con los datos de NASA POWER de 17 municipios."),
  ...figura("01_carga_y_menu.png", "Carga de la base de datos y menú principal."),
  ...figura("03_quicksort_calor.png", "Arreglo: QuickSort con los 15 días más calurosos."),
  ...figura("04_binaria_fecha.png", "Arreglo: MergeSort y búsqueda binaria del 15 de abril de 2026."),
  ...figura("06_pila_recientes.png", "Pila: las 10 alertas más recientes."),
  ...figura("08_lista_rachas.png", "Lista enlazada: rachas secas en Tonalá."),
  ...figura("11a_cola_atender.png", "Cola: atención del primer reporte en la fila."),
  ...figura("12_prioridad_ranking.png", "Cola con prioridad: ranking de riesgo al 30 de abril de 2026."),
  ...figura("15_arbol_rama.png", "Árbol BST: rama de la región Soconusco."),
  ...figura("18_hash_comparacion.png", "HashMap: comparación con la búsqueda lineal."),
];

// ------------------------------------------------------------------ 7. conclusiones
const conclusiones = [
  H1("7. Conclusiones"),
  P("El proyecto mostró que la estructura de datos se elige según la forma del dato y la pregunta que se quiere responder. Con los mismos 5,151 registros de la NASA, el **arreglo** permitió ordenar y buscar una fecha en 12 pasos; la **pila** dejó siempre a la vista la alerta más reciente; la **lista enlazada** representó rachas de largo desconocido; la **cola** modeló la ventana de 7 días y la atención justa de reportes; la **cola con prioridad** atendió primero al municipio más crítico; el **árbol BST** organizó la jerarquía región → municipio, y el **HashMap** volvió O(1) la consulta más frecuente."),
  P("También aprendimos que conocer los datos cambia el algoritmo: los días sin lluvia obligaron a cambiar la partición de QuickSort, y medir comparaciones y tiempos confirmó en la práctica lo que predice el análisis Big O. Los resultados tienen sentido para el campo chiapaneco (Tonalá con 63 días sin lluvia, Palenque con 41.4 °C en mayo). Como limitación, NASA POWER da promedios de celdas de unos 55 × 65 km, las reglas son sencillas y los reportes de agricultores son simulados."),
  H2("Referencias"),
  B("NASA Langley Research Center. POWER Project – Daily API. https://power.larc.nasa.gov"),
  B("NASA Space Apps Challenge 2026. Field Shift: Adapting Farms with NASA Data. https://www.spaceappschallenge.org/2026/challenges/adapting-farms-with-nasa-data/"),
  B("Universidad Politécnica de Chiapas. Proyecto Final – Estructura de Datos."),
];

// ------------------------------------------------------------------ documento
const doc = new Document({
  creator: "Equipo Calor Extremo y Agua para el Campo",
  title: "Reporte Proyecto Final - Calor Extremo y Agua para el Campo",
  styles: {
    default: { document: { run: { font: "Arial", size: 22 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { font: "Arial", size: 32, bold: true, color: AZUL }, paragraph: { spacing: { before: 360, after: 160 }, keepNext: true, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true,
        run: { font: "Arial", size: 26, bold: true, color: AZUL }, paragraph: { spacing: { before: 200, after: 100 }, keepNext: true, outlineLevel: 1 } },
    ],
  },
  numbering: { config: [{ reference: "vinetas", levels: [{ level: 0, format: LevelFormat.BULLET, text: "•", alignment: AlignmentType.LEFT, style: { paragraph: { indent: { left: 540, hanging: 270 } } } }] }] },
  features: { updateFields: true },
  sections: [{
    properties: { page: { size: { width: 12240, height: 15840 }, margin: { top: 1440, bottom: 1440, left: 1440, right: 1440 } }, titlePage: true },
    footers: {
      default: new Footer({ children: [new Paragraph({ alignment: AlignmentType.CENTER, children: [
        new TextRun({ text: "Calor Extremo y Agua para el Campo · Estructura de Datos · Página ", size: 16, color: "808080" }),
        new TextRun({ children: [PageNumber.CURRENT], size: 16, color: "808080" })] })] }),
      first: new Footer({ children: [new Paragraph({ children: [] })] }),
    },
    children: [...portada, ...intro, ...estructuras, ...eficiencia, ...dataset, ...manual, ...evidencias, ...conclusiones],
  }],
});

Packer.toBuffer(doc).then((buf) => {
  fs.writeFileSync(SALIDA, buf);
  console.log("OK", SALIDA, numFigura, "figuras", numTabla, "tablas");
});
