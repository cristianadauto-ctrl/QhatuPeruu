package pe.qhatu.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Puerta de entrada: codificación, CSRF, sesión y permisos de todas las peticiones. */
@WebFilter("/*")
public class FiltroSesion extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        request.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "same-origin");

        // La ruta ya resuelta por el servidor. Con getRequestURI() bastaba escribir
        // /resources/../usuarios o /usuarios;x para saltarse este filtro.
        String ruta = request.getServletPath();

        if (ruta.startsWith("/resources/")) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");

        if ("POST".equals(request.getMethod()) && !Csrf.valido(request)) {
            error(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "El formulario venció. Vuelve a abrirlo e inténtalo otra vez.");
            return;
        }

        if (!esPublica(ruta)) {
            HttpSession sesion = request.getSession(false);
            if (sesion == null || sesion.getAttribute("usuarioLogueado") == null) {
                pedirIngreso(request, response, ruta);
                return;
            }
            String modulo = ruta.substring(1);
            if (!Permisos.puede(sesion.getAttribute("nomRol"), modulo)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                request.getRequestDispatcher("/WEB-INF/vistas/acceso-denegado.jsp").forward(request, response);
                return;
            }
        }

        try {
            chain.doFilter(request, response);
        } catch (DatoInvalido e) {
            error(request, response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private static boolean esPublica(String ruta) {
        return ruta.isEmpty() || ruta.equals("/") || ruta.equals("/index.jsp")
                || ruta.equals("/login") || ruta.equals("/logout");
    }

    private static void pedirIngreso(HttpServletRequest request, HttpServletResponse response, String ruta)
            throws IOException {
        HttpSession sesion = request.getSession();
        if ("GET".equals(request.getMethod())) {
            String consulta = request.getQueryString();
            sesion.setAttribute("urlDestino", consulta == null ? ruta : ruta + "?" + consulta);
        }
        sesion.setAttribute("mensajeError", "Debe iniciar sesión para continuar.");
        response.sendRedirect(request.getContextPath() + "/login");
    }

    private static void error(HttpServletRequest request, HttpServletResponse response, int estado, String mensaje)
            throws ServletException, IOException {
        response.setStatus(estado);
        request.setAttribute("mensajeError", mensaje);
        request.getRequestDispatcher("/WEB-INF/vistas/error.jsp").forward(request, response);
    }
}
