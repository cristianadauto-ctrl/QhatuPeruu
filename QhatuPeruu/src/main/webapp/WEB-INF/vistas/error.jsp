<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ page import="pe.qhatu.util.Html" %>
<%
    Object mensaje = request.getAttribute("mensajeError");
    if (mensaje == null) {
        mensaje = response.getStatus() == 404
                ? "Esa página no existe."
                : "Algo falló de nuestro lado. El error quedó registrado.";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>QhatuPerú</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex min-vh-100 align-items-center justify-content-center bg-light">
    <main class="text-center p-4">
        <h1 class="h3 mb-3"><%= Html.e(mensaje) %></h1>
        <button type="button" class="btn btn-primary" onclick="history.back()">Volver</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/dashboard">Ir al inicio</a>
    </main>
</body>
</html>
