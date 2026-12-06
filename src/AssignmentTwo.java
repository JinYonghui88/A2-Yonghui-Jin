import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Eight independent demonstrations of one day's operations at a coastal theme park. */
public class AssignmentTwo {
    /**
     * Runs every scenario and stops with a diagnostic if a check fails.
     * @param args unused command-line arguments
     * @throws IOException if the temporary example files cannot be prepared or cleaned up
     */
    public static void main(String[] args) throws IOException {
        // Part 1: People, identity and natural order
        heading(1, "People");
        demoPeople();

        // Part 2: Attractions, staff and inspectable facilities
        heading(2, "Operators and inspections");
        demoInspections();

        // Part 3: First-in, first-out service
        heading(3, "Waiting line");
        demoQueue();

        // Part 4: Visit history and its two sorted views
        heading(4, "Visit history");
        demoHistory();

        // Part 5: Dispatch rules, capacity and cycle counts
        heading(5, "Operating cycles");
        demoCycles();

        // Part 6: Registry, occupied seats and distinct visitors
        heading(6, "Park report");
        demoRegistry();

        // Part 7: Restore into a fresh park and recover from file errors
        heading(7, "Backup and recovery");
        demoBackup();

        // Part 8: Parallel dispatch and the shared total
        heading(8, "Concurrent attractions");
        demoConcurrency();
        System.out.println("\nAll eight demonstrations passed.");
    }

    private static Staff operator() {
        return new Staff("050", "Mika Chen", 32, "Ride operator");
    }

    private static Staff stageManager() {
        return new Staff("051", "Rory Lane", 41, "Stage manager");
    }

    private static Visitor eden() {
        return new Visitor("101", "Eden Park", 31, "Season");
    }

    private static Visitor anotherEden() {
        return new Visitor("102", "Eden Park", 17, "Day");
    }

    private static Visitor robin() {
        return new Visitor("103", "Robin Li", 26, "Day");
    }

    private static void demoPeople() {
        System.out.println(operator());
        List<Visitor> group = Arrays.asList(eden(), robin(), anotherEden());
        System.out.println("Arrival order: " + group);
        Collections.sort(group);
        System.out.println("Youngest first: " + group);
        check(group.get(0).getAge() == 17 && group.get(1).getAge() == 26
                && group.get(2).getAge() == 31, "Natural order is 17, 26, 31.");
        check(eden().equals(eden()) && !eden().equals(anotherEden()),
                "Distinct objects with the same ID identify one visitor; names may match across IDs.");
        boolean rejected = false;
        try {
            new Visitor("A19", "Sample visitor", 20, "Day");
        } catch (IllegalArgumentException ex) {
            System.out.println("Invalid ID rejected: " + ex.getMessage());
            rejected = true;
        }
        check(rejected, "A visitor ID must consist of digits.");
    }

    private static void demoInspections() {
        Staff staff = operator();
        Ride ride = new Ride("R1", "Beacon Wheel", 2);
        Show show = new Show("S1", "Harbour Stage", 3);
        Toilet toilet = new Toilet("Pier toilets");
        ride.assignOperator(staff);
        show.assignOperator(stageManager());
        ride.removeOperator();
        check(ride.getOperator() == null && show.getOperator() != null,
                "Removing a ride's operator leaves the show's assignment intact.");

        staff.performInspection(ride, "Brakes passed");
        staff.performInspection(toilet, "Water supply passed");
        check(!ride.isClosed() && ride.getLastInspection().contains("Brakes passed"),
                "Ride reopened with its inspection outcome.");
        check(!toilet.isClosed() && toilet.getLastInspection().contains("Water supply passed"),
                "Toilet reopened with its inspection outcome.");

        toilet.beginInspection();
        check(toilet.isClosed() && !toilet.use(), "An inspection prevents use of the toilet.");
        toilet.finishInspection("Door latch passed");
        check(toilet.use(), "The inspected toilet accepts visitors again.");
    }

    private static void demoQueue() {
        Ride ride = new Ride("R1", "Beacon Wheel", 2);
        ride.joinQueue(eden());
        ride.joinQueue(anotherEden());
        ride.joinQueue(robin());
        ride.printQueue();
        check(eden().equals(ride.serveNext()), "The earliest arrival leaves first.");
        ride.printQueue();
        check(ride.getQueueSnapshot().equals(Arrays.asList(anotherEden(), robin())),
                "The remaining arrivals keep their positions.");
    }

