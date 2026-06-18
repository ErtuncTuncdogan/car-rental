/**
 * Bicycle: parkable, no fuel.
 */
public class Bicycle extends Vehicle implements Parkable {

    private Garage garage;

    public Bicycle(String name) {
        super(name);
        this.garage = null;
    }

    @Override
    public boolean park(Garage g) {
        if (g == null) return false;
        if (this.garage != null) return false;
        if (!g.isEmpty()) return false;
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

    @Override public int typeOrder() { return 2; }
    @Override public String typeLabel() { return "Bicycle"; }

    @Override
    public String toString() {
        return String.format(
            "[%d] Bicycle \"%s\" | parked=%s",
            getId(), getName(),
            isParked() ? ("yes (garage #" + garage.getNumber() + ")") : "no (-)"
        );
    }
}
