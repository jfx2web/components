package javafx.scene.control;

import jfx2web.Bind;

import static luvml.A.*;
import static luvml.E.*;

import java.time.LocalDate;
import java.util.function.Consumer;
import luvx.mutable.MutableElement_I;

/**
 * One day of a {@link DatePicker}'s calendar (the names of the days and the week numbers are such cells too). A
 * dayCellFactory overrides {@link #updateItem}, calling super first; {@code setDisable(true)} there takes the day out.
 */
public class DateCell extends Cell<LocalDate> {
    public Consumer<LocalDate> web_pick;

    public DateCell() { getStyleClass().add("date-cell"); }

    @Override
    protected void updateItem(LocalDate item, boolean empty) { super.updateItem(item, empty); }

    @Override
    protected MutableElement_I<?> web_render() {
        return div(attr("tabindex", "-1"), Bind.attr("aria-selected", web_selected), Bind.attr("aria-disabled", disableProperty()), web_content(),
            onclick(() -> { if (web_pick != null && !isDisable() && getItem() != null) web_pick.accept(getItem()); }));
    }
}
