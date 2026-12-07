package calorcampo.modulos;

import calorcampo.algoritmos.Busqueda;
import calorcampo.datos.BaseDatos;
import calorcampo.modelo.RegistroClima;
import calorcampo.modelo.ReporteAgricultor;
import calorcampo.util.Consola;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;

/**
 * MODULO 4 - COLA (Queue, con ArrayDeque). Dos usos FIFO:
 *  a) Ventana deslizante de 7 dias: entra el dia nuevo por el final y sale el mas viejo por
 *     el frente. Cada paso es O(1) y la lluvia acumulada se actualiza sin volver a sumar todo.
 *  b) Reportes de agricultores: se atienden en estricto orden de llegada.
 */
public class ModuloCola {

    private static final int TAMANIO_VENTANA = 7;

    private final BaseDatos bd;
    private final ArrayDeque<ReporteAgricultor> reportes = new ArrayDeque<>();
    private int siguienteNumero = 1;

    public ModuloCola(BaseDatos bd) {
        this.bd = bd;
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("4. COLA - Ventana de 7 días y reportes de agricultores (FIFO)");
            System.out.println("  Reportes en espera: " + reportes.size());
            System.out.println("  1) Ventana deslizante de 7 días: ¿cuándo regar o sembrar?");
            System.out.println("  2) Recibir reporte de daño de un agricultor (encolar)");
            System.out.println("  3) Atender el siguiente reporte (desencolar)");
            System.out.println("  4) Ver reportes en espera");
            System.out.println("  5) Cargar reportes de ejemplo (simulados)");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 5);
            switch (op) {
                case 1: ventanaDeslizante(); break;
                case 2: recibirReporte(); break;
                case 3: atenderReporte(); break;
                case 4: verPendientes(); break;
                case 5: cargarEjemplos(); break;
                default: return;
            }
        }
    }

    // ------------------------------------------------------------------ a) ventana deslizante

    private void ventanaDeslizante() {
        String m = Consola.elegirMunicipio(bd);
        ArrayList<RegistroClima> datos = bd.registrosDe(m);
        LocalDate desde = Consola.leerFecha("Desde", bd.getFechaInicio(), bd.getFechaFin(), LocalDate.of(2026, 5, 1));
        LocalDate hasta = Consola.leerFecha("Hasta", desde, bd.getFechaFin(), desde.plusDays(45).isAfter(bd.getFechaFin()) ? bd.getFechaFin() : desde.plusDays(45));
        double umbral = bd.getUmbralCalor(m);

        ArrayDeque<RegistroClima> ventana = new ArrayDeque<>();
        double lluvia7 = 0;
        double sumaTMax7 = 0;
        int dias = 0, regar = 0, sembrar = 0;

        Consola.subtitulo("Ventana de " + TAMANIO_VENTANA + " días en " + m + " (" + datos.get(0).getCultivo() + ")");
        System.out.printf("%-10s %7s %9s %11s  %s%n", "Fecha", "Lluvia", "Lluvia 7d", "TMax prom7", "Recomendación");
        for (RegistroClima r : datos) {
            if (r.getFecha().isAfter(hasta)) break;
            ventana.offer(r);                                   // entra el dia nuevo (final)
            lluvia7 += r.getPrecipitacion();
            sumaTMax7 += r.getTempMax();
            if (ventana.size() > TAMANIO_VENTANA) {
                RegistroClima sale = ventana.poll();            // sale el dia mas viejo (frente)
                lluvia7 -= sale.getPrecipitacion();
                sumaTMax7 -= sale.getTempMax();
            }
            if (r.getFecha().isBefore(desde) || ventana.size() < TAMANIO_VENTANA) continue;

            double tProm = sumaTMax7 / ventana.size();
            String rec = recomendar(lluvia7, tProm, umbral);
            if (rec.startsWith("REGAR")) regar++;
            if (rec.startsWith("SEMBRAR")) sembrar++;
            dias++;
            System.out.printf("%-10s %6.1f %8.1f %10.1f   %s%n", r.getFecha(), r.getPrecipitacion(),
                    Math.max(0, lluvia7), tProm, rec);
        }
        System.out.printf("%nDías analizados: %d | Días para regar: %d | Días buenos para sembrar: %d%n", dias, regar, sembrar);
        System.out.printf("Umbral de calor de %s: %.1f °C (percentil 90 de su TMax).%n", m, umbral);
        Consola.pausa();
    }

    /** Reglas sencillas de apoyo: no sustituyen el criterio del agricultor. */
    static String recomendar(double lluvia7, double tMaxProm7, double umbralCalor) {
        if (lluvia7 < 5 && tMaxProm7 >= umbralCalor - 1.5) return "REGAR URGENTE (seco y muy caluroso)";
        if (lluvia7 < 5) return "REGAR (casi sin lluvia en 7 días)";
        if (lluvia7 > 150) return "EXCESO DE LLUVIA (no sembrar, revisar drenaje)";
        if (lluvia7 >= 25) return "SEMBRAR (suelo con humedad suficiente)";
        return "Normal (vigilar)";
    }

    // ------------------------------------------------------------------ b) reportes de agricultores

    private void recibirReporte() {
        String productor = Consola.leerTexto("Nombre del productor: ");
        String m = Consola.elegirMunicipio(bd);
        String cultivo = bd.registrosDe(m).get(0).getCultivo();
        String c = Consola.leerTexto("Cultivo [" + cultivo + "]: ");
        if (!c.isEmpty()) cultivo = c;
        String danio = Consola.leerTexto("Daño observado: ");
        ReporteAgricultor rep = new ReporteAgricultor(siguienteNumero++, productor, m, cultivo, danio);
        reportes.offer(rep);
        System.out.println("Encolado: " + rep);
        System.out.println("Posición en la fila: " + reportes.size());
        Consola.pausa();
    }

    private void atenderReporte() {
        ReporteAgricultor rep = reportes.poll();
        if (rep == null) {
            System.out.println("No hay reportes en espera.");
            return;
        }
        System.out.println("\nAtendiendo (primero en llegar):");
        System.out.println("  " + rep);
        ArrayList<RegistroClima> datos = bd.registrosDe(rep.getMunicipio());
        int i = Busqueda.binariaUltimoHasta(datos, bd.getFechaFin());
        double lluvia7 = 0, t7 = 0;
        int n = 0;
        for (int k = i; k >= 0 && n < TAMANIO_VENTANA; k--, n++) {
            lluvia7 += datos.get(k).getPrecipitacion();
            t7 += datos.get(k).getTempMax();
        }
        System.out.printf("Clima NASA últimos 7 días en %s: lluvia %.1f mm, TMax promedio %.1f °C%n",
                rep.getMunicipio(), lluvia7, t7 / n);
        System.out.println("Sugerencia: " + recomendar(lluvia7, t7 / n, bd.getUmbralCalor(rep.getMunicipio())));
        System.out.println("Reportes restantes: " + reportes.size());
        Consola.pausa();
    }

    private void verPendientes() {
        Consola.subtitulo("Reportes en espera (frente -> final)");
        if (reportes.isEmpty()) System.out.println("La cola está vacía.");
        int pos = 1;
        for (ReporteAgricultor r : reportes) System.out.printf("%2d. %s%n", pos++, r);
        Consola.pausa();
    }

    private void cargarEjemplos() {
        String[][] ejemplos = {
                {"Productor 1 (simulado)", "Tonala", "Maiz", "Milpa marchita por falta de lluvia"},
                {"Productor 2 (simulado)", "Tapachula", "Cafe", "Caída de flor por calor"},
                {"Productor 3 (simulado)", "Villaflores", "Maiz", "Retraso en la siembra, suelo seco"},
                {"Productor 4 (simulado)", "Palenque", "Maiz", "Hojas enrolladas por estrés térmico"},
                {"Productor 5 (simulado)", "Comitan", "Maiz", "Encharcamiento tras lluvia fuerte"},
        };
        for (String[] e : ejemplos) {
            reportes.offer(new ReporteAgricultor(siguienteNumero++, e[0], e[1], e[2], e[3]));
        }
        System.out.println("Se encolaron " + ejemplos.length + " reportes simulados. En espera: " + reportes.size());
        Consola.pausa();
    }
}
