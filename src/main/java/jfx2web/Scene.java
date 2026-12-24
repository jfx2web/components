package jfx2web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;
import javafx.event.EventDispatchChain;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.html.HTMLDocument;

/**
 * A root node with what belongs to the whole window: accelerators, stylesheets (URLs or CSS text, web CSS), the focus
 * owner, the size and handlers. Shown by a {@link Stage}, or inside an element with {@link Live#mount(String, Scene)}.
 * Its key handlers hear every key of the page.
 */
public class Scene implements NodeEvents {
    private final ObjectProperty<Parent> root = new SimpleObjectProperty<>(this, "root");
    private final ObservableList<String> stylesheets = FXCollections.observableArrayList();
    private final ObservableMap<KeyCombination, Runnable> accelerators = FXCollections.observableMap(new HashMap<>());
    final double prefWidth, prefHeight;
    JSObject host;
    private Handlers handlers;
    private List<Consumer<JSObject>> pending = new ArrayList<>();
    private ReadOnlyDoubleWrapper width, height;
    private ReadOnlyObjectWrapper<Node> focusOwner;

    public Scene(Parent root) { this(root, -1, -1); }

    public Scene(Parent root, Paint fill) {
        this(root, -1, -1);
        setFill(fill);
    }

    public Scene(Parent root, double width, double height, Paint fill) {
        this(root, width, height);
        setFill(fill);
    }

    /** depthBuffer is accepted and without effect: there is no 3D here. */
    public Scene(Parent root, double width, double height, boolean depthBuffer) { this(root, width, height); }

    /** depthBuffer and antiAliasing are accepted and without effect. */
    public Scene(Parent root, double width, double height, boolean depthBuffer, SceneAntialiasing antiAliasing) { this(root, width, height); }

    /** The size is the least the scene takes on the page (a page cannot size the window), and the size of an in-page window. */
    public Scene(Parent root, double width, double height) {
        prefWidth = width;
        prefHeight = height;
        this.root.set(root);
        root.scene = this;
        this.root.addListener((o, was, now) -> {
            was.scene = null;
            now.scene = this;
            if (host != null) {
                Js.clearChildren(host);
                Dom.append(host, Live.create(now));
            }
        });
    }

    void show(String elementId) {
        var el = HTMLDocument.current().getElementById(elementId);
        Live.mount(elementId, getRoot());
        attached(el);
    }

    private void attached(JSObject el) {
        if (host != null) return;
        host = el;
        if (fill != null) paint();
        follow(stylesheets);
        // on the html element: after the scene's own handlers (body), before the default and cancel buttons (document)
        Js.listen(Js.documentElement(), "keydown", false, this::accelerate);
        pending.forEach(action -> action.accept(Js.body()));
        pending = null;
    }

    /** The background: a Color; a gradient is refused. */
    public final void setFill(Paint value) {
        if (value != null && !(value instanceof Color)) throw new UnsupportedOperationException("a scene's fill is a Color here");
        fill = value;
        if (host != null) paint();
    }

    public final Paint getFill() { return fill; }

    private void paint() { Dom.style(host, "background", fill instanceof Color c ? c.css() : null); }

    private Paint fill;

    private static void addSheet(String sheet) { Js.addSheet(sheet, sheet.indexOf('{') >= 0); }

    /** Keeps the page's style sheets in step with a list of URLs or CSS texts. */
    static void follow(ObservableList<String> sheets) {
        sheets.forEach(Scene::addSheet);
        sheets.addListener((ListChangeListener<String>) c -> {
            while (c.next()) {
                c.getRemoved().forEach(Js::removeSheet);
                c.getAddedSubList().forEach(Scene::addSheet);
            }
        });
    }

    private void accelerate(JsEvent e) {
        if (accelerators.isEmpty()) return;
        var event = new KeyEvent(handlers(), e, KeyEvent.KEY_PRESSED);
        for (var entry : accelerators.entrySet()) if (entry.getKey().match(event)) {
            e.preventDefault();
            entry.getValue().run();
            return;
        }
    }

    /** Scene handlers listen on the body, so they also hear keys when nothing has the focus. */
    @Override
    public Handlers handlers() {
        if (handlers == null) handlers = new Handlers(this, null, action -> {
            if (pending == null) action.accept(Js.body());
            else pending.add(action);
        });
        return handlers;
    }

    @Override
    public EventDispatchChain buildEventDispatchChain(EventDispatchChain tail) { return tail.prepend(new Dispatcher(handlers())); }

    public final ReadOnlyDoubleProperty widthProperty() { measure(); return width.getReadOnlyProperty(); }
    public final ReadOnlyDoubleProperty heightProperty() { measure(); return height.getReadOnlyProperty(); }
    public final double getWidth() { return width != null ? width.get() : host == null ? Math.max(0, prefWidth) : Js.rect(host).getWidth(); }
    public final double getHeight() { return height != null ? height.get() : host == null ? Math.max(0, prefHeight) : Js.rect(host).getHeight(); }

    private void measure() {
        if (width != null) return;
        width = new ReadOnlyDoubleWrapper(this, "width", getWidth());
        height = new ReadOnlyDoubleWrapper(this, "height", getHeight());
        handlers().element(body -> Js.observeSize(host, (w, h) -> {
            width.set(w);
            height.set(h);
        }));
    }

    public final ReadOnlyObjectProperty<Node> focusOwnerProperty() {
        if (focusOwner == null) {
            focusOwner = new ReadOnlyObjectWrapper<>(this, "focusOwner");
            handlers().element(body -> {
                focusOwner.set(focused());
                Js.listen(body, "focusin", false, e -> focusOwner.set(focused()));
                Js.listen(body, "focusout", false, e -> { if (e.getRelatedTarget() == null) focusOwner.set(null); });
            });
        }
        return focusOwner.getReadOnlyProperty();
    }

    private Node focused() {
        var active = Js.activeElement();
        var top = getRoot();
        return active != null && top.element != null && Js.contains(top.element, active) ? top.deepest(active) : null;
    }

    public final Node getFocusOwner() { return focusOwner != null ? focusOwner.get() : focused(); }
    public final ObjectProperty<Parent> rootProperty() { return root; }
    public final Parent getRoot() { return root.get(); }
    public final void setRoot(Parent value) { root.set(value); }
    public final ObservableList<String> getStylesheets() { return stylesheets; }
    public final ObservableMap<KeyCombination, Runnable> getAccelerators() { return accelerators; }
    public Node lookup(String selector) { return getRoot().lookup(selector); }
}
