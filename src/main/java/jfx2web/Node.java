package jfx2web;

import java.util.HashSet;
import java.util.Set;
import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventDispatchChain;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;

/**
 * A node of the scene: JavaFX-style properties outside, a luvml element inside. The element is built once, when the
 * node is first shown, and its bindings keep it current: id, style classes, disable, visible (hidden but keeping its
 * room, as in JavaFX) and managed (false takes it out of the layout) on every node.
 */
public abstract class Node extends NodeStates implements NodeDragEvents {
    final StringProperty id = new SimpleStringProperty(this, "id");
    final BooleanProperty disable = new SimpleBooleanProperty(this, "disable", false);
    final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    final BooleanProperty managed = new SimpleBooleanProperty(this, "managed", true);
    final ObjectProperty<Priority> grow = new SimpleObjectProperty<>(this, "grow");
    final ObservableList<String> styleClass = FXCollections.observableArrayList();
    private Handlers handlers;
    /** The parent that laid this node out, what it wants from that parent, and the CSS properties the parent set on it. */
    Parent container;
    final Constraints at = new Constraints();
    final Set<String> placed = new HashSet<>();
    /** Where a parent that places its children itself put this one last. */
    double placedLeft, placedTop;
    private Frag_I<?> built;
    /** The tooltip shown over this node, if one is installed. */
    Tooltip tip;
    boolean tipListening;

    /** The luvml element of this node, built once. */
    protected abstract MutableElement_I<?> render();

    /** Whether a VBox stretches this node to its width, as JavaFX does with a node whose maximum width is unbounded (panes, text inputs, lists). */
    protected boolean fillsWidth() { return false; }

    /** Whether an HBox stretches this node to its height (panes, text areas, lists). */
    protected boolean fillsHeight() { return false; }

    /** The height JavaFX prefers for this kind of node whatever is in it, for a column that has to divide its height; -1 for none. */
    double usualHeight() { return -1; }

    /** Whether the element has a width of its own (a preferred one, an input's), which a stretching parent has to overrule. */
    boolean ownWidth() { return false; }
    boolean ownHeight() { return false; }
    /** The CSS display of the element while it is managed; null for the element's own. */
    protected String naturalDisplay() { return null; }

    public final Frag_I<?> fragment() {
        if (built == null) {
            var classes = Bindings.createStringBinding(() -> styleClass.isEmpty() ? null : String.join(" ", styleClass), styleClass);
            var built0 = render();
            built = built0.addAttributes(Bind.attr("id", id), Bind.attr("class", classes), Bind.disabled(disable), Pseudo.of("disabled", disable),
                Bind.style("visibility", visible.map(v -> v ? null : "hidden")),
                Bind.style("display", Bindings.createStringBinding(() -> managed.get() ? naturalDisplay() : "none", managed)),
                Bind.styleIfSet("flex-grow", grow.map(p -> p == Priority.ALWAYS ? "1" : null)),
                new OnAttach("node", this::attached));
            decorate(built0);
        }
        return built;
    }

    /** Adds what a subclass of Node binds on every element of its kind (Region: padding and sizes). */
    void decorate(MutableElement_I<?> el) { }

    /** A layout constraint of this node changed: its parent lays it out again. */
    void constrained() { if (container != null) container.relayout(this); }

    @Override
    public final Handlers handlers() {
        if (handlers == null) handlers = new Handlers(this, self(), this::whenShown);
        return handlers;
    }

    /** For {@link Event#fireEvent}: filters from the root down, then handlers from this node up. */
    @Override
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain tail) {
        for (Node n = self(); n != null; n = n.getParent()) if (n.handlers() != null) tail = tail.prepend(new Dispatcher(n.handlers()));
        return tail;
    }

    public final void fireEvent(Event event) { Event.fireEvent(this, event); }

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
