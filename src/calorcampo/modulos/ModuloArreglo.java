package calorcampo.modulos;

import calorcampo.algoritmos.Busqueda;
import calorcampo.algoritmos.Ordenamiento;
import calorcampo.datos.BaseDatos;
import calorcampo.modelo.RegistroClima;
import calorcampo.util.Consola;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * MODULO 1 - ARREGLO: registro historico con ordenamiento y busqueda.
 * El arreglo guarda los 5,151 registros. Se ordena una COPIA para no perder el orden original.
 */
public class ModuloArreglo {

    private final BaseDatos bd;

    public ModuloArreglo(BaseDatos bd) {
        this.bd = bd;
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("1. ARREGLO - Registro histórico (ordenamiento y búsqueda)");
            System.out.println("  1) Ver la base de datos cargada (paginada)");
            System.out.println("  2) QuickSort: días más calurosos (temp. máxima de mayor a menor)");
            System.out.println("  3) QuickSort: días más lluviosos (precipitación de mayor a menor)");
            System.out.println("  4) MergeSort por fecha + Búsqueda Binaria de una fecha");
            System.out.println("  5) Búsqueda lineal: días con temperatura máxima mayor a X °C");
            System.out.println("  6) Búsqueda lineal: días secos de un municipio en un mes");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 6);
            switch (op) {
                case 1: verBaseDatos(); break;
                case 2: ordenarPorTemperatura(); break;
                case 3: ordenarPorLluvia(); break;
                case 4: buscarPorFecha(); break;
                case 5: buscarTemperaturaMayor(); break;
                case 6: buscarDiasSecosMes(); break;
                default: return;
            }
        }
    }

    private void verBaseDatos() {
        RegistroClima[] r = bd.getRegistros();
        Consola.subtitulo("Base de datos cargada desde " + bd.getArchivo());
        System.out.println("Fuente: NASA POWER (power.larc.nasa.gov), datos diarios por coordenada");
        System.out.printf("Registros: %d | Municipios: %d | Periodo: %s a %s%n",
                r.length, bd.getMunicipiosOrdenados().length, bd.getFechaInicio(), bd.getFechaFin());
        int porPagina = 20;
        int paginas = (r.length + porPagina - 1) / porPagina;
        int pagina = 0;
        while (true) {
            System.out.printf("%nPágina %d de %d%n", pagina + 1, paginas);
            System.out.println("    #  " + RegistroClima.encabezado());
            for (int i = pagina * porPagina; i < Math.min(r.length, (pagina + 1) * porPagina); i++) {
                System.out.printf("%5d  %s%n", i, r[i].comoFila());
            }
            String t = Consola.leerTexto("[ENTER] siguiente, [a] anterior, [número] ir a página, [q] salir: ");
            if (t.equalsIgnoreCase("q")) return;
            if (t.equalsIgnoreCase("a")) {
                pagina = Math.max(0, pagina - 1);
            } else if (t.isEmpty()) {
                if (pagina < paginas - 1) pagina++;
            } else {
                try {
                    pagina = Math.max(0, Math.min(paginas - 1, Integer.parseInt(t) - 1));
                } catch (NumberFormatException ignored) {
                    // se queda en la misma pagina
                }
            }
        }
    }

    private void ordenarPorTemperatura() {
        RegistroClima[] copia = bd.getRegistros().clone();
        long t0 = System.nanoTime();
        Ordenamiento.quickSort(copia, Comparator.comparingDouble(RegistroClima::getTempMax).reversed());
        long t1 = System.nanoTime();
        int n = Consola.leerEntero("¿Cuántos días mostrar?", 1, copia.length, 15);
        Consola.subtitulo("Top " + n + " días más calurosos (QuickSort)");
        mostrarPrimeros(copia, n);
        imprimirEstadisticas("QuickSort", copia.length, t1 - t0);
    }

    private void ordenarPorLluvia() {
        RegistroClima[] copia = bd.getRegistros().clone();
        long t0 = System.nanoTime();
        Ordenamiento.quickSort(copia, Comparator.comparingDouble(RegistroClima::getPrecipitacion).reversed());
        long t1 = System.nanoTime();
        int n = Consola.leerEntero("¿Cuántos días mostrar?", 1, copia.length, 15);
        Consola.subtitulo("Top " + n + " días más lluviosos (QuickSort)");
        mostrarPrimeros(copia, n);
        imprimirEstadisticas("QuickSort", copia.length, t1 - t0);
    }

    private void buscarPorFecha() {
        RegistroClima[] copia = bd.getRegistros().clone();
        long t0 = System.nanoTime();
        // MergeSort es estable: primero por municipio y luego por fecha deja cada dia en orden alfabetico
        Ordenamiento.mergeSort(copia, Comparator.comparing(RegistroClima::getMunicipio));
        Ordenamiento.mergeSort(copia, Comparator.comparing(RegistroClima::getFecha));
        long t1 = System.nanoTime();
        imprimirEstadisticas("MergeSort (por fecha)", copia.length, t1 - t0);

        LocalDate f = Consola.leerFecha("Fecha a buscar", bd.getFechaInicio(), bd.getFechaFin(), LocalDate.of(2026, 4, 15));
        int i = Busqueda.binariaPorFecha(copia, f);
        int pasos = Busqueda.getPasos();
        if (i < 0) {
            System.out.println("No hay registros de esa fecha (la NASA no reportó datos completos ese día).");
            return;
        }
        Consola.subtitulo("Registros del " + f + " (Búsqueda Binaria)");
        System.out.println(RegistroClima.encabezado());
        int encontrados = 0;
        while (i < copia.length && copia[i].getFecha().equals(f)) {
            System.out.println(copia[i++].comoFila());
            encontrados++;
        }
        System.out.printf("%nEncontrados: %d registros. La búsqueda binaria revisó %d elementos;%n", encontrados, pasos);
        System.out.printf("una búsqueda lineal habría revisado los %d registros completos.%n", copia.length);
        Consola.pausa();
    }

    private void buscarTemperaturaMayor() {
        double x = Consola.leerDecimal("Temperatura máxima mayor a (°C)", 38.0);
        ArrayList<RegistroClima> res = Busqueda.lineal(bd.getRegistros(), r -> r.getTempMax() > x);
        Consola.subtitulo("Días con temperatura máxima > " + x + " °C (Búsqueda lineal)");
        System.out.println(RegistroClima.encabezado());
        int limite = Math.min(res.size(), 40);
        for (int i = 0; i < limite; i++) System.out.println(res.get(i).comoFila());
        if (res.size() > limite) System.out.println("... y " + (res.size() - limite) + " más.");
        System.out.printf("%nEncontrados: %d. Elementos revisados: %d (O(n)).%n", res.size(), Busqueda.getPasos());
        Consola.pausa();
    }

    private void buscarDiasSecosMes() {
        String m = Consola.elegirMunicipio(bd);
        int mes = Consola.leerEntero("Mes (1-" + bd.getFechaFin().getMonthValue() + ")", 1, bd.getFechaFin().getMonthValue(), 4);
        ArrayList<RegistroClima> res = Busqueda.lineal(bd.getRegistros(),
                r -> r.getMunicipio().equals(m) && r.getFecha().getMonthValue() == mes && r.esDiaSeco());
        Consola.subtitulo("Días secos (< 1 mm) en " + m + " durante el mes " + mes);
        System.out.println(RegistroClima.encabezado());
        for (RegistroClima r : res) System.out.println(r.comoFila());
        System.out.printf("%nDías secos: %d. Elementos revisados: %d (O(n)).%n", res.size(), Busqueda.getPasos());
        Consola.pausa();
    }

    private static void mostrarPrimeros(RegistroClima[] arr, int n) {
        System.out.println("  #  " + RegistroClima.encabezado());
        for (int i = 0; i < Math.min(n, arr.length); i++) {
            System.out.printf("%3d  %s%n", i + 1, arr[i].comoFila());
        }
    }

    private static void imprimirEstadisticas(String algoritmo, int n, long nanos) {
        double nLogN = n * (Math.log(n) / Math.log(2));
        System.out.printf("%n%s ordenó %d registros en %.2f ms con %,d comparaciones (n·log2 n ≈ %,.0f).%n",
                algoritmo, n, nanos / 1e6, Ordenamiento.getComparaciones(), nLogN);
        Consola.pausa();
    }
}
