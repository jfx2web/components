package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.Pagination;

import static luvml.A.*;
import static luvml.E.*;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import luvx.mutable.MutableElement_I;

/** One page's indicator in a {@link Pagination}. */
public final class PageButton extends Node {
    final StringProperty number = new SimpleStringProperty(this, "number", "");
    final BooleanProperty selected = new SimpleBooleanProperty(this, "selected");
    final Pagination pages;
    final boolean bullet;
    int index;

    public PageButton(Pagination pages, boolean bullet) {
        this.pages = pages;
        this.bullet = bullet;
        getStyleClass().addAll("toggle-button", bullet ? "bullet-button" : "number-button");
    }

    public void show(int page, boolean current) {
        index = page;
        number.set(String.valueOf(page + 1));
        selected.set(current);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        var el = button(typeButton(), Bind.pseudoClass("selected", selected), Bind.attr("aria-pressed", selected), Bind.attr("title", number),
            Bind.attr("aria-label", number), onclick(() -> pages.setCurrentPageIndex(index)));
        if (!bullet) el.addAttributes(Bind.text(number));
        return el;
    }
}
