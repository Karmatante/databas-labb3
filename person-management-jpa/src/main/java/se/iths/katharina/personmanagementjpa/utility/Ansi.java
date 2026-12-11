package se.iths.katharina.personmanagementjpa.utility;

public final class Ansi {

    public static final String RESET = "\u001B[0m";

    public static final String BRIGHT_BLACK = "\u001B[90m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_CYAN = "\u001B[96m";

    public static final String BOLD = "\u001B[1m";

    // No object is needed because all constants are static.
    private Ansi() {
    }
}