package javafx.scene.text;

import javafx.geometry.VPos;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.shape.Shape;
import jfx2web.Dom;
import jfx2web.Gfx;
import jfx2web.TextMeasure;

import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/** A text at (x, y): its baseline there, or with {@link #setTextOrigin} its top, centre or bottom. Inside a TextFlow it flows with the other texts. */
public class Text extends Shape {
    final ObjectProperty<String> text = web_value("text", "");
    final ObjectProperty<Font> font = web_value("font", Font.getDefault());
    final ObjectProperty<TextAlignment> textAlignment = web_value("textAlignment", TextAlignment.LEFT);
    final ObjectProperty<VPos> textOrigin = web_value("textOrigin", VPos.BASELINE);
    final ObjectProperty<TextBoundsType> boundsType = web_value("boundsType", TextBoundsType.LOGICAL);
    final DoubleProperty x = web_number("x", 0), y = web_number("y", 0);
    final DoubleProperty wrappingWidth = web_number("wrappingWidth", 0), lineSpacing = web_number("lineSpacing", 0);
    final BooleanProperty underline = web_flag("underline", false), strikethrough = web_flag("strikethrough", false);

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
    protected void web_styled(String style) {
        if (style == null || style.indexOf("-fx-font") < 0) return;
        var now = getFont().web_styled(style);
        if (now != null) setFont(now);
    }

    @Override
    protected void web_draw() {
        if (getParent() instanceof TextFlow) flowing();
        else super.web_draw();
    }

    /** As HTML text, so that the browser wraps it. */
    private void flowing() {
        Dom.clear(web_host);
        var span = Gfx.html(web_host, "span");
        Gfx.content(span, string());
        Dom.style(span, "font", font.get().web_css());
        if (web_fill.get() instanceof LinearGradient l) {
            Dom.style(span, "background-image", l.web_css());
            Dom.style(span, "-webkit-background-clip", "text");
            Dom.style(span, "color", "transparent");
        } else {
            // a radial gradient shows its first colour here
            var color = web_fill.get() instanceof Color c ? c : web_fill.get() instanceof RadialGradient r ? r.web_stops.get(0).color() : Color.TRANSPARENT;
            Dom.style(span, "color", color.web_css());
        }
        Dom.style(span, "text-decoration", decoration());
        Dom.style(web_host, "line-height", "normal");
    }

    private String string() { return text.get() == null ? "" : text.get(); }

    private String decoration() { return underline.get() ? strikethrough.get() ? "underline line-through" : "underline" : strikethrough.get() ? "line-through" : "none"; }

    /** x, y of the first baseline, the line height, the width of the block and of its ink box. */
    private record Block(java.util.List<String> lines, double[] metrics, double width, double top, double step, double height) {
        double baseline() { return top + metrics[1]; }
    }

    private Block block() {
        var css = font.get().web_css();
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
    public double[] web_measure(JSObject shape) {
        var b = block();
        if (boundsType.get() != TextBoundsType.VISUAL) return new double[] { x.get(), b.top(), b.width(), b.height() };
        double l = Double.MAX_VALUE, t = Double.MAX_VALUE, r = -Double.MAX_VALUE, bottom = -Double.MAX_VALUE;
        for (var i = 0; i < b.lines().size(); i++) {
            var m = TextMeasure.of(b.lines().get(i), font.get().web_css());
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
    public JSObject web_geometry(JSObject parent) {
        var e = Gfx.svg(parent, "text");
        var b = block();
        Gfx.set(e, "style", "font:" + font.get().web_css() + ";white-space:pre;text-decoration:" + decoration());
        for (var i = 0; i < b.lines().size(); i++) {
            var line = Gfx.svg(e, "tspan");
            Gfx.set(line, "x", left(b, TextMeasure.of(b.lines().get(i), font.get().web_css())[0]));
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
