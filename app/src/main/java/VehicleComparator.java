import java.util.Comparator;

/**
 * Multi-criteria comparator. Order of keys:
 *   1. Parked first (parked vehicles come before not-parked).
 *   2. Type order: Car (0) &lt; Motorboat (1) &lt; Bicycle (2) &lt; Scooter (3).
 *   3. Name ascending (case-insensitive).
 *   4. Fuel type ascending (0 for non-combustion).
 *   5. Fuel amount ascending (0.0 for non-combustion).
 */
public class VehicleComparator implements Comparator<Vehicle> {

    @Override
    public int compare(Vehicle a, Vehicle b) {
        // 1) parked first
        boolean pa = (a instanceof Parkable) && ((Parkable) a).isParked();
        boolean pb = (b instanceof Parkable) && ((Parkable) b).isParked();
        if (pa != pb) return pa ? -1 : 1;

        // 2) type order
        int t = Integer.compare(a.typeOrder(), b.typeOrder());
        if (t != 0) return t;

        // 3) name ascending
        int n = a.getName().compareToIgnoreCase(b.getName());
        if (n != 0) return n;

        // 4) fuel type ascending
        int fa = (a instanceof CombustionVehicle) ? ((CombustionVehicle) a).getSupportedFuelMask() : 0;
        int fb = (b instanceof CombustionVehicle) ? ((CombustionVehicle) b).getSupportedFuelMask() : 0;
        int f = Integer.compare(fa, fb);
        if (f != 0) return f;

        // 5) fuel amount ascending
        double xa = (a instanceof CombustionVehicle) ? ((CombustionVehicle) a).getFuelAmount() : 0.0;
        double xb = (b instanceof CombustionVehicle) ? ((CombustionVehicle) b).getFuelAmount() : 0.0;
        return Double.compare(xa, xb);
    }
}
