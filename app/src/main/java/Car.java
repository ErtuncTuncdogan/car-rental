/**
 * Car: combustion + parkable.
 */
public class Car extends Vehicle implements CombustionVehicle, Parkable {

    private final int supportedFuelMask;
    private double fuelAmount;
    private Garage garage;

    public Car(String name, int supportedFuelMask) {
        this(name, supportedFuelMask, 0.0);
    }

    public Car(String name, int supportedFuelMask, double initialFuel) {
        super(name);
        this.supportedFuelMask = supportedFuelMask;
        this.fuelAmount = Math.max(0.0, initialFuel);
        this.garage = null;
    }

    // ---- CombustionVehicle ----
    @Override
    public boolean refuel(int fuelMask, double liters) {
        if (liters <= 0) return false;
        if ((supportedFuelMask & fuelMask) == 0) return false;
        fuelAmount += liters;
        return true;
    }

    @Override public int getSupportedFuelMask() { return supportedFuelMask; }
    @Override public double getFuelAmount()    { return fuelAmount; }

    // ---- Parkable ----
    @Override
    public boolean park(Garage g) {
        if (g == null) return false;
        if (this.garage != null) return false;     // already parked
        if (!g.isEmpty()) return false;            // garage occupied
        this.garage = g;
        g.setParkedVehicle(this);
        return true;
    }

    @Override
    public boolean unpark() {
        if (this.garage == null) return false;
        this.garage.setParkedVehicle(null);
        this.garage = null;
        return true;
    }

    @Override public boolean isParked() { return garage != null; }
    @Override public Garage  getGarage() { return garage; }

    // ---- Vehicle ----
    @Override public int typeOrder() { return 0; }
    @Override public String typeLabel() { return "Car"; }

    @Override
    public String toString() {
        return String.format(
            "[%d] Car \"%s\" | fuels=%s (mask=%d) | fuel=%.2fL | parked=%s",
            getId(), getName(),
            CombustionVehicle.describeMask(supportedFuelMask),
            supportedFuelMask,
            fuelAmount,
            isParked() ? ("yes (garage #" + garage.getNumber() + ")") : "no (-)"
        );
    }
}
