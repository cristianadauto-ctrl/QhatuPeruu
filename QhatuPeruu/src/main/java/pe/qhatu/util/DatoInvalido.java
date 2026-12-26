package pe.qhatu.util;

/** Un dato del formulario o de la dirección no sirve. FiltroSesion responde 400 con el mensaje. */
public class DatoInvalido extends RuntimeException {

    public DatoInvalido(String mensaje) {
        super(mensaje);
    }
}
