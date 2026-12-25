package jfx2web.demo;

import javafx.geometry.Orientation;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import jfx2web.Live;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import jfx2web.*;

/** Every simple control once, each with a label that shows its state. */
public final class ControlsMain {
    public static void main(String[] args) {
        var check = new CheckBox("Subscribe");
        var tri = new CheckBox("Tri-state");
        tri.setAllowIndeterminate(true);
        var checkActions = new Label("0");
        var count = new int[2];
        check.setOnAction(e -> checkActions.setText(String.valueOf(++count[0])));

        var sizes = new ToggleGroup();
        var radios = new HBox(12);
        for (var size : new String[] { "Small", "Medium", "Large" }) {
            var radio = new RadioButton(size);
            radio.setId(size);
            radio.setUserData(size);
            radio.setToggleGroup(sizes);
            radios.getChildren().add(radio);
        }
        var lone = new RadioButton("Alone");

        var modes = new ToggleGroup();
        var day = new ToggleButton("Day");
        var night = new ToggleButton("Night");
        modes.getToggles().addAll(day, night);
        day.setUserData("Day");
        night.setUserData("Night");

        var link = new Hyperlink("Read more");
        var linkState = new Label("not fired");
        link.setOnAction(e -> linkState.setText("fired"));

        var password = new PasswordField();
        password.setPromptText("Password");

        var slider = new Slider(0, 1, 0.25);
        slider.setBlockIncrement(0.1);
        var upright = new Slider();
        upright.setOrientation(Orientation.VERTICAL);
        var bar = new ProgressBar();
        bar.progressProperty().bind(slider.valueProperty());
        var round = new ProgressIndicator();
        round.progressProperty().bind(slider.valueProperty());
        var unknown = new ProgressBar();
        var spinning = new ProgressIndicator();

        var name = new TextField();
        name.setPromptText("Name, then Enter");
        var outcome = new Label("nothing");
        var ok = new Button("OK");
        ok.setDefaultButton(true);
        ok.setOnAction(e -> outcome.setText("ok " + ++count[1]));
        var cancel = new Button("Cancel");
        cancel.setCancelButton(true);
        cancel.setOnAction(e -> outcome.setText("cancelled"));
        var other = new Button("Other");
        other.setOnAction(e -> outcome.setText("other"));

        Live.mount("app", new VBox(10,
            new HBox(12, check, tri, id("check-state", check.selectedProperty().asString()), id("check-actions", checkActions),
                id("tri-state", Bindings.createStringBinding(() -> tri.isIndeterminate() ? "indeterminate" : String.valueOf(tri.isSelected()),
                    tri.selectedProperty(), tri.indeterminateProperty()))),
            new HBox(12, radios, lone, id("size", sizes.selectedToggleProperty().map(t -> String.valueOf(t.getUserData())).orElse("none")),
                id("lone-state", lone.selectedProperty().asString())),
            new HBox(12, day, night, id("mode", modes.selectedToggleProperty().map(t -> String.valueOf(t.getUserData())).orElse("none"))),
            new HBox(12, link, id("link-state", linkState)),
            new HBox(12, password, id("password-state", password.textProperty())),
            new Separator(),
            new HBox(12, slider, upright, new Separator(Orientation.VERTICAL), id("slider-state", slider.valueProperty().asString("%.2f"))),
            new HBox(12, bar, round),
            new HBox(12, unknown, spinning),
            new Separator(),
            new HBox(12, name, ok, cancel, other, id("outcome", outcome))));
    }

    static Label id(String id, ObservableValue<String> text) {
        var label = new Label();
        label.textProperty().bind(text);
        return id(id, label);
    }

    static Label id(String id, Label label) {
        label.setId(id);
        return label;
    }
}
