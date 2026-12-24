package luvmlfx;

import javafx.beans.property.*;
import org.teavm.jso.JSObject;

/** A text with its baseline at (x, y). Inside a TextFlow it flows and wraps with the other texts. */
public class Text extends Shape {
    final ObjectProperty<String> text = value("text", "");
    final ObjectProperty<Font> font = value("font", Font.getDefault());
    final ObjectProperty<TextAlignment> textAlignment = value("textAlignment", TextAlignment.LEFT);
    final DoubleProperty x = number("x", 0), y = number("y", 0);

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

    @Override
    void draw() {
        if (container instanceof TextFlow) flowing();
        else super.draw();
    }

    /** As HTML text, so that the browser wraps it; a gradient fill shows its first colour. */
    private void flowing() {
        Dom.clear(host);
        var span = Gfx.html(host, "span");
        Gfx.content(span, text.get() == null ? "" : text.get());
        var paint = fill.get();
        var color = paint instanceof Color c ? c : paint instanceof LinearGradient l ? l.stops.get(0).color() : Color.BLACK;
        Dom.style(span, "font", font.get().css());
        Dom.style(span, "color", color.css());
        Dom.style(host, "line-height", "normal");
    }

    @Override
    JSObject geometry(JSObject parent) {
        var e = Gfx.svg(parent, "text");
        var lines = (text.get() == null ? "" : text.get()).split("\n");
        Gfx.set(e, "style", "font:" + font.get().css() + ";white-space:pre;text-anchor:" + textAlignment.get().anchor);
        var widest = 0.0;
        for (var line : lines) widest = Math.max(widest, Gfx.textWidth(line, font.get().css()));
        var at = x.get() + switch (textAlignment.get()) { case CENTER -> widest / 2; case RIGHT -> widest; default -> 0; };
        for (var i = 0; i < lines.length; i++) {
            var line = Gfx.svg(e, "tspan");
            Gfx.set(line, "x", at);
            Gfx.set(line, "y", y.get() + i * font.get().size * 1.33);
            Gfx.content(line, lines[i]);
        }
        return e;
    }

    public final ObjectProperty<String> textProperty() { return text; }
    public final String getText() { return text.get(); }
    public final void setText(String value) { text.set(value); }
    public final ObjectProperty<Font> fontProperty() { return font; }
    public final Font getFont() { return font.get(); }
    public final void setFont(Font value) { font.set(value); }
    public final void setTextAlignment(TextAlignment value) { textAlignment.set(value); }
    public final DoubleProperty xProperty() { return x; }
    public final double getX() { return x.get(); }
    public final void setX(double value) { x.set(value); }
    public final DoubleProperty yProperty() { return y; }
    public final double getY() { return y.get(); }
    public final void setY(double value) { y.set(value); }
}
