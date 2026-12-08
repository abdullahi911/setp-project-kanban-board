package com.kanban;

/** Terminal colours. {@link #PLAIN} returns text untouched, which keeps tests and piped output clean. */
public final class Palette {

    public static final Palette PLAIN = new Palette(false);
    public static final Palette COLOR = new Palette(true);

    private final boolean on;

    private Palette(boolean on) {
        this.on = on;
    }

    /** Colour only when a real terminal is attached and NO_COLOR is not set. */
    public static Palette detect() {
        return System.console() != null && System.getenv("NO_COLOR") == null ? COLOR : PLAIN;
    }

    public String bold(String s) {
        return paint("1", s);
    }

    public String dim(String s) {
        return paint("90", s);
    }

    public String ok(String s) {
        return paint("32", s);
    }

    public String error(String s) {
        return paint("31", s);
    }

    public String status(TaskStatus status, String s) {
        switch (status) {
            case TODO:
                return paint("1;34", s);
            case IN_PROGRESS:
                return paint("1;33", s);
            default:
                return paint("1;32", s);
        }
    }

    public static String symbol(TaskStatus status) {
        switch (status) {
            case TODO:
                return "○";
            case IN_PROGRESS:
                return "◐";
            default:
                return "●";
        }
    }

    private String paint(String code, String s) {
        return on ? "\u001B[" + code + "m" + s + "\u001B[0m" : s;
    }
}
