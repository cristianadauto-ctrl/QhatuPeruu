package pe.qhatu.dao;

import pe.qhatu.modelo.Usuario;
import pe.qhatu.util.ConexionDB;
import pe.qhatu.util.Registro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private static final String SELECT_BASE =
        "SELECT u.CodUsuario, u.Username, u.Clave, u.Nombres, u.Apellidos, u.Correo, "
        + "u.Estado, u.CodRol, r.NomRol "
        + "FROM USUARIO u INNER JOIN ROL r ON u.CodRol = r.CodRol ";

    public List<Usuario> listarTodos() {
        List<Usuario> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY u.Nombres";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            Registro.error("Error al listar usuarios", e);
        }
        return lista;
    }

    public Usuario buscarPorId(int codUsuario) {
        Usuario u = null;
        String sql = SELECT_BASE + "WHERE u.CodUsuario = ?";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar usuario", e);
        }
        return u;
    }

    public Usuario buscarPorUsername(String username) {
        Usuario u = null;
        String sql = SELECT_BASE + "WHERE u.Username = ?";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    u = mapearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            Registro.error("Error al buscar usuario por username", e);
        }
        return u;
    }

    /** Busca si otro usuario, distinto de codUsuario, ya usa ese nombre de ingreso. */
    public boolean existeUsername(String username, int codUsuario) {
        String sql = "SELECT COUNT(*) FROM USUARIO WHERE Username = ? AND CodUsuario <> ?";
        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, codUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            Registro.error("Error al verificar username", e);
            return false;
        }
    }

    public boolean cambiarClave(int codUsuario, String claveCifrada) {
        String sql = "UPDATE USUARIO SET Clave = ? WHERE CodUsuario = ?";
        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, claveCifrada);
            ps.setInt(2, codUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            Registro.error("Error al cambiar la clave", e);
            return false;
        }
    }

    public boolean crear(Usuario u) {
        String sql = "INSERT INTO USUARIO (Username, Clave, Nombres, Apellidos, Correo, Estado, CodRol) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getClave());
            ps.setString(3, u.getNombres());
            ps.setString(4, u.getApellidos());
            ps.setString(5, u.getCorreo());
            ps.setBoolean(6, u.isEstado());
            ps.setInt(7, u.getCodRol());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al crear usuario", e);
            return false;
        }
    }

    public boolean actualizarSinClave(Usuario u) {
        String sql = "UPDATE USUARIO SET Username = ?, Nombres = ?, Apellidos = ?, "
                + "Correo = ?, Estado = ?, CodRol = ? WHERE CodUsuario = ?";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNombres());
            ps.setString(3, u.getApellidos());
            ps.setString(4, u.getCorreo());
            ps.setBoolean(5, u.isEstado());
            ps.setInt(6, u.getCodRol());
            ps.setInt(7, u.getCodUsuario());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al actualizar usuario", e);
            return false;
        }
    }

    public boolean actualizarConClave(Usuario u) {
        String sql = "UPDATE USUARIO SET Username = ?, Clave = ?, Nombres = ?, Apellidos = ?, "
                + "Correo = ?, Estado = ?, CodRol = ? WHERE CodUsuario = ?";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getClave());
            ps.setString(3, u.getNombres());
            ps.setString(4, u.getApellidos());
            ps.setString(5, u.getCorreo());
            ps.setBoolean(6, u.isEstado());
            ps.setInt(7, u.getCodRol());
            ps.setInt(8, u.getCodUsuario());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al actualizar usuario con clave", e);
            return false;
        }
    }

    public boolean eliminar(int codUsuario) {
        String sql = "DELETE FROM USUARIO WHERE CodUsuario = ?";

        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, codUsuario);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            Registro.error("Error al eliminar usuario", e);
            return false;
        }
    }

    public int contarUsuarios() {
        return contarPorCondicion("SELECT COUNT(*) AS total FROM USUARIO");
    }

    public int contarActivos() {
        return contarPorCondicion("SELECT COUNT(*) AS total FROM USUARIO WHERE Estado = 1");
    }

    public int contarInactivos() {
        return contarPorCondicion("SELECT COUNT(*) AS total FROM USUARIO WHERE Estado = 0");
    }

    private int contarPorCondicion(String sql) {
        try (Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            Registro.error("Error al contar usuarios", e);
        }
        return 0;
    }

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setCodUsuario(rs.getInt("CodUsuario"));
        u.setUsername(rs.getString("Username"));
        u.setClave(rs.getString("Clave"));
        u.setNombres(rs.getString("Nombres"));
        u.setApellidos(rs.getString("Apellidos"));
        u.setCorreo(rs.getString("Correo"));
        u.setEstado(rs.getBoolean("Estado"));
        u.setCodRol(rs.getInt("CodRol"));
        u.setNomRol(rs.getString("NomRol"));
        return u;
    }
}