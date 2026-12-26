package pe.qhatu.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class DatosTest {

    @Test
    void leeValoresCorrectos() {
        assertEquals(12, Datos.codigo(" 12 ", "el artículo"));
        assertEquals(0, Datos.codigoOpcional(""));
        assertEquals(32767, Datos.cantidad("32767", "la cantidad"));
        assertEquals(4.5, Datos.precio("4.5", "el precio"));
        assertEquals(LocalDateTime.of(2026, 7, 18, 9, 30), Datos.fecha("2026-07-18T09:30", "la fecha"));
        assertNull(Datos.fecha("", "la fecha"));
    }

    @Test
    void rechazaLoQueNoSirve() {
        for (String malo : new String[] {"abc", "-1", "0", "99999999999", ""}) {
            assertThrows(DatoInvalido.class, () -> Datos.codigo(malo, "el artículo"), malo);
        }
        assertThrows(DatoInvalido.class, () -> Datos.cantidad("32768", "la cantidad"));
        assertThrows(DatoInvalido.class, () -> Datos.precio("-0.01", "el precio"));
        assertThrows(DatoInvalido.class, () -> Datos.precio("NaN", "el precio"));
        assertThrows(DatoInvalido.class, () -> Datos.fecha("18/07/2026", "la fecha"));
    }
}
