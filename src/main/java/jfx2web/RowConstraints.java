package jfx2web;

/** How a row of a {@link GridPane} is sized. Set before the grid is shown, or call the grid's requestLayout after a change. */
public class RowConstraints {
    private double minHeight = Region.USE_COMPUTED_SIZE, prefHeight = Region.USE_COMPUTED_SIZE, maxHeight = Region.USE_COMPUTED_SIZE;
    private double percentHeight = Region.USE_COMPUTED_SIZE;
    private Priority vgrow;
    private VPos valignment;
    private boolean fillHeight = true;
    Runnable changed = () -> {};

    public RowConstraints() {}

    public RowConstraints(double height) { minHeight = maxHeight = Region.USE_PREF_SIZE; prefHeight = height; }

    public RowConstraints(double minHeight, double prefHeight, double maxHeight) {
        this.minHeight = minHeight;
        this.prefHeight = prefHeight;
        this.maxHeight = maxHeight;
    }

    public RowConstraints(double minHeight, double prefHeight, double maxHeight, Priority vgrow, VPos valignment, boolean fillHeight) {
        this(minHeight, prefHeight, maxHeight);
        this.vgrow = vgrow;
        this.valignment = valignment;
        this.fillHeight = fillHeight;
    }

    /** As a track of a CSS grid. */
    String track(boolean whole) { return Track.of(minHeight, prefHeight, maxHeight, percentHeight, whole, vgrow); }

    public final double getMinHeight() { return minHeight; }
    public final void setMinHeight(double v) { minHeight = v; changed.run(); }
    public final double getPrefHeight() { return prefHeight; }
    public final void setPrefHeight(double v) { prefHeight = v; changed.run(); }
    public final double getMaxHeight() { return maxHeight; }
    public final void setMaxHeight(double v) { maxHeight = v; changed.run(); }
    public final double getPercentHeight() { return percentHeight; }
    public final void setPercentHeight(double v) { percentHeight = v; changed.run(); }
    public final Priority getVgrow() { return vgrow; }
    public final void setVgrow(Priority v) { vgrow = v; changed.run(); }
    public final VPos getValignment() { return valignment; }
    public final void setValignment(VPos v) { valignment = v; changed.run(); }
    public final boolean isFillHeight() { return fillHeight; }
    public final void setFillHeight(boolean v) { fillHeight = v; changed.run(); }
}
