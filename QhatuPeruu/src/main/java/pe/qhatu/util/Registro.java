package pe.qhatu.util;

import java.util.logging.Level;
import java.util.logging.Logger;

/** Deja los errores en el registro del servidor, con su causa completa. */
public final class Registro {

    private static final Logger LOG = Logger.getLogger("pe.qhatu");

    private Registro() {
    }

    public static void error(String mensaje, Throwable causa) {
        LOG.log(Level.SEVERE, mensaje, causa);
    }
}
