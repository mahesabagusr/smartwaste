<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="TPSU" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="h4 mb-0">Manajemen TPSU</h2>
    <a href="${pageContext.request.contextPath}/tpsu?action=form" class="btn btn-success">
        + Tambah TPSU
    </a>
</div>

<div class="card sw-stat-card">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Nama</th>
                        <th>Lokasi</th>
                        <th class="text-end">Kapasitas (kg)</th>
                        <th class="text-end">Volume (kg)</th>
                        <th class="text-end">Terisi</th>
                        <th>Status</th>
                        <th class="text-end">Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="t" items="${daftarTpsu}">
                        <tr>
                            <td>${t.idTpsu}</td>
                            <td><c:out value="${t.nama}"/></td>
                            <td><c:out value="${t.lokasi}"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.kapasitasMaks}" maxFractionDigits="2"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.volumeSekarang}" maxFractionDigits="2"/></td>
                            <td class="text-end"><fmt:formatNumber value="${t.persentaseKapasitas}" maxFractionDigits="1"/>%</td>
                            <td>
                                <c:choose>
                                    <c:when test="${t.cekStatus() eq 'PENUH'}"><span class="status-penuh">PENUH</span></c:when>
                                    <c:when test="${t.cekStatus() eq 'PERINGATAN'}"><span class="status-peringatan">PERINGATAN</span></c:when>
                                    <c:otherwise><span class="status-aman">AMAN</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="text-end">
                                <a href="${pageContext.request.contextPath}/tpsu?action=form&id=${t.idTpsu}"
                                   class="btn btn-sm btn-outline-primary">Edit</a>
                                <form method="post" action="${pageContext.request.contextPath}/tpsu"
                                      class="d-inline" onsubmit="return confirm('Hapus TPSU ini?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="idTpsu" value="${t.idTpsu}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Hapus</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty daftarTpsu}">
                        <tr><td colspan="8" class="text-center text-muted">Belum ada data TPSU.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/views/partials/footer.jsp" %>
