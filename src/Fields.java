/** Common rules for text stored in a one-line park record. */
final class Fields {
    private Fields() { }

    /** Returns trimmed, nonblank text, rejecting embedded line breaks. */
    static String text(String value, String field) {
        if (value == null || value.trim().isEmpty()
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(field + " must contain text on one line");
        }
        return value.trim();
    }
}
