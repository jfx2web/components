package jfx2web;

import javafx.beans.property.*;
import jfx2web.modena.LabeledContentCss;

/**
 * How a labeled control lays out and draws its text and graphic. Every property is made when first asked for, so a page
 * that never sets one carries none of it. A node shows its text as the browser does until one is set.
 */
public abstract class LabeledLook extends Control {
    private ObjectProperty<Paint> textFill;
    private ObjectProperty<Font> font;
    private BooleanProperty wrapText, underline;
    private ObjectProperty<ContentDisplay> contentDisplay;
    private DoubleProperty graphicTextGap;
    private ObjectProperty<Pos> alignment;
    private ObjectProperty<TextAlignment> textAlignment;
    private ObjectProperty<OverrunStyle> textOverrun;
    boolean flex;
    private boolean listening;

    LabeledLook() {}

    @Override protected String naturalDisplay() { return flex ? "inline-flex" : null; }

    private <T extends javafx.beans.property.Property<?>> T followed(T property) {
        property.addListener((o, was, now) -> look());
        if (!listening) {
            listening = true;
            whenShown(el -> look());
        }
        return property;
    }

    private void look() {
        if (element() == null) return;
        if (textFill != null && textFill.get() != null) Dom.style(element(), "color", css(textFill.get()));
        if (font != null) Dom.style(element(), "font", font.get() == null ? null : font.get().css());
        if (wrapText != null) Dom.style(element(), "white-space", wrapText.get() ? "pre-wrap" : "pre");
        if (wrapText != null) Dom.style(element(), "overflow-wrap", wrapText.get() ? "anywhere" : null);
        if (underline != null) Dom.style(element(), "text-decoration", underline.get() ? "underline" : null);
        if (textAlignment != null) Dom.style(element(), "text-align", textAlignment.get().css);
        if (textOverrun != null) {
            var cut = textOverrun.get() == OverrunStyle.ELLIPSIS ? "ellipsis" : "clip";
            Dom.word(element(), "data-fx", "overrun-" + cut, true);
            Dom.word(element(), "data-fx", "overrun-" + (cut.equals("clip") ? "ellipsis" : "clip"), false);
        }
        if (flex) arrange();
    }

    private void arrange() {
        var how = getContentDisplay();
        var direction = switch (how) {
            case TOP -> "column";
            case BOTTOM -> "column-reverse";
            case RIGHT -> "row-reverse";
            default -> "row";
        };
        var stacked = how == ContentDisplay.TOP || how == ContentDisplay.BOTTOM;
        // graphic and text on top of each other are centred on each other
        var at = alignment != null ? alignment.get() : stacked ? Pos.CENTER : standardAlignment();
        var across = how == ContentDisplay.RIGHT && !at.horizontal.equals("center") ? (at.horizontal.equals("flex-start") ? "flex-end" : "flex-start") : at.horizontal;
        var down = how == ContentDisplay.BOTTOM && !at.vertical.equals("center") && !at.vertical.equals("baseline")
            ? (at.vertical.equals("flex-start") ? "flex-end" : "flex-start") : at.vertical;
        Dom.style(element(), "display", !isManaged() ? "none" : how == ContentDisplay.CENTER ? "inline-grid" : "inline-flex");
        Dom.style(element(), "flex-direction", direction);
        Dom.style(element(), "justify-content", stacked ? down : across);
        Dom.style(element(), "align-items", stacked ? across : down);
        Dom.style(element(), "gap", getGraphicTextGap() + "px");
        for (var each : ContentDisplay.values()) Dom.word(element(), "data-fx", "cd-" + each.name().toLowerCase().replace('_', '-'), how == each);
    }

    private static String css(Paint paint) {
        if (paint instanceof Color c) return c.css();
        throw new UnsupportedOperationException("textFill takes a Color here, not a gradient");
    }

    private void flexing() {
        flex = true;
        Theme.needs("labeled-content", LabeledContentCss::rules);
    }

