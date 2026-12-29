import javax.swing.Timer;

/**
 * BusSimulation.java
 * Simulates bus movement along a predefined route using a Swing Timer.
 *
 * NOTE: This is software-simulated tracking for college demonstration purposes.
 * It does NOT connect to real GPS hardware or external tracking services.
 */
public class BusSimulation {

    /**
     * Listener interface used to notify the GUI whenever the simulated bus moves.
     */
    public interface SimulationListener {
        void onSimulationTick(Bus bus);

        void onBusArrived(Bus bus);

        void onSimulationStateChanged(boolean running, Bus bus);
    }

    private static final int TICK_INTERVAL_MS = 700;
    private static final double BASE_DISTANCE_PER_TICK_KM = 0.50;

    private final Timer timer;
    private Bus activeBus;
    private ArrivalPredictor.TrafficCondition trafficCondition;
    private final SimulationListener listener;

    public BusSimulation(SimulationListener listener) {
        this.listener = listener;
        this.trafficCondition = ArrivalPredictor.TrafficCondition.MODERATE;
        this.timer = new Timer(TICK_INTERVAL_MS, null);
        this.timer.addActionListener(event -> performStep());
        this.timer.setRepeats(true);
    }

    /**
     * Updates the traffic condition used to adjust simulated movement speed.
     */
    public void setTrafficCondition(ArrivalPredictor.TrafficCondition trafficCondition) {
        if (trafficCondition != null) {
            this.trafficCondition = trafficCondition;
        }
    }

    public Bus getActiveBus() {
        return activeBus;
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    /**
     * Starts simulating movement for the specified bus.
     * If the bus already reached the final stop, it automatically resets to the origin first.
     */
    public void start(Bus bus) {
        if (bus == null) {
            return;
        }
        if (timer.isRunning()) {
            stop();
        }
        this.activeBus = bus;
        if (bus.isAtEndOfRoute()) {
            bus.resetPosition();
        }
        bus.setStatus(Bus.STATUS_MOVING);
        timer.start();
        if (listener != null) {
            listener.onSimulationStateChanged(true, activeBus);
            listener.onSimulationTick(activeBus);
        }
    }

    /**
     * Stops the active simulation and marks the bus as stopped if not at origin/terminus.
     */
    public void stop() {
        boolean wasRunning = timer.isRunning();
        timer.stop();
        if (activeBus != null && !activeBus.isAtEndOfRoute() && activeBus.getCurrentPositionKm() > 0.01) {
            activeBus.setStatus(Bus.STATUS_STOPPED);
        }
        if (wasRunning && listener != null) {
            listener.onSimulationStateChanged(false, activeBus);
        }
    }

    /**
     * Stops simulation and moves the given bus back to its starting stop.
     */
    public void reset(Bus bus) {
        timer.stop();
        if (bus != null) {
            bus.resetPosition();
        }
        this.activeBus = bus;
        if (listener != null) {
            listener.onSimulationStateChanged(false, activeBus);
            if (bus != null) {
                listener.onSimulationTick(bus);
            }
        }
    }

    /**
     * Executes a single movement tick on the Swing Event Dispatch Thread.
     */
    private void performStep() {
        if (activeBus == null) {
            stop();
            return;
        }

        // Faster movement in Low Traffic, slower in Heavy Traffic
        double stepKm = BASE_DISTANCE_PER_TICK_KM * trafficCondition.getSpeedFactor();
        activeBus.advanceBy(stepKm);

        if (listener != null) {
            listener.onSimulationTick(activeBus);
        }

        if (activeBus.isAtEndOfRoute()) {
            timer.stop();
            if (listener != null) {
                listener.onSimulationStateChanged(false, activeBus);
                listener.onBusArrived(activeBus);
            }
        }
    }
}
