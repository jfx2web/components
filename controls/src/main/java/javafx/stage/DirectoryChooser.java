package javafx.stage;

import jfx2web.ChosenDirectory;
import jfx2web.ChosenFile;
import jfx2web.FileDom;

import java.util.function.Consumer;

/**
 * JavaFX's DirectoryChooser in a browser: the callback gets the files in the chosen folder and below, or null when the
 * user cancelled. The browser may first ask the user to allow it, and tells nothing about an empty folder, not even its name.
 */
public final class DirectoryChooser {
    public void showDialog(Consumer<ChosenDirectory> done) {
        FileDom.choose(false, true, "", files -> done.accept(files == null ? null : new ChosenDirectory(ChosenFile.all(files))));
    }
}
