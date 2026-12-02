package calorcampo.datos;

import calorcampo.algoritmos.Ordenamiento;
import calorcampo.modelo.RegistroClima;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

/**
 * Datos compartidos por todos los modulos de la app.
 *  - registros     : ARREGLO principal con todos los registros del CSV.
 *  - porMunicipio  : HASHMAP municipio -> lista cronologica de sus registros.
 *  - umbralCalor   : HASHMAP municipio -> percentil 90 de su temperatura maxima.
 */
public class BaseDatos {

    private final String archivo;
    private final RegistroClima[] registros;
    private final HashMap<String, ArrayList<RegistroClima>> porMunicipio = new HashMap<>();
    private final HashMap<String, Double> umbralCalor = new HashMap<>();
    private final String[] municipiosOrdenados;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;

    public BaseDatos(String archivo, RegistroClima[] registros) {
        this.archivo = archivo;
        this.registros = registros;

        LocalDate min = null;
        LocalDate max = null;
        ArrayList<String> nombres = new ArrayList<>();
        for (RegistroClima r : registros) {
            String clave = clave(r.getMunicipio());
            ArrayList<RegistroClima> lista = porMunicipio.get(clave);
            if (lista == null) {
                lista = new ArrayList<>();
                porMunicipio.put(clave, lista);
                nombres.add(r.getMunicipio());
            }
            lista.add(r);
            if (min == null || r.getFecha().isBefore(min)) min = r.getFecha();
            if (max == null || r.getFecha().isAfter(max)) max = r.getFecha();
        }
        this.fechaInicio = min;
        this.fechaFin = max;

        // Cada lista del diccionario se asegura en orden cronologico (MergeSort por fecha)
        for (String clave : porMunicipio.keySet()) {
            ArrayList<RegistroClima> lista = porMunicipio.get(clave);
            RegistroClima[] arr = lista.toArray(new RegistroClima[0]);
            Ordenamiento.mergeSort(arr, Comparator.comparing(RegistroClima::getFecha));
            lista.clear();
            for (RegistroClima r : arr) lista.add(r);
            umbralCalor.put(clave, percentil90(arr));
        }

        municipiosOrdenados = nombres.toArray(new String[0]);
        Ordenamiento.mergeSort(municipiosOrdenados, String.CASE_INSENSITIVE_ORDER);
    }

    /**
     * Umbral de "dia caluroso" de cada municipio: percentil 90 de su temperatura maxima.
     * Se usa un umbral RELATIVO porque 30 C es normal en Palenque pero extremo en Comitan.
     */
    private static double percentil90(RegistroClima[] registrosMunicipio) {
        Double[] temps = new Double[registrosMunicipio.length];
        for (int i = 0; i < temps.length; i++) temps[i] = registrosMunicipio[i].getTempMax();
        Ordenamiento.quickSort(temps, Comparator.naturalOrder());
        int indice = (int) Math.ceil(0.9 * temps.length) - 1;
        return temps[Math.max(0, indice)];
    }

    /** Normaliza un nombre para usarlo como clave del HashMap: minusculas, sin acentos. */
    public static String clave(String nombre) {
        String sinAcentos = Normalizer.normalize(nombre.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase().replaceAll("\\s+", " ");
    }

    public boolean esDiaCaluroso(RegistroClima r) {
        return r.getTempMax() >= getUmbralCalor(r.getMunicipio());
    }

    public double getUmbralCalor(String municipio) {
        Double u = umbralCalor.get(clave(municipio));
        return u == null ? Double.MAX_VALUE : u;
    }

    /** Consulta O(1) en el HashMap. Regresa null si el municipio no existe. */
    public ArrayList<RegistroClima> registrosDe(String municipio) {
        return porMunicipio.get(clave(municipio));
    }

    public HashMap<String, ArrayList<RegistroClima>> getPorMunicipio() { return porMunicipio; }
    public RegistroClima[] getRegistros() { return registros; }
    public String[] getMunicipiosOrdenados() { return municipiosOrdenados; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getArchivo() { return archivo; }
}
