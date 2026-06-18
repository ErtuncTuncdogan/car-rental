/**
 * Motorboat: combustion, NOT parkable.
 */
public class Motorboat extends Vehicle implements CombustionVehicle {

    private final int supportedFuelMask;
    private double fuelAmount;

    public Motorboat(String name, int supportedFuelMask) {
        this(name, supportedFuelMask, 0.0);
    }

    public Motorboat(String name, int supportedFuelMask, double initialFuel) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = Math.max(0.0, initialFuel);
    }

    @Override
    public boolean refuel(int fuelMask, double liters) {
        if (liters <= 0) return false;
        if ((supportedFuelMask & fuelMask) == 0) return false;
        fuelAmount += liters;
        return true;
    }

    @Override public int getSupportedFuelMask() { return supportedFuelMask; }
    @Override public double getFuelAmount()    { return fuelAmount; }

    @Override public int typeOrder() { return 1; }
    @Override public String typeLabel() { return "Motorboat"; }

    @Override
    public String toString() {
        return String.format(
            "[%d] Motorboat \"%s\" | fuels=%s (mask=%d) | fuel=%.2fL",
            getId(), getName(),
            CombustionVehicle.describeMask(supportedFuelMask),
            supportedFuelMask,
            fuelAmount
        );
    }
}
