/**
 * Scooter: not combustion, not parkable.
 */
public class Scooter extends Vehicle {

    public Scooter(String name) {
        super(name);
    }

    @Override public int typeOrder() { return 3; }
    @Override public String typeLabel() { return "Scooter"; }

    @Override
    public String toString() {
        return String.format("[%d] Scooter \"%s\"", getId(), getName());
    }
}
