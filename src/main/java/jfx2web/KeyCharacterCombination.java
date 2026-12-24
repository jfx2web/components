package jfx2web;

/** The key that types a character, wherever the layout has it. */
public final class KeyCharacterCombination extends KeyCombination {
    private final String character;

    public KeyCharacterCombination(String character, Modifier... modifiers) {
        super(modifiers);
        this.character = character;
    }

    public String getCharacter() { return character; }

    @Override public boolean match(KeyEvent event) { return event.getText().equalsIgnoreCase(character) && super.match(event); }
    @Override String keyName() { return "'" + character + "'"; }
}
