package javafx.scene.effect;

import javafx.beans.property.*;

/** The node's box laid onto four corners (upper left, upper right, lower right, lower left) in its own coordinates: CSS matrix3d. */
public class PerspectiveTransform extends Effect {
    final DoubleProperty ulx = new SimpleDoubleProperty(this, "ulx");
    final DoubleProperty uly = new SimpleDoubleProperty(this, "uly");
    final DoubleProperty urx = new SimpleDoubleProperty(this, "urx");
    final DoubleProperty ury = new SimpleDoubleProperty(this, "ury");
    final DoubleProperty lrx = new SimpleDoubleProperty(this, "lrx");
    final DoubleProperty lry = new SimpleDoubleProperty(this, "lry");
    final DoubleProperty llx = new SimpleDoubleProperty(this, "llx");
    final DoubleProperty lly = new SimpleDoubleProperty(this, "lly");

    public PerspectiveTransform() { web_follow(ulx, uly, urx, ury, lrx, lry, llx, lly); }

    public PerspectiveTransform(double ulx, double uly, double urx, double ury, double lrx, double lry, double llx, double lly) {
        this();
        setUlx(ulx);
        setUly(uly);
        setUrx(urx);
        setUry(ury);
        setLrx(lrx);
        setLry(lry);
        setLlx(llx);
        setLly(lly);
    }

    @Override
    protected String web_own() {
        return "\n\n\n" + getUlx() + "," + getUly() + "," + getUrx() + "," + getUry() + "," + getLrx() + "," + getLry() + "," + getLlx() + "," + getLly();
    }

    public final DoubleProperty ulxProperty() { return ulx; }
    public final double getUlx() { return ulx.get(); }
    public final void setUlx(double v) { ulx.set(v); }
    public final DoubleProperty ulyProperty() { return uly; }
    public final double getUly() { return uly.get(); }
    public final void setUly(double v) { uly.set(v); }
    public final DoubleProperty urxProperty() { return urx; }
    public final double getUrx() { return urx.get(); }
    public final void setUrx(double v) { urx.set(v); }
    public final DoubleProperty uryProperty() { return ury; }
    public final double getUry() { return ury.get(); }
    public final void setUry(double v) { ury.set(v); }
    public final DoubleProperty lrxProperty() { return lrx; }
    public final double getLrx() { return lrx.get(); }
    public final void setLrx(double v) { lrx.set(v); }
    public final DoubleProperty lryProperty() { return lry; }
    public final double getLry() { return lry.get(); }
    public final void setLry(double v) { lry.set(v); }
    public final DoubleProperty llxProperty() { return llx; }
    public final double getLlx() { return llx.get(); }
    public final void setLlx(double v) { llx.set(v); }
    public final DoubleProperty llyProperty() { return lly; }
    public final double getLly() { return lly.get(); }
    public final void setLly(double v) { lly.set(v); }
    public final ObjectProperty<Effect> inputProperty() { return web_input; }
    public final Effect getInput() { return web_input.get(); }
    public final void setInput(Effect v) { web_input.set(v); }
}
