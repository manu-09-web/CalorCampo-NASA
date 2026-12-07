package calorcampo.modulos;

import calorcampo.algoritmos.Busqueda;
import calorcampo.datos.BaseDatos;
import calorcampo.modelo.RegistroClima;
import calorcampo.modelo.RiesgoMunicipio;
import calorcampo.util.Consola;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * MODULO 5 - COLA CON PRIORIDAD (PriorityQueue, monticulo binario).
 * Para una fecha se calcula el indice de riesgo de cada municipio (ultimos 14 dias) y se
 * insertan en una cola con prioridad ordenada de MAYOR a MENOR riesgo. Asi el municipio mas
 * critico siempre se atiende primero, sin importar en que orden se calculo.
 *  - offer / poll : O(log n)      - peek : O(1)
 *
 * Indice (0 a 100) = 40 * (dias secos / 14) + 35 * (dias calurosos / 14) + 25 * deficit de lluvia
 * deficit = 1 - lluvia de los 14 dias / lluvia normal de 14 dias del municipio (minimo 0)
 */
public class ModuloPrioridad {

    private static final int DIAS = 14;

    private final BaseDatos bd;
    private PriorityQueue<RiesgoMunicipio> cola = nuevaCola();
    private LocalDate fechaCalculo;

    public ModuloPrioridad(BaseDatos bd) {
        this.bd = bd;
    }

    private static PriorityQueue<RiesgoMunicipio> nuevaCola() {
        return new PriorityQueue<>(Comparator.comparingDouble(RiesgoMunicipio::getIndice).reversed());
    }

    public void ejecutar() {
        if (fechaCalculo == null) calcular(bd.getFechaFin());
        while (true) {
            Consola.titulo("5. COLA CON PRIORIDAD - Municipios en riesgo (el más crítico primero)");
            System.out.println("  Fecha analizada: " + fechaCalculo + " (últimos " + DIAS + " días) | En cola: " + cola.size());
            if (!cola.isEmpty()) System.out.println("  Más urgente (peek): " + cola.peek().getMunicipio()
                    + String.format(" - índice %.1f", cola.peek().getIndice()));
            System.out.println("  1) Calcular el riesgo para otra fecha");
            System.out.println("  2) Atender el municipio más urgente (poll)");
            System.out.println("  3) Ver el ranking completo de riesgo");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 3);
            switch (op) {
                case 1:
                    LocalDate f = Consola.leerFecha("Fecha", bd.getFechaInicio().plusDays(DIAS - 1), bd.getFechaFin(), LocalDate.of(2026, 4, 30));
                    calcular(f);
                    System.out.println("Se insertaron " + cola.size() + " municipios en la cola con prioridad.");
                    break;
                case 2: atender(); break;
                case 3: ranking(); break;
                default: return;
            }
        }
    }

    private void calcular(LocalDate fecha) {
        fechaCalculo = fecha;
        cola = nuevaCola();
        for (String m : bd.getMunicipiosOrdenados()) {
            ArrayList<RegistroClima> datos = bd.registrosDe(m);
            int fin = Busqueda.binariaUltimoHasta(datos, fecha);
            if (fin < 0) continue;

            double lluviaTotal = 0;
            for (RegistroClima r : datos) lluviaTotal += r.getPrecipitacion();
            double normal14 = lluviaTotal / datos.size() * DIAS;

            int secos = 0, calurosos = 0, n = 0;
            double lluvia14 = 0;
            for (int k = fin; k >= 0 && n < DIAS; k--, n++) {
                RegistroClima r = datos.get(k);
                if (r.esDiaSeco()) secos++;
                if (bd.esDiaCaluroso(r)) calurosos++;
                lluvia14 += r.getPrecipitacion();
            }
            double deficit = normal14 > 0 ? Math.max(0, 1 - lluvia14 / normal14) : 0;
            double indice = 40.0 * secos / DIAS + 35.0 * calurosos / DIAS + 25.0 * deficit;

            RegistroClima ref = datos.get(fin);
            cola.offer(new RiesgoMunicipio(m, ref.getRegion(), ref.getCultivo(), fecha,
                    indice, secos, calurosos, lluvia14, normal14));
        }
    }

    private void atender() {
        RiesgoMunicipio r = cola.poll();
        if (r == null) {
            System.out.println("Ya se atendieron todos los municipios.");
            return;
        }
        System.out.println("\nAtendiendo: " + r);
        String accion;
        switch (r.nivel()) {
            case "ALTO": accion = "Priorizar apoyo de riego y avisar a productores de " + r.getCultivo() + "."; break;
            case "MEDIO": accion = "Monitorear y preparar riego de auxilio."; break;
            default: accion = "Sin acción urgente."; break;
        }
        System.out.println("Acción sugerida: " + accion);
        System.out.println("Quedan " + cola.size() + " municipios en la cola.");
        Consola.pausa();
    }

    private void ranking() {
        // Se copia la cola para no perder los datos: poll() siempre saca el de mayor riesgo
        PriorityQueue<RiesgoMunicipio> copia = new PriorityQueue<>(cola);
        Consola.subtitulo("Ranking de riesgo al " + fechaCalculo + " (orden de salida de la cola)");
        System.out.printf("%3s  %-26s %-5s %6s  %-5s  %5s  %5s  %s%n", "#", "Municipio", "Cult.", "Índice", "Nivel",
                "Secos", "Calor", "Lluvia 14d / normal");
        int i = 0;
        while (!copia.isEmpty()) {
            System.out.printf("%3d  %s%n", ++i, copia.poll());
        }
        if (i == 0) System.out.println("La cola está vacía. Calcula una fecha primero.");
        Consola.pausa();
    }
}
