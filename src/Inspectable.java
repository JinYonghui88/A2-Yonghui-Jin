/** Safety checks shared by rides and facilities that staff can close for inspection. */
public interface Inspectable {
    /** Returns the label that staff use to identify the inspected item. */
    String getName();

    /** Closes the item until a result is recorded. */
    void beginInspection();

    /** Records a result and reopens the item. */
    void finishInspection(String outcome);

    /** Returns whether an inspection is currently underway. */
    boolean isClosed();

    /** Returns the last recorded result, or a description of the initial state. */
    String getLastInspection();
}
