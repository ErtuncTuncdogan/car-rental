/**
 * Abstract base class for every vehicle in the system.
 *
 * ID rules:
 *  - assigned automatically in the constructor from a static counter
 *  - unique for the whole runtime (no duplicates)
 *  - applies both to vehicles created by the user and loaded from XML
 */
public abstract class Vehicle {

    private final int id;
    private String name;
    private static int nextId = 1;

    protected Vehicle(String name) {
        this.id = nextId++;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Stable, fixed type ordering used by the multi-criteria sort:
     *   Car (0) < Motorboat (1) < Bicycle (2) < Scooter (3)
     */
    public abstract int typeOrder();

    /** Short type label (e.g. "Car") used in toString and XML. */
    public abstract String typeLabel();

    @Override
    public abstract String toString();
}
