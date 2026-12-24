package luvmlfx;

public enum FontWeight {
    THIN(100), EXTRA_LIGHT(200), LIGHT(300), NORMAL(400), MEDIUM(500), SEMI_BOLD(600), BOLD(700), EXTRA_BOLD(800), BLACK(900);

    final int weight;

    FontWeight(int weight) { this.weight = weight; }

    public int getWeight() { return weight; }
}
