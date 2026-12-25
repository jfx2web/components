package javafx.scene.control;

/** A dialog that says or asks one thing. Its result is the pressed {@link ButtonType}. */
public class Alert extends Dialog<ButtonType> {
    /** What an alert is about: it decides title, header, picture and buttons. */
    public enum AlertType { NONE, INFORMATION, WARNING, CONFIRMATION, ERROR }

    public Alert(AlertType type) { this(type, ""); }

    public Alert(AlertType type, String contentText, ButtonType... buttons) {
        var pane = getDialogPane();
        pane.getStyleClass().add("alert");
        var title = switch (type) {
            case INFORMATION -> "Message";
            case WARNING -> "Warning";
            case CONFIRMATION -> "Confirmation";
            case ERROR -> "Error";
            case NONE -> "";
        };
        if (type != AlertType.NONE) pane.getStyleClass().add(title.equals("Message") ? "information" : title.toLowerCase());
        setTitle(title);
        setHeaderText(title);
        setContentText(contentText);
        if (buttons.length > 0) pane.getButtonTypes().addAll(buttons);
        else if (type == AlertType.CONFIRMATION) pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        else if (type != AlertType.NONE) pane.getButtonTypes().add(ButtonType.OK);
    }
}