    private static void demoHistory() {
        Show stage = new Show("S1", "Harbour Stage", 3);
        stage.recordVisit(eden());
        stage.recordVisit(robin());
        stage.recordVisit(anotherEden());
        stage.recordVisit(eden());
        check(stage.hasVisited(eden()) && !stage.hasVisited(new Visitor("104", "Indy Ross", 22)),
                "Membership recognises a returning ID and rejects an unseen ID.");
        check(stage.getSeatCount() == 4, "Four seats include a repeat visit.");
        stage.printHistory();
        stage.printHistoryByAge();
        stage.printHistoryByNameAndPass();
        check(stage.getHistorySnapshot().equals(Arrays.asList(eden(), robin(), anotherEden(), eden())),
                "Sorted displays preserve the recorded service order.");
    }

    private static void demoCycles() {
        Ride ride = new Ride("R1", "Beacon Wheel", 2);
        Show show = new Show("S1", "Harbour Stage", 3);
        ride.joinQueue(eden());
        ride.joinQueue(anotherEden());
        ride.joinQueue(robin());
        printState(ride);
        ride.runCycle();
        check(ride.getCycles() == 0 && ride.getQueueSnapshot().size() == 3,
                "Without an operator the ride preserves its queue.");

        ride.assignOperator(operator());
        ride.beginInspection();
        ride.runCycle();
        check(ride.getCycles() == 0 && ride.getSeatCount() == 0,
                "A staffed ride cannot dispatch while closed for inspection.");
        ride.finishInspection("Restraints passed");

        check(ride.runCycle() == 2 && ride.getQueueSnapshot().equals(Arrays.asList(robin())),
                "The first dispatch fills two seats and leaves Robin waiting.");
        printState(ride);
        check(ride.runCycle() == 1, "The second dispatch carries the last visitor.");
        ride.runCycle();
        check(ride.getCycles() == 2 && ride.getSeatCount() == 3,
                "An empty ride refuses another cycle.");
        printState(ride);

        printState(show);
        show.runCycle();
        check(show.getCycles() == 0, "The stage also needs an operator.");
        show.assignOperator(stageManager());
        show.joinQueue(robin());
        show.runCycle();
        show.runCycle();
        printState(show);
        check(show.getCycles() == 2 && show.getSeatCount() == 1,
                "The empty performance advances the cycle count without adding seats.");
    }

    private static void demoRegistry() {
        Park park = new Park();
        Ride ride = new Ride("R1", "Beacon Wheel", 2);
        Show show = new Show("S1", "Harbour Stage", 3);
        park.register(ride);
        park.register(show);
        check(park.find("S1") == show, "The registry retrieves a show by ID.");
        check(!park.register(new Ride("S1", "Duplicate", 1)) && park.find("S1") == show,
                "Conflicting registration preserves the original attraction.");

        ride.recordVisit(eden());
        ride.recordVisit(eden());
        show.recordVisit(eden());
        show.recordVisit(robin());
        park.printReport();
        check(ride.getSeatCount() == 2 && show.getSeatCount() == 2
                && park.distinctVisitors() == 2, "Four occupied seats represent two distinct visitors.");
    }

    private static void demoBackup() throws IOException {
        Park before = new Park();
        Ride ride = new Ride("R1", "Beacon Wheel", 1);
        Show show = new Show("S1", "Harbour Stage", 2);
        before.register(ride);
        before.register(show);
        ride.assignOperator(operator());
        show.assignOperator(stageManager());
        ride.joinQueue(eden());
        ride.joinQueue(anotherEden());
        ride.joinQueue(robin());
        show.joinQueue(robin());
        show.joinQueue(eden());
        show.joinQueue(anotherEden());
        ride.runCycle();
        show.runCycle();
        operator().performInspection(ride, "Harness check passed");
        ride.beginInspection();

        // A unique directory protects earlier backups and makes the missing-file check repeatable.
        Path directory = Files.createTempDirectory("coastal-park-");
        Path backup = directory.resolve("park.txt");
        Path damaged = directory.resolve("damaged.txt");
        try {
            check(ParkBackup.save(before, backup), "Backup completed.");
            Park after = ParkBackup.load(backup);
            compareParks(before, after);
            Ride restoredRide = (Ride) after.find("R1");
            restoredRide.finishInspection("Harness rechecked");
            check(restoredRide.runCycle() == 1 && restoredRide.getSeatCount() == 2,
                    "The restored ride can reopen and serve its next queued visitor.");

            // Insert one invalid record between valid records; keep the clean backup intact.
            List<String> lines = new ArrayList<>(Files.readAllLines(backup, StandardCharsets.UTF_8));
            lines.add(lines.size() / 2, "BROKEN");
            Files.write(damaged, lines, StandardCharsets.UTF_8);
            Park recovered = ParkBackup.load(damaged);
            compareParks(before, recovered);
            check(ParkBackup.load(directory.resolve("missing.txt")).getAttractions().isEmpty(),
                    "A missing backup produces an empty usable park.");
        } finally {
            Files.deleteIfExists(damaged);
            Files.deleteIfExists(backup);
            Files.deleteIfExists(directory);
        }
    }

