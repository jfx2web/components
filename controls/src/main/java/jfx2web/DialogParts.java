package jfx2web;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/** What the dialogs that ask for a value share: the content text beside the field, OK and Cancel. */
public final class DialogParts {
    private DialogParts() {}

    public static void ask(Dialog<?> dialog, String styleClass, Node field) {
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
