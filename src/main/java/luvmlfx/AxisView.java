package luvmlfx;

import org.teavm.jso.JSObject;

/** Draws one axis: a box with JavaFX's border on the plot's side, the tick marks, their labels and the axis label. */
final class AxisView {
    private AxisView() {}

    static <T> void draw(JSObject parent, Axis<T> axis, Side side, double x, double y, double width, double height) {
        var box = Draw.box(parent, "axis", x, y, width, height);
        Gfx.set(box, "data-fx", side.name().toLowerCase());
        var svg = Draw.canvas(box, width, height);
        var size = axis.tickSize();
        var shown = axis.shown();
        var marks = new StringBuilder();
        for (var i = 0; i < axis.ticks.size(); i++) {
            var tick = axis.ticks.get(i);
            var at = axis.getDisplayPosition(tick);
            if (at < 0 || at > Math.ceil(axis.length)) continue;
            mark(marks, side, at, size, 0, width, height);
            if (shown[i]) label(svg, side, at, size + axis.tickLabelGap.get(), width, height, axis.rotation, axis.tickText(tick));
        }
        Draw.path(svg, "axis-tick-mark", marks.toString());
        if (axis instanceof NumberAxis numbers) minor(svg, numbers, side, width, height);
        if (axis.hasLabel()) name(svg, side, width, height, axis.label.get());
    }

    private static void minor(JSObject svg, NumberAxis axis, Side side, double width, double height) {
        var values = axis.minorTicks();
        var size = Math.max(0, axis.minorTickLength.get());
        var count = (axis.ticks.size() - 1) * Math.max(1, axis.minorTickCount.get() - 1) + axis.ticks.size();
        if (size <= 0 || axis.length <= count * 2) return;
        var marks = new StringBuilder();
        for (var value : values) {
            var at = axis.getDisplayPosition(value);
            if (at >= 0 && at <= axis.length) mark(marks, side, at, size - 1, 1, width, height);
        }
        Draw.path(svg, "axis-minor-tick-mark", marks.toString());
    }

    /** A line of length size on the middle of a pixel, from {@code off} pixels away from the plot's side of the axis. */
    private static void mark(StringBuilder d, Side side, double at, double size, double off, double width, double height) {
        if (size <= 0) return;
        switch (side) {
            case LEFT -> d.append('M').append(width - off - size - 0.5).append(' ').append(at + 0.5).append('H').append(width - off - 0.5);
            case RIGHT -> d.append('M').append(off + 0.5).append(' ').append(at + 0.5).append('H').append(off + size + 0.5);
            case TOP -> d.append('M').append(at + 0.5).append(' ').append(height - off - 0.5).append('V').append(height - off - size - 0.5);
            case BOTTOM -> d.append('M').append(at + 0.5).append(' ').append(off + 0.5).append('V').append(off + size + 0.5);
        }
    }

    private static void label(JSObject svg, Side side, double at, double away, double width, double height, double rotation, String text) {
        double middle = at + Axis.TICK_FONT * Draw.ASCENT - Axis.TICK_HEIGHT / 2, baseline = Axis.TICK_FONT * Draw.ASCENT;
        if (rotation != 0) {
            var top = side == Side.TOP ? height - away : away;
            var t = Draw.text(svg, "tick-label", 0, middle - at, side == Side.TOP ? "end" : "start", Axis.TICK_FONT, text);
            Gfx.set(t, "transform", "translate(" + at + " " + top + ") rotate(90)");
            return;
        }
        switch (side) {
            case LEFT -> Draw.text(svg, "tick-label", width - away, middle, "end", Axis.TICK_FONT, text);
            case RIGHT -> Draw.text(svg, "tick-label", away, middle, "start", Axis.TICK_FONT, text);
            case TOP -> Draw.text(svg, "tick-label", at, height - away - Axis.TICK_HEIGHT + baseline, "middle", Axis.TICK_FONT, text);
            case BOTTOM -> Draw.text(svg, "tick-label", at, away + baseline, "middle", Axis.TICK_FONT, text);
        }
    }

    private static void name(JSObject svg, Side side, double width, double height, String text) {
        var line = Draw.TEXT;
        var down = 12 * Draw.ASCENT;
        switch (side) {
            case BOTTOM -> Draw.text(svg, "axis-label", width / 2, height - line + down, "middle", 12, text);
            case TOP -> Draw.text(svg, "axis-label", width / 2, down, "middle", 12, text);
            default -> {
                var t = Draw.text(svg, "axis-label", height / 2, down, "middle", 12, text);
                Gfx.set(t, "transform", "translate(" + (side == Side.LEFT ? 0 : width - line - 4) + " " + height + ") rotate(-90)");
            }
        }
    }
}
