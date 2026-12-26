package pe.qhatu.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import pe.qhatu.dao.ArticuloDAO;
import pe.qhatu.dao.OrdenCompraDAO;
import pe.qhatu.modelo.OrdenCompra;
import pe.qhatu.modelo.OrdenDetalle;
import pe.qhatu.util.DatoInvalido;
import pe.qhatu.util.Datos;

@WebServlet("/compras")
public class OrdenCompraServlet extends HttpServlet {

    private static final String VISTAS = "/WEB-INF/vistas/compras/";

    private final OrdenCompraDAO ordenCompraDAO = new OrdenCompraDAO();
    private final ArticuloDAO articuloDAO = new ArticuloDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(request, response, null, null);
        } else if ("editar".equals(accion) || "ver".equals(accion)) {
            OrdenCompra orden = ordenCompraDAO.buscarPorId(Datos.codigo(request.getParameter("id"), "la orden"));
            if (orden == null) {
                mostrarLista(request, response, "La orden de compra solicitada no existe.");
            } else if ("editar".equals(accion)) {
                mostrarFormulario(request, response, orden, null);
            } else {
                request.setAttribute("orden", orden);
                request.getRequestDispatcher(VISTAS + "ver.jsp").forward(request, response);
            }
        } else {
            mostrarLista(request, response, null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if ("guardar".equals(accion)) {
            guardar(request, response);
        } else if ("eliminar".equals(accion)) {
            eliminar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/compras");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        OrdenCompra orden = new OrdenCompra();
        orden.setDetalles(new ArrayList<>());
        try {
            leer(request, orden);
            if (ordenCompraDAO.guardar(orden)) {
                response.sendRedirect(request.getContextPath() + "/compras");
            } else {
                orden.setNumOrden(Datos.codigoOpcional(request.getParameter("numOrden")));
                mostrarFormulario(request, response, orden, "No se pudo guardar la orden. Inténtalo otra vez.");
            }
        } catch (DatoInvalido e) {
            // La orden nueva pudo recibir número antes de fallar: se vuelve al que mandó el formulario
            orden.setNumOrden(Datos.codigoOpcional(request.getParameter("numOrden")));
            mostrarFormulario(request, response, orden, e.getMessage());
        }
    }

    private void leer(HttpServletRequest request, OrdenCompra orden) {
        orden.setNumOrden(Datos.codigoOpcional(request.getParameter("numOrden")));
        LocalDateTime fecha = Datos.fecha(request.getParameter("fechaOrden"), "la fecha de la orden");
        orden.setFechaOrden(fecha != null ? fecha : LocalDateTime.now());
        orden.setFechaIngreso(Datos.fecha(request.getParameter("fechaIngreso"), "la fecha de ingreso"));

        String[] articulos = lista(request, "codArticulo[]");
        String[] precios = lista(request, "precioCompra[]");
        String[] solicitadas = lista(request, "cantidadSolicitada[]");
        String[] recibidas = lista(request, "cantidadRecibida[]");
        if (articulos.length == 0) {
            throw new DatoInvalido("Agrega al menos un artículo a la orden.");
        }
        if (precios.length != articulos.length || solicitadas.length != articulos.length
                || recibidas.length != articulos.length) {
            throw new DatoInvalido("El detalle de la orden llegó incompleto.");
        }

        List<OrdenDetalle> detalles = orden.getDetalles();
        for (int i = 0; i < articulos.length; i++) {
            OrdenDetalle d = new OrdenDetalle();
            d.setCodArticulo(Datos.codigo(articulos[i], "el artículo"));
            d.setPrecioCompra(Datos.precio(precios[i], "el precio"));
            d.setCantidadSolicitada(Datos.cantidad(solicitadas[i], "la cantidad pedida"));
            d.setCantidadRecibida(Datos.cantidad(recibidas[i], "la cantidad recibida"));
            d.setEstado(OrdenDetalle.estadoSegun(d.getCantidadSolicitada(), d.getCantidadRecibida()));
            detalles.add(d);
        }

        Set<Integer> vistos = new HashSet<>();
        for (OrdenDetalle d : detalles) {
            if (!vistos.add(d.getCodArticulo())) {
                throw new DatoInvalido("Hay un artículo repetido. Junta sus cantidades en una sola fila.");
            }
            if (d.getCantidadSolicitada() == 0) {
                throw new DatoInvalido("La cantidad pedida debe ser mayor que 0.");
            }
            if (d.getCantidadRecibida() > d.getCantidadSolicitada()) {
                throw new DatoInvalido("No se puede recibir más de lo que se pidió.");
            }
        }
    }

    private static String[] lista(HttpServletRequest request, String nombre) {
        String[] valores = request.getParameterValues(nombre);
        return valores == null ? new String[0] : valores;
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if (ordenCompraDAO.eliminar(Datos.codigo(request.getParameter("id"), "la orden"))) {
                response.sendRedirect(request.getContextPath() + "/compras");
            } else {
                mostrarLista(request, response, "No se pudo eliminar la orden.");
            }
        } catch (DatoInvalido e) {
            mostrarLista(request, response, "No se puede eliminar la orden. " + e.getMessage());
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
            OrdenCompra orden, String error) throws ServletException, IOException {
        request.setAttribute("orden", orden);
        request.setAttribute("mensajeError", error);
        request.setAttribute("listaArticulos", articuloDAO.listarTodos());
        request.getRequestDispatcher(VISTAS + "formulario.jsp").forward(request, response);
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        request.setAttribute("mensajeError", error);
        request.setAttribute("listaCompras", ordenCompraDAO.listarTodos());
        request.getRequestDispatcher(VISTAS + "lista.jsp").forward(request, response);
    }
}
