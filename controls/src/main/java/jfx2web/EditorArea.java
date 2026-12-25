package jfx2web;

import javafx.scene.Node;
import javafx.scene.web.HTMLEditor;

import static luvml.A.*;
import static luvml.E.*;

import luvx.mutable.MutableElement_I;

/** Where an {@link HTMLEditor} is typed in: a contenteditable div, whose content is the browser's. */
public final class EditorArea extends Node {
    final HTMLEditor editor;
    /** HTML set before the element existed. */
    String html = "";

    public EditorArea(HTMLEditor editor) {
        this.editor = editor;
        getStyleClass().add("html-editor-content");
    }

    public void load(String value) {
        html = value;
        if (web_element() != null) EditorDom.load(web_element(), value);
    }

    public String html() { return web_element() == null ? html : EditorDom.html(web_element()); }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(attr("contenteditable", "true"), attr("role", "textbox"), attr("aria-multiline", "true"), Bind.element("editor", el -> {
            EditorDom.load(el, html);
            EditorDom.follow(el, e -> editor.web_reflect());
        }));
    }
}
