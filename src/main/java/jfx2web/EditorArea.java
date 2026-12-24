package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** Where an {@link HTMLEditor} is typed in: a contenteditable div, whose content is the browser's. */
final class EditorArea extends Node {
    final HTMLEditor editor;
    /** HTML set before the element existed. */
    String html = "";

    EditorArea(HTMLEditor editor) {
        this.editor = editor;
        getStyleClass().add("html-editor-content");
    }

    void load(String value) {
        html = value;
        if (element() != null) EditorDom.load(element(), value);
    }

    String html() { return element() == null ? html : EditorDom.html(element()); }

    @Override
    protected MutableElement_I<?> render() {
        return div(attr("contenteditable", "true"), attr("role", "textbox"), attr("aria-multiline", "true"), Bind.element("editor", el -> {
            EditorDom.load(el, html);
            EditorDom.follow(el, e -> editor.reflect());
        }));
    }
}
