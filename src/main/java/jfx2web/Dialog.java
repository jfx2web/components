package jfx2web;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.util.Callback;
import org.teavm.jso.JSObject;

/**
 * A modal dialog on the browser's dialog element. A page cannot wait for an answer, so there is no showAndWait: use
 * {@link #show(Consumer)}, or listen to {@link #resultProperty}. Esc and the close cross work only if the dialog has one
 * button or a cancel button, as in JavaFX.
 */
public class Dialog<R> {
    private static final List<Dialog<?>> OPEN = new ArrayList<>();

    final StringProperty title = new SimpleStringProperty(this, "title", "");
    final ObjectProperty<R> result = new SimpleObjectProperty<>(this, "result");
    final ObjectProperty<Callback<ButtonType, R>> resultConverter = new SimpleObjectProperty<>(this, "resultConverter");
    final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    private final ObjectProperty<EventHandler<Event>> onHidden = new SimpleObjectProperty<>(this, "onHidden");
    private final DialogStage stage = new DialogStage(this);
    private DialogPane pane;
    private JSObject returnTo;
    private Consumer<? super R> answer;

    public Dialog() { setDialogPane(new DialogPane()); }

    public final void setDialogPane(DialogPane value) {
        pane = value;
        pane.pressed = this::press;
        stage.getChildren().setAll(pane);
    }

    public final DialogPane getDialogPane() { return pane; }

    public void show() { open(null); }

    /** Shows the dialog; {@code onResult} gets the result once it is closed with one, as showAndWait().ifPresent does. */
    public void show(Consumer<? super R> onResult) { open(onResult); }

    private void open(Consumer<? super R> onResult) {
        if (showing.get()) return;
        answer = onResult;
        result.set(null);
        returnTo = PopupDom.focused();
        OPEN.add(this);
        PopupDom.modal(Live.create(stage), returnTo);
        showing.set(true);
        fireDefaultFocus();
    }

    /** Closes the dialog. */
    public void close() {
        if (!showing.get()) return;
        OPEN.remove(this);
        PopupDom.unmodal(stage.element);
        showing.set(false);
        PopupDom.focus(returnTo);
        var then = answer;
        answer = null;
        if (onHidden.get() != null) onHidden.get().handle(new Event(this, null, Event.ANY));
        if (then != null && result.get() != null) then.accept(result.get());
    }

    public void hide() { close(); }

    private void fireDefaultFocus() {
        for (var type : pane.getButtonTypes()) if (pane.lookupButton(type) instanceof Button b && b.isDefaultButton()) b.requestFocus();
    }

    void fireDefault() {
        for (var type : pane.getButtonTypes()) if (pane.lookupButton(type) instanceof Button b && b.isDefaultButton()) { b.fire(); return; }
    }

    /** Esc or the cross: the cancel button's answer, or the only button's. With neither, the dialog stays. */
    void requestClose() {
        var types = pane.getButtonTypes();
        ButtonType cancel = null;
        for (var type : types) if (cancel == null && type.getButtonData().isCancelButton()) cancel = type;
        if (cancel == null && types.size() == 1) cancel = types.get(0);
        if (cancel != null) press(cancel);
        else if (types.isEmpty()) close();
    }

    @SuppressWarnings("unchecked")
    private void press(ButtonType type) {
        var converter = resultConverter.get();
        result.set(converter == null ? (R) type : converter.call(type));
        close();
    }

    public final StringProperty titleProperty() { return title; }
    public final String getTitle() { return title.get(); }
    public final void setTitle(String value) { title.set(value); }
    public final ObjectProperty<R> resultProperty() { return result; }
    public final R getResult() { return result.get(); }
    public final void setResult(R value) {
        result.set(value);
        close();
    }
    public final void setResultConverter(Callback<ButtonType, R> value) { resultConverter.set(value); }
    public final String getHeaderText() { return pane.getHeaderText(); }
    public final void setHeaderText(String value) { pane.setHeaderText(value); }
    public final String getContentText() { return pane.getContentText(); }
    public final void setContentText(String value) { pane.setContentText(value); }
    public final Node getGraphic() { return pane.getGraphic(); }
    public final void setGraphic(Node value) { pane.setGraphic(value); }
    public final ReadOnlyBooleanProperty showingProperty() { return showing.getReadOnlyProperty(); }
    public final boolean isShowing() { return showing.get(); }
    public final void setOnHidden(EventHandler<Event> value) { onHidden.set(value); }
}
