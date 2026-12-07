package calorcampo.modulos;

import calorcampo.datos.BaseDatos;
import calorcampo.estructuras.ArbolBST;
import calorcampo.modelo.RegistroClima;
import calorcampo.util.Consola;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * MODULO 6 - ARBOL BINARIO DE BUSQUEDA: jerarquia geografica Region -> Municipio.
 * Un BST de REGIONES (clave = nombre de la region). Cada nodo-region guarda a su vez un
 * BST de MUNICIPIOS. Es el equivalente a "Estado -> Municipio" del ejemplo de sismos.
 *  - In-Order   : listado alfabetico de regiones y municipios.
 *  - Post-Order : primero se calculan los promedios de cada municipio (hijos) y despues
 *                 el de la region (padre): "desde el municipio hacia la region".
 */
public class ModuloArbol {

    /** Datos de un municipio (hoja de la jerarquia). */
    static class DatosMunicipio {
        final String nombre;
        final String cultivo;
        final ArrayList<RegistroClima> registros;
        double tMaxPromedio;
        double lluviaTotal;
        int diasSecos;

        DatosMunicipio(String nombre, String cultivo, ArrayList<RegistroClima> registros) {
            this.nombre = nombre;
            this.cultivo = cultivo;
            this.registros = registros;
        }
    }

    /** Datos de una region: contiene su propio BST de municipios. */
    static class DatosRegion {
        final String nombre;
        final ArbolBST<DatosMunicipio> municipios = new ArbolBST<>();
        double tMaxPromedio;
        double lluviaPromedio;
        int diasSecosPromedio;

        DatosRegion(String nombre) {
            this.nombre = nombre;
        }
    }

    private final BaseDatos bd;
    private final ArbolBST<DatosRegion> regiones = new ArbolBST<>();

    public ModuloArbol(BaseDatos bd) {
        this.bd = bd;
        construir();
    }

    /** Inserta regiones y municipios en el orden en que aparecen en el CSV. */
    private void construir() {
        HashSet<String> vistos = new HashSet<>();
        for (RegistroClima r : bd.getRegistros()) {
            if (!vistos.add(r.getMunicipio())) continue;
            DatosRegion region = regiones.buscar(r.getRegion());
            if (region == null) {
                region = new DatosRegion(r.getRegion());
                regiones.insertar(r.getRegion(), region);
            }
            region.municipios.insertar(r.getMunicipio(),
                    new DatosMunicipio(r.getMunicipio(), r.getCultivo(), bd.registrosDe(r.getMunicipio())));
        }
        calcularPromediosPostOrder(false);
    }

    public void ejecutar() {
        while (true) {
            Consola.titulo("6. ÁRBOL BST - Jerarquía Región -> Municipio");
            System.out.printf("  Regiones: %d | Altura del árbol de regiones: %d%n", regiones.tamanio(), regiones.altura());
            System.out.println("  1) Recorrido In-Order: listado alfabético de zonas");
            System.out.println("  2) Recorrido Post-Order: promedios por región (municipio -> región)");
            System.out.println("  3) Ver la rama de una región");
            System.out.println("  4) Ver la forma del árbol y recorrido Pre-Order");
            System.out.println("  0) Regresar");
            int op = Consola.leerEntero("Opción: ", 0, 4);
            switch (op) {
                case 1: inOrder(); break;
                case 2: calcularPromediosPostOrder(true); Consola.pausa(); break;
                case 3: rama(); break;
                case 4: forma(); break;
                default: return;
            }
        }
    }

    private void inOrder() {
        Consola.subtitulo("In-Order: regiones y municipios en orden alfabético");
        final int[] contador = {0};
        regiones.inOrder((clave, region, nivel) -> {
            System.out.printf("%n%s  (T. máx. prom. %.1f °C, lluvia prom. %.0f mm)%n",
                    clave.toUpperCase(), region.tMaxPromedio, region.lluviaPromedio);
            region.municipios.inOrder((cm, m, n2) -> {
                contador[0]++;
                System.out.printf("   %2d. %-28s %-5s T. máx. prom. %.1f °C | lluvia %.0f mm | días secos %d%n",
                        contador[0], cm, m.cultivo, m.tMaxPromedio, m.lluviaTotal, m.diasSecos);
            });
        });
        Consola.pausa();
    }

