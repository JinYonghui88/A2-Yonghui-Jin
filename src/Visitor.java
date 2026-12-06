import java.util.Comparator;

/**
 * A guest identified by pass-holder ID. Natural order is by age for reports.
 * Two guests of the same age can have different IDs, so membership uses ID equality.
 */
public final class Visitor extends Person implements Comparable<Visitor> {
    private final String passType;

    /** Alphabetical report order, using the pass to break a tie between names. */
    public static final Comparator<Visitor> BY_NAME_AND_PASS = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            if (byName != 0) {
                return byName;
            }
            return first.passType.compareToIgnoreCase(second.passType);
        }
    };

    /** Issues a day pass when no pass type is requested. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Day");
    }

    /** Creates a visitor with a specified admission pass. */
    public Visitor(String id, String name, int age, String passType) {
        super(id, name, age);
        this.passType = Fields.text(passType, "Pass type");
    }

    /** Returns the admission pass category. */
    public String getPassType() {
        return passType;
    }

    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(getAge(), other.getAge());
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor guest = (Visitor) other;
        return getId().equals(guest.getId());
    }

    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    public String toString() {
        return "Visitor[" + describePerson() + ", pass=" + passType + "]";
    }
}
