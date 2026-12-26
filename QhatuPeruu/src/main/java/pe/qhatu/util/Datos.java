package pe.qhatu.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** Convierte los textos que llegan del navegador y rechaza los que no sirven. */
public final class Datos {

    private Datos() {
    }

    public static int codigo(String texto, String nombre) {
        int valor = entero(texto, nombre, Integer.MAX_VALUE);
        if (valor < 1) {
            throw new DatoInvalido("Falta elegir " + nombre + ".");
        }
        return valor;
    }

    /** Código de un registro que se edita, o 0 si es nuevo. */
    public static int codigoOpcional(String texto) {
        return entero(texto, "el código", Integer.MAX_VALUE);
    }

    public static short cantidad(String texto, String nombre) {
        return (short) entero(texto, nombre, Short.MAX_VALUE);
    }

    public static double precio(String texto, String nombre) {
        if (vacio(texto)) {
            return 0;
        }
        try {
            double valor = Double.parseDouble(texto.trim());
            if (valor >= 0 && valor <= 99_999_999.99) {
                return valor;
            }
        } catch (NumberFormatException e) {
            // se informa abajo, igual que un número fuera de rango
        }
        throw new DatoInvalido("Revisa " + nombre + ": debe ser un número de 0 a más.");
    }

    public static LocalDateTime fecha(String texto, String nombre) {
        if (vacio(texto)) {
            return null;
        }
        try {
            return LocalDateTime.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new DatoInvalido("Revisa " + nombre + ": la fecha no es válida.");
        }
    }

    private static int entero(String texto, String nombre, int maximo) {
        if (vacio(texto)) {
            return 0;
        }
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor >= 0 && valor <= maximo) {
                return valor;
            }
        } catch (NumberFormatException e) {
            // se informa abajo, igual que un número fuera de rango
        }
        throw new DatoInvalido("Revisa " + nombre + ": debe ser un número entero de 0 a " + maximo + ".");
    }

    private static boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
