package javafx.scene.control;

import javafx.scene.Node;
import jfx2web.Arrow;
import jfx2web.Bind;
import jfx2web.PageButton;
import jfx2web.PopupDom;
import jfx2web.Slot;
import jfx2web.Theme;

import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.util.Callback;
import luvx.mutable.MutableElement_I;
import jfx2web.modena.ButtonCss;
import jfx2web.modena.PaginationCss;
import jfx2web.modena.ToggleButtonCss;
import org.teavm.jso.JSObject;

/** Pages shown one at a time, made by the pageFactory, with numbered (or, style class "bullet", round) indicators. */
public class Pagination extends Control {
    public static final int INDETERMINATE = Integer.MAX_VALUE;
    public static final String STYLE_CLASS_BULLET = "bullet";

    final IntegerProperty pageCount = new SimpleIntegerProperty(this, "pageCount", INDETERMINATE);
    final IntegerProperty currentPageIndex = new SimpleIntegerProperty(this, "currentPageIndex", 0);
    final IntegerProperty maxPageIndicatorCount = new SimpleIntegerProperty(this, "maxPageIndicatorCount", 10);
    final ObjectProperty<Callback<Integer, Node>> pageFactory = new SimpleObjectProperty<>(this, "pageFactory");
    private final Slot page = new Slot("page").display("grid").placing((slot, child) -> {
        slot.lay(child, "grid-area", "1 / 1");
        slot.lay(child, "justify-self", child.web_fillsWidth() ? "stretch" : "center");
        slot.lay(child, "align-self", child.web_fillsHeight() ? "stretch" : "center");
    });
    private final Slot box = new Slot("control-box").display("flex");
    private final Label information = new Label();
    private final ArrayList<PageButton> buttons = new ArrayList<>();
    private final Arrow previous, next;
    private int made = -1;

    public Pagination() { this(INDETERMINATE, 0); }

    public Pagination(int pageCount) { this(pageCount, 0); }

    public Pagination(int pageCount, int pageIndex) {
        getStyleClass().add("pagination");
        Theme.needs("button", ButtonCss::rules);
        Theme.needs("toggle-button", ToggleButtonCss::rules);
        Theme.needs("pagination", PaginationCss::rules);
        previous = new Arrow("button left-arrow-button", "left-arrow", "previous page", () -> setCurrentPageIndex(getCurrentPageIndex() - 1));
        next = new Arrow("button right-arrow-button", "right-arrow", "next page", () -> setCurrentPageIndex(getCurrentPageIndex() + 1));
        var control = new Slot("pagination-control");
        var told = new Slot("page-information");
        told.getChildren().add(information);
        control.getChildren().addAll(box, told);
        getChildren().addAll(page, control);
        this.pageCount.set(Math.max(1, pageCount));
        currentPageIndex.set(Math.max(0, Math.min(pageIndex, getPageCount() - 1)));
        currentPageIndex.addListener((o, was, now) -> {
            var in = Math.max(0, Math.min(now.intValue(), getPageCount() - 1));
            if (in != now.intValue()) currentPageIndex.set(in);
            else arrange(was.intValue());
        });
        this.pageCount.addListener((o, was, now) -> {
            if (getCurrentPageIndex() >= getPageCount()) setCurrentPageIndex(getPageCount() - 1);
            else arrange(getCurrentPageIndex());
        });
        maxPageIndicatorCount.addListener((o, was, now) -> arrange(getCurrentPageIndex()));
        pageFactory.addListener((o, was, now) -> {
            made = -1;
            arrange(getCurrentPageIndex());
        });
        getStyleClass().addListener((ListChangeListener<String>) c -> {
            box.getChildren().clear();
            buttons.clear();
            arrange(getCurrentPageIndex());
        });
        arrange(0);
    }

    /** The page of the current index, and the indicators of the block it is in. A factory that has no such page keeps the last. */
    private void arrange(int was) {
        var at = getCurrentPageIndex();
        var factory = getPageFactory();
        if (factory != null && made != at) {
            var node = factory.call(at);
            if (node == null && made >= 0 && was != at) {
                setCurrentPageIndex(was);
                return;
            }
            made = at;
            page.show(node);
        }
        var count = getPageCount();
        var shown = Math.max(1, getMaxPageIndicatorCount());
        var start = at / shown * shown;
        var wanted = count == INDETERMINATE ? shown : Math.min(shown, count - start);
        var bullet = getStyleClass().contains(STYLE_CLASS_BULLET);
        while (buttons.size() < wanted) buttons.add(new PageButton(this, bullet));
        while (buttons.size() > wanted) buttons.remove(buttons.size() - 1);
        for (var i = 0; i < wanted; i++) buttons.get(i).show(start + i, start + i == at);
        var all = new ArrayList<Node>();
        all.add(previous);
        all.addAll(buttons);
        all.add(next);
        web_sync(box.getChildren(), all);
        previous.setDisable(at == 0);
        next.setDisable(at >= count - 1);
        information.setText(count == INDETERMINATE ? String.valueOf(at + 1) : (at + 1) + "/" + count);
    }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(attr("tabindex", "0"), web_childrenFragment(), Bind.element("pages", this::listen));
    }

    private void listen(JSObject el) {
        PopupDom.listen(el, "keydown", e -> {
            if (isDisable() || PopupDom.within(PopupDom.target(e), ".pagination > .page")) return;
            var key = PopupDom.key(e);
            var step = key.equals("ArrowRight") ? 1 : key.equals("ArrowLeft") ? -1 : 0;
            if (step == 0) return;
            PopupDom.prevent(e);
            setCurrentPageIndex(getCurrentPageIndex() + step);
            // the indicator that had the focus may be gone with its block
            requestFocus();
        });
    }

    public final IntegerProperty pageCountProperty() { return pageCount; }
    public final int getPageCount() { return pageCount.get(); }
    public final void setPageCount(int v) { pageCount.set(Math.max(1, v)); }
    public final IntegerProperty currentPageIndexProperty() { return currentPageIndex; }
    public final int getCurrentPageIndex() { return currentPageIndex.get(); }
    public final void setCurrentPageIndex(int v) { currentPageIndex.set(v); }
    public final IntegerProperty maxPageIndicatorCountProperty() { return maxPageIndicatorCount; }
    public final int getMaxPageIndicatorCount() { return maxPageIndicatorCount.get(); }
    public final void setMaxPageIndicatorCount(int v) { maxPageIndicatorCount.set(v); }
    public final ObjectProperty<Callback<Integer, Node>> pageFactoryProperty() { return pageFactory; }
    public final Callback<Integer, Node> getPageFactory() { return pageFactory.get(); }
    public final void setPageFactory(Callback<Integer, Node> v) { pageFactory.set(v); }
}
