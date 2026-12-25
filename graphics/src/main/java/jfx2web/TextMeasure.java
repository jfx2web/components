package jfx2web;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.JSBody;

/** The browser's text metrics, and line breaking at a width. */
public final class TextMeasure {
    private TextMeasure() {}

    /** Width, the font's ascent and descent, and the ink: left of the start, right of it, above and below the baseline. */
    @JSBody(params = {"text", "font"}, script = "var ruler = window.__luvMeasure || (window.__luvMeasure = document.createElement('canvas').getContext('2d')); ruler.font = font; "
        + "var m = ruler.measureText(text); return [m.width, m.fontBoundingBoxAscent, m.fontBoundingBoxDescent, m.actualBoundingBoxLeft, m.actualBoundingBoxRight, "
        + "m.actualBoundingBoxAscent, m.actualBoundingBoxDescent];")
    public static native double[] of(String text, String font);

    /** The lines of a text: at its newlines, and where a word would pass {@code width} (0: nowhere). */
    public static List<String> lines(String text, String font, double width) {
        var lines = new ArrayList<String>();
        for (var paragraph : text.split("\n", -1)) {
            if (width <= 0 || of(paragraph, font)[0] <= width) {
                lines.add(paragraph);
                continue;
            }
            var line = "";
            for (var word : paragraph.split(" ", -1)) {
                var longer = line.isEmpty() ? word : line + " " + word;
                if (!line.isEmpty() && of(longer, font)[0] > width) {
                    lines.add(line);
                    longer = word;
                }
                line = longer;
            }
            lines.add(line);
        }
        return lines;
    }
}
