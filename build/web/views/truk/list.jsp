<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Truk" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="h4 mb-0">Manajemen Truk Sampah</h2>
    <a href="${pageContext.request.contextPath}/truk?action=form" class="btn btn-success">
        + Tambah Truk
    </a>
</div>

<div class="card sw-stat-card">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Plat Nomor</th>
                        <th class="text-end">Beban Maks (kg)</th>
                        <th class="text-end">Muatan (kg)</th>
                        <th class="text-end">Terisi</th>
                        <th class="text-end">Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="t" items="${daftarTruk}">
                        <tr>
                            <td>${t.idTruk}</td>
                            <td><c:out value="${t.platNomor}"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.bebanMaks}" maxFractionDigits="2"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.muatanSekarang}" maxFractionDigits="2"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.persentaseMuatan}" maxFractionDigits="1"/>%</td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/truk?action=form&id=${t.idTruk}"
                                   class="btn btn-sm btn-outline-primary">Edit</a>
                                <form method="post" action="${pageContext.request.contextPath}/truk"
                                      class="d-inline" onsubmit="return confirm('Hapus truk ini?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="idTruk" value="${t.idTruk}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Hapus</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty daftarTruk}">
                        <tr><td colspan="6" class="text-center text-muted">Belum ada data truk.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/views/partials/footer.jsp" %>
