package pe.qhatu.dao;

import pe.qhatu.modelo.OrdenCompra;
import pe.qhatu.modelo.OrdenDetalle;
import pe.qhatu.util.ConexionDB;
import pe.qhatu.util.DatoInvalido;
import pe.qhatu.util.Registro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdenCompraDAO {

    public List<OrdenCompra> listarTodos() {
        List<OrdenCompra> lista = new ArrayList<>();
        String sql = "SELECT o.NumOrden, o.FechaOrden, o.FechaIngreso, "
                + "(SELECT COUNT(*) FROM ORDEN_DETALLE d WHERE d.NumOrden = o.NumOrden) AS Total "
                + "FROM ORDEN_COMPRA o ORDER BY o.NumOrden DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OrdenCompra o = new OrdenCompra();
                o.setNumOrden(rs.getInt("NumOrden"));
                o.setFechaOrden(rs.getTimestamp("FechaOrden").toLocalDateTime());
                if (rs.getTimestamp("FechaIngreso") != null) {
                    o.setFechaIngreso(rs.getTimestamp("FechaIngreso").toLocalDateTime());
                }
                o.setTotalDetalles(rs.getInt("Total"));
                lista.add(o);
            }
        } catch (SQLException e) {
            Registro.error("Error al listar órdenes de compra", e);
        }
        return lista;
    }

    public OrdenCompra buscarPorId(int numOrden) {
        OrdenCompra o = null;
        String sql = "SELECT NumOrden, FechaOrden, FechaIngreso FROM ORDEN_COMPRA WHERE NumOrden = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    o = new OrdenCompra();
                    o.setNumOrden(rs.getInt("NumOrden"));
                    o.setFechaOrden(rs.getTimestamp("FechaOrden").toLocalDateTime());
                    if (rs.getTimestamp("FechaIngreso") != null) {
                        o.setFechaIngreso(rs.getTimestamp("FechaIngreso").toLocalDateTime());
                    }
                    // Cargar detalles
                    o.setDetalles(cargarDetalles(numOrden));
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar orden de compra por ID", e);
        }
        return o;
    }

    /**
     * Guarda la orden de compra, sus artículos y el movimiento de stock en una sola transacción:
     * si algo falla no queda nada a medias. Con número 0 crea una nueva.
     */
    public boolean guardar(OrdenCompra orden) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                if (orden.getNumOrden() == 0) {
                    orden.setNumOrden(siguienteNumero(con));
                    insertarCabecera(con, orden);
                } else {
                    actualizarCabecera(con, orden);
                }
                Map<Integer, Integer> antes = cantidadesGuardadas(con, orden.getNumOrden());
                borrarDetalles(con, orden.getNumOrden());
                Stock.ingresar(con, antes, insertarDetalles(con, orden));
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            Registro.error("Error al guardar la orden de compra", e);
            return false;
        }
    }

    private int siguienteNumero(Connection con) throws SQLException {
        String sql = "SELECT COALESCE(MAX(NumOrden), 0) + 1 FROM ORDEN_COMPRA FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void insertarCabecera(Connection con, OrdenCompra orden) throws SQLException {
        String sql = "INSERT INTO ORDEN_COMPRA (NumOrden, FechaOrden, FechaIngreso) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orden.getNumOrden());
            ps.setObject(2, orden.getFechaOrden());
            ps.setObject(3, orden.getFechaIngreso());
            ps.executeUpdate();
        }
    }

    private void actualizarCabecera(Connection con, OrdenCompra orden) throws SQLException {
        String sql = "UPDATE ORDEN_COMPRA SET FechaOrden = ?, FechaIngreso = ? WHERE NumOrden = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, orden.getFechaOrden());
            ps.setObject(2, orden.getFechaIngreso());
            ps.setInt(3, orden.getNumOrden());
            if (ps.executeUpdate() == 0) {
                throw new DatoInvalido("La orden de compra ya no existe.");
            }
        }
    }

    private Map<Integer, Integer> insertarDetalles(Connection con, OrdenCompra orden) throws SQLException {
        Map<Integer, Integer> recibidas = new HashMap<>();
        String sql = "INSERT INTO ORDEN_DETALLE (NumOrden, CodArticulo, PrecioCompra, "
                + "CantidadSolicitada, CantidadRecibida, Estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (OrdenDetalle d : orden.getDetalles()) {
                ps.setInt(1, orden.getNumOrden());
                ps.setInt(2, d.getCodArticulo());
                ps.setDouble(3, d.getPrecioCompra());
                ps.setShort(4, d.getCantidadSolicitada());
                ps.setShort(5, d.getCantidadRecibida());
                ps.setString(6, d.getEstado());
                ps.addBatch();
                recibidas.put(d.getCodArticulo(), (int) d.getCantidadRecibida());
            }
            ps.executeBatch();
        }
        return recibidas;
    }

    /** Cantidad recibida de cada artículo según lo que está guardado. */
    private Map<Integer, Integer> cantidadesGuardadas(Connection con, int numero) throws SQLException {
        Map<Integer, Integer> cantidades = new HashMap<>();
        String sql = "SELECT CodArticulo, COALESCE(CantidadRecibida, 0) FROM ORDEN_DETALLE WHERE NumOrden = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cantidades.put(rs.getInt(1), rs.getInt(2));
                }
            }
        }
        return cantidades;
    }

    private void borrarDetalles(Connection con, int numero) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM ORDEN_DETALLE WHERE NumOrden = ?")) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }

    /** Anula la orden de compra y devuelve el stock a como estaba. */
    public boolean eliminar(int numero) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM ORDEN_COMPRA WHERE NumOrden = ?")) {
                Map<Integer, Integer> antes = cantidadesGuardadas(con, numero);
                borrarDetalles(con, numero);
                Stock.ingresar(con, antes, Map.of());
                ps.setInt(1, numero);
                ps.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            Registro.error("Error al eliminar la orden de compra", e);
            return false;
        }
    }

    public int contarOrdenes() {
        String sql = "SELECT COUNT(*) AS total FROM ORDEN_COMPRA";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            Registro.error("Error al contar órdenes de compra", e);
        }
        return 0;
    }

    private List<OrdenDetalle> cargarDetalles(int numOrden) {
        List<OrdenDetalle> detalles = new ArrayList<>();
        String sql = "SELECT od.NumOrden, od.CodArticulo, od.PrecioCompra, "
                   + "od.CantidadSolicitada, od.CantidadRecibida, od.Estado, "
                   + "a.DescripcionArticulo, a.Presentacion "
                   + "FROM ORDEN_DETALLE od "
                   + "INNER JOIN ARTICULO a ON od.CodArticulo = a.CodArticulo "
                   + "WHERE od.NumOrden = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numOrden);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrdenDetalle d = new OrdenDetalle();
                    d.setNumOrden(rs.getInt("NumOrden"));
                    d.setCodArticulo(rs.getInt("CodArticulo"));
                    d.setPrecioCompra(rs.getDouble("PrecioCompra"));
                    d.setCantidadSolicitada(rs.getShort("CantidadSolicitada"));
                    d.setCantidadRecibida(rs.getShort("CantidadRecibida"));
                    d.setEstado(rs.getString("Estado"));
                    d.setDescripcionArticulo(rs.getString("DescripcionArticulo"));
                    d.setPresentacion(rs.getString("Presentacion"));
                    detalles.add(d);
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al cargar detalles de orden", e);
        }
        return detalles;
    }
}
