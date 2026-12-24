package jfx2web;

/** What the dialogs that ask for a value share: the content text beside the field, OK and Cancel. */
final class DialogParts {
    private DialogParts() {}

    static void ask(Dialog<?> dialog, String styleClass, Node field) {
        var pane = dialog.getDialogPane();
        pane.getStyleClass().add(styleClass);
        dialog.setTitle("Confirmation");
        dialog.setHeaderText("Confirmation");
        var label = new Label();
        label.textProperty().bind(pane.contentTextProperty());
        HBox.setHgrow(field, Priority.ALWAYS);
        var row = new HBox(10, label, field);
        row.setAlignment(Pos.CENTER_LEFT);
        pane.setContent(row);
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
    }
}
