package pe.qhatu.dao;

import pe.qhatu.modelo.Tienda;
import pe.qhatu.util.ConexionDB;
import pe.qhatu.util.Registro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TiendaDAO {

    public List<Tienda> listarTodos() {
        List<Tienda> lista = new ArrayList<>();
        String sql = "SELECT CodTienda, Direccion, Distrito, Telefono, Fax "
                   + "FROM TIENDA ORDER BY CodTienda";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Tienda t = new Tienda();
                t.setCodTienda(rs.getInt("CodTienda"));
                t.setDireccion(rs.getString("Direccion"));
                t.setDistrito(rs.getString("Distrito"));
                t.setTelefono(rs.getString("Telefono"));
                t.setFax(rs.getString("Fax"));
                lista.add(t);
            }
        } catch (SQLException e) {
            Registro.error("Error al listar tiendas", e);
        }
        return lista;
    }

    public Tienda buscarPorId(int codTienda) {
        Tienda t = null;
        String sql = "SELECT CodTienda, Direccion, Distrito, Telefono, Fax "
                   + "FROM TIENDA WHERE CodTienda = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codTienda);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t = new Tienda();
                    t.setCodTienda(rs.getInt("CodTienda"));
                    t.setDireccion(rs.getString("Direccion"));
                    t.setDistrito(rs.getString("Distrito"));
                    t.setTelefono(rs.getString("Telefono"));
                    t.setFax(rs.getString("Fax"));
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar tienda por ID", e);
        }
        return t;
    }

    public boolean crear(Tienda t) {
        String sql = "INSERT INTO TIENDA (CodTienda, Direccion, Distrito, Telefono, Fax) "
                   + "SELECT COALESCE(MAX(CodTienda), 0) + 1, ?, ?, ?, ? FROM TIENDA";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getDireccion());
            ps.setString(2, t.getDistrito());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getFax());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            Registro.error("Error al crear tienda", e);
            return false;
        }
    }

    public boolean actualizar(Tienda t) {
        String sql = "UPDATE TIENDA SET Direccion = ?, Distrito = ?, Telefono = ?, Fax = ? "
                   + "WHERE CodTienda = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getDireccion());
            ps.setString(2, t.getDistrito());
            ps.setString(3, t.getTelefono());
            ps.setString(4, t.getFax());
            ps.setInt(5, t.getCodTienda());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            Registro.error("Error al actualizar tienda", e);
            return false;
        }
    }

    public boolean eliminar(int codTienda) {
        String sql = "DELETE FROM TIENDA WHERE CodTienda = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codTienda);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            Registro.error("Error al eliminar tienda", e);
            return false;
        }
    }

    public boolean tieneGuiasAsignadas(int codTienda) {
        String sql = "SELECT COUNT(*) AS total FROM GUIA_ENVIO WHERE CodTienda = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codTienda);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al verificar guías asignadas a la tienda", e);
        }
        return false;
    }
}
