/** A park employee who can operate an attraction or inspect a facility. */
public final class Staff extends Person {
    private final String role;

    /** Creates a named employee badge with a role such as technician or host. */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = Fields.text(role, "Staff role");
    }

    /** Returns the employee's role. */
    public String getRole() {
        return role;
    }

    /** Carries out a complete inspection and records who signed off on the result. */
    public void performInspection(Inspectable item, String outcome) {
        if (item == null) {
            throw new IllegalArgumentException("Choose an item to inspect");
        }
        String result = Fields.text(outcome, "Inspection outcome");
        synchronized (item) {
            if (item.isClosed()) {
                System.out.println(item.getName() + ": inspection already underway.");
                return;
            }
            item.beginInspection();
            System.out.println(getName() + " inspecting " + item.getName()
                    + "; closed during check = " + item.isClosed());
            item.finishInspection(result + " (inspector " + getName() + ", badge " + getId() + ")");
        }
    }

    @Override
    public String toString() {
        return "Staff[" + describePerson() + ", role=" + role + "]";
    }
}
