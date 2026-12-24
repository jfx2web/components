package jfx2web;

/** JavaFX's blend modes as CSS mix-blend-mode; the Porter-Duff ones without a CSS equivalent are absent. */
public enum BlendMode {
    SRC_OVER("normal"), ADD("plus-lighter"), MULTIPLY("multiply"), SCREEN("screen"), OVERLAY("overlay"), DARKEN("darken"), LIGHTEN("lighten"),
    COLOR_DODGE("color-dodge"), COLOR_BURN("color-burn"), HARD_LIGHT("hard-light"), SOFT_LIGHT("soft-light"), DIFFERENCE("difference"), EXCLUSION("exclusion");

    final String css;

    BlendMode(String css) { this.css = css; }
}
