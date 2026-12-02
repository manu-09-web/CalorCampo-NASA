package calorcampo.algoritmos;

import calorcampo.modelo.RegistroClima;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Algoritmos de busqueda sobre el arreglo de registros.
 *  - Busqueda binaria : O(log n), requiere el arreglo ORDENADO por fecha.
 *  - Busqueda lineal  : O(n), funciona sin ordenar; se usa para filtros ("mayor a X").
 */
public final class Busqueda {

    private static int pasos;

    private Busqueda() { }

    /** Numero de elementos revisados por la ultima busqueda (para el reporte Big O). */
    public static int getPasos() {
        return pasos;
    }

    /**
     * Busqueda binaria: regresa el PRIMER indice cuyo registro tiene la fecha buscada,
     * o -1 si no existe. El arreglo debe estar ordenado por fecha (MergeSort).
     */
    public static int binariaPorFecha(RegistroClima[] ordenado, LocalDate fecha) {
        pasos = 0;
        int izquierda = 0;
        int derecha = ordenado.length - 1;
        int encontrado = -1;
        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            pasos++;
            int cmp = ordenado[medio].getFecha().compareTo(fecha);
            if (cmp == 0) {
                encontrado = medio;     // seguimos a la izquierda para hallar el primero
                derecha = medio - 1;
            } else if (cmp < 0) {
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }
        return encontrado;
    }

    /**
     * Busqueda binaria en la lista (cronologica) de UN municipio:
     * regresa el indice del ultimo registro con fecha <= la buscada, o -1.
     */
    public static int binariaUltimoHasta(List<RegistroClima> cronologica, LocalDate fecha) {
        pasos = 0;
        int izquierda = 0;
        int derecha = cronologica.size() - 1;
        int resultado = -1;
        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            pasos++;
            if (!cronologica.get(medio).getFecha().isAfter(fecha)) {
                resultado = medio;
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }
        return resultado;
    }

    /** Busqueda lineal / filtrado: recorre TODO el arreglo y junta los que cumplen la condicion. */
    public static ArrayList<RegistroClima> lineal(RegistroClima[] arreglo, Predicate<RegistroClima> condicion) {
        pasos = 0;
        ArrayList<RegistroClima> resultado = new ArrayList<>();
        for (RegistroClima r : arreglo) {
            pasos++;
            if (condicion.test(r)) {
                resultado.add(r);
            }
        }
        return resultado;
    }
}
