/** The immutable identity and demographic details printed on a park pass or staff badge. */
public abstract class Person {
    private final String id;
    private final String name;
    private final int age;

    /** Keeps a numeric ID as text so that a leading zero on a badge survives a restore. */
    protected Person(String id, String name, int age) {
        if (id == null || !id.matches("[0-9]+")) {
            throw new IllegalArgumentException("Person ID must contain digits only");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age must be nonnegative");
        }
        this.id = id;
        this.name = Fields.text(name, "Name");
        this.age = age;
    }

    /** Returns the exact sequence of digits on the badge. */
    public final String getId() {
        return id;
    }

    /** Returns the person's display name. */
    public final String getName() {
        return name;
    }

    /** Returns age in completed years. */
    public final int getAge() {
        return age;
    }

    /** Formats shared details for the concrete person's printable description. */
    protected final String describePerson() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }
}
