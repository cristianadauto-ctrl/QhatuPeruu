package pe.qhatu.controlador;

import pe.qhatu.dao.ArticuloDAO;
import pe.qhatu.dao.GuiaEnvioDAO;
import pe.qhatu.dao.OrdenCompraDAO;
import pe.qhatu.dao.ProveedorDAO;
import pe.qhatu.dao.RolDAO;
import pe.qhatu.dao.UsuarioDAO;
import pe.qhatu.util.Permisos;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final RolDAO rolDAO = new RolDAO();
    private final ArticuloDAO articuloDAO = new ArticuloDAO();
    private final ProveedorDAO proveedorDAO = new ProveedorDAO();
    private final OrdenCompraDAO ordenCompraDAO = new OrdenCompraDAO();
    private final GuiaEnvioDAO guiaEnvioDAO = new GuiaEnvioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        int totalUsuarios = usuarioDAO.contarUsuarios();
        int totalRoles = rolDAO.contarRoles();
        int usuariosActivos = usuarioDAO.contarActivos();
        int usuariosInactivos = usuarioDAO.contarInactivos();
        int totalArticulos = articuloDAO.contarArticulos();
        int totalProveedores = proveedorDAO.contarProveedores();
        int totalCompras = ordenCompraDAO.contarOrdenes();
        int totalGuias = guiaEnvioDAO.contarGuias();

        request.setAttribute("totalUsuarios", totalUsuarios);
        request.setAttribute("totalRoles", totalRoles);
        request.setAttribute("usuariosActivos", usuariosActivos);
        request.setAttribute("usuariosInactivos", usuariosInactivos);
        request.setAttribute("totalArticulos", totalArticulos);
        request.setAttribute("totalProveedores", totalProveedores);
        request.setAttribute("totalCompras", totalCompras);
        request.setAttribute("totalGuias", totalGuias);

        Object rol = request.getSession().getAttribute("nomRol");
        if (Permisos.puede(rol, "usuarios")) {
            request.setAttribute("ultimosUsuarios", usuarioDAO.listarTodos());
        }
        if (Permisos.puede(rol, "compras")) {
            request.setAttribute("ultimasCompras", ordenCompraDAO.listarTodos());
        }
        request.getRequestDispatcher("/WEB-INF/vistas/dashboard.jsp").forward(request, response);
    }
}