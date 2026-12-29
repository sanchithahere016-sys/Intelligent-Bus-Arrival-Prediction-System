import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * ArrivalPredictor.java
 * Calculates the Estimated Time of Arrival (ETA) using the standard formula:
 *
 *     ETA (minutes) = (Remaining Distance / Estimated Speed) * 60
 *
 * The estimated speed is dynamically adjusted based on the selected traffic condition:
 *   - Low Traffic:      100% of base speed (smooth traffic flow)
 *   - Moderate Traffic:  75% of base speed (normal city traffic)
 *   - Heavy Traffic:     40% of base speed (congested peak-hour traffic)
 */
public class ArrivalPredictor {

    private static final DateTimeFormatter CLOCK_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    /**
     * Supported traffic conditions with their speed adjustment multipliers.
     */
    public enum TrafficCondition {
        LOW("Low Traffic", "Low", 1.00, "Clear roads, smooth flow"),
        MODERATE("Moderate Traffic", "Moderate", 0.75, "Normal city congestion"),
        HEAVY("Heavy Traffic", "Heavy", 0.40, "Dense traffic, major slowdown");

        private final String displayName;
        private final String shortName;
        private final double speedFactor;
        private final String description;

        TrafficCondition(String displayName, String shortName, double speedFactor, String description) {
            this.displayName = displayName;
            this.shortName = shortName;
            this.speedFactor = speedFactor;
            this.description = description;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getShortName() {
            return shortName;
        }

        public double getSpeedFactor() {
            return speedFactor;
        }

        public String getDescription() {
            return description;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    /**
     * Immutable data object containing all calculated ETA prediction details.
     */
    public static class PredictionResult {
        private final String busNumber;
        private final String routeName;
        private final String currentLocation;
        private final String destinationName;
        private final double remainingDistanceKm;
        private final double baseSpeedKmH;
        private final double estimatedSpeedKmH;
        private final TrafficCondition trafficCondition;
        private final double etaMinutes;
        private final long etaTotalSeconds;
        private final LocalTime calculatedAt;
        private final LocalTime estimatedArrivalTime;
        private final boolean alreadyArrived;

        public PredictionResult(String busNumber, String routeName, String currentLocation,
                                String destinationName, double remainingDistanceKm,
                                double baseSpeedKmH, double estimatedSpeedKmH,
                                TrafficCondition trafficCondition, double etaMinutes,
                                long etaTotalSeconds, LocalTime calculatedAt,
                                LocalTime estimatedArrivalTime, boolean alreadyArrived) {
            this.busNumber = busNumber;
            this.routeName = routeName;
            this.currentLocation = currentLocation;
            this.destinationName = destinationName;
            this.remainingDistanceKm = remainingDistanceKm;
            this.baseSpeedKmH = baseSpeedKmH;
            this.estimatedSpeedKmH = estimatedSpeedKmH;
            this.trafficCondition = trafficCondition;
            this.etaMinutes = etaMinutes;
            this.etaTotalSeconds = etaTotalSeconds;
            this.calculatedAt = calculatedAt;
            this.estimatedArrivalTime = estimatedArrivalTime;
            this.alreadyArrived = alreadyArrived;
        }

        public String getBusNumber() {
            return busNumber;
        }

        public String getRouteName() {
            return routeName;
        }

        public String getCurrentLocation() {
            return currentLocation;
        }

        public String getDestinationName() {
            return destinationName;
        }

        public double getRemainingDistanceKm() {
            return remainingDistanceKm;
        }

        public double getBaseSpeedKmH() {
            return baseSpeedKmH;
        }

        public double getEstimatedSpeedKmH() {
            return estimatedSpeedKmH;
        }

        public TrafficCondition getTrafficCondition() {
            return trafficCondition;
        }

        public double getEtaMinutes() {
            return etaMinutes;
        }

        public long getEtaTotalSeconds() {
            return etaTotalSeconds;
        }

        public LocalTime getCalculatedAt() {
            return calculatedAt;
        }

        public LocalTime getEstimatedArrivalTime() {
            return estimatedArrivalTime;
        }

        public boolean isAlreadyArrived() {
            return alreadyArrived;
        }

        /**
         * Formats ETA as a concise headline, e.g. "10 Minutes" or "18 min 45 sec".
         */
        public String getFormattedEta() {
            if (alreadyArrived) {
                return "Arrived (0 min)";
            }
            long mins = etaTotalSeconds / 60;
            long secs = etaTotalSeconds % 60;
            if (secs == 0) {
                return mins + (mins == 1 ? " Minute" : " Minutes");
            }
            if (mins == 0) {
                return secs + " Seconds";
            }
            return mins + " min " + secs + " sec";
        }

        public String getFormattedArrivalClock() {
            return estimatedArrivalTime.format(CLOCK_FORMAT);
        }

        public String getFormattedFormula() {
            return String.format("(%.2f \u00F7 %.1f) \u00D7 60 = %.2f min",
                    remainingDistanceKm, estimatedSpeedKmH, etaMinutes);
        }
    }

    /**
     * Adjusts the base bus speed according to traffic conditions.
     */
    public double calculateEstimatedSpeed(double baseSpeedKmH, TrafficCondition trafficCondition) {
        if (trafficCondition == null) {
            throw new IllegalArgumentException("Traffic condition must be selected.");
        }
        validateBaseSpeed(baseSpeedKmH);
        return baseSpeedKmH * trafficCondition.getSpeedFactor();
    }

    /**
     * Core ETA formula: ETA (minutes) = (Distance / Speed) * 60
     */
    public double calculateEtaMinutes(double distanceKm, double speedKmH) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distance cannot be negative.");
        }
        if (speedKmH <= 0) {
            throw new IllegalArgumentException("Estimated speed must be greater than zero.");
        }
        return (distanceKm / speedKmH) * 60.0;
    }

