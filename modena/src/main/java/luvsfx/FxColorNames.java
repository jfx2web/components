package luvsfx;

/** The named colours that stylesheets use; a name outside this list is reported. */
final class FxColorNames {
    private FxColorNames() {}

    private static final String LIST = " black #000000 white #ffffff red #ff0000 green #008000 lime #00ff00 blue #0000ff yellow #ffff00 cyan #00ffff aqua #00ffff"
        + " magenta #ff00ff fuchsia #ff00ff gray #808080 grey #808080 darkgray #a9a9a9 darkgrey #a9a9a9 lightgray #d3d3d3 lightgrey #d3d3d3 silver #c0c0c0"
        + " dimgray #696969 gainsboro #dcdcdc whitesmoke #f5f5f5 orange #ffa500 darkorange #ff8c00 orangered #ff4500 purple #800080 pink #ffc0cb brown #a52a2a"
        + " gold #ffd700 navy #000080 teal #008080 olive #808000 maroon #800000 darkblue #00008b lightblue #add8e6 skyblue #87ceeb steelblue #4682b4"
        + " dodgerblue #1e90ff royalblue #4169e1 cornflowerblue #6495ed darkgreen #006400 lightgreen #90ee90 forestgreen #228b22 seagreen #2e8b57"
        + " darkred #8b0000 crimson #dc143c firebrick #b22222 tomato #ff6347 coral #ff7f50 salmon #fa8072 khaki #f0e68c beige #f5f5dc ivory #fffff0"
        + " indigo #4b0082 violet #ee82ee lightyellow #ffffe0 lightcyan #e0ffff aliceblue #f0f8ff snow #fffafa linen #faf0e6 tan #d2b48c chocolate #d2691e ";

    static String hex(String name) {
        var at = LIST.indexOf(" " + name + " #");
        return at < 0 ? null : LIST.substring(at + name.length() + 2, at + name.length() + 9);
    }
}
