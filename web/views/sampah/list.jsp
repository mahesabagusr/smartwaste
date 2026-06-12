<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Sampah" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="h4 mb-0">Data Sampah</h2>
    <a href="${pageContext.request.contextPath}/sampah?action=form" class="btn btn-success">
        + Input Sampah
    </a>
</div>

<!-- Kirim muatan truk ke TPSU -->
<div class="card sw-stat-card mb-4">
    <div class="card-body">
        <h5 class="card-title">Kirim Muatan Truk ke TPSU</h5>
        <form method="post" action="${pageContext.request.contextPath}/sampah" class="row g-2 align-items-end">
            <input type="hidden" name="action" value="sendTruck">
            <div class="col-md-5">
                <label for="idTruk" class="form-label">Truk</label>
                <select class="form-select" id="idTruk" name="idTruk" required>
                    <option value="">-- pilih truk --</option>
                    <c:forEach var="t" items="${daftarTruk}">
                        <option value="${t.idTruk}">
                            <c:out value="${t.platNomor}"/>
                            (muatan <fmt:formatNumber value="${t.muatanSekarang}" maxFractionDigits="2"/> kg)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-5">
                <label for="idTpsu" class="form-label">TPSU Tujuan</label>
                <select class="form-select" id="idTpsu" name="idTpsu" required>
                    <option value="">-- pilih TPSU --</option>
                    <c:forEach var="p" items="${daftarTpsu}">
                        <option value="${p.idTpsu}">
                            <c:out value="${p.nama}"/>
                            (sisa <fmt:formatNumber value="${p.sisaKapasitas()}" maxFractionDigits="2"/> kg)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2 d-grid">
                <button type="submit" class="btn btn-primary">Kirim</button>
            </div>
        </form>
    </div>
</div>

<div class="card sw-stat-card">
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Jenis</th>
                        <th class="text-end">Berat (kg)</th>
                        <th>Asal</th>
                        <th>Tanggal</th>
                        <th>Truk</th>
                        <th>TPSU</th>
                        <th class="text-end">Aksi</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${daftarSampah}">
                        <tr>
                            <td>${s.idSampah}</td>
                            <td><c:out value="${s.tampilkanJenis()}"/></td>
                            <td class="text-end"><fmt:formatNumber value="${s.berat}" maxFractionDigits="2"/></td>
                            <td><c:out value="${s.asal}"/></td>
                            <td>${s.tanggal}</td>
                            <td>${empty s.idTruk ? '-' : s.idTruk}</td>
                            <td>${empty s.idTpsu ? '-' : s.idTpsu}</td>
                            <td class="text-end">
                                <form method="post" action="${pageContext.request.contextPath}/sampah"
                                      class="d-inline" onsubmit="return confirm('Hapus data sampah ini?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="idSampah" value="${s.idSampah}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Hapus</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty daftarSampah}">
                        <tr><td colspan="8" class="text-center text-muted">Belum ada data sampah.</td></tr>
                    </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="/views/partials/footer.jsp" %>
