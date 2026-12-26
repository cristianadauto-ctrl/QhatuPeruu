package pe.qhatu.controlador;

import pe.qhatu.dao.RolDAO;
import pe.qhatu.modelo.Rol;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.qhatu.util.DatoInvalido;
import pe.qhatu.util.Datos;
import pe.qhatu.util.Permisos;

@WebServlet("/roles")
public class RolServlet extends HttpServlet {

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
                request.getRequestDispatcher("/WEB-INF/vistas/roles/formulario.jsp").forward(request, response);
                break;

            case "editar":
                int idEditar = Datos.codigo(request.getParameter("id"), "el registro");
                Rol rolEditar = rolDAO.buscarPorId(idEditar);

                if (rolEditar == null) {
                    request.setAttribute("mensajeError", "El rol solicitado no existe.");
                    listarRoles(request);
                    request.getRequestDispatcher("/WEB-INF/vistas/roles/lista.jsp").forward(request, response);
                    return;
                }

                request.setAttribute("rol", rolEditar);
                request.getRequestDispatcher("/WEB-INF/vistas/roles/formulario.jsp").forward(request, response);
                break;

            case "listar":
            default:
                listarRoles(request);
                request.getRequestDispatcher("/WEB-INF/vistas/roles/lista.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if (accion == null) {
            response.sendRedirect(request.getContextPath() + "/roles");
            return;
        }

        switch (accion) {
            case "guardar":
                guardarRol(request, response);
                break;

            case "eliminar":
                eliminarRol(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/roles");
                break;
        }
    }

    private void guardarRol(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("codRol");
        String nomRol = request.getParameter("nomRol");
        String descripcion = request.getParameter("descripcion");

        if (nomRol == null || nomRol.trim().isEmpty()) {
            request.setAttribute("mensajeError", "El nombre del rol es obligatorio.");
            request.getRequestDispatcher("/WEB-INF/vistas/roles/formulario.jsp").forward(request, response);
            return;
        }

        Rol rol = new Rol();
        rol.setNomRol(nomRol.trim());
        rol.setDescripcion(descripcion != null ? descripcion.trim() : "");

        boolean exito;
        boolean esNuevo = Datos.codigoOpcional(idParam) == 0;

        if (esNuevo) {
            exito = rolDAO.crear(rol);
        } else {
            rol.setCodRol(Datos.codigo(idParam, "el registro"));
            impedirCambioAdministrador(rol.getCodRol(), rol.getNomRol());
            exito = rolDAO.actualizar(rol);
        }

        if (!exito) {
            request.setAttribute("mensajeError", "Ocurrió un error al guardar el rol.");
            request.setAttribute("rol", rol);
            request.getRequestDispatcher("/WEB-INF/vistas/roles/formulario.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/roles");
    }

    private void eliminarRol(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int codRol = Datos.codigo(request.getParameter("id"), "el registro");

        if (rolDAO.tieneUsuariosAsignados(codRol)) {
            request.setAttribute("mensajeError",
                    "No se puede eliminar el rol porque tiene usuarios asignados.");
            listarRoles(request);
            request.getRequestDispatcher("/WEB-INF/vistas/roles/lista.jsp").forward(request, response);
            return;
        }

        if (!rolDAO.eliminar(codRol)) {
            request.setAttribute("mensajeError", "No se pudo eliminar el registro.");
            listarRoles(request);
            request.getRequestDispatcher("/WEB-INF/vistas/roles/lista.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/roles");
    }

    /** Sin el rol Administrador nadie podría volver a entrar a la gestión de usuarios. */
    private void impedirCambioAdministrador(int codRol, String nombreNuevo) {
        Rol actual = rolDAO.buscarPorId(codRol);
        if (actual != null && Permisos.ADMINISTRADOR.equals(actual.getNomRol())
                && !Permisos.ADMINISTRADOR.equals(nombreNuevo)) {
            throw new DatoInvalido("El rol Administrador no se puede renombrar.");
        }
    }

    private void listarRoles(HttpServletRequest request) {
        request.setAttribute("listaRoles", rolDAO.listarTodos());
    }
}
