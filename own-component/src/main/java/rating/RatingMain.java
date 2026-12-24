package rating;

import jfx2web.*;

/** The component in a page, used as any other. */
public final class RatingMain {
    public static void main(String[] args) {
        Theme.modena();
        var film = new Rating(5);
        film.setId("film");
        film.setRating(2);
        var clear = new Button("Clear");
        clear.setId("clear");
        clear.setOnAction(e -> film.setRating(0));
        film.setCaption(clear);

        var says = new Label();
        says.setId("says");
        says.textProperty().bind(film.ratingProperty().asString("%d of 5"));

        var locked = new Rating(3);
        locked.setId("locked");
        locked.setDisable(true);

        var bar = new Bar();
        bar.setId("bar");
        bar.lengthProperty().bind(film.ratingProperty().multiply(30));
        var faded = new Faded();
        faded.shareProperty().bind(film.ratingProperty().divide(-5.0).add(1));
        bar.setEffect(faded);

        var heard = new Label("nothing pressed");
        heard.setId("heard");
        var page = new VBox(16, film, says, bar, locked, heard);
        page.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> heard.setText("pressed in " + (clear.getParent() == null ? "nothing" : "the page") + ", scene "
            + (clear.getScene() == film.getScene()) + ", found " + (page.lookup("#clear") == clear)));
        Live.mount("app", page);
    }
}
