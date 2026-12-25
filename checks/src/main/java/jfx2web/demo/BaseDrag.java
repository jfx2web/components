package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static jfx2web.demo.BaseMain.*;

import jfx2web.*;

/** Drag and drop of a string and of files, and the clipboard. */
final class BaseDrag {
    static Node build() {
        var source = box("source", "zone", new Label("drag me: apples"));
        var state = label("drag-state", "");
        var refused = box("refused", "zone", new Label("takes nothing"));
        var target = box("target", "zone", label("target-text", "drop here"));
        var over = label("over", "");
        source.setOnDragDetected(e -> {
            var content = new ClipboardContent();
            content.putString("apples");
            source.startDragAndDrop(TransferMode.COPY_OR_MOVE).setContent(content);
            e.consume();
        });
        source.setOnDragDone(e -> state.setText("done " + e.getTransferMode()));
        target.setOnDragOver(e -> {
            var db = e.getDragboard();
            if (db.hasString() || db.hasFiles()) e.acceptTransferModes(TransferMode.COPY_OR_MOVE);
            over.setText("over " + db.getString() + " " + (e.getGestureSource() == source));
            e.consume();
        });
        target.setOnDragEntered(e -> target.setOpacity(0.5));
        target.setOnDragExited(e -> target.setOpacity(1));
        var dropped = label("dropped", "");
        target.setOnDragDropped(e -> {
            var db = e.getDragboard();
            if (db.hasFiles()) for (var file : db.getFiles()) file.readString(text -> dropped.setText("file " + file.getName() + ": " + text.strip()));
            else dropped.setText("got " + db.getString() + " " + e.getTransferMode());
            e.setDropCompleted(true);
            e.consume();
        });

        var copied = label("copied", "");
        var copy = button("copy", "copy", () -> {
            var content = new ClipboardContent();
            content.putString("plain words");
            content.putHtml("<b>bold words</b>");
            copied.setText("copy " + Clipboard.getSystemClipboard().setContent(content));
        });
        var paste = button("paste", "paste", () -> Clipboard.getSystemClipboard().web_readString(
            s -> Clipboard.getSystemClipboard().web_readHtml(h -> copied.setText("read " + s + " | " + (h != null && h.contains("bold words"))), copied::setText), copied::setText));
        return new VBox(6, source, refused, target, state, over, dropped, new HBox(8, copy, paste), copied);
    }
}
