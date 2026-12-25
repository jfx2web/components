package jfx2web;

import java.util.List;

/** A folder the user chose: its files, each with its path from the folder. A browser gives no File and no way to write into it. */
public final class ChosenDirectory {
    private final List<ChosenFile> files;

    public ChosenDirectory(List<ChosenFile> files) { this.files = files; }

    /** The folder's name, empty for an empty folder. */
    public String getName() {
        if (files.isEmpty()) return "";
        var path = files.get(0).getPath();
        var slash = path.indexOf('/');
        return slash < 0 ? "" : path.substring(0, slash);
    }

    public List<ChosenFile> listFiles() { return files; }
}
