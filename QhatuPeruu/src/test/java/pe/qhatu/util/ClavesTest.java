package pe.qhatu.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClavesTest {

    @Test
    void cifraDistintoCadaVezYSigueCoincidiendo() {
        String una = Claves.cifrar("unaClave1");
        String otra = Claves.cifrar("unaClave1");
        assertNotEquals(una, otra);
        assertTrue(Claves.estaCifrada(una));
        assertTrue(Claves.coincide("unaClave1", una));
        assertFalse(Claves.coincide("otraClave", una));
    }

    @Test
    void aceptaCuentasAntiguasYLasReconoceSinCifrar() {
        assertTrue(Claves.coincide("antigua", "antigua"));
        assertFalse(Claves.coincide("Antigua", "antigua"));
        assertFalse(Claves.estaCifrada("antigua"));
    }

    @Test
    void usuarioInexistenteNuncaEntra() {
        assertFalse(Claves.coincide("sin-usuario", null));
    }
}
