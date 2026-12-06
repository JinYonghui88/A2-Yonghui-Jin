import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Registers attractions and reports on one day's admissions. */
public final class Park {
    private final Map<String, Attraction> attractions = new LinkedHashMap<>();
    private final ParkTally tally = new ParkTally();

    /** Registers one attraction per identifier, retaining registration order for reports. */
    public synchronized boolean register(Attraction attraction) {
        if (attraction == null || attractions.containsKey(attraction.getId())) {
            System.out.println("Registration refused: missing attraction or duplicate identifier.");
            return false;
        }
        if (!attraction.attachTally(tally)) {
            System.out.println("Registration refused: " + attraction.getId() + " already belongs to a park.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("Registered " + attraction.getId() + " (" + attraction.getName() + ").");
        return true;
    }

    /** Looks up an identifier directly, reporting the result; returns null if absent. */
    public Attraction find(String id) {
        Attraction attraction = lookup(id);
        System.out.println("Lookup " + id + ": " + (attraction == null ? "no match" : attraction.getName()));
        return attraction;
    }

    /** Resolves a backup row without producing a separate lookup message. */
    synchronized Attraction lookup(String id) {
        return attractions.get(id);
    }

    /** Returns a snapshot of the registered attractions in registration order. */
    public synchronized List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /** Counts a visitor once across every attraction, even for repeated admissions. */
    public int distinctVisitors() {
        Set<Visitor> visitors = new HashSet<>();
        for (Attraction attraction : getAttractions()) {
            visitors.addAll(attraction.getHistorySnapshot());
        }
        return visitors.size();
    }

    /** Returns the live count of seats served, including repeat admissions. */
    public int getTotalServed() {
        return tally.getTotal();
    }

    /** Prints per-attraction seat counts and park-wide admission and visitor counts. */
    public void printReport() {
        for (Attraction attraction : getAttractions()) {
            System.out.printf("%s (%s): %d seats served.%n",
                    attraction.getName(), attraction.getId(), attraction.getSeatCount());
        }
        System.out.printf("Park total: %d seats served, %d distinct visitors.%n",
                getTotalServed(), distinctVisitors());
    }

    /**
     * Assigns each attraction's scheduled cycles to one task and waits for every task.
     * Worker output can interleave. A worker failure is reported to the caller.
     * @param cyclesPerAttraction number of cycles to attempt for each attraction
     */
    public void runConcurrently(int cyclesPerAttraction) {
        if (cyclesPerAttraction < 1) {
            throw new IllegalArgumentException("Schedule at least one cycle per attraction.");
        }
        List<Attraction> scheduled = getAttractions();
        if (scheduled.isEmpty()) {
            System.out.println("No attractions are registered to run.");
            return;
        }
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(scheduled.size(), 4));
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (Attraction attraction : scheduled) {
                tasks.add(pool.submit(() -> {
                    System.out.println(Thread.currentThread().getName() + " operating " + attraction.getId());
                    for (int cycle = 0; cycle < cyclesPerAttraction; cycle++) {
                        if (Thread.currentThread().isInterrupted()) {
                            return;
                        }
                        attraction.runCycle();
                    }
                }));
            }
            for (Future<?> task : tasks) {
                task.get();
            }
            System.out.println("All scheduled work finished. Park seats served: " + getTotalServed());
        } catch (InterruptedException ex) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for attractions.", ex);
        } catch (ExecutionException ex) {
            pool.shutdownNow();
            throw new IllegalStateException("An attraction could not finish its schedule.", ex.getCause());
        } finally {
            pool.shutdown();
        }
    }
}
