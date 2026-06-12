package model;

/**
 * Contract for entities that can report capacity status and emit warnings.
 *
 * <p>Implemented by {@link TPSU}. Enables polymorphic notification handling
 * in the service layer.</p>
 */
public interface INotifikasi {

    /** Status when capacity usage is below the warning threshold. */
    String STATUS_AMAN = "AMAN";
    /** Status when capacity usage has reached the warning threshold (>= 80%). */
    String STATUS_PERINGATAN = "PERINGATAN";
    /** Status when capacity usage has reached or exceeded 100%. */
    String STATUS_PENUH = "PENUH";

    /**
     * @return the current usage percentage (0..n) of the entity.
     */
    double getPersentaseKapasitas();

    /**
     * Evaluates the current capacity status.
     *
     * @return one of {@link #STATUS_AMAN}, {@link #STATUS_PERINGATAN},
     *         or {@link #STATUS_PENUH}
     */
    String cekStatus();

    /**
     * Builds a human-readable warning message appropriate to the current
     * status. Implementations decide the wording (polymorphism).
     *
     * @return the warning text, or an "all clear" message when safe
     */
    String kirimPeringatan();
}
