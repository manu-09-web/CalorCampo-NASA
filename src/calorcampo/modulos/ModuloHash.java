package calorcampo.modulos;

import calorcampo.datos.BaseDatos;
import calorcampo.modelo.RegistroClima;
import calorcampo.util.Consola;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * MODULO 7 - DICCIONARIO DE LOCALIZACION (HashMap).
 *  - porMunicipio : clave = municipio, valor = lista de sus registros  -> consulta O(1)
 *  - porMunicipioFecha : clave = "municipio|fecha", valor = el registro de ese dia -> O(1)
 * Sin el HashMap, encontrar los datos de un municipio exige recorrer los 5,151 registros (O(n)).
 */
public class ModuloHash {

    private final BaseDatos bd;
    private final HashMap<String, RegistroClima> porMunicipioFecha = new HashMap<>();

    public ModuloHash(BaseDatos bd) {
        this.bd = bd;
        for (RegistroClima r : bd.getRegistros()) {
            porMunicipioFecha.put(claveDia(r.getMunicipio(), r.getFecha()), r);
        }
    }

    private static String claveDia(String municipio, LocalDate fecha) {
        return BaseDatos.clave(municipio) + "|" + fecha;
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("7. HASHMAP - Diccionario de localización");
            System.out.println("  1) Consultar un municipio (resumen y últimos 7 días)");
            System.out.println("  2) Consultar un municipio en una fecha exacta");
            System.out.println("  3) Recomendación para el agricultor (último dato disponible)");
            System.out.println("  4) Ver todas las claves del diccionario");
            System.out.println("  5) Comparar: HashMap O(1) vs búsqueda lineal O(n)");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 5);
            switch (op) {
                case 1: consultarMunicipio(); break;
                case 2: consultarFecha(); break;
                case 3: recomendacion(); break;
                case 4: verClaves(); break;
                case 5: comparar(); break;
                default: return;
            }
        }
    }

    private void consultarMunicipio() {
        String m = Consola.leerTexto("Escribe el municipio (ej. Tonala, comitan, TAPACHULA): ");
        long t0 = System.nanoTime();
        ArrayList<RegistroClima> lista = bd.registrosDe(m);          // O(1)
        long t1 = System.nanoTime();
        if (lista == null) {
            System.out.println("La clave \"" + BaseDatos.clave(m) + "\" no está en el diccionario.");
            return;
        }
        RegistroClima primero = lista.get(0);
        double sumaT = 0, lluvia = 0, tMax = -100;
        int secos = 0;
        for (RegistroClima r : lista) {
            sumaT += r.getTempMax();
            lluvia += r.getPrecipitacion();
            if (r.esDiaSeco()) secos++;
            tMax = Math.max(tMax, r.getTempMax());
        }
        Consola.subtitulo(primero.getMunicipio() + " (clave \"" + BaseDatos.clave(m) + "\", encontrada en "
                + String.format("%.3f", (t1 - t0) / 1e6) + " ms)");
        System.out.printf("Región: %s | Cultivo principal: %s | Coordenadas: %.3f, %.3f%n",
                primero.getRegion(), primero.getCultivo(), primero.getLatitud(), primero.getLongitud());
        System.out.printf("Registros: %d | TMax promedio: %.1f °C | TMax récord: %.1f °C | Umbral de calor (p90): %.1f °C%n",
                lista.size(), sumaT / lista.size(), tMax, bd.getUmbralCalor(m));
        System.out.printf("Lluvia acumulada: %.0f mm | Días secos: %d (%.0f%%)%n", lluvia, secos, 100.0 * secos / lista.size());
        System.out.println("\nÚltimos 7 días:");
        System.out.println(RegistroClima.encabezado());
        for (int i = Math.max(0, lista.size() - 7); i < lista.size(); i++) System.out.println(lista.get(i).comoFila());
        Consola.pausa();
    }

    private void consultarFecha() {
        String m = Consola.elegirMunicipio(bd);
        LocalDate f = Consola.leerFecha("Fecha", bd.getFechaInicio(), bd.getFechaFin(), LocalDate.of(2026, 4, 15));
        RegistroClima r = porMunicipioFecha.get(claveDia(m, f));    // O(1)
        if (r == null) {
            System.out.println("No hay dato de NASA POWER para " + m + " el " + f + ".");
        } else {
            System.out.println("\nClave buscada: \"" + claveDia(m, f) + "\"");
            System.out.println(RegistroClima.encabezado());
            System.out.println(r.comoFila());
            System.out.println(r.esDiaSeco() ? "Día SECO." : "Día con lluvia.");
            if (bd.esDiaCaluroso(r)) System.out.println("Día CALUROSO para este municipio (>= percentil 90).");
        }
        Consola.pausa();
    }

    private void recomendacion() {
        String m = Consola.elegirMunicipio(bd);
        ArrayList<RegistroClima> lista = bd.registrosDe(m);
        RegistroClima ultimo = lista.get(lista.size() - 1);
        double lluvia7 = 0, t7 = 0, lluvia30 = 0;
        int calurosos7 = 0;
        for (int i = lista.size() - 1, n = 0; i >= 0 && n < 30; i--, n++) {
            RegistroClima r = lista.get(i);
            lluvia30 += r.getPrecipitacion();
            if (n < 7) {
                lluvia7 += r.getPrecipitacion();
                t7 += r.getTempMax();
                if (bd.esDiaCaluroso(r)) calurosos7++;
            }
        }
        t7 /= 7;
        Consola.subtitulo("Recomendación para productores de " + ultimo.getCultivo() + " en " + m + " (al " + ultimo.getFecha() + ")");
        System.out.printf("Lluvia últimos 7 días: %.1f mm | últimos 30 días: %.1f mm%n", lluvia7, lluvia30);
        System.out.printf("TMax promedio 7 días: %.1f °C | días calurosos: %d de 7%n", t7, calurosos7);
        System.out.println("\n>> " + ModuloCola.recomendar(lluvia7, t7, bd.getUmbralCalor(m)));
        if (calurosos7 >= 3) System.out.println(">> Ola de calor: regar temprano o al atardecer y proteger con sombra/mulch.");
        if (ultimo.getCultivo().equalsIgnoreCase("Cafe") && t7 > 30) {
            System.out.println(">> Café: temperaturas arriba de 30 °C afectan la floración; mantener sombra en el cafetal.");
        }
        System.out.println("\n(Herramienta de apoyo: no sustituye el criterio del productor ni de técnicos agrícolas.)");
        Consola.pausa();
    }

    private void verClaves() {
        Consola.subtitulo("Claves del diccionario porMunicipio (" + bd.getPorMunicipio().size() + " claves)");
        for (String clave : bd.getPorMunicipio().keySet()) {
            System.out.printf("  %-28s -> %d registros   (hashCode %d, cubeta aprox. %d)%n", clave,
                    bd.getPorMunicipio().get(clave).size(), clave.hashCode(), (clave.hashCode() & 0x7fffffff) % 32);
        }
        System.out.println("\nEl orden de las claves lo decide la función hash, no el alfabeto.");
        System.out.println("Diccionario porMunicipioFecha: " + porMunicipioFecha.size() + " claves.");
        Consola.pausa();
    }

    private void comparar() {
        String m = Consola.elegirMunicipio(bd);
        RegistroClima[] arreglo = bd.getRegistros();

        long t0 = System.nanoTime();
        int revisados = 0;
        ArrayList<RegistroClima> lineal = new ArrayList<>();
        for (RegistroClima r : arreglo) {
            revisados++;
            if (r.getMunicipio().equals(m)) lineal.add(r);
        }
        long t1 = System.nanoTime();
        ArrayList<RegistroClima> hash = bd.registrosDe(m);
        long t2 = System.nanoTime();

        Consola.subtitulo("Buscar todos los registros de " + m);
        System.out.printf("Búsqueda lineal en el arreglo: %d registros revisados, %d encontrados, %.3f ms  -> O(n)%n",
                revisados, lineal.size(), (t1 - t0) / 1e6);
        System.out.printf("HashMap.get(\"%s\"): 1 cálculo de hash, %d encontrados, %.3f ms  -> O(1)%n",
                BaseDatos.clave(m), hash.size(), (t2 - t1) / 1e6);
        Consola.pausa();
    }
}
