import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BusRoute.java
 * Represents a bus route containing an ordered sequence of BusStop objects.
 * Provides helper methods to calculate distances and format the route path.
 */
public class BusRoute {
    private final String routeId;
    private final String routeName;
    private final List<BusStop> stops;

    /**
     * Creates a new bus route with at least two stops.
     *
     * @param routeId   Unique route code (e.g., "R-101").
     * @param routeName Human-readable route name.
     * @param stops     Ordered list of stops from origin to destination.
     */
    public BusRoute(String routeId, String routeName, List<BusStop> stops) {
        if (routeId == null || routeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Route ID cannot be empty.");
        }
        if (routeName == null || routeName.trim().isEmpty()) {
            throw new IllegalArgumentException("Route name cannot be empty.");
        }
        if (stops == null || stops.size() < 2) {
            throw new IllegalArgumentException("A route must contain at least 2 bus stops.");
        }

        // Validate that stop distances are strictly increasing along the route
        for (int i = 1; i < stops.size(); i++) {
            if (stops.get(i).getDistanceFromStartKm() <= stops.get(i - 1).getDistanceFromStartKm()) {
                throw new IllegalArgumentException(
                        "Stop distances must strictly increase along the route: " + stops.get(i).getName());
            }
        }

        this.routeId = routeId.trim();
        this.routeName = routeName.trim();
        this.stops = Collections.unmodifiableList(new ArrayList<>(stops));
    }

    public String getRouteId() {
        return routeId;
    }

    public String getRouteName() {
        return routeName;
    }

    public List<BusStop> getStops() {
        return stops;
    }

    public int getStopCount() {
        return stops.size();
    }

    public BusStop getStop(int index) {
        return stops.get(index);
    }

    public BusStop getOrigin() {
        return stops.get(0);
    }

    public BusStop getDestination() {
        return stops.get(stops.size() - 1);
    }

    public double getTotalDistanceKm() {
        return getDestination().getDistanceFromStartKm();
    }

    public int getIndexOfStop(BusStop target) {
        if (target == null) {
            return -1;
        }
        for (int i = 0; i < stops.size(); i++) {
            if (stops.get(i).getName().equalsIgnoreCase(target.getName())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Formats the full path using arrows, e.g. "Majestic -> Banashankari -> ...".
     */
    public String getFormattedPath() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < stops.size(); i++) {
            if (i > 0) {
                sb.append("  \u2192  ");
            }
            sb.append(stops.get(i).getName());
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return routeId + ": " + routeName;
    }
}
