package jfx2web;

public enum StrokeLineJoin {
    MITER("miter"), BEVEL("bevel"), ROUND("round");

    final String css;

    StrokeLineJoin(String css) { this.css = css; }
}
