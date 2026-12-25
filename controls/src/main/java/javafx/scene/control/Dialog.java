package javafx.scene.control;

import javafx.scene.Node;
import javafx.stage.Modality;
import javafx.stage.Window;
import jfx2web.DialogStage;
import jfx2web.Live;
import jfx2web.PopupDom;
import jfx2web.Waiting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.jso.JSObject;

/**
 * A modal dialog on the browser's dialog element. {@link #showAndWait} waits for the answer in an application that was
 * started with launch(args), or a page that called {@link Waiting#allow}; any page can use {@link #show(Consumer)}, or listen to {@link #resultProperty}. Esc and the close
 * cross work only if the dialog has one button or a cancel button, as in JavaFX.
 */
public class Dialog<R> {
    private static final List<Dialog<?>> OPEN = new ArrayList<>();

    public final StringProperty web_title = new SimpleStringProperty(this, "title", "");
    final ObjectProperty<R> result = new SimpleObjectProperty<>(this, "result");
    final ObjectProperty<Callback<ButtonType, R>> resultConverter = new SimpleObjectProperty<>(this, "resultConverter");
    final ReadOnlyBooleanWrapper showing = new ReadOnlyBooleanWrapper(this, "showing");
    private final ObjectProperty<EventHandler<Event>> onHidden = new SimpleObjectProperty<>(this, "onHidden");
    private final DialogStage stage = new DialogStage(this);
    private DialogPane pane;
    private JSObject returnTo;
    private Consumer<? super R> answer;
    private Modality modality = Modality.APPLICATION_MODAL;
    private Runnable closed;
    private Window owner;

    public Dialog() { setDialogPane(new DialogPane()); }

    public final void setDialogPane(DialogPane value) {
        pane = value;
        pane.pressed = this::press;
        stage.getChildren().setAll(pane);
    }

    public final DialogPane getDialogPane() { return pane; }

    public void show() { open(null); }

    /** Shows the dialog; {@code onResult} gets the result once it is closed with one, as showAndWait().ifPresent does. */
    public void web_show(Consumer<? super R> onResult) { open(onResult); }

    private void open(Consumer<? super R> onResult) {
        if (showing.get()) return;
        answer = onResult;
        result.set(null);
        returnTo = PopupDom.focused();
        OPEN.add(this);
        if (modality == Modality.NONE) PopupDom.modeless(Live.create(stage));
        else PopupDom.modal(Live.create(stage), returnTo);
        showing.set(true);
        fireDefaultFocus();
    }

    /** Shows the dialog and waits for it to close, while the page lives on. Needs {@link Waiting#allow} and a button or menu action. */
    public Optional<R> showAndWait() {
        if (!Waiting.possible())
            throw new IllegalStateException("showAndWait needs Waiting.allow() in main, and a button or menu action: or use show(result -> ...)");
        open(null);
        Waiting.begin();
        awaitClose();
        Waiting.end();
        return Optional.ofNullable(result.get());
    }

    @Async private native void awaitClose();

    private void awaitClose(AsyncCallback<Void> done) { closed = () -> done.complete(null); }

    /** Closes the dialog. */
    public void close() {
        if (!showing.get()) return;
        OPEN.remove(this);
        PopupDom.unmodal(stage.web_element());
        showing.set(false);
        PopupDom.focus(returnTo);
        var then = answer;
        answer = null;
        if (onHidden.get() != null) onHidden.get().handle(new Event(this, null, Event.ANY));
        if (then != null && result.get() != null) then.accept(result.get());
        var waiting = closed;
        closed = null;
        // resumed from a timer: a thread cannot be resumed from inside another one
        if (waiting != null) Waiting.later(waiting);
    }

    public void hide() { close(); }

    private void fireDefaultFocus() {
        for (var type : pane.getButtonTypes()) if (pane.lookupButton(type) instanceof Button b && b.isDefaultButton()) b.requestFocus();
    }

    public void web_fireDefault() {
        for (var type : pane.getButtonTypes()) if (pane.lookupButton(type) instanceof Button b && b.isDefaultButton()) { b.fire(); return; }
    }

    /** Esc or the cross: the cancel button's answer, or the only button's. With neither, the dialog stays. */
    public void web_requestClose() {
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

    /** Before it is shown. NONE leaves the page usable behind the dialog; the two others shade it, as there is one window. */
    public final void initModality(Modality value) { modality = value; }
    /** Accepted and without effect: a dialog here is always inside the page. */
    public final void initOwner(Window owner) { this.owner = owner; }
    public final Window getOwner() { return owner; }
    /** Accepted and without effect: the dialog is as large as its content. */
    public final void setResizable(boolean value) {}

    public final StringProperty titleProperty() { return web_title; }
    public final String getTitle() { return web_title.get(); }
    public final void setTitle(String value) { web_title.set(value); }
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
