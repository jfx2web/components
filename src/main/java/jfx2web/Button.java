package jfx2web;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import luvsfx.modena.ButtonCss;
import luvx.mutable.MutableElement_I;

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

    @Override Pos standardAlignment() { return Pos.CENTER; }

    @Override
    protected MutableElement_I<?> render() {
        return button(typeButton(), content(), onclick(this::fire), Pseudo.of("default", defaultButton),
            Pseudo.of("cancel", cancelButton), new OnAttach("keys", el -> Dom.sceneKeys()));
    }

    public final BooleanProperty defaultButtonProperty() { return defaultButton; }
    public final boolean isDefaultButton() { return defaultButton.get(); }
    public final void setDefaultButton(boolean value) { defaultButton.set(value); }
    public final BooleanProperty cancelButtonProperty() { return cancelButton; }
    public final boolean isCancelButton() { return cancelButton.get(); }
    public final void setCancelButton(boolean value) { cancelButton.set(value); }
}
