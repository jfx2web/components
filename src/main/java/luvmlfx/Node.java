package luvmlfx;

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;
import org.teavm.jso.JSObject;

/**
 * A node of the scene: JavaFX-style properties outside, a luvml element inside. The element is built once, when the
 * node is first shown, and its bindings keep it current: id, style classes, disable, visible (hidden but keeping its
 * room, as in JavaFX) and managed (false takes it out of the layout) on every node.
 */
public abstract class Node {
    final StringProperty id = new SimpleStringProperty(this, "id");
    final BooleanProperty disable = new SimpleBooleanProperty(this, "disable", false);
    final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    final BooleanProperty managed = new SimpleBooleanProperty(this, "managed", true);
    final ObjectProperty<Priority> grow = new SimpleObjectProperty<>(this, "grow");
    final ObservableList<String> styleClass = FXCollections.observableArrayList();
    JSObject element;
    private Frag_I<?> built;

    /** The luvml element of this node, built once. */
    protected abstract MutableElement_I<?> render();

    /** Whether a VBox stretches this node to its width, as JavaFX does with a node whose maximum width is unbounded (panes, text inputs, lists). */
    protected boolean fillsWidth() { return false; }

    /** Whether an HBox stretches this node to its height (panes, text areas, lists). */
    protected boolean fillsHeight() { return false; }

    /** The CSS display of the element while it is managed; null for the element's own. */
    protected String naturalDisplay() { return null; }

    public final Frag_I<?> fragment() {
        if (built == null) {
            var classes = Bindings.createStringBinding(() -> styleClass.isEmpty() ? null : String.join(" ", styleClass), styleClass);
            built = render().addAttributes(Bind.attr("id", id), Bind.attr("class", classes), Bind.disabled(disable), Pseudo.of("disabled", disable),
                Bind.style("visibility", visible.map(v -> v ? null : "hidden")),
                Bind.style("display", Bindings.createStringBinding(() -> managed.get() ? naturalDisplay() : "none", managed)),
                Bind.style("flex-grow", grow.map(p -> p == Priority.ALWAYS ? "1" : null)),
                new OnAttach("node", el -> element = el));
        }
        return built;
    }

    public void requestFocus() { if (element != null) Dom.focus(element); }

    public final StringProperty idProperty() { return id; }
    public final String getId() { return id.get(); }
    public final void setId(String value) { id.set(value); }
    public final BooleanProperty disableProperty() { return disable; }
    public final boolean isDisable() { return disable.get(); }
    public final void setDisable(boolean value) { disable.set(value); }
    public final BooleanProperty visibleProperty() { return visible; }
    public final boolean isVisible() { return visible.get(); }
    public final void setVisible(boolean value) { visible.set(value); }
    public final BooleanProperty managedProperty() { return managed; }
    public final boolean isManaged() { return managed.get(); }
    public final void setManaged(boolean value) { managed.set(value); }
    public final ObservableList<String> getStyleClass() { return styleClass; }
}
