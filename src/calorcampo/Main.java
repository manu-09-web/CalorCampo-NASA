package calorcampo;

import calorcampo.datos.BaseDatos;
import calorcampo.datos.CargadorCSV;
import calorcampo.modelo.RegistroClima;
import calorcampo.modulos.ModuloArbol;
import calorcampo.modulos.ModuloArreglo;
import calorcampo.modulos.ModuloCola;
import calorcampo.modulos.ModuloHash;
import calorcampo.modulos.ModuloLista;
import calorcampo.modulos.ModuloPila;
import calorcampo.modulos.ModuloPrioridad;
import calorcampo.util.Consola;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CALOR EXTREMO Y AGUA PARA EL CAMPO - Chiapas
 * Proyecto Final de Estructura de Datos (UPChiapas)
 * Reto NASA Space Apps Challenge 2026: "Field Shift: Adapting Farms with NASA Data"
 * Dataset: NASA POWER (temperatura, lluvia, radiacion y humedad diarias por coordenada).
 *
 * Uso: java -cp out calorcampo.Main [ruta_del_csv]
 */
public class Main {

    private static final String CSV_POR_DEFECTO = "datos/clima_chiapas_nasa_power.csv";

    public static void main(String[] args) {
        Path archivo = Paths.get(args.length > 0 ? args[0] : CSV_POR_DEFECTO);
        if (!Files.exists(archivo)) {
            System.out.println("No encontré el archivo " + archivo.toAbsolutePath());
            System.out.println("Ejecuta el programa desde la carpeta del proyecto o pasa la ruta del CSV como argumento.");
            return;
        }

        RegistroClima[] registros;
        long t0 = System.nanoTime();
        try {
            registros = CargadorCSV.cargar(archivo);
        } catch (IOException e) {
            System.out.println("Error al leer el CSV: " + e.getMessage());
            return;
        }
        BaseDatos bd = new BaseDatos(archivo.toString(), registros);
        long t1 = System.nanoTime();

        ModuloArreglo arreglo = new ModuloArreglo(bd);
        ModuloPila pila = new ModuloPila(bd);
        ModuloLista lista = new ModuloLista(bd);
        ModuloCola cola = new ModuloCola(bd);
        ModuloPrioridad prioridad = new ModuloPrioridad(bd);
        ModuloArbol arbol = new ModuloArbol(bd);
        ModuloHash hash = new ModuloHash(bd);

        Consola.titulo("CALOR EXTREMO Y AGUA PARA EL CAMPO - Chiapas | Datos NASA POWER");
        System.out.println("  NASA Space Apps Challenge 2026 - Reto: Field Shift: Adapting Farms with NASA Data");
        System.out.printf("  Datos cargados: %d registros de %d municipios (%s a %s) en %.0f ms%n",
                registros.length, bd.getMunicipiosOrdenados().length, bd.getFechaInicio(), bd.getFechaFin(), (t1 - t0) / 1e6);
        if (CargadorCSV.getLineasInvalidas() > 0) {
            System.out.println("  Líneas inválidas ignoradas: " + CargadorCSV.getLineasInvalidas());
        }

        while (true) {
            Consola.titulo("MENÚ PRINCIPAL");
            System.out.println("  1) Arreglo: registro histórico (ordenamiento y búsqueda)");
            System.out.println("  2) Pila: alertas recientes de calor y sequía");
            System.out.println("  3) Lista enlazada: rachas de días secos y de calor");
            System.out.println("  4) Cola: ventana de 7 días y reportes de agricultores");
            System.out.println("  5) Cola con prioridad: municipios en mayor riesgo");
            System.out.println("  6) Árbol BST: jerarquía región -> municipio");
            System.out.println("  7) HashMap: diccionario de localización");
            System.out.println("  0) Salir");
            int op = Consola.leerEntero("Elige una opción: ", 0, 7);
            switch (op) {
                case 1: arreglo.ejecutar(); break;
                case 2: pila.ejecutar(); break;
                case 3: lista.ejecutar(); break;
                case 4: cola.ejecutar(); break;
                case 5: prioridad.ejecutar(); break;
                case 6: arbol.ejecutar(); break;
                case 7: hash.ejecutar(); break;
                default:
                    System.out.println("¡Hasta luego! Cuidemos el agua del campo chiapaneco.");
                    return;
            }
        }
    }
}
