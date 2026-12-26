<%@ page import="pe.qhatu.modelo.Articulo" %>
<%@ page import="pe.qhatu.modelo.Linea" %>
<%@ page import="pe.qhatu.modelo.Proveedor" %>
<%@ page import="java.util.List" %>
<%@ include file="../includes/header.jsp" %>

<%
    Articulo articulo = (Articulo) request.getAttribute("articulo");
    boolean esEdicion = (articulo != null);
    boolean yaExiste = esEdicion && articulo.getCodArticulo() > 0;

    List<Linea> listaLineas =
            (List<Linea>) request.getAttribute("listaLineas");

    List<Proveedor> listaProveedores =
            (List<Proveedor>) request.getAttribute("listaProveedores");

    String mensajeError =
            (String) request.getAttribute("mensajeError");
%>

<h2>
    <i class="bi bi-box-seam"></i>
    <%= yaExiste ? "Editar Artículo" : "Nuevo Artículo" %>
</h2>

<% if (mensajeError != null) { %>
<div class="alert alert-danger">
    <i class="bi bi-exclamation-triangle"></i>
    <%= Html.e(mensajeError) %>
</div>
<% } %>

<div class="card">
    <div class="card-body">

        <form action="${pageContext.request.contextPath}/articulos"
              method="post">
            <%= Csrf.campo(session) %>

            <input type="hidden"
                   name="accion"
                   value="guardar">

            <% if(esEdicion){ %>

            <input type="hidden"
                   name="codArticulo"
                   value="<%= articulo.getCodArticulo() %>">

            <% } %>

            <div class="row g-3">

                <div class="col-md-6">

                    <label class="form-label">Línea</label>

                    <select class="form-select"
                            name="codLinea"
                            required>

                        <option value="">Seleccione...</option>

                        <%

                        if(listaLineas!=null){

                        for(Linea l : listaLineas){

                        boolean seleccionado =
                        esEdicion &&
                        articulo.getCodLinea()==l.getCodLinea();

                        %>

                        <option value="<%= l.getCodLinea() %>"
                                <%= seleccionado?"selected":"" %>>

                            <%= Html.e(l.getNomLinea()) %>

                        </option>

                        <% }} %>

                    </select>

                </div>

                <div class="col-md-6">

                    <label class="form-label">Proveedor</label>

                    <select class="form-select"
                            name="codProveedor"
                            required>

                        <option value="">Seleccione...</option>

                        <%

                        if(listaProveedores!=null){

                        for(Proveedor p : listaProveedores){

                        boolean seleccionado=
                        esEdicion &&
                        articulo.getCodProveedor()==p.getCodProveedor();

                        %>

                        <option value="<%= p.getCodProveedor() %>"
                                <%= seleccionado?"selected":"" %>>

                            <%= Html.e(p.getNomProveedor()) %>

                        </option>

                        <% }} %>

                    </select>

                </div>

                <div class="col-md-6">

                    <label class="form-label">
                        Descripción
                    </label>

                    <input
                        type="text"
                        class="form-control"
                        name="descripcionArticulo"
                        required
                        value="<%= Html.e(esEdicion ? articulo.getDescripcionArticulo() : "") %>">

                </div>

                <div class="col-md-6">

                    <label class="form-label">
                        Presentación
                    </label>

                    <input
                        type="text"
                        class="form-control"
                        name="presentacion"
                        value="<%= Html.e(esEdicion ? articulo.getPresentacion() : "") %>">

                </div>

                <div class="col-md-4">

                    <label class="form-label">
                        Precio Proveedor
                    </label>

                    <input
                        type="number"
                        step="0.01"
                        class="form-control"
                        name="precioProveedor"
                        value="<%= Html.e(esEdicion ? articulo.getPrecioProveedor() : "") %>">

                </div>

                <div class="col-md-4">

                    <label class="form-label">
                        Stock Actual
                    </label>

                    <input
                        type="number"
                        class="form-control"
                        name="stockActual"
                        value="<%= Html.e(esEdicion ? articulo.getStockActual() : "") %>">

                </div>

                <div class="col-md-4">

                    <label class="form-label">
                        Stock Mínimo
                    </label>

                    <input
                        type="number"
                        class="form-control"
                        name="stockMinimo"
                        value="<%= Html.e(esEdicion ? articulo.getStockMinimo() : "") %>">

                </div>

                <div class="col-md-4">

                    <label class="form-label">
                        Estado
                    </label>

                    <select class="form-select"
                            name="descontinuado">

                        <option value="0"
                                <%= (!esEdicion || !articulo.isDescontinuado()) ? "selected":"" %>>

                            Activo

                        </option>

                        <option value="1"
                                <%= (esEdicion && articulo.isDescontinuado()) ? "selected":"" %>>

                            Descontinuado

                        </option>

                    </select>

                </div>

            </div>

            <div class="mt-4">

                <!-- CORREGIDO: btn-success en lugar de btn-primary -->
                <button class="btn btn-success">

                    <i class="bi bi-save"></i>

                    Guardar

                </button>

                <a href="${pageContext.request.contextPath}/articulos"
                   class="btn btn-secondary">

                    Cancelar

                </a>

            </div>

        </form>

    </div>
</div>

<%@ include file="../includes/footer.jsp" %>