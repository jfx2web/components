package luvsfx;

/** A looked-up colour that one control's stylesheet defines for itself, such as -fx-table-cell-border-color; on the web a CSS variable. */
record LookedUp(String name) implements Paint {
    @Override public String fx() { return name; }
    @Override public String web(Palette p) { return "var(-" + name + ")"; }
}
