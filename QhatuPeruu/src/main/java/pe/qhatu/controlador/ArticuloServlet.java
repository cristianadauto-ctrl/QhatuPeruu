package pe.qhatu.controlador;

import pe.qhatu.dao.ArticuloDAO;
import pe.qhatu.dao.LineaDAO;
import pe.qhatu.dao.ProveedorDAO;
import pe.qhatu.modelo.Articulo;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.qhatu.util.Datos;

@WebServlet("/articulos")
public class ArticuloServlet extends HttpServlet {

    private final ArticuloDAO articuloDAO = new ArticuloDAO();
    private final LineaDAO lineaDAO = new LineaDAO();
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

                request.setAttribute("listaLineas", lineaDAO.listarTodos());
                request.setAttribute("listaProveedores", proveedorDAO.listarTodos());

                request.getRequestDispatcher("/WEB-INF/vistas/articulos/formulario.jsp")
                        .forward(request, response);

                break;

            case "editar":

                int idEditar = Datos.codigo(request.getParameter("id"), "el registro");

                Articulo articuloEditar = articuloDAO.buscarPorId(idEditar);

                if (articuloEditar == null) {

                    request.setAttribute("mensajeError",
                            "El artículo solicitado no existe.");

                    listarArticulos(request);

                    request.getRequestDispatcher("/WEB-INF/vistas/articulos/lista.jsp")
                            .forward(request, response);

                    return;
                }

                request.setAttribute("articulo", articuloEditar);
                request.setAttribute("listaLineas", lineaDAO.listarTodos());
                request.setAttribute("listaProveedores", proveedorDAO.listarTodos());

                request.getRequestDispatcher("/WEB-INF/vistas/articulos/formulario.jsp")
                        .forward(request, response);

                break;

            case "listar":
            default:

                listarArticulos(request);

                request.getRequestDispatcher("/WEB-INF/vistas/articulos/lista.jsp")
                        .forward(request, response);

                break;

        }

    }

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {


        String accion = request.getParameter("accion");

        if (accion == null) {

            response.sendRedirect(request.getContextPath() + "/articulos");
            return;

        }

        switch (accion) {

            case "guardar":

                guardarArticulo(request, response);

                break;

            case "eliminar":

                eliminarArticulo(request, response);

                break;

            default:

                response.sendRedirect(request.getContextPath() + "/articulos");

                break;

        }

    }

    private void guardarArticulo(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("codArticulo");

        String codLinea = request.getParameter("codLinea");
        String codProveedor = request.getParameter("codProveedor");
        String descripcion = request.getParameter("descripcionArticulo");
        String presentacion = request.getParameter("presentacion");
        String precio = request.getParameter("precioProveedor");
        String stockActual = request.getParameter("stockActual");
        String stockMinimo = request.getParameter("stockMinimo");
        String descontinuado = request.getParameter("descontinuado");

        boolean esNuevo = Datos.codigoOpcional(idParam) == 0;

        if (codLinea == null || codLinea.trim().isEmpty()
                || codProveedor == null || codProveedor.trim().isEmpty()
                || descripcion == null || descripcion.trim().isEmpty()) {

            request.setAttribute("mensajeError",
                    "La línea, proveedor y descripción son obligatorios.");

            request.setAttribute("listaLineas", lineaDAO.listarTodos());
            request.setAttribute("listaProveedores", proveedorDAO.listarTodos());

            request.getRequestDispatcher("/WEB-INF/vistas/articulos/formulario.jsp")
                    .forward(request, response);

            return;
        }

        Articulo articulo = new Articulo();

        articulo.setCodLinea(Datos.codigo(codLinea, "la línea"));
        articulo.setCodProveedor(Datos.codigo(codProveedor, "el proveedor"));
        articulo.setDescripcionArticulo(descripcion.trim());

        articulo.setPresentacion(
                presentacion != null ? presentacion.trim() : "");

        articulo.setPrecioProveedor(
                Datos.precio(precio, "el precio"));

        articulo.setStockActual(
                Datos.cantidad(stockActual, "el stock actual"));

        articulo.setStockMinimo(
                Datos.cantidad(stockMinimo, "el stock mínimo"));

        articulo.setDescontinuado("1".equals(descontinuado));

        boolean exito;

        if (esNuevo) {

            exito = articuloDAO.crear(articulo);

        } else {

            articulo.setCodArticulo(Datos.codigo(idParam, "el registro"));

            exito = articuloDAO.actualizar(articulo);

        }

        if (!exito) {

            request.setAttribute("mensajeError",
                    "Ocurrió un error al guardar el artículo.");

            request.setAttribute("articulo", articulo);
            request.setAttribute("listaLineas", lineaDAO.listarTodos());
            request.setAttribute("listaProveedores", proveedorDAO.listarTodos());

            request.getRequestDispatcher("/WEB-INF/vistas/articulos/formulario.jsp")
                    .forward(request, response);

            return;

        }

        response.sendRedirect(request.getContextPath() + "/articulos");

    }

    private void eliminarArticulo(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        int codArticulo = Datos.codigo(request.getParameter("id"), "el registro");

        if (articuloDAO.tieneDetallesOrden(codArticulo)
                || articuloDAO.tieneDetallesGuia(codArticulo)) {

            request.setAttribute("mensajeError",
                    "No se puede eliminar el artículo porque tiene movimientos registrados.");

            listarArticulos(request);

            request.getRequestDispatcher("/WEB-INF/vistas/articulos/lista.jsp")
                    .forward(request, response);

            return;

        }

        if (!articuloDAO.eliminar(codArticulo)) {
            request.setAttribute("mensajeError", "No se pudo eliminar el registro.");
            listarArticulos(request);
            request.getRequestDispatcher("/WEB-INF/vistas/articulos/lista.jsp").forward(request, response);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/articulos");

    }

    private void listarArticulos(HttpServletRequest request) {

        request.setAttribute("listaArticulos",
                articuloDAO.listarTodos());

    }

}
