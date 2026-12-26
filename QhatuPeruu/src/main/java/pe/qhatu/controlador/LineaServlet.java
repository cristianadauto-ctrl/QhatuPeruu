package pe.qhatu.controlador;

import pe.qhatu.dao.LineaDAO;
import pe.qhatu.modelo.Linea;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.qhatu.util.Datos;

@WebServlet("/lineas")
public class LineaServlet extends HttpServlet {

    private final LineaDAO lineaDAO = new LineaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");
        if (accion == null) {
            accion = "listar";
        }

        switch (accion) {
            case "nuevo":
                request.getRequestDispatcher("/WEB-INF/vistas/lineas/formulario.jsp").forward(request, response);
                break;

            case "editar":
                int idEditar = Datos.codigo(request.getParameter("id"), "el registro");
                Linea lineaEditar = lineaDAO.buscarPorId(idEditar);

                if (lineaEditar == null) {
                    request.setAttribute("mensajeError", "La línea de producto solicitada no existe.");
                    listarLineas(request);
                    request.getRequestDispatcher("/WEB-INF/vistas/lineas/lista.jsp").forward(request, response);
                    return;
                }

                request.setAttribute("linea", lineaEditar);
                request.getRequestDispatcher("/WEB-INF/vistas/lineas/formulario.jsp").forward(request, response);
                break;

            case "listar":
            default:
                listarLineas(request);
                request.getRequestDispatcher("/WEB-INF/vistas/lineas/lista.jsp").forward(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if (accion == null) {
            response.sendRedirect(request.getContextPath() + "/lineas");
            return;
        }

        switch (accion) {
            case "guardar":
                guardarLinea(request, response);
                break;

            case "eliminar":
                eliminarLinea(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/lineas");
                break;
        }
    }

    private void guardarLinea(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("codLinea");
        String nomLinea = request.getParameter("nomLinea");
        String descripcion = request.getParameter("descripcion");

        boolean esNuevo = Datos.codigoOpcional(idParam) == 0;

        // Validaciones básicas
        if (nomLinea == null || nomLinea.trim().isEmpty()) {
            request.setAttribute("mensajeError", "El nombre de la línea es obligatorio.");
            request.getRequestDispatcher("/WEB-INF/vistas/lineas/formulario.jsp").forward(request, response);
            return;
        }

        Linea linea = new Linea();
        linea.setNomLinea(nomLinea.trim());
        linea.setDescripcion(descripcion != null ? descripcion.trim() : "");

        boolean exito;

        if (esNuevo) {
            exito = lineaDAO.crear(linea);
        } else {
            linea.setCodLinea(Datos.codigo(idParam, "el registro"));
            exito = lineaDAO.actualizar(linea);
        }

        if (!exito) {
            request.setAttribute("mensajeError", "Ocurrió un error al guardar la línea.");
            request.setAttribute("linea", linea);
            request.getRequestDispatcher("/WEB-INF/vistas/lineas/formulario.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/lineas");
    }

    private void eliminarLinea(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int codLinea = Datos.codigo(request.getParameter("id"), "el registro");
        if (lineaDAO.tieneArticulosAsignados(codLinea)) {
            request.setAttribute("mensajeError",
                    "No se puede eliminar la línea porque tiene artículos asociados.");
            listarLineas(request);
            request.getRequestDispatcher("/WEB-INF/vistas/lineas/lista.jsp").forward(request, response);
            return;
        }
        if (!lineaDAO.eliminar(codLinea)) {
            request.setAttribute("mensajeError", "No se pudo eliminar el registro.");
            listarLineas(request);
            request.getRequestDispatcher("/WEB-INF/vistas/lineas/lista.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/lineas");
    }

    private void listarLineas(HttpServletRequest request) {
        request.setAttribute("listaLineas", lineaDAO.listarTodos());
    }
}
