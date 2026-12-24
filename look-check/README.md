# look-check

Compares how real JavaFX (modena) draws a control with how Chrome draws our CSS version of it.

    bash run.sh <webPageUrl or file> [javafx.css] [base]

- `javafx.css` replaces modena as JavaFX's user-agent stylesheet. `base` sets `-fx-base`, e.g. `"#335577"`; use `""` for the CSS when you only want a base.
- Needs JDK 25, Chrome, Node with a global `WebSocket`, and the JavaFX 25.0.2 win jars in `~/.m2`.
- It starts its own headless Chrome on port 9353 and stops it at the end. It refuses to run if that port is taken.
- Output: one line per specimen on the console, and `target/out/index.html` with reference, web and difference pictures at 1x and 4x. It reports, it does not judge.
- Reference pictures are cached in `target/ref-<hash>`. The hash covers the CSS, the base colour and the specimen sources.

## The web page

- Put `data-specimen="<name>"` on an element that wraps the control tightly, for example `display: table`.
- Leave at least 10 px free around it, or neighbours get into the picture.
- `data-force="hover"` (also `active`, `focus`, space separated) forces that state on the first control inside.
- Use `"Segoe UI"` 12px and the window background `#f4f4f4`, as `test/page.html` does.

## Specimens

button, button-hover, button-armed, button-focused, button-disabled, button-default (text "Button"); toggle-button, toggle-button-selected ("Toggle"); label; text-field, text-field-focused ("Text"), text-field-prompt ("Prompt"); check-box, check-box-selected, check-box-indeterminate ("Check"); radio-button, radio-button-selected ("Radio"); hyperlink ("Link"); separator (100 px wide); progress-bar-50; slider (0-100 at 50); choice-box ("Choice"); combo-box ("Combo"); list-view (One to Five, Three selected, unfocused, 160x130); titled-pane ("Title" / "Content", open); tab-pane (First, Second, "Content", no close buttons); text-area ("Text", 160x80); tool-bar (buttons One, Two); menu-bar (File, Edit), menu-bar-hover; context-menu (New, Open recent, a ticked check and radio item, a disabled one), context-menu-focused; menu-button ("Actions"; hover, focused, showing), split-menu-button ("Save"; focused); combo-box-editable, combo-box-focused; tooltip ("Saves the file"); dialog-pane, dialog-pane-plain ("Header", "Content", OK, Cancel).

table-view (200x122, columns Name 100 and City 70, four rows, the third selected; -focused with the second focused; -sorted by Name, ascending), tree-view (160x130, Root, an open branch with two leaves, a closed one; Leaf 1 selected; -focused with Open focused).

tree-table-view (200x150, columns Name 120 and Size 60, the tree of tree-view with sizes; -focused), table-view-constrained (the table with the constrained resize policy), table-view-check (a CheckBoxTableCell column), table-view-editing (a TextFieldTableCell being edited). Their web HTML is what the components produce: `demo/browser-checks/more.mjs` of luvmlfx writes it with `LOOKDUMP=<folder>`.

Charts (320x240, `ChartSpecimens`): line-chart, area-chart, bar-chart, pie-chart, scatter-chart, bubble-chart; their pages are the HTML of jfx2web's graphics demo.

`specimens.json` in the reference folder has the picture size of each, margin included.

## Reading the numbers

- The background is taken from the top left pixel of each picture and trimmed away. Size is web minus reference, of what is left.
- Colour differences are taken after aligning the top left corners, so a 1 px shift of text shows as a large difference.
- "background differs" means the two pictures have different backgrounds. A generated JavaFX stylesheet must give `.root` its background, or the reference is drawn on white.
