package jfx2web;

/** The CSS grid track of a column or row constraint. */
final class Track {
    private Track() {}

    /** Percentages that make up the whole are shares: they also hold in a grid whose size follows from its content, as in JavaFX. */
    static String of(double min, double pref, double max, double percent, boolean whole, Priority grow) {
        if (percent >= 0) return whole ? "minmax(0," + percent + "fr)" : percent + "%";
        var grows = grow == Priority.ALWAYS || grow == Priority.SOMETIMES;
        var low = min >= 0 ? min + "px" : min == Region.USE_PREF_SIZE && pref >= 0 ? pref + "px" : null;
        var high = max >= 0 && max < Double.MAX_VALUE ? max + "px" : max == Region.USE_PREF_SIZE && pref >= 0 ? pref + "px" : null;
        if (grows) return "minmax(" + (low == null ? "auto" : low) + "," + (high == null ? "1fr" : high) + ")";
        if (pref >= 0) return "minmax(" + (low == null ? "min-content" : low) + "," + (high == null ? pref + "px" : "min(" + pref + "px," + high + ")") + ")";
        if (low == null && high == null) return "auto";
        return "minmax(" + (low == null ? "auto" : low) + "," + (high == null ? "max-content" : high) + ")";
    }
}
