package jfx2web;

public enum StrokeLineCap {
    SQUARE("square"), BUTT("butt"), ROUND("round");

    final String css;

    StrokeLineCap(String css) { this.css = css; }
}
