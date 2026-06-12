<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Dashboard" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h2 class="h4 mb-0">Dashboard Statistik</h2>
</div>

<c:choose>
    <c:when test="${empty stats}">
        <div class="alert alert-warning">Statistik tidak tersedia saat ini.</div>
    </c:when>
    <c:otherwise>
        <!-- Summary cards -->
        <div class="row g-3 mb-4">
            <div class="col-6 col-lg-3">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <div class="text-muted small">Total Berat Sampah</div>
                        <div class="display-6 text-success">
                            <fmt:formatNumber value="${stats.totalBerat}" maxFractionDigits="2"/>
                        </div>
                        <div class="text-muted small">kg</div>
                    </div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <div class="text-muted small">Jumlah Record Sampah</div>
                        <div class="display-6">${stats.totalSampah}</div>
                    </div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <div class="text-muted small">Jumlah TPSU</div>
                        <div class="display-6">${stats.totalTpsu}</div>
                    </div>
                </div>
            </div>
            <div class="col-6 col-lg-3">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <div class="text-muted small">Jumlah Truk</div>
                        <div class="display-6">${stats.totalTruk}</div>
                    </div>
                </div>
            </div>
        </div>

        <div class="row g-3">
            <!-- Per-category breakdown -->
            <div class="col-lg-6">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <h5 class="card-title">Berat per Kategori</h5>
                        <table class="table table-sm mb-0">
                            <thead>
                                <tr><th>Kategori</th><th class="text-end">Jumlah</th><th class="text-end">Berat (kg)</th></tr>
                            </thead>
                            <tbody>
                                <c:forEach var="entry" items="${stats.beratPerKategori}">
                                    <tr>
                                        <td><c:out value="${entry.key}"/></td>
                                        <td class="text-end">${stats.countPerKategori[entry.key]}</td>
                                        <td class="text-end">
                                            <fmt:formatNumber value="${entry.value}" maxFractionDigits="2"/>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty stats.beratPerKategori}">
                                    <tr><td colspan="3" class="text-muted text-center">Belum ada data.</td></tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <!-- TPSU warnings -->
            <div class="col-lg-6">
                <div class="card sw-stat-card h-100">
                    <div class="card-body">
                        <h5 class="card-title">
                            Peringatan Kapasitas TPSU
                            <span class="badge bg-warning text-dark ms-1">&ge;80%: ${stats.tpsuPeringatan}</span>
                            <span class="badge bg-danger ms-1">&ge;100%: ${stats.tpsuPenuh}</span>
                        </h5>
                        <c:choose>
                            <c:when test="${empty stats.tpsuBermasalah}">
                                <p class="text-muted mb-0">Semua TPSU dalam kapasitas aman.</p>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="t" items="${stats.tpsuBermasalah}">
                                    <div class="mb-3">
                                        <div class="d-flex justify-content-between">
                                            <span><c:out value="${t.nama}"/></span>
                                            <span class="${t.cekStatus() eq 'PENUH' ? 'status-penuh' : 'status-peringatan'}">
                                                <fmt:formatNumber value="${t.persentaseKapasitas}" maxFractionDigits="1"/>%
                                            </span>
                                        </div>
                                        <div class="progress sw-capacity-bar">
                                            <div class="progress-bar ${t.cekStatus() eq 'PENUH' ? 'bg-danger' : 'bg-warning'}"
                                                 role="progressbar"
                                                 style="width: ${t.persentaseKapasitas gt 100 ? 100 : t.persentaseKapasitas}%">
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/views/partials/footer.jsp" %>
