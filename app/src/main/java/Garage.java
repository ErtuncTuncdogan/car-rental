/**
 * A single garage slot. Holds at most one Parkable vehicle.
 * The Parkable.park / Parkable.unpark methods are responsible for keeping
 * both sides of the relation in sync; this class only exposes setters used
 * internally by those methods.
 */
public class Garage {

    private final int number;
    private Parkable parkedVehicle;

    public Garage(int number) {
        this.number = number;
        this.parkedVehicle = null;
    }

    public int getNumber() {
        return number;
    }

    public boolean isEmpty() {
        return parkedVehicle == null;
    }

    public Parkable getParkedVehicle() {
        return parkedVehicle;
    }

    /** Package-internal: called by Parkable implementations only. */
    void setParkedVehicle(Parkable v) {
        this.parkedVehicle = v;
    }

    @Override
    public String toString() {
        return "Garage #" + number + " [" + (isEmpty() ? "empty" : "occupied") + "]";
    }
}
