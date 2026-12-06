import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/** The shared line, seating records and dispatch procedure of one attraction. */
public abstract class Attraction {
    private final String id;
    private final String name;
    private final int capacity;
    private final Queue<Visitor> waiting = new LinkedList<Visitor>();
    private final List<Visitor> history = new ArrayList<Visitor>();
    private Staff operator;
    private int cycles;
    private ParkTally tally;

    /** Creates an attraction that starts without an operator and has at least one seat. */
    protected Attraction(String id, String name, int capacity) {
        this.id = Fields.text(id, "Attraction ID");
        this.name = Fields.text(name, "Attraction name");
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
    }

    /** Returns the park's lookup key. */
    public final String getId() {
        return id;
    }

    /** Returns the attraction name used in console messages. */
    public final String getName() {
        return name;
    }

    /** Returns the maximum batch size. */
    public final int getCapacity() {
        return capacity;
    }

    /** Returns the assigned employee, or null for an unstaffed attraction. */
    public final synchronized Staff getOperator() {
        return operator;
    }

    /** Assigns the employee responsible for running cycles. */
    public final synchronized void assignOperator(Staff employee) {
        if (employee == null) {
            throw new IllegalArgumentException("An operator must be a staff member");
        }
        operator = employee;
        System.out.println(name + ": assigned operator " + employee + ".");
    }

    /** Removes the current operator, preventing further cycles. */
    public final synchronized void removeOperator() {
        if (operator == null) {
            System.out.println(name + ": no operator to remove.");
            return;
        }
        System.out.println(name + ": removed operator " + operator.getName() + ".");
        operator = null;
    }

    /** Adds a visitor at the tail, independently of the attraction's seat capacity. */
    public final synchronized void joinQueue(Visitor visitor) {
        requireVisitor(visitor);
        waiting.offer(visitor);
        System.out.println(name + ": joined queue: " + visitor);
    }

    /** Removes the head for service. A cycle records that visitor once seated. */
    public final synchronized Visitor serveNext() {
        Visitor visitor = waiting.poll();
        if (visitor == null) {
            System.out.println(name + ": no visitor waiting.");
        } else {
            System.out.println(name + ": called from front: " + visitor);
        }
        return visitor;
    }

    /** Returns a detached copy in arrival order. */
    public final synchronized List<Visitor> getQueueSnapshot() {
        return new ArrayList<Visitor>(waiting);
    }

    /** Displays the next visitor first, leaving the line intact. */
    public final void printQueue() {
        printVisitors("waiting, front first", getQueueSnapshot());
    }

    /** Records one admission, including a repeat visit by the same guest. */
    public final synchronized void recordVisit(Visitor visitor) {
        requireVisitor(visitor);
        history.add(visitor);
        if (tally != null) {
            tally.add(1);
        }
        System.out.println(name + ": recorded seat for " + visitor);
    }

    /** Reports whether the visitor's ID appears anywhere in the history. */
    public final synchronized boolean hasVisited(Visitor visitor) {
        requireVisitor(visitor);
        boolean found = history.contains(visitor);
        System.out.println(name + ": visitor " + visitor.getId() + " in history = " + found);
        return found;
    }

    /** Reports the total seats occupied, including repeat admissions. */
    public final synchronized int getSeatCount() {
        System.out.println(name + ": seats served = " + history.size());
        return history.size();
    }

    /** Returns a detached copy in service order for reporting and backup. */
    public final synchronized List<Visitor> getHistorySnapshot() {
        return new ArrayList<Visitor>(history);
    }

    /** Prints the unmodified chronology of admissions. */
    public final void printHistory() {
        printVisitors("history, service order", getHistorySnapshot());
    }

    /** Sorts a copy by the visitor's natural age order; tied ages retain service order. */
    public final void printHistoryByAge() {
        List<Visitor> ordered = getHistorySnapshot();
        Collections.sort(ordered);
        printVisitors("history, youngest first", ordered);
    }

    /** Sorts a copy by the name and pass comparator without disturbing the original. */
    public final void printHistoryByNameAndPass() {
        List<Visitor> ordered = getHistorySnapshot();
        Collections.sort(ordered, Visitor.BY_NAME_AND_PASS);
        printVisitors("history, name then pass", ordered);
    }

    private void printVisitors(String order, List<Visitor> visitors) {
        System.out.println(name + ": " + order + " (" + visitors.size() + ")");
        for (Visitor visitor : visitors) {
            System.out.println("  " + visitor);
        }
    }

    private static void requireVisitor(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("A visitor is required");
        }
    }

    /** Returns completed cycles, including a staffed show performed to an empty house. */
    public final synchronized int getCycles() {
        return cycles;
    }

    /** Supplies the subtype-specific refusal reason, or null if the cycle may run. */
    protected abstract String refusalReason(boolean lineEmpty);

    /**
     * Applies common and subtype rules, then transfers at most one batch atomically.
     * @return seats occupied in this cycle, zero for a refusal or an empty performance
     */
    public final synchronized int runCycle() {
        String reason = operator == null ? "no operator assigned" : refusalReason(waiting.isEmpty());
        if (reason != null) {
            System.out.println(name + ": cycle refused: " + reason + ".");
            return 0;
        }
        int served = 0;
        while (served < capacity && !waiting.isEmpty()) {
            recordVisit(serveNext());
            served++;
        }
        cycles++;
        System.out.println(name + ": cycle " + cycles + " complete; seats served = " + served + ".");
        return served;
    }

    /** Registers existing seats exactly once when the attraction first joins a park. */
    final synchronized boolean attachTally(ParkTally parkTally) {
        if (parkTally == null || tally != null) {
            return false;
        }
        tally = parkTally;
        tally.add(history.size());
        return true;
    }

    /** Restores the count directly, as some saved cycles may have had no guests. */
    final synchronized void restoreCycles(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Saved cycle count must be nonnegative");
        }
        cycles = count;
        System.out.println(name + ": restored completed cycles = " + count);
    }

    @Override
    public final String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", name=" + name
                + ", capacity=" + capacity + "]";
    }
}
