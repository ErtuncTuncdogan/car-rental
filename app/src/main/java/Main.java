import java.util.Scanner;

/**
 * Console entry point.
 *
 * Run:
 *   javac *.java
 *   java Main
 *
 * Reads vehicles.xml at startup and writes vehicles_out.xml on exit.
 */
public class Main {

    private static final String IN_XML  = "vehicles.xml";
    private static final String OUT_XML = "vehicles_out.xml";

    public static void main(String[] args) {
        Rental rental = new Rental(5);
        try { rental.loadFromXml(IN_XML); }
        catch (Exception ex) { System.out.println("XML load error: " + ex.getMessage()); }

        Scanner sc = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n=== Vehicle Rental ===");
            System.out.println("1. Print all vehicles (sorted)");
            System.out.println("2. Add a new vehicle");
            System.out.println("3. Park a vehicle in a garage");
            System.out.println("4. Unpark a vehicle");
            System.out.println("5. Refuel a combustion vehicle");
            System.out.println("6. Remove a vehicle by ID");
            System.out.println("7. Show garages");
            System.out.println("0. Save & exit");
            System.out.print("> ");
            String line = sc.nextLine().trim();
            switch (line) {
                case "1":
                    rental.sortVehicles();
                    rental.printAll();
                    break;
                case "2":
                    addFlow(sc, rental);
                    break;
                case "3":
                    parkFlow(sc, rental);
                    break;
                case "4":
                    unparkFlow(sc, rental);
                    break;
                case "5":
                    refuelFlow(sc, rental);
                    break;
                case "6":
                    System.out.print("Vehicle ID: ");
                    System.out.println(rental.removeById(readInt(sc)));
                    break;
                case "7":
                    for (Garage g : rental.getGarages()) {
                        System.out.println("  " + g
                            + (g.isEmpty() ? "" : " -> vehicle ID " + ((Vehicle) g.getParkedVehicle()).getId()));
                    }
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown choice.");
            }
        }

        try { rental.saveToXml(OUT_XML); }
        catch (Exception ex) { System.out.println("XML save error: " + ex.getMessage()); }
        sc.close();
    }

    // ------------------------------------------------------------------

    private static void addFlow(Scanner sc, Rental rental) {
        System.out.println("Type: 1=Car  2=Motorboat  3=Bicycle  4=Scooter");
        System.out.print("> ");
        int t = readInt(sc);
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }

        switch (t) {
            case 1: {
                int mask = readFuelMask(sc);
                System.out.print("Initial fuel (liters, 0 if none): ");
                double f = readDouble(sc);
                rental.addVehicle(new Car(name, mask, f));
                break;
            }
            case 2: {
                int mask = readFuelMask(sc);
                System.out.print("Initial fuel (liters, 0 if none): ");
                double f = readDouble(sc);
                rental.addVehicle(new Motorboat(name, mask, f));
                break;
            }
            case 3: rental.addVehicle(new Bicycle(name)); break;
            case 4: rental.addVehicle(new Scooter(name)); break;
            default: System.out.println("Invalid type."); return;
        }
        System.out.println("Added.");
    }

    private static int readFuelMask(Scanner sc) {
        System.out.println("Supported fuels (bitmask sum):  DIESEL=1  PETROL=2  LPG=4  CNG=8");
        System.out.println("  e.g. 3 = DIESEL+PETROL, 5 = DIESEL+LPG");
        System.out.print("Fuel mask: ");
        return readInt(sc);
    }

    private static void parkFlow(Scanner sc, Rental rental) {
        System.out.print("Vehicle ID: "); int vid = readInt(sc);
        System.out.print("Garage number: "); int gn = readInt(sc);
        System.out.println(rental.parkVehicle(vid, gn));
    }

    private static void unparkFlow(Scanner sc, Rental rental) {
        System.out.print("Vehicle ID: "); int vid = readInt(sc);
        Vehicle v = rental.findById(vid);
        if (v == null) { System.out.println("No vehicle with that ID."); return; }
        if (!(v instanceof Parkable)) { System.out.println("Not a parkable vehicle."); return; }
        Parkable p = (Parkable) v;
        if (!p.isParked()) { System.out.println("Vehicle is not parked."); return; }
        int gn = p.getGarage().getNumber();
        System.out.println(p.unpark() ? "Unparked from garage #" + gn + "." : "Failed to unpark.");
    }

    private static void refuelFlow(Scanner sc, Rental rental) {
        System.out.print("Vehicle ID: "); int vid = readInt(sc);
        Vehicle v = rental.findById(vid);
        if (v == null) { System.out.println("No vehicle with that ID."); return; }
        if (!(v instanceof CombustionVehicle)) { System.out.println("Not a combustion vehicle."); return; }
        System.out.println("Fuel type to add (single bit): DIESEL=1  PETROL=2  LPG=4  CNG=8");
        System.out.print("Fuel: "); int ft = readInt(sc);
        System.out.print("Liters: "); double l = readDouble(sc);
        boolean ok = ((CombustionVehicle) v).refuel(ft, l);
        System.out.println(ok ? "Refueled. Current fuel: "
                                  + String.format("%.2fL", ((CombustionVehicle) v).getFuelAmount())
                              : "Refuel failed: unsupported fuel or non-positive liters.");
    }

    private static int readInt(Scanner sc) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private static double readDouble(Scanner sc) {
        try { return Double.parseDouble(sc.nextLine().trim().replace(',', '.')); }
        catch (NumberFormatException e) { return 0.0; }
    }
}
