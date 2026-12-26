<%@ page import="pe.qhatu.modelo.Tienda" %>
<%@ include file="../includes/header.jsp" %>

<%
    Tienda tienda = (Tienda) request.getAttribute("tienda");
    boolean esEdicion = (tienda != null);
    boolean yaExiste = esEdicion && tienda.getCodTienda() > 0;
    String mensajeError = (String) request.getAttribute("mensajeError");
%>

<h2><i class="bi bi-<%= yaExiste ? "pencil-square" : "plus-circle" %>"></i> <%= yaExiste ? "Editar Tienda" : "Nueva Tienda" %></h2>

<% if (mensajeError != null) { %>
    <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> <%= Html.e(mensajeError) %></div>
<% } %>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/tiendas" method="post">
            <%= Csrf.campo(session) %>
            <input type="hidden" name="accion" value="guardar">
            <% if (yaExiste) { %>
                <input type="hidden" name="codTienda" value="<%= tienda.getCodTienda() %>">
            <% } %>

            <div class="row g-3">
                <% if (yaExiste) { %>
                <div class="col-md-3">
                    <label class="form-label">Código</label>
                    <input type="text" class="form-control" value="<%= tienda.getCodTienda() %>" disabled>
                </div>
                <% } %>

                <div class="col-md-6">
                    <label class="form-label">Dirección</label>
                    <input type="text" class="form-control" name="direccion"
                           value="<%= Html.e(esEdicion && tienda.getDireccion() != null ? tienda.getDireccion() : "") %>">
                </div>

                <div class="col-md-6">
                    <label class="form-label">Distrito</label>
                    <input type="text" class="form-control" name="distrito"
                           value="<%= Html.e(esEdicion && tienda.getDistrito() != null ? tienda.getDistrito() : "") %>">
                </div>

                <div class="col-md-6">
                    <label class="form-label">Teléfono</label>
                    <input type="text" class="form-control" name="telefono"
                           value="<%= Html.e(esEdicion && tienda.getTelefono() != null ? tienda.getTelefono() : "") %>">
                </div>

                <div class="col-md-6">
                    <label class="form-label">Fax</label>
                    <input type="text" class="form-control" name="fax"
                           value="<%= Html.e(esEdicion && tienda.getFax() != null ? tienda.getFax() : "") %>">
                </div>

                <div class="col-12 text-center mt-4">
                    <button type="submit" class="btn btn-success">
                        <i class="bi bi-check-circle"></i> Guardar
                    </button>
                    <a href="${pageContext.request.contextPath}/tiendas" class="btn btn-secondary">
                        <i class="bi bi-x-circle"></i> Cancelar
                    </a>
                </div>
            </div>
        </form>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>