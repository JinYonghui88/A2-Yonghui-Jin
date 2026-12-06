/** A staffed ride dispatches only when open and at least one visitor is waiting. */
public final class Ride extends Attraction implements Inspectable {
    private final InspectionRecord inspection = new InspectionRecord();

    /** Creates a ride with a fixed number of seats per dispatch. */
    public Ride(String id, String name, int capacity) {
        super(id, name, capacity);
    }

    @Override
    protected String refusalReason(boolean lineEmpty) {
        if (isClosed()) {
            return "closed for inspection";
        }
        return lineEmpty ? "queue is empty" : null;
    }

    @Override
    public synchronized void beginInspection() {
        inspection.begin(getName());
    }

    @Override
    public synchronized void finishInspection(String outcome) {
        inspection.finish(getName(), outcome);
    }

    @Override
    public synchronized boolean isClosed() {
        return inspection.isClosed();
    }

    @Override
    public synchronized String getLastInspection() {
        return inspection.lastResult();
    }

    /** Restores both the previous result and any closure still in progress. */
    synchronized void restoreInspection(boolean closed, String outcome) {
        inspection.restore(closed, outcome);
        System.out.println(getName() + ": restored inspection; closed = " + closed
                + ", last result = " + outcome);
    }
}
