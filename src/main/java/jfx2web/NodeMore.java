package jfx2web;

import javafx.beans.InvalidationListener;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import org.teavm.jso.JSObject;

/** Mouse transparency, accessible text, blend mode, clip and the caching hints. */
public abstract class NodeMore extends NodeLayout {
    private BooleanProperty mouseTransparent;
    private StringProperty accessibleText;
    private ObjectProperty<BlendMode> blendMode;
    private ObjectProperty<Node> clip;
    private InvalidationListener reclip;
    private boolean cache;
    private CacheHint cacheHint = CacheHint.DEFAULT;

    NodeMore() { }

    /** CSS pointer-events: the node and what is in it let the mouse through. */
    public final BooleanProperty mouseTransparentProperty() {
        if (mouseTransparent == null) {
            mouseTransparent = new SimpleBooleanProperty(this, "mouseTransparent", false);
            mirror(mouseTransparent, false, (el, v) -> Dom.style(el, "pointer-events", v ? "none" : null));
        }
        return mouseTransparent;
    }

    public final boolean isMouseTransparent() { return mouseTransparent != null && mouseTransparent.get(); }
    public final void setMouseTransparent(boolean value) { mouseTransparentProperty().set(value); }

    public final StringProperty accessibleTextProperty() {
        if (accessibleText == null) {
            accessibleText = new SimpleStringProperty(this, "accessibleText");
            mirror(accessibleText, null, (el, v) -> Dom.attr(el, "aria-label", v));
        }
        return accessibleText;
    }

    public final String getAccessibleText() { return accessibleText == null ? null : accessibleText.get(); }
    public final void setAccessibleText(String value) { accessibleTextProperty().set(value); }

    public final ObjectProperty<BlendMode> blendModeProperty() {
        if (blendMode == null) {
            blendMode = new SimpleObjectProperty<>(this, "blendMode");
            mirror(blendMode, null, (el, v) -> Dom.style(el, "mix-blend-mode", v == null ? null : v.css));
        }
        return blendMode;
    }

    public final BlendMode getBlendMode() { return blendMode == null ? null : blendMode.get(); }
    public final void setBlendMode(BlendMode value) { blendModeProperty().set(value); }

    /** A Rectangle or a Circle cuts the node to its shape (CSS clip-path); other clips are refused. */
    public final ObjectProperty<Node> clipProperty() {
        if (clip == null) {
            clip = new SimpleObjectProperty<>(this, "clip");
            reclip = o -> { if (element != null) applyClip(element); };
            clip.addListener((o, was, now) -> {
                if (was != null) was.watchOutline(reclip, false);
                if (now != null) now.watchOutline(reclip, true);
                reclip.invalidated(o);
            });
            whenShown(this::applyClip);
        }
        return clip;
    }

    /** Its outline as a CSS clip-path for a node whose own coordinates begin at (originX, originY) of its element. */
    protected String clipPath(double originX, double originY) { throw new UnsupportedOperationException("a clip is a shape here"); }

    /** Tells the listener whenever that outline changes. */
    protected void watchOutline(javafx.beans.InvalidationListener listener, boolean on) { }

    private void applyClip(JSObject el) { Dom.style(el, "clip-path", clip.get() == null ? null : clip.get().clipPath(self().originX(), self().originY())); }

    public final Node getClip() { return clip == null ? null : clip.get(); }
    public final void setClip(Node value) { clipProperty().set(value); }

    /** Kept and without effect: the browser decides what to cache. */
    public final void setCache(boolean value) { cache = value; }
    public final boolean isCache() { return cache; }
    /** Kept and without effect: the browser decides what to cache. */
    public final void setCacheHint(CacheHint value) { cacheHint = value; }
    public final CacheHint getCacheHint() { return cacheHint; }
}
