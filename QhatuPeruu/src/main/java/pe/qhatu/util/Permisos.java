package pe.qhatu.util;

import java.util.Map;
import java.util.Set;

/** Qué módulos puede usar cada rol. El panel de inicio es para todos. */
public final class Permisos {

    public static final String ADMINISTRADOR = "Administrador";

    private static final Set<String> ALMACEN = Set.of("articulos", "guias", "transportistas");
    private static final Set<String> REPORTES = Set.of("reportes");

    private static final Map<String, Set<String>> POR_ROL = Map.of(
            "Gerente de Operaciones", Set.of("lineas", "proveedores", "articulos", "transportistas",
                    "tiendas", "compras", "guias", "reportes"),
            "Jefe de Compras", Set.of("lineas", "proveedores", "articulos", "compras"),
            "Almacenero Principal", ALMACEN,
            "Almacenero Secundario", ALMACEN,
            "Asistente de Logística", ALMACEN,
            "Auditor Interno", REPORTES,
            "Analista de Datos", REPORTES,
            "Contador", REPORTES,
            "Gerente Comercial", REPORTES,
            "Supervisor de Ventas", REPORTES);

    private Permisos() {
    }

    public static boolean puede(Object rol, String modulo) {
        if (rol == null) {
            return false;
        }
        return "dashboard".equals(modulo)
                || ADMINISTRADOR.equals(rol)
                || POR_ROL.getOrDefault(rol.toString(), Set.of()).contains(modulo);
    }
}
