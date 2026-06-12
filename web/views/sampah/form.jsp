<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Input Sampah" scope="request"/>
<%@ include file="/views/partials/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <h2 class="h4 mb-4">Input Sampah</h2>
        <div class="card sw-stat-card">
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/sampah">
                    <div class="mb-3">
                        <label for="kategori" class="form-label">Kategori</label>
                        <select class="form-select" id="kategori" name="kategori"
                                onchange="toggleKategori()">
                            <option value="ORGANIK">Organik</option>
                            <option value="ANORGANIK">Anorganik</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="berat" class="form-label">Berat (kg)</label>
                        <input type="number" step="0.01" min="0.01" class="form-control"
                               id="berat" name="berat" required>
                    </div>
                    <div class="mb-3">
                        <label for="asal" class="form-label">Asal</label>
                        <input type="text" class="form-control" id="asal" name="asal" required>
                    </div>

                    <div class="mb-3" id="grpOrganik">
                        <label for="kadarAir" class="form-label">Kadar Air (%)</label>
                        <input type="number" step="0.01" min="0" class="form-control"
                               id="kadarAir" name="kadarAir" value="0">
                    </div>

                    <div class="mb-3 d-none" id="grpAnorganik">
                        <label for="jenis" class="form-label">Jenis (plastik, logam, kaca, dll.)</label>
                        <input type="text" class="form-control" id="jenis" name="jenis">
                    </div>

                    <div class="mb-4">
                        <label for="idTruk" class="form-label">Muat ke Truk (opsional)</label>
                        <select class="form-select" id="idTruk" name="idTruk">
                            <option value="">-- tidak dimuat ke truk --</option>
                            <c:forEach var="t" items="${daftarTruk}">
                                <option value="${t.idTruk}"><c:out value="${t.platNomor}"/></option>
                            </c:forEach>
                        </select>
                        <div class="form-text">
                            Jika dipilih, sistem akan menolak bila melebihi kapasitas truk.
                        </div>
                    </div>

                    <button type="submit" class="btn btn-success">Simpan</button>
                    <a href="${pageContext.request.contextPath}/sampah" class="btn btn-link">Batal</a>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    function toggleKategori() {
        var kategori = document.getElementById('kategori').value;
        var organik = document.getElementById('grpOrganik');
        var anorganik = document.getElementById('grpAnorganik');
        var jenis = document.getElementById('jenis');
        if (kategori === 'ANORGANIK') {
            organik.classList.add('d-none');
            anorganik.classList.remove('d-none');
            jenis.required = true;
        } else {
            anorganik.classList.add('d-none');
            organik.classList.remove('d-none');
            jenis.required = false;
        }
    }
    document.addEventListener('DOMContentLoaded', toggleKategori);
</script>

<%@ include file="/views/partials/footer.jsp" %>
