package pe.qhatu.controlador;

import pe.qhatu.dao.RolDAO;
import pe.qhatu.dao.UsuarioDAO;
import pe.qhatu.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.qhatu.util.Claves;
import pe.qhatu.util.DatoInvalido;
import pe.qhatu.util.Datos;

@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        switch (accion) {
            case "nuevo":
                request.setAttribute("listaRoles", rolDAO.listarTodos());
                request.getRequestDispatcher("/WEB-INF/vistas/usuarios/formulario.jsp").forward(request, response);
                break;

            case "editar":
                int idEditar = Datos.codigo(request.getParameter("id"), "el registro");
                Usuario usuarioEditar = usuarioDAO.buscarPorId(idEditar);

                if (usuarioEditar == null) {
                    request.setAttribute("mensajeError", "El usuario solicitado no existe.");
                    listarUsuarios(request);
                    request.getRequestDispatcher("/WEB-INF/vistas/usuarios/lista.jsp").forward(request, response);
                    return;
                }

                request.setAttribute("usuario", usuarioEditar);
                request.setAttribute("listaRoles", rolDAO.listarTodos());
                request.getRequestDispatcher("/WEB-INF/vistas/usuarios/formulario.jsp").forward(request, response);
                break;

            case "listar":
            default:
                listarUsuarios(request);
                request.getRequestDispatcher("/WEB-INF/vistas/usuarios/lista.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if (accion == null) {
            response.sendRedirect(request.getContextPath() + "/usuarios");
            return;
        }

        switch (accion) {
            case "guardar":
                guardarUsuario(request, response);
                break;

            case "eliminar":
                eliminarUsuario(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/usuarios");
                break;
        }
    }

    private void guardarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("codUsuario");
        String username = request.getParameter("username");
        String clave = request.getParameter("clave");
        String nombres = request.getParameter("nombres");
        String apellidos = request.getParameter("apellidos");
        String correo = request.getParameter("correo");
        String estadoParam = request.getParameter("estado");
        String codRolParam = request.getParameter("codRol");

        boolean esNuevo = Datos.codigoOpcional(idParam) == 0;

        // Validaciones básicas
        if (username == null || username.trim().isEmpty()
                || nombres == null || nombres.trim().isEmpty()
                || codRolParam == null || codRolParam.trim().isEmpty()) {

            request.setAttribute("mensajeError", "Los campos usuario, nombres y rol son obligatorios.");
            request.setAttribute("listaRoles", rolDAO.listarTodos());
            request.getRequestDispatcher("/WEB-INF/vistas/usuarios/formulario.jsp").forward(request, response);
            return;
        }

        if (esNuevo && (clave == null || clave.trim().isEmpty())) {
            request.setAttribute("mensajeError", "La contraseña es obligatoria para un usuario nuevo.");
            request.setAttribute("listaRoles", rolDAO.listarTodos());
            request.getRequestDispatcher("/WEB-INF/vistas/usuarios/formulario.jsp").forward(request, response);
            return;
        }

        int codUsuario = Datos.codigoOpcional(idParam);
        if (clave != null && !clave.isBlank() && clave.length() < 8) {
            throw new DatoInvalido("La contraseña debe tener al menos 8 caracteres.");
        }
        if (usuarioDAO.existeUsername(username.trim(), codUsuario)) {
            throw new DatoInvalido("Ese nombre de usuario ya está en uso.");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username.trim());
        usuario.setNombres(nombres.trim());
        usuario.setApellidos(apellidos != null ? apellidos.trim() : "");
        usuario.setCorreo(correo != null ? correo.trim() : "");
        usuario.setEstado("1".equals(estadoParam));
        usuario.setCodRol(Datos.codigo(codRolParam, "el rol"));

        Usuario conectado = (Usuario) request.getSession().getAttribute("usuarioLogueado");
        if (codUsuario == conectado.getCodUsuario()
                && (!usuario.isEstado() || usuario.getCodRol() != conectado.getCodRol())) {
            throw new DatoInvalido("No puedes desactivar tu propia cuenta ni cambiarle el rol.");
        }

        boolean exito;

        if (esNuevo) {
            usuario.setClave(Claves.cifrar(clave));
            exito = usuarioDAO.crear(usuario);
        } else {
            usuario.setCodUsuario(codUsuario);
            if (clave != null && !clave.isBlank()) {
                usuario.setClave(Claves.cifrar(clave));
                exito = usuarioDAO.actualizarConClave(usuario);
            } else {
                exito = usuarioDAO.actualizarSinClave(usuario);
            }
        }

        if (!exito) {
            request.setAttribute("mensajeError", "Ocurrió un error al guardar el usuario.");
            request.setAttribute("usuario", usuario);
            request.setAttribute("listaRoles", rolDAO.listarTodos());
            request.getRequestDispatcher("/WEB-INF/vistas/usuarios/formulario.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/usuarios");
    }

    private void eliminarUsuario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int codUsuario = Datos.codigo(request.getParameter("id"), "el registro");
        Usuario conectado = (Usuario) request.getSession().getAttribute("usuarioLogueado");
        if (codUsuario == conectado.getCodUsuario()) {
            throw new DatoInvalido("No puedes eliminar tu propia cuenta.");
        }
        if (!usuarioDAO.eliminar(codUsuario)) {
            request.setAttribute("mensajeError", "No se pudo eliminar el registro.");
            listarUsuarios(request);
            request.getRequestDispatcher("/WEB-INF/vistas/usuarios/lista.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/usuarios");
    }

    private void listarUsuarios(HttpServletRequest request) {
        request.setAttribute("listaUsuarios", usuarioDAO.listarTodos());
    }
}
