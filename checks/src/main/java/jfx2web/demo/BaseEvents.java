package jfx2web.demo;

import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static jfx2web.demo.BaseMain.*;

import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import jfx2web.*;

/** Mouse, key, wheel and context menu events, filters, accelerators, hover, pressed and focus. */
final class BaseEvents {
    private static final StringBuilder LOG = new StringBuilder();

    static Node build(Scene scene) {
        var log = label("log", "");
        var inner = label("inner", "inner part");
        inner.setStyle("display:inline-block;padding:6px;background:#fff");
        var outer = box("outer", "zone", inner);
        outer.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> add(log, "filter(" + (e.getTarget() == inner) + ")"));
        inner.setOnMousePressed(e -> add(log, "inner"));
        outer.setOnMousePressed(e -> add(log, "outer " + e.getButton()));
        inner.setOnMouseClicked(e -> {
            add(log, "click " + e.getClickCount() + (e.getX() > 0 && e.getX() < 120 && e.getSceneY() > e.getY() ? " at" : " ?")
                + (e.isShiftDown() ? " shift" : ""));
            if (e.isShiftDown()) e.consume();
        });
        outer.setOnMouseClicked(e -> add(log, "outer-click " + e.getButton()));
        var moves = label("moves", "");
        outer.setOnMouseEntered(e -> moves.setText(moves.getText() + "in;"));
        outer.setOnMouseExited(e -> moves.setText(moves.getText() + "out;"));
        var dragged = label("dragged", "");
        var handle = box("handle", "zone", new Label("drag over me and away"));
        handle.setOnMouseDragged(e -> dragged.setText("dragged " + (int) e.getX() + " " + e.getButton()));
        var released = label("released", "");
        handle.setOnMouseReleased(e -> released.setText("released " + (int) e.getX()));
        handle.setOnMouseClicked(e -> released.setText("clicked"));
        var wheel = label("wheel", "");
        handle.setOnScroll(e -> {
            wheel.setText("scroll " + (e.getDeltaY() < 0 ? "down" : "up"));
            e.consume();
        });
        var menu = label("menu", "");
        handle.setOnContextMenuRequested(e -> menu.setText("menu " + (int) e.getX() + " " + e.isKeyboardTrigger()));

        var field = new TextField();
        field.setId("field");
        var keys = label("keys", "");
        field.setOnKeyPressed(e -> add(keys, "down " + e.getCode() + (e.isControlDown() ? " ctrl" : "")));
        field.setOnKeyReleased(e -> add(keys, "up " + e.getCode()));
        field.addEventFilter(KeyEvent.KEY_TYPED, e -> {
            add(keys, "typed " + e.getCharacter());
            if (e.getCharacter().equals("x")) e.consume();
        });
        var sceneKey = label("scene-key", "");
        scene.setOnKeyPressed(e -> sceneKey.setText("scene " + e.getCode()));
        var accel = label("accel", "");
        scene.getAccelerators().put(new KeyCodeCombination(KeyCode.K, KeyCombination.SHORTCUT_DOWN), () -> accel.setText("accelerator K"));
        scene.getAccelerators().put(KeyCombination.keyCombination("Alt+Shift+J"), () -> accel.setText("accelerator J"));

        var watched = button("watched", "hover, press, focus me", () -> { });
        watched.setCursor(Cursor.CROSSHAIR);
        var states = label("states", "");
        states.textProperty().bind(Bindings.format("h=%s p=%s f=%s", watched.hoverProperty(), watched.pressedProperty(), watched.focusedProperty()));
        // not empty at the start: a line appearing when a button takes the focus would move it from under the click
        var owner = label("owner", "owner none");
        scene.focusOwnerProperty().addListener((o, was, now) -> owner.setText("owner " + (now == null ? "none" : now.getId())));
        var plain = label("plain", "focusable label");
        plain.setFocusTraversable(true);
        var size = label("size", "");
        size.textProperty().bind(Bindings.format("scene %.0f", scene.widthProperty()));

        var fired = label("fired", "");
        var leaf = new Label("leaf");
        var branch = new HBox(leaf);
        EventHandler<ActionEvent> heard = e -> add(fired, "handler " + (e.getSource() == leaf) + " " + (e.getTarget() == leaf));
        leaf.addEventHandler(ActionEvent.ACTION, heard);
        branch.addEventFilter(ActionEvent.ACTION, e -> add(fired, "filter"));
        branch.addEventHandler(ActionEvent.ACTION, e -> add(fired, "parent"));
        var fire = button("fire", "fire", () -> {
            leaf.fireEvent(new ActionEvent());
            leaf.removeEventHandler(ActionEvent.ACTION, heard);
            add(fired, "|");
            leaf.fireEvent(new ActionEvent());
        });
        var off = box("off", "zone", new Label("disabled zone"));
        off.setDisable(true);
        off.setOnMouseClicked(e -> add(fired, "DISABLED"));

        var zone = new VBox(6, new HBox(8, fire, branch), fired, off, outer, log, moves, handle, dragged, released, wheel, menu, field, keys, sceneKey, accel,
            new HBox(8, watched, plain), states, owner, size, button("clear", "clear log", () -> {
                LOG.setLength(0);
                log.setText("");
                keys.setText("");
            }));
        return zone;
    }

    private static void add(Label to, String what) { to.setText(to.getText() + what + ";"); }
}
