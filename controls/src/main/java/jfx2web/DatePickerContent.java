package jfx2web;

import javafx.scene.Node;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;

import static luvml.A.*;
import static luvml.E.*;

import java.time.LocalDate;
import java.util.ArrayList;
import luvx.mutable.MutableElement_I;

/** The calendar of a {@link DatePicker}: the month and year with their arrows, the days' names, six weeks. */
public final class DatePickerContent extends Pane {
    final DatePicker picker;
    private final Label monthName = new Label(), yearName = new Label();
    private final Slot grid = new Slot("calendar-grid").display("grid");
    private final ArrayList<DateCell> days = new ArrayList<>();
    private final int firstDay = Dates.firstDayOfWeek(), minimalDays = Dates.minimalDays();
    /** The first day of the month shown. */
    private LocalDate shown = Dates.today().withDayOfMonth(1);

    public DatePickerContent(DatePicker picker) {
        this.picker = picker;
        getStyleClass().add("date-picker-popup");
        var head = new Slot("month-year-pane").display("flex");
        head.getChildren().addAll(spinner("month", monthName, 1), spinner("year", yearName, 12));
        getChildren().addAll(head, grid);
        picker.web_showWeekNumbers.addListener((o, was, now) -> build());
        picker.web_dayCellFactory.addListener((o, was, now) -> build());
        web_whenShown(el -> PopupDom.listen(el, "keydown", e -> { if (key(PopupDom.key(e))) PopupDom.prevent(e); }));
        build();
    }

    private Slot spinner(String what, Label name, int months) {
        var box = new Slot("spinner").display("flex");
        box.getChildren().addAll(new Arrow("button left-button", "left-arrow", "previous " + what, () -> month(shown.minusMonths(months))), name,
            new Arrow("button right-button", "right-arrow", "next " + what, () -> month(shown.plusMonths(months))));
        return box;
    }

    /** The names, the week numbers and the day cells, made anew. */
    private void build() {
        var weeks = picker.isShowWeekNumbers();
        var all = new ArrayList<Node>();
        days.clear();
        if (weeks) all.add(cell("week-number-cell", ""));
        for (var i = 0; i < 7; i++) all.add(cell("day-name-cell", Dates.dayName((firstDay - 1 + i) % 7 + 1)));
        for (var i = 0; i < 42; i++) {
            if (weeks && i % 7 == 0) all.add(cell("week-number-cell", ""));
            var factory = picker.getDayCellFactory();
            var day = factory == null ? new DateCell() : factory.call(picker);
            day.getStyleClass().add("day-cell");
            day.web_pick = this::pick;
            days.add(day);
            all.add(day);
        }
        grid.getChildren().setAll(all);
        grid.web_whenShown(el -> Dom.style(el, "grid-template-columns", "repeat(" + (weeks ? 8 : 7) + ", auto)"));
        fill();
    }

    private static DateCell cell(String styleClass, String text) {
        var cell = new DateCell();
        cell.getStyleClass().add(styleClass);
        cell.setText(text);
        return cell;
    }

    /** Shows the month of this date. */
    public void month(LocalDate date) {
        shown = date.withDayOfMonth(1);
        fill();
    }

    private void fill() {
        monthName.setText(Dates.monthName(shown.getMonthValue()));
        yearName.setText(String.valueOf(shown.getYear()));
        var first = shown.minusDays((shown.getDayOfWeek().getValue() - firstDay + 7) % 7);
        var today = Dates.today();
        for (var i = 0; i < 42; i++) {
            var date = first.plusDays(i);
            var cell = days.get(i);
            cell.setDisable(false);
            cell.getStyleClass().removeAll("today", "previous-month", "next-month");
            if (date.equals(today)) cell.getStyleClass().add("today");
            if (date.isBefore(shown)) cell.getStyleClass().add("previous-month");
            else if (date.getMonthValue() != shown.getMonthValue()) cell.getStyleClass().add("next-month");
            cell.web_selected.set(date.equals(picker.getValue()));
            cell.setText(String.valueOf(date.getDayOfMonth()));
            cell.web_callUpdateItem(date, false);
        }
        if (!picker.isShowWeekNumbers()) return;
        // the week-number cells are the first of each row of eight, below the names
        for (var row = 0; row < 6; row++) {
            var number = (DateCell) grid.getChildren().get(8 + row * 8);
            number.setText(String.valueOf(Dates.week(first.plusWeeks(row), firstDay, minimalDays)));
        }
    }

    private void pick(LocalDate date) {
        if (!picker.web_value.isBound()) picker.setValue(date);
        picker.hide();
        picker.requestFocus();
    }

    /** The chosen day, else today, else the first of the month. */
    public void focusStart() {
        var value = picker.getValue();
        var today = Dates.today();
        focus(value != null ? value : today.withDayOfMonth(1).equals(shown) ? today : shown);
    }

    private void focus(LocalDate date) {
        if (!date.withDayOfMonth(1).equals(shown)) month(date);
        for (var day : days) if (date.equals(day.getItem())) day.requestFocus();
    }

    private DateCell focused() {
        var at = PopupDom.focused();
        for (var day : days) if (day.web_element() != null && PopupDom.contains(day.web_element(), at)) return day;
        return null;
    }

    private boolean key(String key) {
        var cell = focused();
        if (cell == null) return false;
        var date = cell.getItem();
        switch (key) {
            case "ArrowLeft" -> focus(date.minusDays(1));
            case "ArrowRight" -> focus(date.plusDays(1));
            case "ArrowUp" -> focus(date.minusWeeks(1));
            case "ArrowDown" -> focus(date.plusWeeks(1));
            case "PageUp" -> focus(date.minusMonths(1));
            case "PageDown" -> focus(date.plusMonths(1));
            case "Home" -> focus(date.withDayOfMonth(1));
            case "End" -> focus(date.withDayOfMonth(date.lengthOfMonth()));
            case "Enter", " " -> { if (!cell.isDisable()) pick(date); }
            default -> { return false; }
        }
        return true;
    }

    @Override
    protected MutableElement_I<?> web_render() { return div(web_childrenFragment()); }
}
