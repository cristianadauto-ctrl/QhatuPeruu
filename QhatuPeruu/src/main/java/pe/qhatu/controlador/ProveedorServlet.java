package pe.qhatu.controlador;

import pe.qhatu.dao.ProveedorDAO;
import pe.qhatu.modelo.Proveedor;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.qhatu.util.Datos;

@WebServlet("/proveedores")
public class ProveedorServlet extends HttpServlet {

    private final ProveedorDAO proveedorDAO = new ProveedorDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion = request.getParameter("accion");

        if (accion == null) {
            accion = "listar";
        }

        switch (accion) {

            case "nuevo":
                request.getRequestDispatcher("/WEB-INF/vistas/proveedores/formulario.jsp").forward(request, response);
                break;

            case "editar":

                int idEditar = Datos.codigo(request.getParameter("id"), "el registro");
                Proveedor proveedorEditar = proveedorDAO.buscarPorId(idEditar);

                if (proveedorEditar == null) {

                    request.setAttribute("mensajeError", "El proveedor solicitado no existe.");
                    listarProveedores(request);
                    request.getRequestDispatcher("/WEB-INF/vistas/proveedores/lista.jsp").forward(request, response);
                    return;

                }

                request.setAttribute("proveedor", proveedorEditar);
                request.getRequestDispatcher("/WEB-INF/vistas/proveedores/formulario.jsp").forward(request, response);
                break;

            case "listar":
            default:

                listarProveedores(request);
                request.getRequestDispatcher("/WEB-INF/vistas/proveedores/lista.jsp").forward(request, response);
                break;

        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {


        String accion = request.getParameter("accion");

        if (accion == null) {
            response.sendRedirect(request.getContextPath() + "/proveedores");
            return;
        }

        switch (accion) {

            case "guardar":
                guardarProveedor(request, response);
                break;

            case "eliminar":
                eliminarProveedor(request, response);
                break;

            default:
                response.sendRedirect(request.getContextPath() + "/proveedores");
                break;

        }

    }

    private void guardarProveedor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("codProveedor");
        String nomProveedor = request.getParameter("nomProveedor");
        String representante = request.getParameter("representante");
        String direccion = request.getParameter("direccion");
        String ciudad = request.getParameter("ciudad");
        String departamento = request.getParameter("departamento");
        String codigoPostal = request.getParameter("codigoPostal");
        String telefono = request.getParameter("telefono");
        String fax = request.getParameter("fax");

        boolean esNuevo = Datos.codigoOpcional(idParam) == 0;

        if (nomProveedor == null || nomProveedor.trim().isEmpty()) {

            request.setAttribute("mensajeError", "El nombre del proveedor es obligatorio.");
            request.getRequestDispatcher("/WEB-INF/vistas/proveedores/formulario.jsp").forward(request, response);
            return;

        }

        Proveedor proveedor = new Proveedor();

        proveedor.setNomProveedor(nomProveedor.trim());
        proveedor.setRepresentante(representante != null ? representante.trim() : "");
        proveedor.setDireccion(direccion != null ? direccion.trim() : "");
        proveedor.setCiudad(ciudad != null ? ciudad.trim() : "");
        proveedor.setDepartamento(departamento != null ? departamento.trim() : "");
        proveedor.setCodigoPostal(codigoPostal != null ? codigoPostal.trim() : "");
        proveedor.setTelefono(telefono != null ? telefono.trim() : "");
        proveedor.setFax(fax != null ? fax.trim() : "");

        boolean exito;

        if (esNuevo) {

            exito = proveedorDAO.crear(proveedor);

        } else {

            proveedor.setCodProveedor(Datos.codigo(idParam, "el registro"));
            exito = proveedorDAO.actualizar(proveedor);

        }

        if (!exito) {

            request.setAttribute("mensajeError", "Ocurrió un error al guardar el proveedor.");
            request.setAttribute("proveedor", proveedor);
            request.getRequestDispatcher("/WEB-INF/vistas/proveedores/formulario.jsp").forward(request, response);
            return;

        }

        response.sendRedirect(request.getContextPath() + "/proveedores");

    }

    private void eliminarProveedor(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int codProveedor = Datos.codigo(request.getParameter("id"), "el registro");

        if (proveedorDAO.tieneArticulosAsignados(codProveedor)) {

            request.setAttribute("mensajeError",
                    "No se puede eliminar el proveedor porque tiene artículos asociados.");

            listarProveedores(request);

            request.getRequestDispatcher("/WEB-INF/vistas/proveedores/lista.jsp").forward(request, response);
            return;

        }

        if (!proveedorDAO.eliminar(codProveedor)) {
            request.setAttribute("mensajeError", "No se pudo eliminar el registro.");
            listarProveedores(request);
            request.getRequestDispatcher("/WEB-INF/vistas/proveedores/lista.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/proveedores");

    }

    private void listarProveedores(HttpServletRequest request) {

        request.setAttribute("listaProveedores", proveedorDAO.listarTodos());

    }

}
