/** An inspectable facility with no attraction operator, waiting line or cycles. */
public final class Toilet implements Inspectable {
    private final String name;
    private final InspectionRecord inspection = new InspectionRecord();

    /** Names the facility so that its inspections can be traced in the console. */
    public Toilet(String name) {
        this.name = Fields.text(name, "Facility name");
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public synchronized void beginInspection() {
        inspection.begin(name);
    }

    @Override
    public synchronized void finishInspection(String outcome) {
        inspection.finish(name, outcome);
    }

    @Override
    public synchronized boolean isClosed() {
        return inspection.isClosed();
    }

    @Override
    public synchronized String getLastInspection() {
        return inspection.lastResult();
    }

    /** Attempts to use the facility and reports whether it admitted the visitor. */
    public synchronized boolean use() {
        if (isClosed()) {
            System.out.println(name + ": entry refused during inspection.");
            return false;
        }
        System.out.println(name + ": facility available, visitor admitted.");
        return true;
    }
}
