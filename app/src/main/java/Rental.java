import java.io.*;
import java.util.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

/**
 * Rental: manages vehicles and garages, handles XML persistence
 * and exposes business operations used by Main's menu.
 */
public class Rental {

    private final List<Vehicle> vehicles = new ArrayList<>();
    private final List<Garage> garages   = new ArrayList<>();

    public Rental(int garageCount) {
        for (int i = 1; i <= garageCount; i++) garages.add(new Garage(i));
    }

    public List<Vehicle> getVehicles() { return vehicles; }
    public List<Garage>  getGarages()  { return garages; }

    public Vehicle findById(int id) {
        for (Vehicle v : vehicles) if (v.getId() == id) return v;
        return null;
    }

    public Garage findGarage(int number) {
        for (Garage g : garages) if (g.getNumber() == number) return g;
        return null;
    }

    // ------------------------------------------------------------------
    //  Operations
    // ------------------------------------------------------------------

    public void addVehicle(Vehicle v) { vehicles.add(v); }

    /** Remove vehicle by ID. If it is parked, auto-unpark it first. */
    public String removeById(int id) {
        Vehicle v = findById(id);
        if (v == null) return "No vehicle with ID " + id + ".";
        if (v instanceof Parkable && ((Parkable) v).isParked()) {
            ((Parkable) v).unpark();
        }
        vehicles.remove(v);
        return "Removed: " + v;
    }

    public String parkVehicle(int vehicleId, int garageNumber) {
        Vehicle v = findById(vehicleId);
        if (v == null) return "Failure: no vehicle with ID " + vehicleId + ".";
        if (!(v instanceof Parkable)) return "Failure: vehicle is not parkable.";
        Garage g = findGarage(garageNumber);
        if (g == null) return "Failure: no garage #" + garageNumber + ".";

        Parkable p = (Parkable) v;
        if (p.isParked())  return "Failure: vehicle already parked in garage #"
                                    + p.getGarage().getNumber() + ".";
        if (!g.isEmpty())  return "Failure: garage #" + garageNumber + " is occupied.";

        return p.park(g) ? "Parked vehicle " + vehicleId + " in garage #" + garageNumber + "."
                         : "Failure: could not park (unknown reason).";
    }

    public void sortVehicles() {
        Collections.sort(vehicles, new VehicleComparator());
    }

    public void printAll() {
        if (vehicles.isEmpty()) { System.out.println("(no vehicles)"); return; }
        for (Vehicle v : vehicles) System.out.println("  " + v);
    }

    // ------------------------------------------------------------------
    //  XML load
    // ------------------------------------------------------------------

    public void loadFromXml(String path) throws Exception {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("XML file not found: " + path + " (starting empty)");
            return;
        }
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = db.parse(file);
        doc.getDocumentElement().normalize();

        NodeList children = doc.getDocumentElement().getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node n = children.item(i);
            if (n.getNodeType() != Node.ELEMENT_NODE) continue;
            Element e = (Element) n;
            String tag = e.getTagName().toLowerCase();
            String name = textOf(e, "name");
            switch (tag) {
                case "car": {
                    int fuel = intOf(e, "fuelType", 0);
                    vehicles.add(new Car(name, fuel));
                    break;
                }
                case "motorboat": {
                    int fuel = intOf(e, "fuelType", 0);
                    vehicles.add(new Motorboat(name, fuel));
                    break;
                }
                case "bicycle":
                    vehicles.add(new Bicycle(name));
                    break;
                case "scooter":
                    vehicles.add(new Scooter(name));
                    break;
                default:
                    System.out.println("Unknown tag in XML, skipping: " + tag);
            }
        }
        System.out.println("Loaded " + vehicles.size() + " vehicle(s) from " + path);
    }

    private static String textOf(Element parent, String tag) {
        NodeList list = parent.getElementsByTagName(tag);
        if (list.getLength() == 0) return "";
        return list.item(0).getTextContent().trim();
    }

    private static int intOf(Element parent, String tag, int defVal) {
        String s = textOf(parent, tag);
        if (s.isEmpty()) return defVal;
        try { return Integer.parseInt(s); } catch (NumberFormatException ex) { return defVal; }
    }

    // ------------------------------------------------------------------
    //  XML save
    // ------------------------------------------------------------------

    public void saveToXml(String path) throws Exception {
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement("vehicles");
        doc.appendChild(root);

        for (Vehicle v : vehicles) {
            String tag = v.typeLabel().toLowerCase();   // car, motorboat, bicycle, scooter
            Element e = doc.createElement(tag);

            Element nameEl = doc.createElement("name");
            nameEl.setTextContent(v.getName());
            e.appendChild(nameEl);

            if (v instanceof CombustionVehicle) {
                Element ft = doc.createElement("fuelType");
                ft.setTextContent(String.valueOf(((CombustionVehicle) v).getSupportedFuelMask()));
                e.appendChild(ft);
            }
            root.appendChild(e);
        }

        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        t.transform(new DOMSource(doc), new StreamResult(new File(path)));
        System.out.println("Saved " + vehicles.size() + " vehicle(s) to " + path);
    }
}
