package calorcampo.modulos;

import calorcampo.algoritmos.Ordenamiento;
import calorcampo.datos.BaseDatos;
import calorcampo.estructuras.ListaEnlazada;
import calorcampo.modelo.RegistroClima;
import calorcampo.util.Consola;

import java.util.function.Predicate;

/**
 * MODULO 3 - LISTA ENLAZADA: deteccion de rachas.
 * Una racha (de dias secos o calurosos) es una SECUENCIA de dias consecutivos cuyo largo
 * no se conoce de antemano: crece un nodo a la vez (agregarAlFinal en O(1)) y se recorre
 * de principio a fin. Por eso cada racha es una ListaEnlazada<RegistroClima>, y todas
 * las rachas de un municipio forman una ListaEnlazada de rachas.
 */
public class ModuloLista {

    private final BaseDatos bd;

    public ModuloLista(BaseDatos bd) {
        this.bd = bd;
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("3. LISTA ENLAZADA - Rachas de días secos y de calor");
            System.out.println("  1) Rachas de días secos de un municipio");
            System.out.println("  2) Rachas de días calurosos de un municipio");
            System.out.println("  3) Ver día por día la racha seca más larga de un municipio");
            System.out.println("  4) Ranking: racha seca más larga de cada municipio");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 4);
            switch (op) {
                case 1: listarRachas(true); break;
                case 2: listarRachas(false); break;
                case 3: detalleRachaMasLarga(); break;
                case 4: ranking(); break;
                default: return;
            }
        }
    }

    /** Recorre los dias en orden y agrupa en listas enlazadas los dias consecutivos que cumplen la condicion. */
    private ListaEnlazada<ListaEnlazada<RegistroClima>> detectarRachas(String municipio,
                                                                      Predicate<RegistroClima> condicion,
                                                                      int minimoDias) {
        ListaEnlazada<ListaEnlazada<RegistroClima>> rachas = new ListaEnlazada<>();
        ListaEnlazada<RegistroClima> actual = new ListaEnlazada<>();
        for (RegistroClima r : bd.registrosDe(municipio)) {
            if (condicion.test(r)) {
                actual.agregarAlFinal(r);
            } else {
                if (actual.tamanio() >= minimoDias) rachas.agregarAlFinal(actual);
                actual = new ListaEnlazada<>();
            }
        }
        if (actual.tamanio() >= minimoDias) rachas.agregarAlFinal(actual);
        return rachas;
    }

    private void listarRachas(boolean secas) {
        String m = Consola.elegirMunicipio(bd);
        int minimo = Consola.leerEntero("Duración mínima de la racha (días)", 1, 365, secas ? 7 : 3);
        Predicate<RegistroClima> cond = secas ? RegistroClima::esDiaSeco : bd::esDiaCaluroso;
        ListaEnlazada<ListaEnlazada<RegistroClima>> rachas = detectarRachas(m, cond, minimo);

        Consola.subtitulo((secas ? "Rachas secas (< 1 mm)" : String.format("Rachas de calor (TMax >= %.1f °C, percentil 90)",
                bd.getUmbralCalor(m))) + " en " + m);
        System.out.printf("%3s  %-10s  %-10s  %5s  %10s  %12s%n", "#", "Inicio", "Fin", "Días", "TMax prom", "Lluvia total");
        int i = 0;
        for (ListaEnlazada<RegistroClima> racha : rachas) {
            double sumaT = 0, lluvia = 0;
            for (RegistroClima r : racha) {
                sumaT += r.getTempMax();
                lluvia += r.getPrecipitacion();
            }
            System.out.printf("%3d  %-10s  %-10s  %5d  %10.1f  %10.1f mm%n", ++i,
                    racha.primero().getFecha(), racha.ultimo().getFecha(), racha.tamanio(),
                    sumaT / racha.tamanio(), lluvia);
        }
        if (rachas.estaVacia()) System.out.println("No hay rachas de " + minimo + " días o más.");
        else System.out.println("\nTotal de rachas encontradas: " + rachas.tamanio());
        Consola.pausa();
    }

    private ListaEnlazada<RegistroClima> rachaSecaMasLarga(String municipio) {
        ListaEnlazada<RegistroClima> mejor = null;
        for (ListaEnlazada<RegistroClima> racha : detectarRachas(municipio, RegistroClima::esDiaSeco, 1)) {
            if (mejor == null || racha.tamanio() > mejor.tamanio()) mejor = racha;
        }
        return mejor;
    }

    private void detalleRachaMasLarga() {
        String m = Consola.elegirMunicipio(bd);
        ListaEnlazada<RegistroClima> racha = rachaSecaMasLarga(m);
        if (racha == null) { System.out.println("Sin días secos."); return; }
        Consola.subtitulo("Racha seca más larga de " + m + ": " + racha.tamanio() + " días (recorrido nodo por nodo)");
        System.out.println("Nodo " + RegistroClima.encabezado());
        int i = 0;
        for (RegistroClima r : racha) {
            System.out.printf("%4d %s%n", ++i, r.comoFila());
        }
        Consola.pausa();
    }

    private void ranking() {
        String[] municipios = bd.getMunicipiosOrdenados();
        // Se guarda la racha mas larga de cada municipio en un arreglo para ordenarlo
        @SuppressWarnings({"unchecked", "rawtypes"})
        ListaEnlazada<RegistroClima>[] mejores = new ListaEnlazada[municipios.length];
        for (int i = 0; i < municipios.length; i++) mejores[i] = rachaSecaMasLarga(municipios[i]);
        Ordenamiento.mergeSort(mejores, (a, b) -> Integer.compare(b == null ? 0 : b.tamanio(), a == null ? 0 : a.tamanio()));

        Consola.subtitulo("Ranking de la racha seca más larga por municipio");
        System.out.printf("%3s  %-26s  %-10s  %-10s  %5s%n", "#", "Municipio", "Inicio", "Fin", "Días");
        for (int i = 0; i < mejores.length; i++) {
            ListaEnlazada<RegistroClima> r = mejores[i];
            if (r == null) continue;
            System.out.printf("%3d  %-26s  %-10s  %-10s  %5d%n", i + 1, r.primero().getMunicipio(),
                    r.primero().getFecha(), r.ultimo().getFecha(), r.tamanio());
        }
        Consola.pausa();
    }
}
