<%@ page import="pe.qhatu.modelo.Rol" %>
<%@ include file="../includes/header.jsp" %>

<%
    Rol rol = (Rol) request.getAttribute("rol");
    boolean esEdicion = (rol != null);
    boolean yaExiste = esEdicion && rol.getCodRol() > 0;
    String mensajeError = (String) request.getAttribute("mensajeError");
%>

<h2><i class="bi bi-shield-<%= yaExiste ? "check" : "plus" %>"></i>
    <%= yaExiste ? "Editar Rol" : "Nuevo Rol" %>
</h2>

<% if (mensajeError != null) { %>
    <div class="alert alert-danger"><i class="bi bi-exclamation-triangle"></i> <%= Html.e(mensajeError) %></div>
<% } %>

<div class="card">
    <div class="card-body">
        <form action="${pageContext.request.contextPath}/roles" method="post">
            <%= Csrf.campo(session) %>
            <input type="hidden" name="accion" value="guardar">
            <% if (yaExiste) { %>
                <input type="hidden" name="codRol" value="<%= rol.getCodRol() %>">
            <% } %>

            <div class="mb-3">
                <label class="form-label">Nombre del Rol</label>
                <input type="text" class="form-control" name="nomRol" required
                       value="<%= Html.e(esEdicion ? rol.getNomRol() : "") %>">
            </div>

            <div class="mb-3">
                <label class="form-label">Descripción</label>
                <textarea class="form-control" name="descripcion" rows="3"><%= Html.e(esEdicion && rol.getDescripcion() != null ? rol.getDescripcion() : "") %></textarea>
            </div>

            <div class="mt-4">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-save"></i> Guardar
                </button>
                <a href="${pageContext.request.contextPath}/roles" class="btn btn-outline-secondary">
                    <i class="bi bi-x-circle"></i> Cancelar
                </a>
            </div>
        </form>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
