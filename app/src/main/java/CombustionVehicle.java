/**
 * Capability interface for combustion-powered vehicles (Car, Motorboat).
 *
 * Fuels are stored as an integer BITMASK; a vehicle may support several fuels
 * combined with bitwise OR, e.g. (PETROL | LPG).
 *
 * Mapping XML &lt;fuelType&gt; integer -&gt; bitmask:
 *   The integer in XML IS the bitmask value (sum of constants below).
 *   Examples:
 *     1 = DIESEL
 *     2 = PETROL
 *     3 = DIESEL | PETROL
 *     4 = LPG
 *     5 = DIESEL | LPG
 *     8 = CNG
 *    15 = DIESEL | PETROL | LPG | CNG
 *   For non-combustion vehicles (Bicycle, Scooter) the &lt;fuelType&gt; element is omitted.
 */
public interface CombustionVehicle {

    int DIESEL = 1 << 0; // 1
    int PETROL = 1 << 1; // 2
    int LPG    = 1 << 2; // 4
    int CNG    = 1 << 3; // 8

    /**
     * Add fuel of the given type.
     * @return true if fuelMask is allowed by the vehicle and liters &gt; 0; false otherwise.
     */
    boolean refuel(int fuelMask, double liters);

    int getSupportedFuelMask();

    double getFuelAmount();

    /** Human-readable list of supported fuels, e.g. "PETROL|LPG". */
    static String describeMask(int mask) {
        if (mask == 0) return "NONE";
        StringBuilder sb = new StringBuilder();
        if ((mask & DIESEL) != 0) sb.append("DIESEL|");
        if ((mask & PETROL) != 0) sb.append("PETROL|");
        if ((mask & LPG)    != 0) sb.append("LPG|");
        if ((mask & CNG)    != 0) sb.append("CNG|");
        if (sb.length() == 0) return "UNKNOWN(" + mask + ")";
        sb.setLength(sb.length() - 1);
        return sb.toString();
    }
}
