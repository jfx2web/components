package luvsfx;

/**
 * JavaFX's looked-up colours: OUTER_BORDER is -fx-outer-border in JavaFX and var(--fx-outer-border) on the web. Each is
 * worked out by {@link Palette} from what its group follows: the theme, -fx-color (changed by hover and pressed), or
 * -fx-background (changed by a selected row).
 */
public enum Look implements Paint {
    BASE(Group.THEME), ACCENT(Group.THEME), DEFAULT_BUTTON(Group.THEME), FOCUS_COLOR(Group.THEME), FAINT_FOCUS_COLOR(Group.THEME),
    CONTROL_INNER_BACKGROUND(Group.THEME), CONTROL_INNER_BACKGROUND_ALT(Group.THEME), TEXT_INNER_COLOR(Group.THEME),
    HOVER_BASE(Group.THEME), PRESSED_BASE(Group.THEME), SELECTION_BAR(Group.THEME), SELECTION_BAR_NON_FOCUSED(Group.THEME),
    SELECTION_BAR_TEXT(Group.THEME), DARK_TEXT_COLOR(Group.THEME), MID_TEXT_COLOR(Group.THEME), LIGHT_TEXT_COLOR(Group.THEME),
    BACKGROUND(Group.BACKGROUND), TEXT_BACKGROUND_COLOR(Group.BACKGROUND), TEXT_BOX_BORDER(Group.BACKGROUND), SHADOW_HIGHLIGHT_COLOR(Group.BACKGROUND),
    COLOR(Group.COLOR), BOX_BORDER(Group.COLOR), OUTER_BORDER(Group.COLOR), TEXT_BASE_COLOR(Group.COLOR), MARK_COLOR(Group.COLOR), MARK_HIGHLIGHT_COLOR(Group.COLOR),
    INNER_BORDER(Group.COLOR), INNER_BORDER_HORIZONTAL(Group.COLOR), INNER_BORDER_BOTTOMUP(Group.COLOR),
    BODY_COLOR(Group.COLOR), BODY_COLOR_BOTTOMUP(Group.COLOR), BODY_COLOR_TO_RIGHT(Group.COLOR);

    enum Group { THEME, COLOR, BACKGROUND }

    final Group group;

    Look(Group group) { this.group = group; }

    @Override public boolean gradient() { return ordinal() >= INNER_BORDER.ordinal(); }
    @Override public String fx() { return "-fx-" + name().toLowerCase().replace('_', '-'); }
    @Override public String web(Palette p) { return "var(-" + fx() + ")"; }
    String property() { return "-" + fx(); }
}
