<%@ page import="pe.qhatu.modelo.Proveedor" %>
<%@ page import="java.util.List" %>
<%@ include file="../includes/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2><i class="bi bi-truck"></i> Reporte de Proveedores</h2>
    <div>
        <button onclick="window.print()" class="btn btn-outline-primary">
            <i class="bi bi-printer"></i> Imprimir
        </button>
        <a href="${pageContext.request.contextPath}/reportes" class="btn btn-secondary">
            <i class="bi bi-arrow-left"></i> Volver
        </a>
    </div>
</div>

<div class="card">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Proveedor</th>
                        <th>Representante</th>
                        <th>Direcci&oacute;n</th>
                        <th>Ciudad</th>
                        <th>Departamento</th>
                        <th>Tel&eacute;fono</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        List<Proveedor> lista = (List<Proveedor>) request.getAttribute("listaProveedores");
                        int contador = 1;
                        if (lista != null && !lista.isEmpty()) {
                            for (Proveedor p : lista) {
                    %>
                    <tr>
                        <td><%= Html.e(contador++) %></td>
                        <td><%= Html.e(p.getNomProveedor()) %></td>
                        <td><%= Html.e(p.getRepresentante() != null ? p.getRepresentante() : "-") %></td>
                        <td><%= Html.e(p.getDireccion() != null ? p.getDireccion() : "-") %></td>
                        <td><%= Html.e(p.getCiudad() != null ? p.getCiudad() : "-") %></td>
                        <td><%= Html.e(p.getDepartamento() != null ? p.getDepartamento() : "-") %></td>
                        <td><%= Html.e(p.getTelefono() != null ? p.getTelefono() : "-") %></td>
                    </tr>
                    <%
                            }
                        } else {
                    %>
                    <tr>
                        <td colspan="7" class="text-center text-muted">No hay proveedores registrados.</td>
                    </tr>
                    <% } %>
                </tbody>
                <tfoot>
                    <tr>
                        <td colspan="7" class="text-end">
                            <strong>Total: <%= Html.e(lista != null ? lista.size() : 0) %> proveedores</strong>
                        </td>
                    </tr>
                </tfoot>
            </table>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jsp" %>
