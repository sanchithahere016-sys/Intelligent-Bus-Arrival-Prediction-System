/**
 * Bus.java
 * Stores details and live simulated tracking state for a single bus.
 * Uses encapsulation so movement updates always keep stop index and status consistent.
 */
public class Bus {
    public static final String STATUS_AT_ORIGIN = "At Origin";
    public static final String STATUS_MOVING = "Moving (Simulated)";
    public static final String STATUS_STOPPED = "Stopped (Simulated)";
    public static final String STATUS_ARRIVED = "Arrived at Destination";

    private final String busNumber;
    private final String serviceType;
    private final String driverName;
    private final int capacity;
    private final double defaultBaseSpeedKmH;
    private final BusRoute route;

    // Live simulated tracking state
    private double currentPositionKm;
    private int currentStopIndex;
    private String status;

    /**
     * Creates a new Bus positioned at the starting stop of its assigned route.
     */
    public Bus(String busNumber, String serviceType, String driverName, int capacity,
               double defaultBaseSpeedKmH, BusRoute route) {
        if (busNumber == null || busNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus number cannot be empty.");
        }
        if (route == null) {
            throw new IllegalArgumentException("Bus must be assigned to a valid route.");
        }
        if (defaultBaseSpeedKmH <= 0) {
            throw new IllegalArgumentException("Base speed must be greater than zero.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }

        this.busNumber = busNumber.trim();
        this.serviceType = (serviceType == null || serviceType.trim().isEmpty()) ? "City Express" : serviceType.trim();
        this.driverName = (driverName == null || driverName.trim().isEmpty()) ? "Assigned Driver" : driverName.trim();
        this.capacity = capacity;
        this.defaultBaseSpeedKmH = defaultBaseSpeedKmH;
        this.route = route;

        this.currentPositionKm = 0.0;
        this.currentStopIndex = 0;
        this.status = STATUS_AT_ORIGIN;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getDriverName() {
        return driverName;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getDefaultBaseSpeedKmH() {
        return defaultBaseSpeedKmH;
    }

    public BusRoute getRoute() {
        return route;
    }

    public double getCurrentPositionKm() {
        return currentPositionKm;
    }

    public int getCurrentStopIndex() {
        return currentStopIndex;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BusStop getCurrentStop() {
        return route.getStop(currentStopIndex);
    }

    /**
     * Returns the next upcoming stop on the route, or null if the bus reached the terminus.
     */
    public BusStop getNextStop() {
        if (currentStopIndex + 1 < route.getStopCount()) {
            return route.getStop(currentStopIndex + 1);
        }
        return null;
    }

    /**
     * Returns a human-readable current location string for dashboard display.
     */
    public String getCurrentLocationLabel() {
        BusStop current = getCurrentStop();
        BusStop next = getNextStop();

        if (isAtEndOfRoute()) {
            return current.getName() + " (Terminus)";
        }
        if (currentPositionKm <= 0.01) {
            return current.getName() + " (Starting Stop)";
        }
        double distPastCurrent = Math.abs(currentPositionKm - current.getDistanceFromStartKm());
        if (distPastCurrent < 0.08) {
            return "At " + current.getName();
        }
        if (next != null) {
            return "En route: " + current.getName() + " \u2192 " + next.getName();
        }
        return current.getName();
    }

    /**
     * Calculates remaining distance from the bus's current simulated position
     * to the chosen destination stop. Returns a negative number if already passed.
     */
    public double getSignedDistanceTo(BusStop destination) {
        if (destination == null) {
            throw new IllegalArgumentException("Destination stop cannot be null.");
        }
        return destination.getDistanceFromStartKm() - currentPositionKm;
    }

    /**
     * Returns remaining distance clamped to 0.0 km (never negative).
     */
    public double getRemainingDistanceTo(BusStop destination) {
        return Math.max(0.0, getSignedDistanceTo(destination));
    }

    public boolean hasPassedStop(BusStop destination) {
        return getSignedDistanceTo(destination) < -0.05;
    }

    public boolean hasReachedStop(BusStop destination) {
        return Math.abs(getSignedDistanceTo(destination)) <= 0.05;
    }

    public boolean isAtEndOfRoute() {
        return currentPositionKm >= route.getTotalDistanceKm() - 0.001;
    }

    /**
     * Returns route completion percentage from 0.0 to 100.0.
     */
    public double getProgressPercent() {
        double total = route.getTotalDistanceKm();
        if (total <= 0) {
            return 100.0;
        }
        return Math.min(100.0, Math.max(0.0, (currentPositionKm / total) * 100.0));
    }

    /**
     * Moves the bus forward along its route by the given distance in kilometres.
     * Automatically updates currentStopIndex and bus status.
     */
    public void advanceBy(double deltaKm) {
        if (deltaKm <= 0 || isAtEndOfRoute()) {
            return;
        }

        double maxKm = route.getTotalDistanceKm();
        currentPositionKm = Math.min(maxKm, currentPositionKm + deltaKm);

        // Update current stop index to the latest stop reached or passed
        for (int i = route.getStopCount() - 1; i >= 0; i--) {
            if (currentPositionKm + 0.001 >= route.getStop(i).getDistanceFromStartKm()) {
                currentStopIndex = i;
                break;
            }
        }

        if (isAtEndOfRoute()) {
            currentPositionKm = maxKm;
            currentStopIndex = route.getStopCount() - 1;
            status = STATUS_ARRIVED;
        } else {
            status = STATUS_MOVING;
        }
    }

    /**
     * Resets the bus back to its starting stop.
     */
    public void resetPosition() {
        this.currentPositionKm = 0.0;
        this.currentStopIndex = 0;
        this.status = STATUS_AT_ORIGIN;
    }

    @Override
    public String toString() {
        return busNumber + "  (" + route.getRouteId() + ")";
    }
}
