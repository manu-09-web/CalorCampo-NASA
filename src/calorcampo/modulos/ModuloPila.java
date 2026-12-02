package calorcampo.modulos;

import calorcampo.algoritmos.Ordenamiento;
import calorcampo.datos.BaseDatos;
import calorcampo.estructuras.Pila;
import calorcampo.modelo.Alerta;
import calorcampo.modelo.RegistroClima;
import calorcampo.util.Consola;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * MODULO 2 - PILA (Stack): panel de "Alertas Recientes".
 * Se recorren los datos de cada municipio dia por dia y se generan alertas de:
 *  - OLA DE CALOR  : 3 o mas dias seguidos con temp. maxima >= percentil 90 del municipio.
 *  - RACHA SECA    : cada 10 dias seguidos sin lluvia (< 1 mm).
 *  - LLUVIA INTENSA: 50 mm o mas en un dia (riesgo de encharcamiento / erosion).
 * Las alertas se apilan en orden cronologico, asi la CIMA siempre es la mas reciente (LIFO).
 */
public class ModuloPila {

    private final BaseDatos bd;
    private final Pila<Alerta> alertas = new Pila<>();

    public ModuloPila(BaseDatos bd) {
        this.bd = bd;
        generarAlertas();
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("2. PILA - Alertas recientes (LIFO)");
            System.out.println("  Alertas en la pila: " + alertas.tamanio()
                    + (alertas.estaVacia() ? "" : "   | Cima: " + alertas.peek().getFecha() + " " + alertas.peek().getMunicipio()));
            System.out.println("  1) Ver las N alertas más recientes (sin sacarlas)");
            System.out.println("  2) Atender la alerta más reciente (pop)");
            System.out.println("  3) Ver alertas recientes de un municipio");
            System.out.println("  4) Registrar una alerta manual (push)");
            System.out.println("  5) Volver a generar las alertas desde los datos");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 5);
            switch (op) {
                case 1: verRecientes(); break;
                case 2: atender(); break;
                case 3: verPorMunicipio(); break;
                case 4: registrarManual(); break;
                case 5: generarAlertas(); System.out.println("Pila regenerada: " + alertas.tamanio() + " alertas."); break;
                default: return;
            }
        }
    }

    private void generarAlertas() {
        alertas.vaciar();
        ArrayList<Alerta> temporales = new ArrayList<>();
        for (String m : bd.getMunicipiosOrdenados()) {
            int rachaSeca = 0;
            int rachaCalor = 0;
            for (RegistroClima r : bd.registrosDe(m)) {
                rachaSeca = r.esDiaSeco() ? rachaSeca + 1 : 0;
                rachaCalor = bd.esDiaCaluroso(r) ? rachaCalor + 1 : 0;

                if (rachaSeca > 0 && rachaSeca % 10 == 0) {
                    String nivel = rachaSeca >= 30 ? "ALTO" : (rachaSeca >= 20 ? "MEDIO" : "BAJO");
                    temporales.add(new Alerta(r.getFecha(), m, "RACHA SECA", nivel,
                            rachaSeca + " días seguidos sin lluvia. Considerar riego."));
                }
                if (rachaCalor == 3 || (rachaCalor > 3 && rachaCalor % 5 == 0)) {
                    String nivel = rachaCalor >= 5 ? "ALTO" : "MEDIO";
                    temporales.add(new Alerta(r.getFecha(), m, "OLA DE CALOR", nivel,
                            String.format("%d días con TMax >= %.1f °C (hoy %.1f °C). Regar temprano o al atardecer.",
                                    rachaCalor, bd.getUmbralCalor(m), r.getTempMax())));
                }
                if (r.getPrecipitacion() >= 50) {
                    temporales.add(new Alerta(r.getFecha(), m, "LLUVIA INTENSA", "MEDIO",
                            String.format("%.1f mm en un día. Revisar drenaje y erosión.", r.getPrecipitacion())));
                }
            }
        }
        // Se ordenan por fecha (MergeSort estable) y se apilan: la ultima en entrar queda en la cima
        Alerta[] arr = temporales.toArray(new Alerta[0]);
        Ordenamiento.mergeSort(arr, Comparator.comparing(Alerta::getFecha));
        for (Alerta a : arr) alertas.push(a);
    }

    private void verRecientes() {
        if (alertas.estaVacia()) { System.out.println("No hay alertas."); return; }
        int n = Consola.leerEntero("¿Cuántas alertas mostrar?", 1, alertas.tamanio(), 10);
        Consola.subtitulo("Últimas " + n + " alertas (de la cima hacia abajo)");
        int i = 0;
        for (Alerta a : alertas) {
            if (i++ >= n) break;
            System.out.printf("%3d. %s%n", i, a);
        }
        Consola.pausa();
    }

    private void atender() {
        if (alertas.estaVacia()) { System.out.println("No hay alertas por atender."); return; }
        Alerta a = alertas.pop();
        System.out.println("\nAtendiendo (pop): " + a);
        System.out.println("Quedan " + alertas.tamanio() + " alertas en la pila.");
        if (!alertas.estaVacia()) System.out.println("Nueva cima: " + alertas.peek());
        Consola.pausa();
    }

    private void verPorMunicipio() {
        String m = Consola.elegirMunicipio(bd);
        int n = Consola.leerEntero("¿Cuántas alertas mostrar?", 1, 1000, 10);
        Consola.subtitulo("Alertas recientes de " + m);
        int i = 0;
        for (Alerta a : alertas) {
            if (a.getMunicipio().equals(m)) {
                System.out.printf("%3d. %s%n", ++i, a);
                if (i >= n) break;
            }
        }
        if (i == 0) System.out.println("Sin alertas para este municipio.");
        Consola.pausa();
    }

    private void registrarManual() {
        String m = Consola.elegirMunicipio(bd);
        String detalle = Consola.leerTexto("Descripción de la alerta: ");
        Alerta a = new Alerta(bd.getFechaFin(), m, "MANUAL", "MEDIO", detalle);
        alertas.push(a);
        System.out.println("Alerta apilada. Ahora está en la cima: " + alertas.peek());
        Consola.pausa();
    }
}
