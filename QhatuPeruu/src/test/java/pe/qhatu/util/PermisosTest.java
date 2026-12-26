package pe.qhatu.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PermisosTest {

    @Test
    void elAdministradorEntraATodo() {
        assertTrue(Permisos.puede("Administrador", "usuarios"));
        assertTrue(Permisos.puede("Administrador", "compras"));
    }

    @Test
    void cadaRolSoloVeLoSuyo() {
        assertTrue(Permisos.puede("Jefe de Compras", "compras"));
        assertFalse(Permisos.puede("Jefe de Compras", "guias"));
        assertTrue(Permisos.puede("Almacenero Principal", "guias"));
        assertFalse(Permisos.puede("Almacenero Principal", "compras"));
        assertFalse(Permisos.puede("Gerente de Operaciones", "usuarios"));
    }

    @Test
    void unRolSinModulosSoloVeElPanel() {
        assertTrue(Permisos.puede("Cajero", "dashboard"));
        assertFalse(Permisos.puede("Cajero", "articulos"));
        assertFalse(Permisos.puede(null, "dashboard"));
    }
}
