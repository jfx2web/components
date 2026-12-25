package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.control.Spinner;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.web.HTMLEditor;
import jfx2web.Live;
import jfx2web.Theme;

import java.time.LocalDate;
import javafx.collections.FXCollections;
import jfx2web.*;

/** The date picker, spinners, colour picker, paginations and HTML editor, each telling its value in a label. */
public final class FieldsMain {
    public static void main(String[] args) {
        Theme.modena();
        var date = named("date", new DatePicker(LocalDate.of(2026, 12, 15)));
        date.setPromptText("Date");
        var picked = named("picked", new Label("none"));
        var actions = named("date-actions", new Label("0"));
        var changes = new int[1];
        date.setOnAction(e -> {
            picked.setText(String.valueOf(date.getValue()));
            actions.setText(String.valueOf(++changes[0]));
        });
        var limited = named("limited", new DatePicker(LocalDate.of(2026, 12, 15)));
        limited.setShowWeekNumbers(true);
        limited.setDayCellFactory(picker -> new DateCell() {
            @Override protected void updateItem(LocalDate day, boolean empty) {
                super.updateItem(day, empty);
                setDisable(day.isBefore(LocalDate.of(2026, 12, 10)));
            }
        });

        var whole = named("whole", new Spinner<Integer>(0, 100, 5));
        whole.setEditable(true);
        var wholeValue = named("whole-value", new Label());
        wholeValue.textProperty().bind(whole.valueProperty().asString());
        var fraction = named("fraction", new Spinner<Double>(0.0, 1.0, 0.5, 0.1));
        fraction.getStyleClass().add(Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL);
        var fractionValue = named("fraction-value", new Label());
        fractionValue.textProperty().bind(fraction.valueProperty().asString());
        var listed = named("listed", new Spinner<>(FXCollections.observableArrayList("Red", "Green", "Blue")));
        listed.getValueFactory().setWrapAround(true);
        var listedValue = named("listed-value", new Label());
        listedValue.textProperty().bind(listed.valueProperty());
        var variants = new HBox(8);
        for (var style : new String[] {Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL, Spinner.STYLE_CLASS_ARROWS_ON_LEFT_VERTICAL,
            Spinner.STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL, Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL}) {
            var spinner = named(style, new Spinner<Integer>(0, 9, 1));
            spinner.getStyleClass().add(style);
            variants.getChildren().add(spinner);
        }

        var color = named("color", new ColorPicker());
        var colorValue = named("color-value", new Label("none"));
        color.setOnAction(e -> {
            var c = color.getValue();
            colorValue.setText(Math.round(c.getRed() * 255) + "," + Math.round(c.getGreen() * 255) + "," + Math.round(c.getBlue() * 255));
        });

        var pages = named("pages", new Pagination(25));
        pages.setMaxPageIndicatorCount(5);
        pages.setPageFactory(i -> named("page-" + i, new Label("Page " + (i + 1))));
        var pageValue = named("page-value", new Label());
        pageValue.textProperty().bind(pages.currentPageIndexProperty().asString());
        var bullets = named("bullets", new Pagination(4));
        bullets.getStyleClass().add(Pagination.STYLE_CLASS_BULLET);
        bullets.setPageFactory(i -> new Label("Slide " + (i + 1)));

        var editor = named("editor", new HTMLEditor());
        editor.setPrefSize(700, 260);
        editor.setHtmlText("<html><body><p>Hello world</p></body></html>");
        var html = named("html", new Label());
        var read = named("read", new Button("Read"));
        read.setOnAction(e -> html.setText(editor.getHtmlText()));
        var write = named("write", new Button("Write"));
        write.setOnAction(e -> editor.setHtmlText("<p onclick=\"window.bad = 1\">new <b>text</b><img src=\"x:\" onerror=\"window.bad = 2\">"
            + "<script>window.bad = 3</script><a href=\" JavaScript:window.bad=4\">link</a></p>"));

        Live.mount("app", new VBox(10, new HBox(12, date, picked, actions, limited), new HBox(12, whole, wholeValue, fraction, fractionValue, listed, listedValue),
            variants, new HBox(12, color, colorValue), new HBox(30, pages, pageValue, bullets), editor, new HBox(12, read, write), html));
    }

    static <N extends Node> N named(String id, N node) {
        node.setId(id);
        return node;
    }
}
