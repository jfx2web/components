package javafx.scene.control;

import javafx.scene.Node;
import javafx.scene.input.KeyCombination;
import jfx2web.Waiting;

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
    public final StringProperty web_id = new SimpleStringProperty(this, "id");
    public final StringProperty web_text = new SimpleStringProperty(this, "text", "");
    public final ObjectProperty<Node> web_graphic = new SimpleObjectProperty<>(this, "graphic");
    public final BooleanProperty web_disable = new SimpleBooleanProperty(this, "disable", false);
    public final BooleanProperty web_visible = new SimpleBooleanProperty(this, "visible", true);
    final ObjectProperty<EventHandler<ActionEvent>> onAction = new SimpleObjectProperty<>(this, "onAction");
    public final ObservableList<String> web_styleClass = FXCollections.observableArrayList("menu-item");
    private Object userData;
    public ObjectProperty<KeyCombination> web_accelerator;

    public MenuItem() { this(""); }

    public MenuItem(String text) { this.web_text.set(text); }

    public MenuItem(String text, Node graphic) {
        this(text);
        this.web_graphic.set(graphic);
    }

    public void fire() {
        var handler = onAction.get();
        if (handler != null && !isDisable()) Waiting.run(() -> handler.handle(new ActionEvent(this, null)));
    }

    /** The keys that fire this item anywhere in the window, once the menu bar holding it is shown. */
    public final ObjectProperty<KeyCombination> acceleratorProperty() {
        if (web_accelerator == null) web_accelerator = new SimpleObjectProperty<>(this, "accelerator");
        return web_accelerator;
    }
    public final KeyCombination getAccelerator() { return web_accelerator == null ? null : web_accelerator.get(); }
    public final void setAccelerator(KeyCombination value) { acceleratorProperty().set(value); }
    /** Accepted and without effect: underscores are shown as written. */
    public final void setMnemonicParsing(boolean value) {}

    public final StringProperty idProperty() { return web_id; }
    public final String getId() { return web_id.get(); }
    public final void setId(String value) { web_id.set(value); }
    public final StringProperty textProperty() { return web_text; }
    public final String getText() { return web_text.get(); }
    public final void setText(String value) { web_text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return web_graphic; }
    public final Node getGraphic() { return web_graphic.get(); }
    public final void setGraphic(Node value) { web_graphic.set(value); }
    public final BooleanProperty disableProperty() { return web_disable; }
    public final boolean isDisable() { return web_disable.get(); }
    public final void setDisable(boolean value) { web_disable.set(value); }
    public final BooleanProperty visibleProperty() { return web_visible; }
    public final boolean isVisible() { return web_visible.get(); }
    public final void setVisible(boolean value) { web_visible.set(value); }
    public final ObjectProperty<EventHandler<ActionEvent>> onActionProperty() { return onAction; }
    public final EventHandler<ActionEvent> getOnAction() { return onAction.get(); }
    public final void setOnAction(EventHandler<ActionEvent> value) { onAction.set(value); }
    public final ObservableList<String> getStyleClass() { return web_styleClass; }
    public Object getUserData() { return userData; }
    public void setUserData(Object value) { userData = value; }
}
