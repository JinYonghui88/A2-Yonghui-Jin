/** Counts admissions across the attractions registered to one park. */
final class ParkTally {
    private int total;

    /** Adds a completed admission or the existing history of a newly registered attraction. */
    synchronized void add(int admissions) {
        if (admissions < 0) {
            throw new IllegalArgumentException("Admissions cannot be negative.");
        }
        total += admissions;
    }

    /** Reads the total under the same lock used by the attraction workers. */
    synchronized int getTotal() {
        return total;
    }
}
