package javafx.scene.control;

/** One button a dialog offers. */
public final class ButtonType {
    public static final ButtonType APPLY = new ButtonType("Apply", ButtonBar.ButtonData.APPLY);
    public static final ButtonType OK = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
    public static final ButtonType CANCEL = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
    public static final ButtonType CLOSE = new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE);
    public static final ButtonType YES = new ButtonType("Yes", ButtonBar.ButtonData.YES);
    public static final ButtonType NO = new ButtonType("No", ButtonBar.ButtonData.NO);
    public static final ButtonType FINISH = new ButtonType("Finish", ButtonBar.ButtonData.FINISH);
    public static final ButtonType NEXT = new ButtonType("Next", ButtonBar.ButtonData.NEXT_FORWARD);
    public static final ButtonType PREVIOUS = new ButtonType("Previous", ButtonBar.ButtonData.BACK_PREVIOUS);

    private final String text;
    private final ButtonBar.ButtonData buttonData;

    public ButtonType(String text) { this(text, ButtonBar.ButtonData.OTHER); }

    public ButtonType(String text, ButtonBar.ButtonData buttonData) {
        this.text = text;
        this.buttonData = buttonData;
    }

    public String getText() { return text; }
    public ButtonBar.ButtonData getButtonData() { return buttonData; }

    @Override public String toString() { return "ButtonType [text=" + text + ", buttonData=" + buttonData + "]"; }
}
