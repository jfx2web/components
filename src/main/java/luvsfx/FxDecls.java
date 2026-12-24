package luvsfx;

import static luvsfx.Fx.*;
import static luvsfx.FxValues.*;

import java.util.ArrayList;
import java.util.List;

/** One declaration of an app's JavaFX CSS as the declarations of this vocabulary; null when it has no web form here. */
final class FxDecls {
    private FxDecls() {}

    private static final String[] SIDES = {"top", "right", "bottom", "left"};

    static List<Decl> of(String name, String value) {
        var out = new ArrayList<Decl>();
        if (value.equalsIgnoreCase("null") && cleared(name, out)) return out;
        switch (name) {
            case "-fx-background-color" -> out.add(background_color(split(value, ',').stream().map(FxValues::paint).toArray(Paint[]::new)));
            case "-fx-background-insets" -> out.add(background_insets(boxes(value)));
            case "-fx-background-radius" -> out.add(background_radius(boxes(value)));
            case "-fx-padding" -> out.add(only_web("padding", lengths(value)));
            case "-fx-text-fill" -> out.add(text_fill(paint(value)));
            case "-fx-prompt-text-fill" -> out.add(prompt_text_fill(paint(value)));
            case "-fx-highlight-fill" -> out.add(highlight_fill(paint(value)));
            case "-fx-highlight-text-fill" -> out.add(highlight_text_fill(paint(value)));
            case "-fx-color" -> out.add(color((Look) paint(value)));
            case "-fx-base" -> out.add(FxDecls.base(value));
            case "-fx-background" -> out.add(paint(value) instanceof Look look ? background(look) : new Behind((Rgba) paint(value)));
            case "-fx-shape" -> out.add(FxImages.shape(value));
            // twice: for an element drawn here, and for the shape inside a node's element
            case "-fx-fill" -> {
                var fill = paint(value);
                if (fill.gradient()) {
                    // svg takes no CSS gradient: the area of a chart paints it on a box cut to its shape
                    out.add(only_web("fill", "transparent"));
                    out.add(only_web("--fx-fill-gradient", fill.web(Palette.MODENA)));
                } else {
                    out.add(paint(name, "fill", fill));
                    out.add(only_web("--fx-fill", fill.web(Palette.MODENA)));
                }
            }
            case "-fx-stroke" -> {
                out.add(paint(name, "stroke", paint(value)));
                if (!paint(value).gradient()) out.add(only_web("--fx-stroke", paint(value).web(Palette.MODENA)));
            }
            case "-fx-stroke-width" -> {
                out.add(only_web("stroke-width", length(value)));
                out.add(only_web("--fx-stroke-width", length(value)));
            }
            case "-fx-progress-color" -> out.add(paint(name, Look.ACCENT.property(), paint(value)));
            case "-fx-bubble-fill" -> out.add(paint(name, "background", BubbleFill.of(paint(value))));
            case "-fx-tick-label-fill" -> out.add(paint(name, "--fx-tick-label-fill", paint(value)));
            case "-fx-tick-mark-visible" -> out.add(only_web("--fx-tick-mark", value.equals("false") ? "none" : "inline"));
            case "-fx-minor-tick-visible" -> out.add(only_web("--fx-minor-tick-mark", value.equals("false") ? "none" : "inline"));
            case "-fx-stroke-line-cap" -> out.add(only_web("stroke-linecap", value.toLowerCase()));
            case "-fx-stroke-dash-array" -> out.add(only_web("stroke-dasharray", value));
            case "-fx-opacity" -> out.add(only_web("opacity", value));
            case "-fx-cursor" -> out.add(only_web("cursor", value.equalsIgnoreCase("hand") ? "pointer" : value.toLowerCase().replace('_', '-')));
            case "-fx-font-size" -> out.add(only_web("font-size", length(value)));
            case "-fx-font-family" -> out.add(only_web("font-family", value));
            case "-fx-font-weight" -> out.add(only_web("font-weight", value.toLowerCase()));
            case "-fx-font-style" -> out.add(only_web("font-style", value.toLowerCase()));
            case "-fx-font" -> out.add(only_web("font", value));
            case "-fx-border-color" -> {
                var sides = split(split(value, ',').get(0), ' ');
                var colours = new StringBuilder();
                for (var side : sides) colours.append(colours.isEmpty() ? "" : " ").append(paint(side).web(Palette.MODENA));
                out.add(only_web("border-style", "solid"));
                out.add(only_web("border-color", colours.toString()));
                for (var side : SIDES) out.add(only_web("border-" + side + "-width", "var(--fx-border-" + side + ", 1px)"));
            }
            case "-fx-border-width" -> {
                out.add(only_web("border-width", lengths(split(value, ',').get(0))));
                var each = split(lengths(split(value, ',').get(0)), ' ');
                for (var i = 0; i < 4; i++) out.add(only_web("--fx-border-" + SIDES[i], each.get(each.size() == 4 ? i : each.size() == 3 && i == 3 ? 1 : i % each.size())));
            }
            case "-fx-border-radius" -> out.add(only_web("border-radius", lengths(split(value, ',').get(0))));
            case "-fx-border-style" -> out.add(only_web("border-style", split(value, ' ').get(0)));
            case "-fx-spacing" -> out.add(only_web("gap", length(value)));
            case "-fx-hgap" -> out.add(only_web("column-gap", length(value)));
            case "-fx-vgap" -> out.add(only_web("row-gap", length(value)));
            case "-fx-pref-width" -> out.add(only_web("width", length(value)));
            case "-fx-pref-height" -> out.add(only_web("height", length(value)));
            case "-fx-min-width" -> out.add(only_web("min-width", length(value)));
            case "-fx-min-height" -> out.add(only_web("min-height", length(value)));
            case "-fx-max-width" -> out.add(only_web("max-width", length(value)));
            case "-fx-max-height" -> out.add(only_web("max-height", length(value)));
            case "-fx-alignment" -> alignment(value, out);
            case "-fx-content-display" -> {
                var how = value.toLowerCase().replace('_', '-');
                // the text of a button that shows its picture only
                if (how.equals("graphic-only")) out.add(only_web("font-size", "0"));
                out.add(only_web("flex-direction", switch (how) {
                    case "top" -> "column";
                    case "bottom" -> "column-reverse";
                    case "right" -> "row-reverse";
                    default -> "row";
                }));
            }
            case "-fx-graphic" -> FxImages.graphic(value, out);
            case "-fx-background-image" -> out.add(FxImages.images(value));
            case "-fx-background-repeat" -> out.add(only_web("background-repeat", upended(value.replace("stretch", "no-repeat"))));
            case "-fx-background-position" -> out.add(only_web("background-position", upended(lengths(value))));
            case "-fx-background-size" -> out.add(only_web("background-size", value.equals("stretch") ? "100% 100%" : upended(lengths(value))));
            case "-fx-border-image-source" -> out.add(only_web("border-image-source", value));
            case "-fx-border-image-slice" -> out.add(only_web("border-image-slice", value.replace("fill", "").strip() + (value.contains("fill") ? " fill" : "")));
            case "-fx-border-image-width" -> {
                out.add(only_web("border-image-width", lengths(value)));
                out.add(only_web("border-style", "solid"));
                out.add(only_web("border-width", lengths(value)));
            }
            case "-fx-border-image-repeat" -> out.add(only_web("border-image-repeat", value));
            case "-fx-blend-mode" -> out.add(only_web("mix-blend-mode", value.toLowerCase().replace('_', '-').replace("src-over", "normal")));
            case "-fx-effect" -> FxImages.effect(value, out);
            default -> {
                if (name.startsWith("-fx-")) return null;
                // a looked-up colour of the stylesheet's own, or plain web CSS
                out.add(name.startsWith("-") ? only_web("-" + name, paint(value).web(Palette.MODENA)) : only_web(name, value));
            }
        }
        return out;
    }

