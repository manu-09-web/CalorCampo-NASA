package calorcampo.algoritmos;

import java.util.Comparator;

/**
 * Algoritmos de ordenamiento implementados a mano sobre arreglos.
 *  - QuickSort : O(n log n) promedio, O(log n) memoria extra. No es estable.
 *  - MergeSort : O(n log n) siempre, O(n) memoria extra. Es ESTABLE (respeta el orden previo
 *                de los empates), por eso se usa para ordenar por fecha.
 * Ambos cuentan las comparaciones realizadas para el reporte de eficiencia (Big O).
 */
public final class Ordenamiento {

    private static long comparaciones;

    private Ordenamiento() { }

    public static long getComparaciones() {
        return comparaciones;
    }

    // ------------------------------------------------------------------ QuickSort

    public static <T> void quickSort(T[] arreglo, Comparator<? super T> criterio) {
        comparaciones = 0;
        quickSort(arreglo, 0, arreglo.length - 1, criterio);
    }

    private static <T> void quickSort(T[] a, int inicio, int fin, Comparator<? super T> c) {
        // Se recursa sobre la parte mas chica y se itera sobre la grande: la pila de llamadas
        // nunca pasa de O(log n) aunque el arreglo tenga muchos valores repetidos.
        while (inicio < fin) {
            int p = particion(a, inicio, fin, c);
            if (p - inicio < fin - p) {
                quickSort(a, inicio, p - 1, c);
                inicio = p + 1;
            } else {
                quickSort(a, p + 1, fin, c);
                fin = p - 1;
            }
        }
    }

    /** Particion de Lomuto con pivote "mediana de tres" para evitar el peor caso O(n^2). */
    private static <T> int particion(T[] a, int inicio, int fin, Comparator<? super T> c) {
        int medio = inicio + (fin - inicio) / 2;
        if (comparar(a[medio], a[inicio], c) < 0) intercambiar(a, medio, inicio);
        if (comparar(a[fin], a[inicio], c) < 0) intercambiar(a, fin, inicio);
        if (comparar(a[medio], a[fin], c) < 0) intercambiar(a, medio, fin);
        T pivote = a[fin];

        int i = inicio - 1;
        for (int j = inicio; j < fin; j++) {
            if (comparar(a[j], pivote, c) <= 0) {
                i++;
                intercambiar(a, i, j);
            }
        }
        intercambiar(a, i + 1, fin);
        return i + 1;
    }

    // ------------------------------------------------------------------ MergeSort

    public static <T> void mergeSort(T[] arreglo, Comparator<? super T> criterio) {
        comparaciones = 0;
        if (arreglo.length < 2) return;
        T[] auxiliar = arreglo.clone();
        mergeSort(arreglo, auxiliar, 0, arreglo.length - 1, criterio);
    }

    private static <T> void mergeSort(T[] a, T[] aux, int inicio, int fin, Comparator<? super T> c) {
        if (inicio >= fin) return;
        int medio = inicio + (fin - inicio) / 2;
        mergeSort(a, aux, inicio, medio, c);
        mergeSort(a, aux, medio + 1, fin, c);
        mezclar(a, aux, inicio, medio, fin, c);
    }

    private static <T> void mezclar(T[] a, T[] aux, int inicio, int medio, int fin, Comparator<? super T> c) {
        System.arraycopy(a, inicio, aux, inicio, fin - inicio + 1);
        int i = inicio;
        int j = medio + 1;
        for (int k = inicio; k <= fin; k++) {
            if (i > medio) {
                a[k] = aux[j++];
            } else if (j > fin) {
                a[k] = aux[i++];
            } else if (comparar(aux[j], aux[i], c) < 0) {   // estricto: mantiene estabilidad
                a[k] = aux[j++];
            } else {
                a[k] = aux[i++];
            }
        }
    }

    // ------------------------------------------------------------------ utilidades

    private static <T> int comparar(T x, T y, Comparator<? super T> c) {
        comparaciones++;
        return c.compare(x, y);
    }

    private static <T> void intercambiar(T[] a, int i, int j) {
        T temporal = a[i];
        a[i] = a[j];
        a[j] = temporal;
    }
}
