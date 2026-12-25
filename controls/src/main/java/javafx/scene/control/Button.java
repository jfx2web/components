package javafx.scene.control;

import javafx.geometry.Pos;
import javafx.scene.Node;
import jfx2web.Bind;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import jfx2web.modena.ButtonCss;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSBody;

/** A button: runs its onAction handler when clicked. The default button also on Enter, the cancel button on Esc, from anywhere in the page. */
public class Button extends ButtonBase {
    final BooleanProperty defaultButton = new SimpleBooleanProperty(this, "defaultButton", false);
    final BooleanProperty cancelButton = new SimpleBooleanProperty(this, "cancelButton", false);

    public Button() { this(""); }

    public Button(String text) {
        super(text);
        getStyleClass().add("button");
        Theme.needs("button", ButtonCss::rules);
    }

    public Button(String text, Node graphic) {
        this(text);
        setGraphic(graphic);
    }

    @Override public Pos web_standardAlignment() { return Pos.CENTER; }

    @Override
    protected MutableElement_I<?> web_render() {
        return button(typeButton(), web_content(), onclick(this::fire), Bind.pseudoClass("default", defaultButton),
            Bind.pseudoClass("cancel", cancelButton), Bind.element("keys", el -> sceneKeys()));
    }

    public final BooleanProperty defaultButtonProperty() { return defaultButton; }
    public final boolean isDefaultButton() { return defaultButton.get(); }
    public final void setDefaultButton(boolean value) { defaultButton.set(value); }
    public final BooleanProperty cancelButtonProperty() { return cancelButton; }
    public final boolean isCancelButton() { return cancelButton.get(); }
    public final void setCancelButton(boolean value) { cancelButton.set(value); }

    /** Once per page: Enter clicks the default button, Esc the cancel button, unless the key was already used. A focused button or text area keeps its Enter. */
    @JSBody(script = "if (document.__luvKeys) return; document.__luvKeys = true; document.addEventListener('keydown', function (e) { "
        + "var state = e.key === 'Enter' ? 'default' : e.key === 'Escape' ? 'cancel' : null; "
        + "if (!state || e.defaultPrevented || e.repeat || e.isComposing || e.ctrlKey || e.altKey || e.metaKey || e.shiftKey) return; "
        + "if (state === 'default' && e.target.closest && e.target.closest('button, a[href], textarea, [contenteditable]')) return; "
        + "var b = Array.from(document.querySelectorAll('button[data-fx~=' + state + ']')).find(function (x) { "
        + "return !x.disabled && x.checkVisibility({checkVisibilityCSS: true, visibilityProperty: true}); }); "
        + "if (b) { e.preventDefault(); b.click(); } });")
    private static native void sceneKeys();
}
