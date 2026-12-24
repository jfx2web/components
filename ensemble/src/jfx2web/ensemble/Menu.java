package jfx2web.ensemble;

import jfx2web.*;
import org.teavm.jso.JSBody;

/** Every sample of this build under its category, with its preview picture. */
final class Menu {
    private Menu() {}

    static Parent build() {
        var page = new VBox(8);
        page.setId("menu");
        page.setPadding(new Insets(12));
        var category = "";
        FlowPane row = null;
        for (var entry : Samples.ALL) {
            var path = entry[0];
            var under = path.substring(0, path.lastIndexOf('/'));
            if (!under.equals(category)) {
                category = under;
                var heading = new Label(under.replace("/", "  /  "));
                heading.setStyle("font-size: 18px; font-weight: bold");
                row = new FlowPane(10, 10);
                page.getChildren().addAll(heading, row);
            }
            row.getChildren().add(tile(path, entry[1]));
        }
        var scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setStyle("height: 100vh");
        return scroll;
    }

    private static Node tile(String path, String name) {
        var picture = new ImageView(Resources.address(Menu.class, "/ensemble/samples/" + path + "/preview.png"));
        picture.setFitWidth(206);
        picture.setFitHeight(152);
        picture.setPreserveRatio(true);
        var tile = new VBox(4, picture, new Label(name));
        tile.setPrefWidth(206);
        tile.setStyle("cursor: pointer");
        tile.setOnMouseClicked(e -> go("?sample=" + path));
        return tile;
    }

    @JSBody(params = {"url"}, script = "location.search = url;")
    private static native void go(String url);
}
