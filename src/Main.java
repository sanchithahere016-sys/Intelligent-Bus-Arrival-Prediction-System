import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main.java
 * Entry point for the Intelligent Bus Arrival Time Prediction System.
 * Initializes sample routes and buses, then launches the Java Swing GUI
 * on the Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) {
        // Enable crisp text anti-aliasing for Swing on desktop displays
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look and Feel
        }

        SwingUtilities.invokeLater(() -> {
            List<Bus> sampleBuses = createSampleFleet();
            BusTrackingGUI gui = new BusTrackingGUI(sampleBuses);
            gui.setVisible(true);
        });
    }

    /**
     * Creates sample Bengaluru bus routes and buses for demonstration.
     */
    private static List<Bus> createSampleFleet() {
        List<Bus> fleet = new ArrayList<>();

        // Route 1: Majestic -> AMC Engineering College (primary demo route)
        BusRoute route101 = new BusRoute(
                "R-101",
                "Majestic \u2192 AMC Engineering College",
                Arrays.asList(
                        new BusStop("Majestic", 0.0, "Kempegowda Bus Station"),
                        new BusStop("Banashankari", 6.5, "Banashankari TTMC"),
                        new BusStop("JP Nagar", 9.5, "JP Nagar 6th Phase"),
                        new BusStop("BTM Layout", 13.0, "BTM Water Tank Junction"),
                        new BusStop("AMC Engineering College", 18.0, "Bannerghatta Road Campus")
                )
        );

        // Route 2: Majestic -> Electronic City
        BusRoute route202 = new BusRoute(
                "R-202",
                "Majestic \u2192 Electronic City",
                Arrays.asList(
                        new BusStop("Majestic", 0.0, "City Bus Terminal"),
                        new BusStop("Richmond Circle", 4.0, "Central Business Area"),
                        new BusStop("Koramangala", 9.0, "Sony World Signal"),
                        new BusStop("Silk Board", 12.5, "Outer Ring Road Junction"),
                        new BusStop("Electronic City", 21.5, "IT Hub Phase 1")
                )
        );

        // Route 3: Kengeri -> Silk Board
        BusRoute route303 = new BusRoute(
                "R-303",
                "Kengeri \u2192 Silk Board",
                Arrays.asList(
                        new BusStop("Kengeri", 0.0, "Kengeri Bus Terminal"),
                        new BusStop("RR Nagar", 4.5, "Rajarajeshwari Nagar Gate"),
                        new BusStop("Nayandahalli", 7.5, "Mysore Road Junction"),
                        new BusStop("Jayanagar", 13.0, "Jayanagar 4th Block"),
                        new BusStop("Silk Board", 17.5, "Hosur Road Flyover")
                )
        );

        fleet.add(new Bus("KA 01 AB 1234", "City Express", "Ramesh Kumar", 50, 40.0, route101));
        fleet.add(new Bus("KA 02 CD 5678", "Metro Feeder Express", "Suresh Gowda", 45, 42.0, route202));
        fleet.add(new Bus("KA 03 EF 9012", "University Special", "Mahesh Babu", 52, 38.0, route303));

        return fleet;
    }
}
