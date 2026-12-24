package luvmlfx.demo;

import luvmlfx.Theme;

/** The hello world unchanged, in JavaFX's modena look. #base=3a3f44 at the end of the address draws it from another base colour. */
public final class ModenaMain {
    public static void main(String[] args) {
        if (args.length > 0 && !args[0].isEmpty()) Theme.modena(args[0]);
        else Theme.modena();
        HelloMain.main(args);
    }
}
