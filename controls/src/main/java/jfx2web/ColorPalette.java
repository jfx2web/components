/*
 * The colour grid in this file (STANDARD) is taken from javafx.scene.control.skin.ColorPalette of OpenJFX 25.
 * Copyright (c) 2010, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import luvx.mutable.MutableElement_I;
import javafx.collections.ListChangeListener;
import org.teavm.jso.JSObject;

/** The popup of a {@link ColorPicker}: the standard grid, the custom colours chosen so far, and the way to a new one. */
public final class ColorPalette extends Pane {
    static final int COLUMNS = 12;
    /** The row of named colours above the grid: aqua, teal, blue, navy, fuchsia, purple, red, maroon, yellow, olive, green, lime. */
    static final String NAMED = "00ffff0080800000ff000080ff00ff800080ff0000800000ffff00808000008000" + "00ff00";
    /** javafx.scene.control.skin.ColorPalette's grid, OpenJFX 25, row by row. */
    static final String STANDARD =
        "fffffff2f2f2e6e6e6ccccccb3b3b39999998080806666664d4d4d3333331a1a1a000000"
        + "003333001a801a00683300334d001a990000993300994d00996600999900666600003300"
        + "1a4d4d1a3399331a804d1a4d661a33b31a1ab34d1ab3661ab3801ab3b31a80801a1a4d1a"
        + "336666334db34d339966336680334dcc3333cc6633cc8033cc9933cccc33999933336633"
        + "4d80804d66cc664db3804d80994d66e64d4de6804de6994de6b34de6e64db3b34d4d804d"
        + "6699996680e68066cc996699b36680ff6666ff9966ffb366ffcc66ffff4dcccc66669966"
        + "80b3b38099ff9980e6b380b3cc8099ff8080ff9980ffcc80ffe666ffff66e6e68080b380"
        + "99cccc99b3ffb399ffcc99cce699b3ff9999ffb380ffcc99ffe680ffff80e6e69999cc99"
        + "b3e6e6b3ccffccb3ffe6b3e6e6b3ccffb3b3ffb399ffe6b3ffe699ffff99e6e6b3b3e6b3"
        + "ccffffcce6ffe6ccffffccffffcce6ffccccffccb3ffe6ccffffb3ffffcce6e6ccccffcc";

    final ColorPicker picker;
    private final Slot grid = new Slot("color-picker-grid").display("grid");
    private final Slot custom = new Slot("color-picker-grid").display("grid");
    private final ArrayList<ColorSquare> squares = new ArrayList<>();

    public ColorPalette(ColorPicker picker) {
        this.picker = picker;
        custom.getStyleClass().add("custom-colors");
        getStyleClass().add("color-palette");
        var all = NAMED + STANDARD;
        for (var i = 0; i < all.length() / 6; i++) squares.add(new ColorSquare(this, Color.web(all.substring(i * 6, i * 6 + 6))));
        var named = new Slot("color-picker-grid").display("grid");
        named.getChildren().addAll(squares.subList(0, COLUMNS));
        grid.getChildren().addAll(squares.subList(COLUMNS, squares.size()));
        getChildren().addAll(named, grid, custom, new CustomColorLink(this));
        picker.web_customColors.addListener((ListChangeListener<Color>) c -> custom());
        custom();
        web_whenShown(el -> PopupDom.listen(el, "keydown", e -> { if (key(PopupDom.key(e))) PopupDom.prevent(e); }));
    }

    private void custom() {
        var all = new ArrayList<Node>();
        for (var color : picker.web_customColors) all.add(new ColorSquare(this, color));
        custom.getChildren().setAll(all);
        custom.setManaged(!all.isEmpty());
    }

    void pick(Color color) {
        if (!picker.web_value.isBound()) picker.setValue(color);
        picker.hide();
        picker.requestFocus();
    }

    /** A colour from the browser's chooser: kept with the custom colours, and chosen. */
    void add(Color color) {
        if (!picker.web_customColors.contains(color)) picker.web_customColors.add(color);
        pick(color);
    }

    public void refresh() { squares.forEach(s -> s.selected.set(s.color.equals(picker.getValue()))); }

    public void focusChosen() {
        for (var square : squares) if (square.color.equals(picker.getValue())) { square.requestFocus(); return; }
        squares.get(COLUMNS).requestFocus();
    }

    private boolean key(String key) {
        var at = PopupDom.focused();
        var all = new ArrayList<ColorSquare>(squares);
        for (var node : custom.getChildren()) all.add((ColorSquare) node);
        var i = -1;
        for (var n = 0; n < all.size(); n++) if (all.get(n).web_element() != null && PopupDom.contains(all.get(n).web_element(), at)) i = n;
        if (i < 0) return false;
        var to = switch (key) {
            case "ArrowLeft" -> i - 1;
            case "ArrowRight" -> i + 1;
            case "ArrowUp" -> i - COLUMNS;
            case "ArrowDown" -> i + COLUMNS;
            case "Home" -> 0;
            case "End" -> all.size() - 1;
            case "Enter", " " -> { pick(all.get(i).color); yield -1; }
            default -> -2;
        };
        if (to >= 0 && to < all.size()) all.get(to).requestFocus();
        return to != -2;
    }

    @Override
    protected MutableElement_I<?> web_render() { return div(web_childrenFragment()); }
}
