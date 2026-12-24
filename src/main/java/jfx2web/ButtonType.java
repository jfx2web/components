package jfx2web;

/** One button a dialog offers. */
public final class ButtonType {
    public static final ButtonType APPLY = new ButtonType("Apply", ButtonData.APPLY);
    public static final ButtonType OK = new ButtonType("OK", ButtonData.OK_DONE);
    public static final ButtonType CANCEL = new ButtonType("Cancel", ButtonData.CANCEL_CLOSE);
    public static final ButtonType CLOSE = new ButtonType("Close", ButtonData.CANCEL_CLOSE);
    public static final ButtonType YES = new ButtonType("Yes", ButtonData.YES);
    public static final ButtonType NO = new ButtonType("No", ButtonData.NO);
    public static final ButtonType FINISH = new ButtonType("Finish", ButtonData.FINISH);
    public static final ButtonType NEXT = new ButtonType("Next", ButtonData.NEXT_FORWARD);
    public static final ButtonType PREVIOUS = new ButtonType("Previous", ButtonData.BACK_PREVIOUS);

    private final String text;
    private final ButtonData buttonData;

    public ButtonType(String text) { this(text, ButtonData.OTHER); }

    public ButtonType(String text, ButtonData buttonData) {
        this.text = text;
        this.buttonData = buttonData;
    }

    public String getText() { return text; }
    public ButtonData getButtonData() { return buttonData; }

    @Override public String toString() { return "ButtonType [text=" + text + ", buttonData=" + buttonData + "]"; }
}
