package pe.qhatu.dao;

import pe.qhatu.modelo.Linea;
import pe.qhatu.util.ConexionDB;
import pe.qhatu.util.Registro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LineaDAO {

    public List<Linea> listarTodos() {
        List<Linea> lista = new ArrayList<>();
        String sql = "SELECT CodLinea, NomLinea, Descripcion FROM LINEA ORDER BY NomLinea";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Linea l = new Linea();
                l.setCodLinea(rs.getInt("CodLinea"));
                l.setNomLinea(rs.getString("NomLinea"));
                l.setDescripcion(rs.getString("Descripcion"));
                lista.add(l);
            }
        } catch (SQLException e) {
            Registro.error("Error al listar líneas", e);
        }
        return lista;
    }

    public boolean crear(Linea l) {
        String sql = "INSERT INTO LINEA (NomLinea, Descripcion) VALUES (?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, l.getNomLinea());
            ps.setString(2, l.getDescripcion());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al crear línea", e);
            return false;
        }
    }

    public boolean actualizar(Linea l) {
        String sql = "UPDATE LINEA SET NomLinea = ?, Descripcion = ? WHERE CodLinea = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, l.getNomLinea());
            ps.setString(2, l.getDescripcion());
            ps.setInt(3, l.getCodLinea());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al actualizar línea", e);
            return false;
        }
    }

    public boolean tieneArticulosAsignados(int codLinea) {
        String sql = "SELECT COUNT(*) FROM ARTICULO WHERE CodLinea = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, codLinea);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            Registro.error("Error al verificar los artículos de la línea", e);
            return true; // ante la duda no se borra
        }
    }

    public boolean eliminar(int codLinea) {
        String sql = "DELETE FROM LINEA WHERE CodLinea = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codLinea);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al eliminar línea", e);
            return false;
        }
    }
    
    public Linea buscarPorId(int codLinea) {
        Linea l = null;
        String sql = "SELECT CodLinea, NomLinea, Descripcion FROM LINEA WHERE CodLinea = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codLinea);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    l = new Linea();
                    l.setCodLinea(rs.getInt("CodLinea"));
                    l.setNomLinea(rs.getString("NomLinea"));
                    l.setDescripcion(rs.getString("Descripcion"));
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar línea", e);
        }
        return l;
    }
}