<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Terjadi Kesalahan &middot; SmartWaste</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
<div class="container py-5 text-center">
    <h1 class="display-4 text-danger">Oops!</h1>
    <p class="lead">Terjadi kesalahan saat memproses permintaan Anda.</p>
    <c:if test="${not empty requestScope['jakarta.servlet.error.status_code']}">
        <p class="text-muted">Kode status: ${requestScope['jakarta.servlet.error.status_code']}</p>
    </c:if>
    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-success mt-3">
        Kembali ke Dashboard
    </a>
</div>
</body>
</html>
