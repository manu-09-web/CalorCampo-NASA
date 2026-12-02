package calorcampo.datos;

import calorcampo.modelo.RegistroClima;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/**
 * Lee el CSV de NASA POWER y lo carga en un ARREGLO de objetos RegistroClima.
 * Columnas: municipio,region,cultivo,latitud,longitud,fecha,temp_max_c,temp_min_c,
 *           precipitacion_mm,radiacion_mj_m2,humedad_pct
 */
public final class CargadorCSV {

    private static int lineasInvalidas;

    private CargadorCSV() { }

    public static int getLineasInvalidas() {
        return lineasInvalidas;
    }

    public static RegistroClima[] cargar(Path archivo) throws IOException {
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        lineasInvalidas = 0;

        // Se crea el arreglo con el tamanio maximo posible (lineas - encabezado)
        RegistroClima[] temporal = new RegistroClima[Math.max(0, lineas.size() - 1)];
        int cantidad = 0;

        for (int i = 1; i < lineas.size(); i++) {           // i = 1: se salta el encabezado
            String linea = lineas.get(i).trim();
            if (linea.isEmpty()) continue;
            String[] c = linea.split(",");
            try {
                temporal[cantidad++] = new RegistroClima(
                        c[0], c[1], c[2],
                        Double.parseDouble(c[3]), Double.parseDouble(c[4]),
                        LocalDate.parse(c[5]),
                        Double.parseDouble(c[6]), Double.parseDouble(c[7]),
                        Double.parseDouble(c[8]), Double.parseDouble(c[9]),
                        Double.parseDouble(c[10]));
            } catch (RuntimeException e) {
                cantidad--;
                lineasInvalidas++;
            }
        }

        // Arreglo final del tamanio exacto
        RegistroClima[] registros = new RegistroClima[cantidad];
        System.arraycopy(temporal, 0, registros, 0, cantidad);
        return registros;
    }
}
