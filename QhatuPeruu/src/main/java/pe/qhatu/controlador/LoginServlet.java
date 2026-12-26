package pe.qhatu.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import pe.qhatu.dao.UsuarioDAO;
import pe.qhatu.modelo.Usuario;
import pe.qhatu.util.Claves;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String clave = request.getParameter("clave");

        if (username == null || username.isBlank() || clave == null || clave.isBlank()) {
            rechazar(request, response, "Debe ingresar usuario y contraseña.");
            return;
        }

        Usuario usuario = usuarioDAO.buscarPorUsername(username.trim());

        if (!Claves.coincide(clave, usuario == null ? null : usuario.getClave())) {
            rechazar(request, response, "Usuario o contraseña incorrectos.");
            return;
        }
        if (!usuario.isEstado()) {
            rechazar(request, response, "Su cuenta se encuentra inactiva. Contacte al administrador.");
            return;
        }
        if (!Claves.estaCifrada(usuario.getClave())) {
            usuarioDAO.cambiarClave(usuario.getCodUsuario(), Claves.cifrar(clave));
        }
        usuario.setClave(null);

        // Identificador nuevo: el que tenía el navegador antes de entrar deja de servir
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("usuarioLogueado", usuario);
        session.setAttribute("nombreCompleto", usuario.getNombreCompleto());
        session.setAttribute("nomRol", usuario.getNomRol());

        String destino = (String) session.getAttribute("urlDestino");
        session.removeAttribute("urlDestino");
        response.sendRedirect(request.getContextPath() + (destino == null ? "/dashboard" : destino));
    }

    private void rechazar(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws ServletException, IOException {
        request.setAttribute("mensajeError", mensaje);
        request.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(request, response);
    }
}
