package jfx2web;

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
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    final BooleanProperty closable = new SimpleBooleanProperty(this, "closable", true);
    final BooleanProperty disable = new SimpleBooleanProperty(this, "disable", false);
    final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(this, "selected");
    final ObjectProperty<EventHandler<Event>> onClosed = new SimpleObjectProperty<>(this, "onClosed");

    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");
    private ObjectProperty<Tooltip> tooltip;

    public Tab() { this(""); }

    public Tab(String text) { this.text.set(text); }

    public Tab(String text, Node content) {
        this(text);
        this.content.set(content);
    }

    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node value) { graphic.set(value); }
    public final ObjectProperty<Tooltip> tooltipProperty() {
        if (tooltip == null) tooltip = new SimpleObjectProperty<>(this, "tooltip");
        return tooltip;
    }
    public final Tooltip getTooltip() { return tooltip == null ? null : tooltip.get(); }
    public final void setTooltip(Tooltip value) { tooltipProperty().set(value); }
    public final ObjectProperty<Node> contentProperty() { return content; }
    public final Node getContent() { return content.get(); }
    public final void setContent(Node value) { content.set(value); }
    public final BooleanProperty closableProperty() { return closable; }
    public final boolean isClosable() { return closable.get(); }
    public final void setClosable(boolean value) { closable.set(value); }
    public final BooleanProperty disableProperty() { return disable; }
    public final boolean isDisable() { return disable.get(); }
    public final void setDisable(boolean value) { disable.set(value); }
    public final ReadOnlyBooleanProperty selectedProperty() { return selected.getReadOnlyProperty(); }
    public final boolean isSelected() { return selected.get(); }
    public final ObjectProperty<EventHandler<Event>> onClosedProperty() { return onClosed; }
    public final EventHandler<Event> getOnClosed() { return onClosed.get(); }
    public final void setOnClosed(EventHandler<Event> value) { onClosed.set(value); }
}
