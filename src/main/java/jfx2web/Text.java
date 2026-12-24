package jfx2web;

import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/** A text at (x, y): its baseline there, or with {@link #setTextOrigin} its top, centre or bottom. Inside a TextFlow it flows with the other texts. */
public class Text extends Shape {
    final ObjectProperty<String> text = value("text", "");
    final ObjectProperty<Font> font = value("font", Font.getDefault());
    final ObjectProperty<TextAlignment> textAlignment = value("textAlignment", TextAlignment.LEFT);
    final ObjectProperty<VPos> textOrigin = value("textOrigin", VPos.BASELINE);
    final ObjectProperty<TextBoundsType> boundsType = value("boundsType", TextBoundsType.LOGICAL);
    final DoubleProperty x = number("x", 0), y = number("y", 0);
    final DoubleProperty wrappingWidth = number("wrappingWidth", 0), lineSpacing = number("lineSpacing", 0);
    final BooleanProperty underline = flag("underline", false), strikethrough = flag("strikethrough", false);

    public Text() { getStyleClass().add("text-shape"); }

    public Text(String text) {
        this();
        this.text.set(text);
    }

    public Text(double x, double y, String text) {
        this(text);
        this.x.set(x);
        this.y.set(y);
    }

    /** JavaFX's -fx-font-size, -family, -weight and -style on a text are its font, which its size is measured with. */
    @Override
    protected void styled(String style) {
        if (style == null || style.indexOf("-fx-font") < 0) return;
        var now = getFont().styled(style);
        if (now != null) setFont(now);
    }

    @Override
    protected void draw() {
        if (getParent() instanceof TextFlow) flowing();
        else super.draw();
    }

    /** As HTML text, so that the browser wraps it. */
    private void flowing() {
        Dom.clear(host);
        var span = Gfx.html(host, "span");
        Gfx.content(span, string());
        Dom.style(span, "font", font.get().css());
        if (fill.get() instanceof LinearGradient l) {
            Dom.style(span, "background-image", l.css());
            Dom.style(span, "-webkit-background-clip", "text");
            Dom.style(span, "color", "transparent");
        } else {
            // a radial gradient shows its first colour here
            var color = fill.get() instanceof Color c ? c : fill.get() instanceof RadialGradient r ? r.stops.get(0).color() : Color.TRANSPARENT;
            Dom.style(span, "color", color.css());
        }
        Dom.style(span, "text-decoration", decoration());
        Dom.style(host, "line-height", "normal");
    }

    private String string() { return text.get() == null ? "" : text.get(); }

    private String decoration() { return underline.get() ? strikethrough.get() ? "underline line-through" : "underline" : strikethrough.get() ? "line-through" : "none"; }

    /** x, y of the first baseline, the line height, the width of the block and of its ink box. */
    private record Block(java.util.List<String> lines, double[] metrics, double width, double top, double step, double height) {
        double baseline() { return top + metrics[1]; }
    }

    private Block block() {
        var css = font.get().css();
        var lines = TextMeasure.lines(string(), css, wrappingWidth.get());
        var metrics = TextMeasure.of(lines.get(0), css);
        var width = wrappingWidth.get();
        if (width <= 0) for (var line : lines) width = Math.max(width, TextMeasure.of(line, css)[0]);
        var step = metrics[1] + metrics[2] + lineSpacing.get();
        var height = step * lines.size() - lineSpacing.get();
        var top = y.get() - switch (textOrigin.get()) { case TOP -> 0; case CENTER -> height / 2; case BOTTOM -> height; case BASELINE -> metrics[1]; };
        return new Block(lines, metrics, width, top, step, height);
    }

    private double left(Block b, double lineWidth) {
        return x.get() + switch (textAlignment.get()) { case CENTER -> (b.width() - lineWidth) / 2; case RIGHT -> b.width() - lineWidth; default -> 0; };
    }

    @Override
    double[] measure(JSObject shape) {
        var b = block();
        if (boundsType.get() != TextBoundsType.VISUAL) return new double[] { x.get(), b.top(), b.width(), b.height() };
        double l = Double.MAX_VALUE, t = Double.MAX_VALUE, r = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var i = 0; i < b.lines().size(); i++) {
            var m = TextMeasure.of(b.lines().get(i), font.get().css());
            var at = left(b, m[0]);
            var base = b.baseline() + i * b.step();
            l = Math.min(l, at - m[3]);
            r = Math.max(r, at + m[4]);
            t = Math.min(t, base - m[5]);
            bottom = Math.max(bottom, base + m[6]);
        }
        return new double[] { l, t, r - l, bottom - t };
    }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "text");
        var b = block();
        Gfx.set(e, "style", "font:" + font.get().css() + ";white-space:pre;text-decoration:" + decoration());
        for (var i = 0; i < b.lines().size(); i++) {
            var line = Gfx.svg(e, "tspan");
            Gfx.set(line, "x", left(b, TextMeasure.of(b.lines().get(i), font.get().css())[0]));
            Gfx.set(line, "y", b.baseline() + i * b.step());
            Gfx.content(line, b.lines().get(i));
        }
        return e;
    }

    /** How far the first baseline is below the top of the bounds. */
    public final double getBaselineOffset() { return block().metrics()[1]; }

    public final ObjectProperty<String> textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Font> fontProperty() { return font; }
    public final Font getFont() { return font.get(); }
    public final void setFont(Font value) { font.set(value); }
    public final ObjectProperty<TextAlignment> textAlignmentProperty() { return textAlignment; }
    public final TextAlignment getTextAlignment() { return textAlignment.get(); }
    public final void setTextAlignment(TextAlignment value) { textAlignment.set(value); }
    public final ObjectProperty<VPos> textOriginProperty() { return textOrigin; }
    public final VPos getTextOrigin() { return textOrigin.get(); }
    public final void setTextOrigin(VPos value) { textOrigin.set(value); }
    public final ObjectProperty<TextBoundsType> boundsTypeProperty() { return boundsType; }
    public final TextBoundsType getBoundsType() { return boundsType.get(); }
    public final void setBoundsType(TextBoundsType value) { boundsType.set(value); }
    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
    public final DoubleProperty wrappingWidthProperty() { return wrappingWidth; }
    public final double getWrappingWidth() { return wrappingWidth.get(); }
    public final void setWrappingWidth(double value) { wrappingWidth.set(value); }
    public final DoubleProperty lineSpacingProperty() { return lineSpacing; }
    public final double getLineSpacing() { return lineSpacing.get(); }
    public final void setLineSpacing(double value) { lineSpacing.set(value); }
    public final BooleanProperty underlineProperty() { return underline; }
    public final boolean isUnderline() { return underline.get(); }
    public final void setUnderline(boolean value) { underline.set(value); }
    public final BooleanProperty strikethroughProperty() { return strikethrough; }
    public final boolean isStrikethrough() { return strikethrough.get(); }
    public final void setStrikethrough(boolean value) { strikethrough.set(value); }
}
