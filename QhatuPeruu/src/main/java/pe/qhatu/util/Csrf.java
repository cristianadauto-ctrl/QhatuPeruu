package pe.qhatu.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Un valor secreto por sesión que todo formulario debe devolver. */
public final class Csrf {

    private static final String NOMBRE = "_csrf";
    private static final SecureRandom AZAR = new SecureRandom();

    private Csrf() {
    }

    public static String campo(HttpSession sesion) {
        return "<input type=\"hidden\" name=\"" + NOMBRE + "\" value=\"" + valor(sesion) + "\">";
    }

    public static boolean valido(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        String esperado = sesion == null ? null : (String) sesion.getAttribute(NOMBRE);
        String recibido = request.getParameter(NOMBRE);
        return esperado != null && recibido != null && MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8), recibido.getBytes(StandardCharsets.UTF_8));
    }

    private static String valor(HttpSession sesion) {
        synchronized (sesion) {
            String valor = (String) sesion.getAttribute(NOMBRE);
            if (valor == null) {
                byte[] bytes = new byte[32];
                AZAR.nextBytes(bytes);
                valor = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                sesion.setAttribute(NOMBRE, valor);
            }
            return valor;
        }
    }
}
