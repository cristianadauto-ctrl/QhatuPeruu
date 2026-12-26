package pe.qhatu.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.mindrot.jbcrypt.BCrypt;

/** Las contraseñas se guardan con BCrypt, nunca como texto. */
public final class Claves {

    private static final int COSTO = 10;

    /** Se compara contra este valor cuando el usuario no existe, para tardar lo mismo. */
    private static final String CIFRADA_FALSA = BCrypt.hashpw("sin-usuario", BCrypt.gensalt(COSTO));

    private Claves() {
    }

    public static String cifrar(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(COSTO));
    }

    public static boolean estaCifrada(String guardada) {
        return guardada != null && guardada.matches("\\$2[aby]\\$\\d{2}\\$.{53}");
    }

    /**
     * Compara la clave escrita con la guardada. Acepta también las cuentas
     * antiguas en texto plano, que LoginServlet cifra en su primer ingreso.
     */
    public static boolean coincide(String escrita, String guardada) {
        if (guardada == null) {
            BCrypt.checkpw(escrita, CIFRADA_FALSA);
            return false;
        }
        if (estaCifrada(guardada)) {
            return BCrypt.checkpw(escrita, guardada);
        }
        return MessageDigest.isEqual(
                escrita.getBytes(StandardCharsets.UTF_8), guardada.getBytes(StandardCharsets.UTF_8));
    }
}
