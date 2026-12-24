package lookcheck;

import java.time.LocalDate;
import java.util.function.BiConsumer;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.skin.*;

/** The date picker, spinner, colour picker and pagination specimens; the popups' content is taken from their skins. */
interface FieldSpecimens {

    static DatePicker date() { return new DatePicker(LocalDate.of(2026, 12, 15)); }

    static Spinner<Integer> spinner(String styleClass) {
        var spinner = new Spinner<Integer>(0, 100, 5);
        if (styleClass != null) spinner.getStyleClass().add(styleClass);
        return spinner;
    }

    /** The popup's content, without a window. "today" is taken off, so that the picture does not depend on the day it is drawn. */
    static Node popup(Object skin) {
        try {
            var method = skin.getClass().getDeclaredMethod("getPopupContent");
            method.setAccessible(true);
            var content = (javafx.scene.layout.Region) method.invoke(skin);
            content.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
            return content;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static Pagination pages(String styleClass) {
        var pages = new Pagination(10);
        pages.setMaxPageIndicatorCount(5);
        pages.setPageFactory(i -> new Label("Page " + (i + 1)));
        if (styleClass != null) pages.getStyleClass().add(styleClass);
        return Specimens.sized(pages, 240, 80);
    }

    static void add(BiConsumer<String, Node> add) {
        add.accept("date-picker", date());
        add.accept("date-picker-focused", Specimens.forced(date(), "focused"));
        var calendar = (javafx.scene.layout.Region) popup(new DatePickerSkin(date()));
        var holder = new javafx.scene.layout.Pane(calendar);
        new javafx.scene.Scene(holder);
        holder.applyCss();
        calendar.lookupAll(".today").forEach(cell -> cell.getStyleClass().remove("today"));
        holder.getChildren().clear();
        add.accept("date-picker-popup", calendar);

        add.accept("spinner", spinner(null));
        add.accept("spinner-focused", Specimens.forced(spinner(null), "focused"));
        for (var variant : new String[] {"arrows-on-right-horizontal", "arrows-on-left-vertical", "arrows-on-left-horizontal", "split-arrows-vertical",
            "split-arrows-horizontal"}) add.accept("spinner-" + variant, spinner(variant));

        add.accept("color-picker", new ColorPicker());
        add.accept("color-palette", popup(new ColorPickerSkin(new ColorPicker())));
        add.accept("pagination", pages(null));
        add.accept("pagination-bullet", pages("bullet"));
    }
}
