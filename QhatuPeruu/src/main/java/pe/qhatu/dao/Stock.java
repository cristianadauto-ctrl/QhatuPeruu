package pe.qhatu.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import pe.qhatu.util.DatoInvalido;

/** Mueve el stock dentro de la misma transacción que guarda la orden o la guía. */
final class Stock {

    private Stock() {
    }

    /** Ingresa al almacén la diferencia entre lo recibido antes y lo recibido ahora. */
    static void ingresar(Connection con, Map<Integer, Integer> antes, Map<Integer, Integer> ahora)
            throws SQLException {
        Set<Integer> articulos = new TreeSet<>(antes.keySet()); // siempre en el mismo orden: evita bloqueos cruzados
        articulos.addAll(ahora.keySet());
        for (int codArticulo : articulos) {
            mover(con, codArticulo, ahora.getOrDefault(codArticulo, 0) - antes.getOrDefault(codArticulo, 0));
        }
    }

    /** Saca del almacén la diferencia entre lo enviado antes y lo enviado ahora. */
    static void sacar(Connection con, Map<Integer, Integer> antes, Map<Integer, Integer> ahora)
            throws SQLException {
        ingresar(con, ahora, antes);
    }

    private static void mover(Connection con, int codArticulo, int cambio) throws SQLException {
        if (cambio == 0) {
            return;
        }
        String sql = "UPDATE ARTICULO SET StockActual = COALESCE(StockActual, 0) + ? "
                + "WHERE CodArticulo = ? AND COALESCE(StockActual, 0) + ? BETWEEN 0 AND 32767";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cambio);
            ps.setInt(2, codArticulo);
            ps.setInt(3, cambio);
            if (ps.executeUpdate() == 0) {
                throw new DatoInvalido(explicar(con, codArticulo, cambio));
            }
        }
    }

    private static String explicar(Connection con, int codArticulo, int cambio) throws SQLException {
        String sql = "SELECT DescripcionArticulo, COALESCE(StockActual, 0) AS stock FROM ARTICULO WHERE CodArticulo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codArticulo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return "El artículo elegido ya no existe.";
                }
                String nombre = rs.getString("DescripcionArticulo");
                return cambio < 0
                        ? "No hay stock suficiente de " + nombre + ": quedan " + rs.getInt("stock") + "."
                        : "El stock de " + nombre + " pasaría el máximo permitido.";
            }
        }
    }
}
