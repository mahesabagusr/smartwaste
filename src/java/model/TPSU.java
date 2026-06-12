package model;

import util.Constants;

/**
 * TPSU (Tempat Pembuangan Sampah Sementara) — a temporary disposal site
 * that receives waste and monitors its fill level.
 *
 * <p>Implements {@link INotifikasi}: it reports capacity status and emits
 * warnings when usage reaches the warning (80%) or full (100%) thresholds.</p>
 */
public class TPSU implements INotifikasi {

    private int idTpsu;
    private String nama;
    private String lokasi;
    private double kapasitasMaks;     // kg
    private double volumeSekarang;    // kg

    public TPSU() {
    }

    public TPSU(int idTpsu, String nama, String lokasi,
                double kapasitasMaks, double volumeSekarang) {
        this.idTpsu = idTpsu;
        this.nama = nama;
        this.lokasi = lokasi;
        this.kapasitasMaks = kapasitasMaks;
        this.volumeSekarang = volumeSekarang;
    }

    @Override
    public double getPersentaseKapasitas() {
        if (kapasitasMaks <= 0) {
            return 0.0;
        }
        return (volumeSekarang / kapasitasMaks) * 100.0;
    }

    @Override
    public String cekStatus() {
        double persen = getPersentaseKapasitas();
        if (persen >= Constants.MAX_CAPACITY_PERCENTAGE) {
            return STATUS_PENUH;
        }
        if (persen >= Constants.WARNING_CAPACITY_PERCENTAGE) {
            return STATUS_PERINGATAN;
        }
        return STATUS_AMAN;
    }

    @Override
    public String kirimPeringatan() {
        String persen = String.format("%.1f%%", getPersentaseKapasitas());
        switch (cekStatus()) {
            case STATUS_PENUH:
                return "PENUH: TPSU '" + nama + "' telah mencapai kapasitas maksimum (" + persen + ").";
            case STATUS_PERINGATAN:
                return "PERINGATAN: TPSU '" + nama + "' hampir penuh (" + persen + ").";
            default:
                return "AMAN: TPSU '" + nama + "' masih dalam kapasitas normal (" + persen + ").";
        }
    }

    /**
     * @return remaining free capacity in kg (never negative).
     */
    public double sisaKapasitas() {
        return Math.max(0.0, kapasitasMaks - volumeSekarang);
    }

    public int getIdTpsu() {
        return idTpsu;
    }

    public void setIdTpsu(int idTpsu) {
        this.idTpsu = idTpsu;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getLokasi() {
        return lokasi;
    }

    public void setLokasi(String lokasi) {
        this.lokasi = lokasi;
    }

    public double getKapasitasMaks() {
        return kapasitasMaks;
    }

    public void setKapasitasMaks(double kapasitasMaks) {
        this.kapasitasMaks = kapasitasMaks;
    }

    public double getVolumeSekarang() {
        return volumeSekarang;
    }

    public void setVolumeSekarang(double volumeSekarang) {
        this.volumeSekarang = volumeSekarang;
    }
}
