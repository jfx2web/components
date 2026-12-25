package app;

/** Classes as apps write them, with methods of names that are ours elsewhere: they only have to compile. */
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.layout.*;
class Game extends Canvas { private void draw() { getGraphicsContext2D().fillRect(0, 0, 9, 9); } }
class Tile extends Pane { void render() { } }
class Board extends Pane { boolean place(Node piece) { return getChildren().add(piece); } }
class Card extends StackPane { Node element() { return null; } }
class Shelf extends VBox { void hold(Node n) { } }
class Inbox extends Region { java.util.Set<String> inside() { return null; } }
class Gauge extends Region { void arranged(String how) { } }
