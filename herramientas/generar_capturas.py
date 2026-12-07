"""
Genera las capturas de evidencia del reporte ejecutando el programa REAL con entradas
predefinidas y convirtiendo la salida de la consola en imagenes PNG con estilo de terminal.

Uso (desde la raiz del proyecto):  python herramientas/generar_capturas.py
Salida: docs/capturas/*.png
"""
import glob
import os
import subprocess

from PIL import Image, ImageDraw, ImageFont

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SALIDA = os.path.join(RAIZ, "docs", "capturas")
FUENTE = "C:/Windows/Fonts/consola.ttf"

# nombre -> (entradas tecleadas, como recortar la salida)
#   "modulo": desde el ultimo encabezado de modulo hasta la ultima pausa
#   "inicio": desde el principio hasta el primer menu principal
#   "pagina": desde el ultimo encabezado de modulo hasta el aviso de paginacion
CAPTURAS = {
    "01_carga_y_menu": (["0"], "inicio"),
    "02_base_datos": (["1", "1", "q", "0", "0"], "pagina"),
    "03_quicksort_calor": (["1", "2", "", ""], "modulo"),
    "04_binaria_fecha": (["1", "4", "", "", ""], "modulo"),
    "05_lineal_temp": (["1", "5", "39", ""], "modulo"),
    "06_pila_recientes": (["2", "1", "10", ""], "modulo"),
    "07_pila_pop": (["2", "2", ""], "modulo"),
    "08_lista_rachas": (["3", "1", "14", "", ""], "modulo"),
    "09_lista_ranking": (["3", "4", ""], "modulo"),
    "10_cola_ventana": (["4", "1", "14", "2026-05-10", "2026-05-31", ""], "modulo"),
    "11a_cola_atender": (["4", "5", "", "3", ""], "modulo"),
    "11b_cola_espera": (["4", "5", "", "3", "", "4", ""], "modulo"),
    "12_prioridad_ranking": (["5", "1", "2026-04-30", "3", ""], "modulo"),
    "13_arbol_inorder": (["6", "1", ""], "modulo"),
    "14_arbol_postorder": (["6", "2", ""], "modulo"),
    "15_arbol_rama": (["6", "3", "Soconusco", ""], "modulo"),
    "16_arbol_forma": (["6", "4", ""], "modulo"),
    "17_hash_municipio": (["7", "1", "tonalá", ""], "modulo"),
    "18_hash_comparacion": (["7", "5", "9", ""], "modulo"),
}


def compilar():
    out = os.path.join(RAIZ, "out")
    fuentes = glob.glob(os.path.join(RAIZ, "src", "**", "*.java"), recursive=True)
    subprocess.run(["javac", "--release", "11", "-encoding", "UTF-8", "-d", out] + fuentes, check=True)


def ejecutar(entradas):
    texto = "\n".join(entradas + ["0"] * 6) + "\n"
    r = subprocess.run(
        ["java", "-Dcalorcampo.eco=true", "-Dstdout.encoding=UTF-8", "-cp", "out", "calorcampo.Main"],
        input=texto.encode("utf-8"), capture_output=True, cwd=RAIZ, timeout=60)
    return r.stdout.decode("utf-8").replace("\r\n", "\n").split("\n")


def inicio_encabezado(lineas, antes_de):
    """Indice de la primera linea '====' del ultimo encabezado (3 lineas) antes de 'antes_de'."""
    for i in range(antes_de - 1, 1, -1):
        if lineas[i].startswith("====") and lineas[i - 2].startswith("===="):
            return i - 2
    return 0


def recortar(lineas, modo):
    if modo == "inicio":
        fin = next(i for i, l in enumerate(lineas) if l.startswith("Elige una opción"))
        return lineas[:fin + 1]
    if modo == "pagina":
        fin = max(i for i, l in enumerate(lineas) if l.startswith("[ENTER] siguiente"))
    else:
        fin = max(i for i, l in enumerate(lineas) if l.startswith("Presiona ENTER"))
    ini = inicio_encabezado(lineas, fin)
    while ini < len(lineas) and not lineas[ini].strip():
        ini += 1
    return lineas[ini:fin + 1]


def dibujar(lineas, ruta):
    fuente = ImageFont.truetype(FUENTE, 17)
    ancho_car = fuente.getbbox("M")[2]
    alto_linea = 22
    margen = 18
    barra = 30
    columnas = max(80, max(len(l) for l in lineas))
    ancho = margen * 2 + columnas * ancho_car
    alto = barra + margen * 2 + alto_linea * len(lineas)
    img = Image.new("RGB", (ancho, alto), (12, 12, 12))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, ancho, barra], fill=(40, 40, 46))
    d.text((margen, 7), "java calorcampo.Main  -  Calor extremo y agua para el campo",
           font=ImageFont.truetype(FUENTE, 14), fill=(200, 200, 200))
    y = barra + margen
    for l in lineas:
        color = (204, 204, 204)
        if l.startswith("====") or l.startswith("---") or l.startswith("  ") and l.strip().isupper():
            color = (97, 214, 214)
        if "ALTO" in l or "URGENTE" in l:
            color = (255, 140, 120)
        d.text((margen, y), l, font=fuente, fill=color)
        y += alto_linea
    img.save(ruta)


def main():
    os.makedirs(SALIDA, exist_ok=True)
    compilar()
    for nombre, (entradas, modo) in CAPTURAS.items():
        lineas = recortar(ejecutar(entradas), modo)
        dibujar(lineas, os.path.join(SALIDA, nombre + ".png"))
        print(f"{nombre}: {len(lineas)} lineas")


if __name__ == "__main__":
    main()
