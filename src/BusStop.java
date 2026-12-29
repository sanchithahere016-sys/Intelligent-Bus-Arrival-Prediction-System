/**
 * BusStop.java
 * Represents a single bus stop along a bus route.
 * Demonstrates Java encapsulation using private fields and public getters.
 */
public class BusStop {
    private final String name;
    private final double distanceFromStartKm;
    private final String landmark;

    /**
     * Creates a new bus stop.
     *
     * @param name                Name of the bus stop (e.g., "Majestic").
     * @param distanceFromStartKm Distance in km from the route's starting stop.
     * @param landmark            Short landmark or area note for clarity.
     */
    public BusStop(String name, double distanceFromStartKm, String landmark) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus stop name cannot be empty.");
        }
        if (distanceFromStartKm < 0) {
            throw new IllegalArgumentException("Distance from start cannot be negative.");
        }
        this.name = name.trim();
        this.distanceFromStartKm = distanceFromStartKm;
        this.landmark = (landmark == null || landmark.trim().isEmpty()) ? "Bus Stop" : landmark.trim();
    }

    public String getName() {
        return name;
    }

    public double getDistanceFromStartKm() {
        return distanceFromStartKm;
    }

    public String getLandmark() {
        return landmark;
    }

    /**
     * Returns the stop name so Swing JComboBox displays a clean label.
     */
    @Override
    public String toString() {
        return name;
    }
}
