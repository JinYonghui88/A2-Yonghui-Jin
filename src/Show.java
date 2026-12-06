/** A show with an operator gives its scheduled performance even to an empty house. */
public final class Show extends Attraction {
    /** Creates a show with a fixed audience capacity per performance. */
    public Show(String id, String name, int capacity) {
        super(id, name, capacity);
    }

    @Override
    protected String refusalReason(boolean lineEmpty) {
        // A staffed show has no audience-size or inspection restriction.
        return null;
    }
}
