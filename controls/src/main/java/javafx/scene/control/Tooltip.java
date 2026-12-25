package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.PopupDom;
import jfx2web.Theme;
import jfx2web.TooltipBox;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;
import jfx2web.modena.TooltipCss;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;

/** A small text that appears while the pointer rests on a node. */
public class Tooltip extends PopupControl {
    final StringProperty text = new SimpleStringProperty(this, "text", "");
    final ObjectProperty<Node> graphic = new SimpleObjectProperty<>(this, "graphic");
    final ObjectProperty<Duration> showDelay = new SimpleObjectProperty<>(this, "showDelay", Duration.millis(1000));
    final ObjectProperty<Duration> showDuration = new SimpleObjectProperty<>(this, "showDuration", Duration.millis(5000));
    final ObjectProperty<Duration> hideDelay = new SimpleObjectProperty<>(this, "hideDelay", Duration.millis(200));
    private int timer = -1;
    private double x, y;

    public Tooltip() { this(""); }

    public Tooltip(String text) {
        super(new TooltipBox());
        Theme.needs("tooltip", TooltipCss::rules);
        this.text.set(text);
        var box = (TooltipBox) root;
        box.web_text.bind(this.text);
        box.web_graphic.bind(graphic);
        setAutoHide(false);
    }

    public static void install(Node node, Tooltip tooltip) {
        var known = of(node);
        if (known != null) {
            known[0] = tooltip;
            return;
        }
        Tooltip[] tip = { tooltip };
        node.getProperties().put(KEY, tip);
        node.web_whenShown(el -> listen(node, tip, el));
    }

    public static void uninstall(Node node, Tooltip tooltip) {
        var tip = of(node);
        if (tooltip == null || tip == null || tip[0] != tooltip) return;
        tooltip.cancel();
        tooltip.hide();
        tip[0] = null;
    }

    /** Where a node keeps its tooltip, as in JavaFX: null in it once taken off, no place at all if it never had one. */
    private static Tooltip[] of(Node node) { return node.hasProperties() ? (Tooltip[]) node.getProperties().get(KEY) : null; }

    private static final String KEY = "jfx2web.tooltip";

    private static void listen(Node node, Tooltip[] tip, JSObject el) {
        PopupDom.listen(el, "mouseenter", e -> { if (tip[0] != null) tip[0].enter(node, e); });
        PopupDom.listen(el, "mousemove", e -> { if (tip[0] != null) tip[0].at(e); });
        PopupDom.listen(el, "mouseleave", e -> { if (tip[0] != null) tip[0].leave(); });
        PopupDom.listen(el, "mousedown", e -> {
            if (tip[0] == null) return;
            tip[0].cancel();
            tip[0].hide();
        });
    }

    private void at(JSObject e) {
        x = PopupDom.x(e);
        y = PopupDom.y(e);
    }

    private void enter(Node node, JSObject e) {
        at(e);
        if (isShowing()) {
            cancel();
            return;
        }
        after(showDelay.get(), () -> {
            show(node, x + 10, y + 7);
            after(showDuration.get(), this::hide);
        });
    }

    private void leave() {
        cancel();
        if (isShowing()) after(hideDelay.get(), this::hide);
    }

    private void after(Duration delay, Runnable then) {
        cancel();
        if (delay.isIndefinite()) return;
        timer = Window.setTimeout(() -> then.run(), (int) delay.toMillis());
    }

    private void cancel() {
        if (timer >= 0) Window.clearTimeout(timer);
        timer = -1;
    }

    /** At a point of the window. */
    public void show(Node owner, double screenX, double screenY) {
        web_open(owner, false, el -> PopupDom.placeAt(el, screenX, screenY));
    }

    public final StringProperty textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Node> graphicProperty() { return graphic; }
    public final Node getGraphic() { return graphic.get(); }
    public final void setGraphic(Node value) { graphic.set(value); }
    public final ObjectProperty<Duration> showDelayProperty() { return showDelay; }
    public final void setShowDelay(Duration value) { showDelay.set(value); }
    public final ObjectProperty<Duration> showDurationProperty() { return showDuration; }
    public final void setShowDuration(Duration value) { showDuration.set(value); }
    public final ObjectProperty<Duration> hideDelayProperty() { return hideDelay; }
    public final void setHideDelay(Duration value) { hideDelay.set(value); }
}