    /**
     * Validates user input and computes a full PredictionResult for a bus heading to a stop.
     */
    public PredictionResult predict(Bus bus, BusStop destination,
                                    TrafficCondition trafficCondition, double baseSpeedKmH) {
        if (bus == null) {
            throw new IllegalArgumentException("Please select a valid bus.");
        }
        if (destination == null) {
            throw new IllegalArgumentException("Please select a destination bus stop.");
        }
        if (trafficCondition == null) {
            throw new IllegalArgumentException("Please select a traffic condition.");
        }
        validateBaseSpeed(baseSpeedKmH);

        if (bus.hasPassedStop(destination)) {
            throw new IllegalArgumentException(
                    "Bus " + bus.getBusNumber() + " has already passed " + destination.getName()
                            + ".\nPlease select an upcoming stop or click Reset to restart the trip.");
        }

        double remainingDistance = bus.getRemainingDistanceTo(destination);
        double estimatedSpeed = calculateEstimatedSpeed(baseSpeedKmH, trafficCondition);
        boolean arrived = bus.hasReachedStop(destination) || remainingDistance < 0.01;

        double etaMinutes = arrived ? 0.0 : calculateEtaMinutes(remainingDistance, estimatedSpeed);
        long etaTotalSeconds = Math.round(etaMinutes * 60.0);

        LocalTime now = LocalTime.now();
        LocalTime arrivalTime = now.plusSeconds(etaTotalSeconds);

        return new PredictionResult(
                bus.getBusNumber(),
                bus.getRoute().getRouteName(),
                bus.getCurrentLocationLabel(),
                destination.getName(),
                arrived ? 0.0 : remainingDistance,
                baseSpeedKmH,
                estimatedSpeed,
                trafficCondition,
                etaMinutes,
                etaTotalSeconds,
                now,
                arrivalTime,
                arrived
        );
    }

    private void validateBaseSpeed(double baseSpeedKmH) {
        if (Double.isNaN(baseSpeedKmH) || Double.isInfinite(baseSpeedKmH)) {
            throw new IllegalArgumentException("Base speed must be a valid number.");
        }
        if (baseSpeedKmH <= 0) {
            throw new IllegalArgumentException("Base speed must be greater than 0 km/h.");
        }
        if (baseSpeedKmH > 120) {
            throw new IllegalArgumentException("Base speed cannot exceed 120 km/h for city buses.");
        }
    }
}
