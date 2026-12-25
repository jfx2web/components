package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.MultipleSelectionModel;
import javafx.scene.control.SelectionMode;

import luvml.DomEvent;
import org.teavm.jso.JSObject;

/** Mouse and keyboard selection, the same in the list, table and tree views. */
public final class RowInput {
    private RowInput() {}

    public static void click(Node view, MultipleSelectionModel<?> selection, int index, DomEvent e) {
        if (index < 0) return;
        var mods = RowDom.modifiers((JSObject) e.raw());
        var multiple = selection.getSelectionMode() == SelectionMode.MULTIPLE;
        if ((mods & 2) != 0 && selection.isSelected(index)) selection.clearSelection(index);
        else if (multiple && (mods & 2) != 0) selection.select(index);
        else if (multiple && (mods & 1) != 0) selection.web_extend(index);
        else selection.clearAndSelect(index);
        view.requestFocus();
    }

    /** Arrows, Home, End, PageUp, PageDown; with multiple selection Shift extends, Ctrl moves only, Ctrl+Space toggles, Ctrl+A takes all. */
    public static void key(MultipleSelectionModel<?> selection, int size, int page, DomEvent e) { key(selection, size, page, false, e); }

    public static void key(MultipleSelectionModel<?> selection, int size, int page, boolean across, DomEvent e) {
        var mods = RowDom.modifiers((JSObject) e.raw());
        var multiple = selection.getSelectionMode() == SelectionMode.MULTIPLE;
        var at = selection.web_focus;
        if (multiple && mods == 2 && (e.key().equals("a") || e.key().equals("A"))) {
            selection.selectAll();
            e.preventDefault();
            return;
        }
        if (multiple && mods == 2 && e.key().equals(" ")) {
            if (selection.isSelected(at)) selection.clearSelection(at);
            else selection.select(at);
            e.preventDefault();
            return;
        }
        var key = e.key();
        if (across) key = switch (key) { case "ArrowRight" -> "ArrowDown"; case "ArrowLeft" -> "ArrowUp"; case "ArrowUp", "ArrowDown" -> ""; default -> key; };
        var to = switch (key) {
            case "ArrowDown" -> at + 1;
            case "ArrowUp" -> at < 0 ? size - 1 : at - 1;
            case "Home" -> 0;
            case "End" -> size - 1;
            case "PageDown" -> Math.min(size - 1, Math.max(at, 0) + page);
            case "PageUp" -> Math.max(0, at - page);
            default -> -2;
        };
        if (to == -2) return;
        e.preventDefault();
        if (to < 0 || to >= size) return;
        if (multiple && (mods & 1) != 0) selection.web_extend(to);
        else if (multiple && mods == 2) selection.web_focusOn(to);
        else selection.clearAndSelect(to);
    }
}
