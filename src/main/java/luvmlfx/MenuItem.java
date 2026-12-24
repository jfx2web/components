package luvmlfx;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

/** One entry of a menu. Not a Node, as in JavaFX; the menu shows it as a row. */
public class MenuItem {
    final StringProperty id = new SimpleStringProperty(this, "id");
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");
    final BooleanProperty disable = new SimpleBooleanProperty(this, "disable", false);
    final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");
    final ObservableList<String> styleClass = FXCollections.observableArrayList("menu-item");
    private Object userData;

    public MenuItem() { this(""); }

    public MenuItem(String text) { this.text.set(text); }

    public MenuItem(String text, Node graphic) {
        this(text);
        this.graphic.set(graphic);
    }

    public void fire() {
        var handler = onAction.get();
        if (handler != null && !isDisable()) handler.handle(new ActionEvent(this, null));
    }

    public final StringProperty idProperty() { return id; }
    public final String getId() { return id.get(); }
    public final void setId(String value) { id.set(value); }
    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node value) { graphic.set(value); }
    public final BooleanProperty disableProperty() { return disable; }
    public final boolean isDisable() { return disable.get(); }
    public final void setDisable(boolean value) { disable.set(value); }
    public final BooleanProperty visibleProperty() { return visible; }
    public final boolean isVisible() { return visible.get(); }
    public final void setVisible(boolean value) { visible.set(value); }
    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
    public final ObservableList<String> getStyleClass() { return styleClass; }
    public Object getUserData() { return userData; }
    public void setUserData(Object value) { userData = value; }
}
