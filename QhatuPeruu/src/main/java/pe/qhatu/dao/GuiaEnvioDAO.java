package pe.qhatu.dao;

import pe.qhatu.modelo.GuiaEnvio;
import pe.qhatu.modelo.GuiaDetalle;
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

public class GuiaEnvioDAO {

    public List<GuiaEnvio> listarTodos() {
        List<GuiaEnvio> lista = new ArrayList<>();
        String sql = "SELECT g.NumGuia, g.CodTienda, g.FechaSalida, g.CodTransportista, "
                   + "t.Direccion AS NomTienda, "
                   + "tr.NomTransportista, "
                   + "(SELECT COUNT(*) FROM GUIA_DETALLE d WHERE d.NumGuia = g.NumGuia) AS Total "
                   + "FROM GUIA_ENVIO g "
                   + "INNER JOIN TIENDA t ON g.CodTienda = t.CodTienda "
                   + "INNER JOIN TRANSPORTISTA tr ON g.CodTransportista = tr.CodTransportista "
                   + "ORDER BY g.NumGuia DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                GuiaEnvio g = new GuiaEnvio();
                g.setNumGuia(rs.getInt("NumGuia"));
                g.setCodTienda(rs.getInt("CodTienda"));
                g.setFechaSalida(rs.getTimestamp("FechaSalida").toLocalDateTime());
                g.setCodTransportista(rs.getInt("CodTransportista"));
                g.setNomTienda(rs.getString("NomTienda"));
                g.setNomTransportista(rs.getString("NomTransportista"));
                g.setTotalDetalles(rs.getInt("Total"));
                lista.add(g);
            }
        } catch (SQLException e) {
            Registro.error("Error al listar guías de envío", e);
        }
        return lista;
    }

    public GuiaEnvio buscarPorId(int numGuia) {
        GuiaEnvio g = null;
        String sql = "SELECT g.NumGuia, g.CodTienda, g.FechaSalida, g.CodTransportista, "
                   + "t.Direccion AS NomTienda, "
                   + "tr.NomTransportista "
                   + "FROM GUIA_ENVIO g "
                   + "INNER JOIN TIENDA t ON g.CodTienda = t.CodTienda "
                   + "INNER JOIN TRANSPORTISTA tr ON g.CodTransportista = tr.CodTransportista "
                   + "WHERE g.NumGuia = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numGuia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    g = new GuiaEnvio();
                    g.setNumGuia(rs.getInt("NumGuia"));
                    g.setCodTienda(rs.getInt("CodTienda"));
                    g.setFechaSalida(rs.getTimestamp("FechaSalida").toLocalDateTime());
                    g.setCodTransportista(rs.getInt("CodTransportista"));
                    g.setNomTienda(rs.getString("NomTienda"));
                    g.setNomTransportista(rs.getString("NomTransportista"));
                    g.setDetalles(cargarDetalles(numGuia));
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar guía de envío por ID", e);
        }
        return g;
    }

    /**
     * Guarda la guía de envío, sus artículos y el movimiento de stock en una sola transacción:
     * si algo falla no queda nada a medias. Con número 0 crea una nueva.
     */
    public boolean guardar(GuiaEnvio guia) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                if (guia.getNumGuia() == 0) {
                    guia.setNumGuia(siguienteNumero(con));
                    insertarCabecera(con, guia);
                } else {
                    actualizarCabecera(con, guia);
                }
                Map<Integer, Integer> antes = cantidadesGuardadas(con, guia.getNumGuia());
                borrarDetalles(con, guia.getNumGuia());
                Stock.sacar(con, antes, insertarDetalles(con, guia));
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            Registro.error("Error al guardar la guía de envío", e);
            return false;
        }
    }

    private int siguienteNumero(Connection con) throws SQLException {
        String sql = "SELECT COALESCE(MAX(NumGuia), 0) + 1 FROM GUIA_ENVIO FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private void insertarCabecera(Connection con, GuiaEnvio guia) throws SQLException {
        String sql = "INSERT INTO GUIA_ENVIO (NumGuia, CodTienda, FechaSalida, CodTransportista) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, guia.getNumGuia());
            ps.setInt(2, guia.getCodTienda());
            ps.setObject(3, guia.getFechaSalida());
            ps.setInt(4, guia.getCodTransportista());
            ps.executeUpdate();
        }
    }

    private void actualizarCabecera(Connection con, GuiaEnvio guia) throws SQLException {
        String sql = "UPDATE GUIA_ENVIO SET CodTienda = ?, FechaSalida = ?, CodTransportista = ? WHERE NumGuia = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, guia.getCodTienda());
            ps.setObject(2, guia.getFechaSalida());
            ps.setInt(3, guia.getCodTransportista());
            ps.setInt(4, guia.getNumGuia());
            if (ps.executeUpdate() == 0) {
                throw new DatoInvalido("La guía de envío ya no existe.");
            }
        }
    }

    private Map<Integer, Integer> insertarDetalles(Connection con, GuiaEnvio guia) throws SQLException {
        Map<Integer, Integer> enviadas = new HashMap<>();
        String sql = "INSERT INTO GUIA_DETALLE (NumGuia, CodArticulo, PrecioVenta, CantidadEnviada) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (GuiaDetalle d : guia.getDetalles()) {
                ps.setInt(1, guia.getNumGuia());
                ps.setInt(2, d.getCodArticulo());
                ps.setDouble(3, d.getPrecioVenta());
                ps.setShort(4, d.getCantidadEnviada());
                ps.addBatch();
                enviadas.put(d.getCodArticulo(), (int) d.getCantidadEnviada());
            }
            ps.executeBatch();
        }
        return enviadas;
    }

    /** Cantidad enviada de cada artículo según lo que está guardado. */
    private Map<Integer, Integer> cantidadesGuardadas(Connection con, int numero) throws SQLException {
        Map<Integer, Integer> cantidades = new HashMap<>();
        String sql = "SELECT CodArticulo, COALESCE(CantidadEnviada, 0) FROM GUIA_DETALLE WHERE NumGuia = ? FOR UPDATE";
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
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM GUIA_DETALLE WHERE NumGuia = ?")) {
            ps.setInt(1, numero);
            ps.executeUpdate();
        }
    }

    /** Anula la guía de envío y devuelve el stock a como estaba. */
    public boolean eliminar(int numero) {
        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM GUIA_ENVIO WHERE NumGuia = ?")) {
                Map<Integer, Integer> antes = cantidadesGuardadas(con, numero);
                borrarDetalles(con, numero);
                Stock.sacar(con, antes, Map.of());
                ps.setInt(1, numero);
                ps.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            Registro.error("Error al eliminar la guía de envío", e);
            return false;
        }
    }

    public int contarGuias() {
        String sql = "SELECT COUNT(*) AS total FROM GUIA_ENVIO";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            Registro.error("Error al contar guías de envío", e);
        }
        return 0;
    }

    private List<GuiaDetalle> cargarDetalles(int numGuia) {
        List<GuiaDetalle> detalles = new ArrayList<>();
        String sql = "SELECT gd.NumGuia, gd.CodArticulo, gd.PrecioVenta, gd.CantidadEnviada, "
                   + "a.DescripcionArticulo, a.Presentacion "
                   + "FROM GUIA_DETALLE gd "
                   + "INNER JOIN ARTICULO a ON gd.CodArticulo = a.CodArticulo "
                   + "WHERE gd.NumGuia = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, numGuia);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    GuiaDetalle d = new GuiaDetalle();
                    d.setNumGuia(rs.getInt("NumGuia"));
                    d.setCodArticulo(rs.getInt("CodArticulo"));
                    d.setPrecioVenta(rs.getDouble("PrecioVenta"));
                    d.setCantidadEnviada(rs.getShort("CantidadEnviada"));
                    d.setDescripcionArticulo(rs.getString("DescripcionArticulo"));
                    d.setPresentacion(rs.getString("Presentacion"));
                    detalles.add(d);
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al cargar detalles de guía", e);
        }
        return detalles;
    }
}