    /** Compares field values and ordering because visitor equality deliberately uses only ID. */
    private static void compareParks(Park expected, Park actual) {
        check(actual.getAttractions().size() == expected.getAttractions().size(),
                "Restored attraction count matches.");
        for (Attraction original : expected.getAttractions()) {
            Attraction copy = actual.find(original.getId());
            check(copy != null && original.getClass() == copy.getClass()
                    && original.getId().equals(copy.getId()) && original.getName().equals(copy.getName())
                    && original.getCapacity() == copy.getCapacity() && original.getCycles() == copy.getCycles(),
                    "Restored identity, type, capacity and cycle count for " + original.getName() + ".");
            Staff a = original.getOperator();
            Staff b = copy.getOperator();
            check(b != null && a.getId().equals(b.getId()) && a.getName().equals(b.getName())
                    && a.getAge() == b.getAge() && a.getRole().equals(b.getRole()),
                    "Restored all operator details for " + original.getName() + ".");
            check(sameVisitors(original.getQueueSnapshot(), copy.getQueueSnapshot())
                    && sameVisitors(original.getHistorySnapshot(), copy.getHistorySnapshot()),
                    "Restored every visitor field, queue position and history entry for " + original.getName() + ".");
            printState(copy);
            if (original instanceof Ride) {
                Ride sourceRide = (Ride) original;
                Ride copyRide = (Ride) copy;
                check(sourceRide.isClosed() == copyRide.isClosed()
                        && sourceRide.getLastInspection().equals(copyRide.getLastInspection()),
                        "Restored the ride's inspection outcome and closure.");
            }
        }
        check(actual.getTotalServed() == expected.getTotalServed(), "Restored the shared park tally.");
    }

    private static boolean sameVisitors(List<Visitor> expected, List<Visitor> actual) {
        if (expected.size() != actual.size()) {
            return false;
        }
        for (int i = 0; i < expected.size(); i++) {
            Visitor a = expected.get(i);
            Visitor b = actual.get(i);
            if (!a.getId().equals(b.getId()) || !a.getName().equals(b.getName())
                    || a.getAge() != b.getAge() || !a.getPassType().equals(b.getPassType())) {
                return false;
            }
        }
        return true;
    }

    private static void demoConcurrency() {
        Park park = new Park();
        Ride ride = new Ride("R1", "Beacon Wheel", 1);
        Show show = new Show("S1", "Harbour Stage", 1);
        park.register(ride);
        park.register(show);
        ride.assignOperator(operator());
        show.assignOperator(stageManager());
        for (Visitor visitor : Arrays.asList(eden(), anotherEden(), robin())) {
            ride.joinQueue(visitor);
            show.joinQueue(visitor);
        }
        show.joinQueue(new Visitor("104", "Indy Ross", 22));
        park.runConcurrently(4);
        park.printReport();
        check(ride.getCycles() == 3 && show.getCycles() == 4,
                "Workers finished three ride cycles and four performances.");
        check(park.getTotalServed() == 7 && ride.getSeatCount() + show.getSeatCount() == 7
                && park.distinctVisitors() == 4, "Final shared tally: seven seats, four distinct visitors.");
    }

    private static void printState(Attraction attraction) {
        System.out.println(attraction.getName() + " | completed cycles: " + attraction.getCycles()
                + " | occupied seats: " + attraction.getSeatCount());
        attraction.printQueue();
        attraction.printHistory();
    }

    private static void heading(int number, String title) {
        System.out.println("\nPart " + number + " - " + title);
    }

    private static void check(boolean condition, String observation) {
        if (!condition) {
            throw new IllegalStateException("Check failed: " + observation);
        }
        System.out.println("[PASS] " + observation);
    }
}
