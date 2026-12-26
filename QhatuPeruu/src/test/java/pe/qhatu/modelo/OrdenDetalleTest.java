package pe.qhatu.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class OrdenDetalleTest {

    @Test
    void elEstadoSaleDeLasCantidades() {
        assertEquals("Pendiente", OrdenDetalle.estadoSegun(10, 0));
        assertEquals("Parcial", OrdenDetalle.estadoSegun(10, 4));
        assertEquals("Completo", OrdenDetalle.estadoSegun(10, 10));
    }
}
