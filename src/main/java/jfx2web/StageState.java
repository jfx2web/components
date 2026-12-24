package jfx2web;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;

/**
 * A stage's properties. The page's stage cannot be moved, sized, resized by the user, iconified or made translucent: on
 * it those are kept and without effect.
 */
public abstract class StageState {
    final StringProperty title = new SimpleStringProperty(this, "title");
    final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    final DoubleProperty x = new SimpleDoubleProperty(this, "x", Double.NaN), y = new SimpleDoubleProperty(this, "y", Double.NaN);
    final DoubleProperty width = new SimpleDoubleProperty(this, "width", Double.NaN), height = new SimpleDoubleProperty(this, "height", Double.NaN);
    final DoubleProperty opacity = new SimpleDoubleProperty(this, "opacity", 1);
    final BooleanProperty resizable = new SimpleBooleanProperty(this, "resizable", true);
    final BooleanProperty fullScreen = new SimpleBooleanProperty(this, "fullScreen");
    final BooleanProperty iconified = new SimpleBooleanProperty(this, "iconified");
    final ObservableList<Image> icons = FXCollections.observableArrayList();
    final StageStyle style;
    Scene scene;
    Modality modality = Modality.NONE;
    private StageState owner;
    EventHandler<WindowEvent> onShown, onHiding, onHidden, onCloseRequest;

    StageState(StageStyle style) { this.style = style; }

    final boolean decorated() { return style != StageStyle.UNDECORATED && style != StageStyle.TRANSPARENT; }

    public final Scene getScene() { return scene; }
    public final ReadOnlyBooleanProperty showingProperty() { return showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return showing.get(); }
    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }
    public final void initModality(Modality value) { modality = value; }
    /** Kept: a window in the page is always above it. */
    public final void initOwner(StageState value) { owner = value; }
    public final void setX(double value) { x.set(value); }
    public final void setY(double value) { y.set(value); }
    public final void setWidth(double value) { width.set(value); }
    public final void setHeight(double value) { height.set(value); }
    public final DoubleProperty opacityProperty() { return opacity; }
    public final double getOpacity() { return opacity.get(); }
    public final void setOpacity(double value) { opacity.set(value); }
    public final BooleanProperty resizableProperty() { return resizable; }
    public final boolean isResizable() { return resizable.get(); }
    public final void setResizable(boolean value) { resizable.set(value); }
    /** The browser allows it only from a click or key press. */
    public final void setFullScreen(boolean value) { fullScreen.set(value); }
    public final boolean isFullScreen() { return fullScreen.get(); }
    public final ReadOnlyBooleanProperty fullScreenProperty() { return fullScreen; }
    public final void setIconified(boolean value) { iconified.set(value); }
    public final boolean isIconified() { return iconified.get(); }
    /** The first is the page's icon; a window in the page shows none. */
    public final ObservableList<Image> getIcons() { return icons; }
    public final void setOnShown(EventHandler<WindowEvent> h) { onShown = h; }
    public final void setOnHiding(EventHandler<WindowEvent> h) { onHiding = h; }
    public final void setOnHidden(EventHandler<WindowEvent> h) { onHidden = h; }
    public final void setOnCloseRequest(EventHandler<WindowEvent> h) { onCloseRequest = h; }
}
