"""
Descarga datos diarios reales de NASA POWER (https://power.larc.nasa.gov)
para municipios agricolas de Chiapas y los une en un solo CSV para el proyecto
"Calor extremo y agua para el campo" (Reto NASA Space Apps 2026: Field Shift).

Uso:  python herramientas/descargar_nasa_power.py
Salida:
  datos/nasa_power_original/<Municipio>.csv   (archivos tal cual los entrega la NASA)
  datos/clima_chiapas_nasa_power.csv          (CSV unido que carga la app en Java)
"""
import csv
import datetime
import os
import time
import urllib.request

INICIO = "20260101"
FIN = "20261031"
PARAMETROS = "T2M_MAX,T2M_MIN,PRECTOTCORR,ALLSKY_SFC_SW_DWN,RH2M"

# municipio, region, cultivo principal, latitud, longitud
# (cada municipio cae en una celda distinta de la malla de NASA POWER de 0.5 x 0.625 grados,
#  para que ningun par tenga datos identicos)
MUNICIPIOS = [
    ("Tapachula", "Soconusco", "Cafe", 14.905, -92.263),
    ("Cacahoatan", "Soconusco", "Cafe", 14.993, -92.165),
    ("Suchiate", "Soconusco", "Maiz", 14.670, -92.150),
    ("Motozintla", "Sierra Mariscal", "Cafe", 15.367, -92.248),
    ("Amatenango de la Frontera", "Sierra Mariscal", "Cafe", 15.433, -92.117),
    ("Villaflores", "Frailesca", "Maiz", 16.233, -93.267),
    ("Chiapa de Corzo", "Metropolitana", "Maiz", 16.707, -93.012),
    ("Angel Albino Corzo", "Frailesca", "Cafe", 15.870, -92.720),
    ("San Cristobal de las Casas", "Altos", "Maiz", 16.737, -92.638),
    ("Comitan", "Meseta Comiteca", "Maiz", 16.251, -92.134),
    ("Tuxtla Gutierrez", "Metropolitana", "Maiz", 16.753, -93.116),
    ("Cintalapa", "Valles Zoque", "Maiz", 16.697, -93.720),
    ("Ocosingo", "Selva Lacandona", "Maiz", 16.907, -92.094),
    ("Palenque", "Maya", "Maiz", 17.509, -91.982),
    ("Yajalon", "Tulija Tseltal Chol", "Cafe", 17.173, -92.333),
    ("Tonala", "Istmo Costa", "Maiz", 16.089, -93.752),
    ("Pijijiapan", "Istmo Costa", "Maiz", 15.686, -93.209),
]

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIR_ORIGINAL = os.path.join(RAIZ, "datos", "nasa_power_original")
SALIDA = os.path.join(RAIZ, "datos", "clima_chiapas_nasa_power.csv")


def descargar(nombre, lat, lon):
    destino = os.path.join(DIR_ORIGINAL, nombre.replace(" ", "_") + ".csv")
    if not os.path.exists(destino):
        url = ("https://power.larc.nasa.gov/api/temporal/daily/point"
               f"?parameters={PARAMETROS}&community=AG&longitude={lon}&latitude={lat}"
               f"&start={INICIO}&end={FIN}&format=CSV")
        print("Descargando", nombre, "...")
        with urllib.request.urlopen(url, timeout=120) as r:
            contenido = r.read().decode("utf-8")
        with open(destino, "w", encoding="utf-8", newline="") as f:
            f.write(contenido)
        time.sleep(1)  # no saturar el servidor de la NASA
    return destino


def leer_power(ruta):
    """Regresa las filas de datos (despues de -END HEADER-) como diccionarios."""
    with open(ruta, encoding="utf-8") as f:
        lineas = f.read().splitlines()
    inicio = lineas.index("-END HEADER-") + 1
    return list(csv.DictReader(lineas[inicio:]))


def main():
    os.makedirs(DIR_ORIGINAL, exist_ok=True)
    total = 0
    with open(SALIDA, "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(["municipio", "region", "cultivo", "latitud", "longitud", "fecha",
                    "temp_max_c", "temp_min_c", "precipitacion_mm",
                    "radiacion_mj_m2", "humedad_pct"])
        for nombre, region, cultivo, lat, lon in MUNICIPIOS:
            for fila in leer_power(descargar(nombre, lat, lon)):
                valores = [fila[k] for k in ("T2M_MAX", "T2M_MIN", "PRECTOTCORR",
                                             "ALLSKY_SFC_SW_DWN", "RH2M")]
                if any(float(v) == -999 for v in valores):
                    continue  # dato faltante en la fuente
                fecha = (datetime.date(int(fila["YEAR"]), 1, 1)
                         + datetime.timedelta(days=int(fila["DOY"]) - 1))
                w.writerow([nombre, region, cultivo, lat, lon, fecha.isoformat()] + valores)
                total += 1
    print(f"Listo: {total} registros en {SALIDA}")


if __name__ == "__main__":
    main()
