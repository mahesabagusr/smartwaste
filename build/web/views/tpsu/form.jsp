<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Form TPSU" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <h2 class="h4 mb-4">${empty tpsu ? 'Tambah' : 'Edit'} TPSU</h2>
        <div class="card sw-stat-card">
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/tpsu">
                    <input type="hidden" name="idTpsu" value="${tpsu.idTpsu}">
                    <div class="mb-3">
                        <label for="nama" class="form-label">Nama TPSU</label>
                        <input type="text" class="form-control" id="nama" name="nama"
                               value="<c:out value='${tpsu.nama}'/>" required>
                    </div>
                    <div class="mb-3">
                        <label for="lokasi" class="form-label">Lokasi</label>
                        <input type="text" class="form-control" id="lokasi" name="lokasi"
                               value="<c:out value='${tpsu.lokasi}'/>" required>
                    </div>
                    <div class="mb-3">
                        <label for="kapasitasMaks" class="form-label">Kapasitas Maksimum (kg)</label>
                        <input type="number" step="0.01" min="0.01" class="form-control"
                               id="kapasitasMaks" name="kapasitasMaks"
                               value="${tpsu.kapasitasMaks}" required>
                    </div>
                    <div class="mb-4">
                        <label for="volumeSekarang" class="form-label">Volume Sekarang (kg)</label>
                        <input type="number" step="0.01" min="0" class="form-control"
                               id="volumeSekarang" name="volumeSekarang"
                               value="${empty tpsu ? 0 : tpsu.volumeSekarang}">
                    </div>
                    <button type="submit" class="btn btn-success">Simpan</button>
                    <a href="${pageContext.request.contextPath}/tpsu" class="btn btn-link">Batal</a>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/views/partials/footer.jsp" %>
