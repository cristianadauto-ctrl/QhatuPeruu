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
import pe.qhatu.dao.GuiaEnvioDAO;
import pe.qhatu.dao.TiendaDAO;
import pe.qhatu.dao.TransportistaDAO;
import pe.qhatu.modelo.GuiaEnvio;
import pe.qhatu.modelo.GuiaDetalle;
import pe.qhatu.util.DatoInvalido;
import pe.qhatu.util.Datos;

@WebServlet("/guias")
public class GuiaEnvioServlet extends HttpServlet {

    private static final String VISTAS = "/WEB-INF/vistas/guias/";

    private final GuiaEnvioDAO guiaEnvioDAO = new GuiaEnvioDAO();
    private final TiendaDAO tiendaDAO = new TiendaDAO();
    private final TransportistaDAO transportistaDAO = new TransportistaDAO();
    private final ArticuloDAO articuloDAO = new ArticuloDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(request, response, null, null);
        } else if ("editar".equals(accion) || "ver".equals(accion)) {
            GuiaEnvio guia = guiaEnvioDAO.buscarPorId(Datos.codigo(request.getParameter("id"), "la guía"));
            if (guia == null) {
                mostrarLista(request, response, "La guía de envío solicitada no existe.");
            } else if ("editar".equals(accion)) {
                mostrarFormulario(request, response, guia, null);
            } else {
                request.setAttribute("guia", guia);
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
            response.sendRedirect(request.getContextPath() + "/guias");
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        GuiaEnvio guia = new GuiaEnvio();
        guia.setDetalles(new ArrayList<>());
        try {
            leer(request, guia);
            if (guiaEnvioDAO.guardar(guia)) {
                response.sendRedirect(request.getContextPath() + "/guias");
            } else {
                guia.setNumGuia(Datos.codigoOpcional(request.getParameter("numGuia")));
                mostrarFormulario(request, response, guia, "No se pudo guardar la guía. Inténtalo otra vez.");
            }
        } catch (DatoInvalido e) {
            // La guía nueva pudo recibir número antes de fallar: se vuelve al que mandó el formulario
            guia.setNumGuia(Datos.codigoOpcional(request.getParameter("numGuia")));
            mostrarFormulario(request, response, guia, e.getMessage());
        }
    }

    private void leer(HttpServletRequest request, GuiaEnvio guia) {
        guia.setNumGuia(Datos.codigoOpcional(request.getParameter("numGuia")));
        guia.setCodTienda(Datos.codigo(request.getParameter("codTienda"), "la tienda"));
        guia.setCodTransportista(Datos.codigo(request.getParameter("codTransportista"), "el transportista"));
        LocalDateTime fecha = Datos.fecha(request.getParameter("fechaSalida"), "la fecha de salida");
        guia.setFechaSalida(fecha != null ? fecha : LocalDateTime.now());

        String[] articulos = lista(request, "codArticulo[]");
        String[] precios = lista(request, "precioVenta[]");
        String[] enviadas = lista(request, "cantidadEnviada[]");
        if (articulos.length == 0) {
            throw new DatoInvalido("Agrega al menos un artículo a la guía.");
        }
        if (precios.length != articulos.length || enviadas.length != articulos.length) {
            throw new DatoInvalido("El detalle de la guía llegó incompleto.");
        }

        List<GuiaDetalle> detalles = guia.getDetalles();
        for (int i = 0; i < articulos.length; i++) {
            GuiaDetalle d = new GuiaDetalle();
            d.setCodArticulo(Datos.codigo(articulos[i], "el artículo"));
            d.setPrecioVenta(Datos.precio(precios[i], "el precio"));
            d.setCantidadEnviada(Datos.cantidad(enviadas[i], "la cantidad enviada"));
            detalles.add(d);
        }

        Set<Integer> vistos = new HashSet<>();
        for (GuiaDetalle d : detalles) {
            if (!vistos.add(d.getCodArticulo())) {
                throw new DatoInvalido("Hay un artículo repetido. Junta sus cantidades en una sola fila.");
            }
            if (d.getCantidadEnviada() == 0) {
                throw new DatoInvalido("La cantidad enviada debe ser mayor que 0.");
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
            if (guiaEnvioDAO.eliminar(Datos.codigo(request.getParameter("id"), "la guía"))) {
                response.sendRedirect(request.getContextPath() + "/guias");
            } else {
                mostrarLista(request, response, "No se pudo eliminar la guía.");
            }
        } catch (DatoInvalido e) {
            mostrarLista(request, response, "No se puede eliminar la guía. " + e.getMessage());
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response,
            GuiaEnvio guia, String error) throws ServletException, IOException {
        request.setAttribute("guia", guia);
        request.setAttribute("mensajeError", error);
        request.setAttribute("listaTiendas", tiendaDAO.listarTodos());
        request.setAttribute("listaTransportistas", transportistaDAO.listarTodos());
        request.setAttribute("listaArticulos", articuloDAO.listarTodos());
        request.getRequestDispatcher(VISTAS + "formulario.jsp").forward(request, response);
    }

    private void mostrarLista(HttpServletRequest request, HttpServletResponse response, String error)
            throws ServletException, IOException {
        request.setAttribute("mensajeError", error);
        request.setAttribute("listaGuias", guiaEnvioDAO.listarTodos());
        request.getRequestDispatcher(VISTAS + "lista.jsp").forward(request, response);
    }
}
