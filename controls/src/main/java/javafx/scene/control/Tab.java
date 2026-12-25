package javafx.scene.control;

import javafx.scene.Node;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.Event;
import javafx.event.EventHandler;

/** One tab of a {@link TabPane}: a text in the header and the content shown while it is selected. Not a Node, as in JavaFX. */
public class Tab {
    public final StringProperty web_text = new SimpleStringProperty(this, "text", "");
    public final ObjectProperty<Node> web_content = new SimpleObjectProperty<>(this, "content");
    public final BooleanProperty web_closable = new SimpleBooleanProperty(this, "closable", true);
    public final BooleanProperty web_disable = new SimpleBooleanProperty(this, "disable", false);
    public final ReadOnlyBooleanWrapper web_selected = new ReadOnlyBooleanWrapper(this, "selected");
    final ObjectProperty<EventHandler<Event>> onClosed = new SimpleObjectProperty<>(this, "onClosed");

    public final ObjectProperty<Node> web_graphic = new SimpleObjectProperty<>(this, "graphic");
    private ObjectProperty<Tooltip> tooltip;

    public Tab() { this(""); }

    public Tab(String text) { this.web_text.set(text); }

    public Tab(String text, Node content) {
        this(text);
        this.web_content.set(content);
    }

    public final StringProperty textProperty() { return web_text; }
    public final String getText() { return web_text.get(); }
    public final void setText(String value) { web_text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return web_graphic; }
    public final Node getGraphic() { return web_graphic.get(); }
    public final void setGraphic(Node value) { web_graphic.set(value); }
    public final ObjectProperty<Tooltip> tooltipProperty() {
        if (tooltip == null) tooltip = new SimpleObjectProperty<>(this, "tooltip");
        return tooltip;
    }
    public final Tooltip getTooltip() { return tooltip == null ? null : tooltip.get(); }
    public final void setTooltip(Tooltip value) { tooltipProperty().set(value); }
    public final ObjectProperty<Node> contentProperty() { return web_content; }
    public final Node getContent() { return web_content.get(); }
    public final void setContent(Node value) { web_content.set(value); }
    public final BooleanProperty closableProperty() { return web_closable; }
    public final boolean isClosable() { return web_closable.get(); }
    public final void setClosable(boolean value) { web_closable.set(value); }
    public final BooleanProperty disableProperty() { return web_disable; }
    public final boolean isDisable() { return web_disable.get(); }
    public final void setDisable(boolean value) { web_disable.set(value); }
    public final ReadOnlyBooleanProperty selectedProperty() { return web_selected.getReadOnlyProperty(); }
    public final boolean isSelected() { return web_selected.get(); }
    public final ObjectProperty<EventHandler<Event>> onClosedProperty() { return onClosed; }
    public final EventHandler<Event> getOnClosed() { return onClosed.get(); }
    public final void setOnClosed(EventHandler<Event> value) { onClosed.set(value); }
}
