package javafx.scene.control;

/** Only JavaFX's names for what a dialog button means; the bar of a dialog is drawn by its {@link DialogPane}. */
public final class ButtonBar {
    private ButtonBar() {}

    public enum ButtonData {
        LEFT, RIGHT, HELP, HELP_2, YES, NO, NEXT_FORWARD, BACK_PREVIOUS, FINISH, APPLY, CANCEL_CLOSE, OK_DONE, OTHER, BIG_GAP, SMALL_GAP;

        /** Fired by Enter. */
        public final boolean isDefaultButton() { return this == OK_DONE || this == APPLY || this == YES || this == FINISH || this == NEXT_FORWARD; }

        /** Fired by Esc. */
        public final boolean isCancelButton() { return this == CANCEL_CLOSE || this == NO || this == BACK_PREVIOUS; }
    }
}
