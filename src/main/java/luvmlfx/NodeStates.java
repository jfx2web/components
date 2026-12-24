package luvmlfx;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;

/** hover, pressed, focused and focusTraversable. The element is listened to only once a property is asked for. */
public abstract class NodeStates extends NodeLook {
    private ReadOnlyBooleanWrapper hover, pressed, focused;
    private BooleanProperty focusTraversable;

    NodeStates() { }

    public final ReadOnlyBooleanProperty hoverProperty() {
        if (hover == null) {
            hover = new ReadOnlyBooleanWrapper(this, "hover");
            whenShown(el -> {
                hover.set(Js.matches(el, ":hover"));
                Js.listen(el, "mouseenter", false, e -> hover.set(true));
                Js.listen(el, "mouseleave", false, e -> hover.set(false));
            });
        }
        return hover.getReadOnlyProperty();
    }

    public final ReadOnlyBooleanProperty pressedProperty() {
        if (pressed == null) {
            pressed = new ReadOnlyBooleanWrapper(this, "pressed");
            whenShown(el -> Js.listen(el, "mousedown", false, down -> {
                pressed.set(true);
                Js.onRelease(up -> pressed.set(false));
            }));
        }
        return pressed.getReadOnlyProperty();
    }

    public final ReadOnlyBooleanProperty focusedProperty() {
        if (focused == null) {
            focused = new ReadOnlyBooleanWrapper(this, "focused");
            whenShown(el -> {
                focused.set(focusOwnerNow());
                Js.listen(el, "focusin", false, e -> focused.set(deepest(e.getTarget()) == self()));
                Js.listen(el, "focusout", false, e -> {
                    var next = e.getRelatedTarget();
                    if (next == null || !Js.contains(el, next) || deepest(next) != self()) focused.set(false);
                });
            });
        }
        return focused.getReadOnlyProperty();
    }

    private boolean focusOwnerNow() {
        var active = Js.activeElement();
        return element != null && active != null && Js.contains(element, active) && deepest(active) == self();
    }

    /** Controls are reached by Tab, other nodes are not, as in JavaFX. */
    public final BooleanProperty focusTraversableProperty() {
        if (focusTraversable == null) {
            focusTraversable = new SimpleBooleanProperty(this, "focusTraversable", traversableByDefault());
            mirror(focusTraversable, traversableByDefault(), (el, v) -> Js.traversable(el, v));
        }
        return focusTraversable;
    }

    private boolean traversableByDefault() {
        return (Object) this instanceof Control && !((Object) this instanceof Label || (Object) this instanceof ProgressIndicator);
    }

    public final boolean isHover() { return hover != null ? hover.get() : element != null && Js.matches(element, ":hover"); }
    public final boolean isPressed() { return pressed != null ? pressed.get() : element != null && Js.matches(element, ":active"); }
    public final boolean isFocused() { return focused != null ? focused.get() : focusOwnerNow(); }
    public final boolean isFocusTraversable() { return focusTraversable == null ? traversableByDefault() : focusTraversable.get(); }

    public final void setFocusTraversable(boolean value) {
        focusTraversableProperty().set(value);
        // also when the value did not change: the element may not agree with the default
        whenShown(el -> Js.traversable(el, isFocusTraversable()));
    }
}
