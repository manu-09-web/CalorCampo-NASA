# Calor extremo y agua para el campo – Chiapas

Proyecto Final de Estructura de Datos (UPChiapas).
Reto NASA Space Apps Challenge 2026: **Field Shift: Adapting Farms with NASA Data**.

La app analiza datos diarios reales de **NASA POWER** (temperatura máxima/mínima, lluvia,
radiación solar y humedad) de 17 municipios cafetaleros y maiceros de Chiapas
(1 de enero al 31 de octubre de 2026, 5,151 registros). Con ellos avisa de olas de calor y
rachas secas, y sugiere cuándo regar o sembrar.

## Cómo ejecutar
- Windows: doble clic en `ejecutar.bat` (requiere JDK 11 o superior).
- Desde cualquier IDE: abrir la carpeta, marcar `src` como carpeta de fuentes, ejecutar
  `calorcampo.Main` con el directorio de trabajo en la raíz del proyecto.

## Estructura
```
datos/clima_chiapas_nasa_power.csv     CSV que carga la app (datos NASA unidos)
datos/nasa_power_original/             CSV originales tal como los entrega la NASA
herramientas/descargar_nasa_power.py   Script que descarga y une los datos
herramientas/generar_capturas.py       Corre el programa y genera las capturas de evidencia
herramientas/generar_reporte.js        Genera el reporte en Word (npm install docx)
herramientas/exportar_pdf.ps1          Actualiza el índice y exporta el Word a PDF con MS Word
docs/Reporte_Proyecto_Final_CalorCampo.docx / .pdf   Reporte del proyecto
docs/capturas/                         Capturas de la ejecución usadas en el reporte
src/calorcampo/
  Main.java                            Menú principal
  modelo/        RegistroClima, Alerta, ReporteAgricultor, RiesgoMunicipio
  datos/         CargadorCSV (CSV -> arreglo), BaseDatos (arreglo + HashMap)
  algoritmos/    Ordenamiento (QuickSort, MergeSort), Busqueda (binaria, lineal)
  estructuras/   Pila, ListaEnlazada, ArbolBST (implementadas a mano)
  modulos/       Un módulo del menú por cada estructura
```

## Módulos y estructuras
| # | Estructura | Uso en la app |
|---|---|---|
| 1 | Arreglo | Registro histórico. QuickSort (días más calurosos/lluviosos), MergeSort por fecha, búsqueda binaria por fecha, búsqueda lineal (TMax > X, días secos) |
| 2 | Pila | Alertas recientes (ola de calor, racha seca, lluvia intensa): la más reciente en la cima |
| 3 | Lista enlazada | Cada racha de días secos o calurosos es una lista de días consecutivos |
| 4 | Cola (ArrayDeque) | Ventana deslizante de 7 días (regar/sembrar) y reportes de agricultores en orden de llegada |
| 5 | Cola con prioridad | Municipios ordenados por índice de riesgo (14 días): se atiende primero el más crítico |
| 6 | Árbol BST | Región -> municipio. In-Order alfabético, Post-Order promedios, rama de una región |
| 7 | HashMap | Municipio -> lista de registros y municipio\|fecha -> registro, consultas O(1) |

## Definiciones
- **Día seco:** lluvia < 1 mm.
- **Día caluroso:** temperatura máxima >= percentil 90 del propio municipio.
- **Ola de calor:** 3 o más días calurosos seguidos.
- **Índice de riesgo (0-100):** 40·(días secos/14) + 35·(días calurosos/14) + 25·(déficit de lluvia).

Fuente de datos: NASA POWER Project, https://power.larc.nasa.gov (comunidad AG, datos diarios).
