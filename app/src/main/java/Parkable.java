/**
 * Capability interface for vehicles that may be stored in a Garage.
 * Implemented by Car and Bicycle.
 *
 * Consistency rule: when parking succeeds, BOTH sides of the relation
 * (vehicle -&gt; garage and garage -&gt; vehicle) must be updated.
 */
public interface Parkable {

    /**
     * @return true only if the garage is empty AND this vehicle is not
     *         currently parked elsewhere; both references are then updated.
     */
    boolean park(Garage garage);

    /**
     * @return true if the vehicle was parked and the garage was released; false otherwise.
     */
    boolean unpark();

    boolean isParked();

    Garage getGarage();
}
