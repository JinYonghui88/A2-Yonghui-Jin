/** Inspection state kept separately from how the owner normally operates. */
final class InspectionRecord {
    private boolean closed;
    private String lastResult = "No inspection recorded";

    boolean isClosed() {
        return closed;
    }

    String lastResult() {
        return lastResult;
    }

    void begin(String name) {
        if (closed) {
            System.out.println(name + ": inspection already underway.");
            return;
        }
        closed = true;
        System.out.println(name + ": closed for inspection.");
    }

    void finish(String name, String outcome) {
        if (!closed) {
            System.out.println(name + ": no inspection underway.");
            return;
        }
        lastResult = Fields.text(outcome, "Inspection outcome");
        closed = false;
        System.out.println(name + ": inspection recorded: " + lastResult + "; reopened.");
    }

    void restore(boolean closed, String outcome) {
        this.lastResult = Fields.text(outcome, "Saved inspection result");
        this.closed = closed;
    }
}