    /** JavaFX paints the first image of a list at the bottom, the web at the top. */
    static String upended(String list) {
        var parts = new ArrayList<>(split(list, ','));
        java.util.Collections.reverse(parts);
        return String.join(", ", parts);
    }

    /** "null" takes a paint away. */
    private static boolean cleared(String name, List<Decl> out) {
        switch (name) {
            case "-fx-background-color" -> {
                out.add(only_web("background", "none"));
                out.add(only_web("box-shadow", "none"));
            }
            case "-fx-border-color" -> out.add(only_web("border-color", "transparent"));
            case "-fx-effect" -> out.add(only_web("filter", "none"));
            case "-fx-color" -> { }
            default -> { return false; }
        }
        return true;
    }

    private static Decl base(String value) {
        var paint = paint(value);
        if (paint instanceof Look look) return Fx.base(look);
        return new Base((Rgba) paint);
    }

    private static void alignment(String value, List<Decl> out) {
        var v = value.toUpperCase().replace('-', '_');
        out.add(only_web("justify-content", v.endsWith("LEFT") ? "flex-start" : v.endsWith("RIGHT") ? "flex-end" : "center"));
        out.add(only_web("align-items", v.startsWith("TOP") ? "flex-start" : v.startsWith("BOTTOM") ? "flex-end" : v.startsWith("BASELINE") ? "baseline" : "center"));
    }

    /** -fx-background with a colour of the app's own: it, and the text on it. */
    record Behind(Rgba colour) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-background", colour.css()); }

        @Override public void web(Out out, Palette p) {
            var now = p.withBackground(colour);
            for (var look : Look.values()) if (look.group == Look.Group.BACKGROUND) out.set(look.property(), now.value(look));
        }
    }

    /** -fx-base with a colour of the app's own: everything below it is drawn from that colour. */
    record Base(Rgba colour) implements Decl {
        @Override public void fx(Out out) { out.set("-fx-base", colour.css()); }

        @Override public void web(Out out, Palette p) {
            var now = p.withBase(colour);
            for (var look : Look.values()) out.set(look.property(), now.value(look));
            out.set("--fx-top-color", now.top(0).css());
            out.set("--fx-top-color-light", now.top(0.25).css());
            out.set("background-color", now.value(Look.BACKGROUND));
        }
    }
}
