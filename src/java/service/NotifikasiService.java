package service;

import java.util.ArrayList;
import java.util.List;

import model.INotifikasi;
import model.TPSU;

/**
 * Business logic for capacity notifications.
 *
 * <p>Implements business rules 6-8: TPSU capacity is monitored, a warning is
 * raised at >= 80% and a "full" notification at >= 100%. Works polymorphically
 * through {@link INotifikasi}.</p>
 */
public class NotifikasiService {

    /**
     * @return the capacity status of the given notifiable entity.
     */
    public String cekStatus(INotifikasi entitas) {
        return entitas.cekStatus();
    }

    /**
     * @return a human-readable warning/notification message.
     */
    public String pesanPeringatan(INotifikasi entitas) {
        return entitas.kirimPeringatan();
    }

    /**
     * @return {@code true} if the entity needs attention (warning or full).
     */
    public boolean perluPerhatian(INotifikasi entitas) {
        String status = entitas.cekStatus();
        return INotifikasi.STATUS_PERINGATAN.equals(status)
                || INotifikasi.STATUS_PENUH.equals(status);
    }

    /**
     * Filters a list of TPSU down to those that have reached the warning
     * threshold or beyond.
     */
    public List<TPSU> daftarTpsuBermasalah(List<TPSU> semua) {
        List<TPSU> hasil = new ArrayList<>();
        for (TPSU tpsu : semua) {
            if (perluPerhatian(tpsu)) {
                hasil.add(tpsu);
            }
        }
        return hasil;
    }
}
