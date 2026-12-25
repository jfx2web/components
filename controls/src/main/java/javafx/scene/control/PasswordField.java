package javafx.scene.control;

import static luvml.A.*;

import luvml.EnumAttribute;

/** A text field that hides what is typed. */
public class PasswordField extends TextField {
    public PasswordField() {
        getStyleClass().add("password-field");
    }

    @Override protected EnumAttribute web_inputType() { return typePassword(); }
}
