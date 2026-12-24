package jfx2web;

import java.util.List;

/** JavaFX's FileChooser.ExtensionFilter: {@code new ExtensionFilter("Text files", "*.txt", "*.md")}. */
public final class ExtensionFilter {
    private final String description;
    private final List<String> extensions;

    public ExtensionFilter(String description, String... extensions) { this(description, List.of(extensions)); }

    public ExtensionFilter(String description, List<String> extensions) {
        this.description = description;
        this.extensions = List.copyOf(extensions);
    }

    public String getDescription() { return description; }
    public List<String> getExtensions() { return extensions; }
}
