package jfx2web.demo;

import javafx.scene.Node;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;

import static jfx2web.demo.BaseMain.*;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import jfx2web.*;

/** What belongs to what: a button's action heard further up, a graphic and a list row with their parents. */
final class BaseTree {
    static Node build() {
        var heard = label("heard", "");
        var picture = label("picture", "*");
        var press = button("press", "Press", () -> heard.setText(heard.getText() + "own;"));
        press.setGraphic(picture);
        var list = new ListView<>(FXCollections.observableArrayList("One", "Two"));
        list.setPrefSize(120, 60);
        var kin = label("kin", "");
        var ask = button("ask", "Ask", () -> {
            var row = list.lookup(".list-cell");
            kin.setText((picture.getParent() == press) + " " + (row != null && row.getParent() == list) + " " + (press.getParent().lookup("#picture") == picture));
        });
        var group = new HBox(8, press, heard, list, ask, kin);
        group.addEventHandler(ActionEvent.ACTION, e -> { if (e.getTarget() == press) heard.setText(heard.getText() + "above;"); });
        return group;
    }
}
