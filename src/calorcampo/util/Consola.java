package calorcampo.util;

import calorcampo.datos.BaseDatos;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/** Utilidades para leer datos del teclado y dibujar titulos en la consola. */
public final class Consola {

    private static final Scanner ENTRADA = new Scanner(System.in);

    private Consola() { }

    public static void titulo(String texto) {
        String linea = "=".repeat(Math.max(60, texto.length() + 4));
        System.out.println();
        System.out.println(linea);
        System.out.println("  " + texto);
        System.out.println(linea);
    }

    public static void subtitulo(String texto) {
        System.out.println();
        System.out.println("--- " + texto + " ---");
    }

    /**
     * Con -Dcalorcampo.eco=true se repite en pantalla lo que se lee del teclado.
     * Sirve para que una ejecucion con la entrada redirigida desde un archivo muestre lo tecleado.
     */
    private static final boolean ECO = Boolean.getBoolean("calorcampo.eco");

    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        if (!ENTRADA.hasNextLine()) System.exit(0);
        String linea = ENTRADA.nextLine().trim();
        if (ECO) System.out.println(linea);
        return linea;
    }

    public static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String t = leerTexto(mensaje);
            try {
                int v = Integer.parseInt(t);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
                // se vuelve a pedir
            }
            System.out.println("  Escribe un numero entre " + min + " y " + max + ".");
        }
    }

    /** Lee un entero; si se deja vacio regresa el valor por defecto. */
    public static int leerEntero(String mensaje, int min, int max, int porDefecto) {
        while (true) {
            String t = leerTexto(mensaje + " [" + porDefecto + "]: ");
            if (t.isEmpty()) return porDefecto;
            try {
                int v = Integer.parseInt(t);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
                // se vuelve a pedir
            }
            System.out.println("  Escribe un numero entre " + min + " y " + max + ".");
        }
    }

    public static double leerDecimal(String mensaje, double porDefecto) {
        while (true) {
            String t = leerTexto(mensaje + " [" + porDefecto + "]: ");
            if (t.isEmpty()) return porDefecto;
            try {
                return Double.parseDouble(t);
            } catch (NumberFormatException e) {
                System.out.println("  Escribe un numero valido (ejemplo: 35.5).");
            }
        }
    }

    public static LocalDate leerFecha(String mensaje, LocalDate min, LocalDate max, LocalDate porDefecto) {
        while (true) {
            String t = leerTexto(mensaje + " (AAAA-MM-DD) [" + porDefecto + "]: ");
            if (t.isEmpty()) return porDefecto;
            try {
                LocalDate f = LocalDate.parse(t);
                if (!f.isBefore(min) && !f.isAfter(max)) return f;
                System.out.println("  La fecha debe estar entre " + min + " y " + max + ".");
            } catch (DateTimeParseException e) {
                System.out.println("  Formato invalido. Ejemplo: 2026-04-15");
            }
        }
    }

    /** Muestra la lista numerada de municipios y deja elegir por numero o por nombre. */
    public static String elegirMunicipio(BaseDatos bd) {
        String[] m = bd.getMunicipiosOrdenados();
        System.out.println();
        for (int i = 0; i < m.length; i++) {
            System.out.printf("  %2d) %-28s", i + 1, m[i]);
            if ((i + 1) % 3 == 0 || i == m.length - 1) System.out.println();
        }
        while (true) {
            String t = leerTexto("Municipio (numero o nombre): ");
            try {
                int n = Integer.parseInt(t);
                if (n >= 1 && n <= m.length) return m[n - 1];
            } catch (NumberFormatException e) {
                if (bd.registrosDe(t) != null) return bd.registrosDe(t).get(0).getMunicipio();
            }
            System.out.println("  No encontre ese municipio, intenta de nuevo.");
        }
    }

    public static void pausa() {
        leerTexto("\nPresiona ENTER para continuar...");
    }
}