    /**
     * Post-Order sobre el arbol de regiones y, dentro de cada region, Post-Order sobre sus municipios:
     * los municipios (hijos) se calculan antes que su region (padre).
     */
    private void calcularPromediosPostOrder(boolean mostrar) {
        if (mostrar) Consola.subtitulo("Post-Order: cálculo de promedios desde el municipio hacia la región");
        final int[] paso = {0};
        regiones.postOrder((clave, region, nivel) -> {
            final double[] suma = new double[3];   // tMax, lluvia, diasSecos
            final int[] cuantos = {0};
            region.municipios.postOrder((cm, m, n2) -> {
                double t = 0, ll = 0;
                int secos = 0;
                for (RegistroClima r : m.registros) {
                    t += r.getTempMax();
                    ll += r.getPrecipitacion();
                    if (r.esDiaSeco()) secos++;
                }
                m.tMaxPromedio = t / m.registros.size();
                m.lluviaTotal = ll;
                m.diasSecos = secos;
                suma[0] += m.tMaxPromedio;
                suma[1] += m.lluviaTotal;
                suma[2] += m.diasSecos;
                cuantos[0]++;
                if (mostrar) System.out.printf("%3d. visita municipio %-28s T. máx. %.1f °C | lluvia %.0f mm%n",
                        ++paso[0], cm, m.tMaxPromedio, m.lluviaTotal);
            });
            region.tMaxPromedio = suma[0] / cuantos[0];
            region.lluviaPromedio = suma[1] / cuantos[0];
            region.diasSecosPromedio = (int) Math.round(suma[2] / cuantos[0]);
            if (mostrar) System.out.printf("%3d. => REGIÓN %-24s T. máx. prom. %.1f °C | lluvia prom. %.0f mm | días secos prom. %d%n%n",
                    ++paso[0], clave.toUpperCase(), region.tMaxPromedio, region.lluviaPromedio, region.diasSecosPromedio);
        });
    }

    private void rama() {
        Consola.subtitulo("Regiones disponibles");
        regiones.inOrder((clave, region, nivel) -> System.out.println("  - " + clave));
        String nombre = Consola.leerTexto("Nombre de la región: ");
        DatosRegion region = regiones.buscar(nombre);
        if (region == null) {
            System.out.println("No existe la región \"" + nombre + "\".");
            return;
        }
        System.out.printf("%nRegión encontrada en %d comparaciones del BST.%n", regiones.getComparacionesUltimaBusqueda());
        Consola.subtitulo("Rama de " + region.nombre.toUpperCase());
        System.out.println(region.nombre);
        region.municipios.inOrder((cm, m, n) -> {
            RegistroClima ultimo = m.registros.get(m.registros.size() - 1);
            System.out.printf("  └── %-28s %-5s registros: %d | T. máx. prom. %.1f °C | lluvia %.0f mm | último: %s%n",
                    cm, m.cultivo, m.registros.size(), m.tMaxPromedio, m.lluviaTotal, ultimo.getFecha());
        });
        System.out.println("\nForma del sub-árbol de municipios:");
        System.out.print(region.municipios.dibujar());
        Consola.pausa();
    }

    private void forma() {
        Consola.subtitulo("Árbol BST de regiones (raíz a la izquierda, mayores arriba)");
        System.out.print(regiones.dibujar());
        System.out.println("\nPre-Order (raíz, izquierda, derecha):");
        final int[] contador = {0};
        regiones.preOrder((clave, region, nivel) -> {
            contador[0]++;
            System.out.print((contador[0] % 4 == 1 ? "  " : " -> ") + clave);
            if (contador[0] % 4 == 0) System.out.println();
        });
        System.out.println();
        System.out.printf("%nNodos: %d | Altura: %d (un BST perfectamente balanceado tendría altura %d)%n",
                regiones.tamanio(), regiones.altura(),
                (int) Math.ceil(Math.log(regiones.tamanio() + 1) / Math.log(2)));
        Consola.pausa();
    }
}