    /** Accepted and without effect: underscores are shown as written. */
    public final void setMnemonicParsing(boolean value) {}

    public final ObjectProperty<Paint> textFillProperty() {
        if (textFill == null) textFill = followed(new SimpleObjectProperty<>(this, "textFill"));
        return textFill;
    }
    public final Paint getTextFill() { return textFill == null ? Color.BLACK : textFill.get(); }
    public final void setTextFill(Paint value) { textFillProperty().set(value); }
    public final ObjectProperty<Font> fontProperty() {
        if (font == null) font = followed(new SimpleObjectProperty<>(this, "font", Font.getDefault()));
        return font;
    }
    public final Font getFont() { return font == null ? Font.getDefault() : font.get(); }
    public final void setFont(Font value) { fontProperty().set(value); }
    public final BooleanProperty wrapTextProperty() {
        if (wrapText == null) wrapText = followed(new SimpleBooleanProperty(this, "wrapText"));
        return wrapText;
    }
    public final boolean isWrapText() { return wrapText != null && wrapText.get(); }
    public final void setWrapText(boolean value) { wrapTextProperty().set(value); }
    public final BooleanProperty underlineProperty() {
        if (underline == null) underline = followed(new SimpleBooleanProperty(this, "underline"));
        return underline;
    }
    public final boolean isUnderline() { return underline != null && underline.get(); }
    public final void setUnderline(boolean value) { underlineProperty().set(value); }
    public final ObjectProperty<TextAlignment> textAlignmentProperty() {
        if (textAlignment == null) textAlignment = followed(new SimpleObjectProperty<>(this, "textAlignment", TextAlignment.LEFT));
        return textAlignment;
    }
    public final TextAlignment getTextAlignment() { return textAlignment == null ? TextAlignment.LEFT : textAlignment.get(); }
    public final void setTextAlignment(TextAlignment value) { textAlignmentProperty().set(value); }
    public final ObjectProperty<OverrunStyle> textOverrunProperty() {
        if (textOverrun == null) {
            Theme.needs("labeled-content", LabeledContentCss::rules);
            textOverrun = followed(new SimpleObjectProperty<>(this, "textOverrun", OverrunStyle.ELLIPSIS));
        }
        return textOverrun;
    }
    public final OverrunStyle getTextOverrun() { return textOverrun == null ? OverrunStyle.ELLIPSIS : textOverrun.get(); }
    public final void setTextOverrun(OverrunStyle value) { textOverrunProperty().set(value); }

    public final ObjectProperty<ContentDisplay> contentDisplayProperty() {
        if (contentDisplay == null) {
            flexing();
            contentDisplay = followed(new SimpleObjectProperty<>(this, "contentDisplay", ContentDisplay.LEFT));
        }
        return contentDisplay;
    }
    public final ContentDisplay getContentDisplay() { return contentDisplay == null ? ContentDisplay.LEFT : contentDisplay.get(); }
    public final void setContentDisplay(ContentDisplay value) { contentDisplayProperty().set(value); }
    public final DoubleProperty graphicTextGapProperty() {
        if (graphicTextGap == null) {
            flexing();
            graphicTextGap = followed(new SimpleDoubleProperty(this, "graphicTextGap", 4));
        }
        return graphicTextGap;
    }
    public final double getGraphicTextGap() { return graphicTextGap == null ? 4 : graphicTextGap.get(); }
    public final void setGraphicTextGap(double value) { graphicTextGapProperty().set(value); }
    public final ObjectProperty<Pos> alignmentProperty() {
        if (alignment == null) {
            flexing();
            alignment = followed(new SimpleObjectProperty<>(this, "alignment", standardAlignment()));
        }
        return alignment;
    }
    /** Where a control of this kind has its text until told otherwise. */
    Pos standardAlignment() { return Pos.CENTER_LEFT; }

    public final Pos getAlignment() { return alignment == null ? standardAlignment() : alignment.get(); }
    public final void setAlignment(Pos value) { alignmentProperty().set(value); }
}
