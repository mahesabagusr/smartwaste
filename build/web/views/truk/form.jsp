<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Form Truk" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <h2 class="h4 mb-4">${empty truk ? 'Tambah' : 'Edit'} Truk Sampah</h2>
        <div class="card sw-stat-card">
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/truk">
                    <input type="hidden" name="idTruk" value="${truk.idTruk}">
                    <div class="mb-3">
                        <label for="platNomor" class="form-label">Plat Nomor</label>
                        <input type="text" class="form-control" id="platNomor" name="platNomor"
                               value="<c:out value='${truk.platNomor}'/>" required>
                    </div>
                    <div class="mb-3">
                        <label for="bebanMaks" class="form-label">Beban Maksimum (kg)</label>
                        <input type="number" step="0.01" min="0.01" class="form-control"
                               id="bebanMaks" name="bebanMaks" value="${truk.bebanMaks}" required>
                    </div>
                    <div class="mb-4">
                        <label for="muatanSekarang" class="form-label">Muatan Sekarang (kg)</label>
                        <input type="number" step="0.01" min="0" class="form-control"
                               id="muatanSekarang" name="muatanSekarang"
                               value="${empty truk ? 0 : truk.muatanSekarang}">
                    </div>
                    <button type="submit" class="btn btn-success">Simpan</button>
                    <a href="${pageContext.request.contextPath}/truk" class="btn btn-link">Batal</a>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/views/partials/footer.jsp" %>
