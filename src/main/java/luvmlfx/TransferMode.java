package luvmlfx;

public enum TransferMode {
    COPY, MOVE, LINK;

    public static final TransferMode[] ANY = {COPY, MOVE, LINK};
    public static final TransferMode[] COPY_OR_MOVE = {COPY, MOVE};

    String css() { return name().toLowerCase(); }

    static TransferMode of(String effect) {
        for (var mode : values()) if (mode.css().equals(effect)) return mode;
        return null;
    }
}
