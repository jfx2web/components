package lookcheck;

import java.util.List;
import java.util.function.BiConsumer;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.chart.*;

/** The charts of luvmlfx's GraphicsCharts, with the same data, at 320 x 240 and without animation. */
interface ChartSpecimens {
    String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May"};

    static XYChart.Series<String, Number> months(String name, int... values) {
        var series = new XYChart.Series<String, Number>();
        series.setName(name);
        for (var i = 0; i < values.length; i++) series.getData().add(new XYChart.Data<>(MONTHS[i], values[i]));
        return series;
    }

    static XYChart.Series<Number, Number> points(String name, double... xy) {
        var series = new XYChart.Series<Number, Number>();
        series.setName(name);
        for (var i = 0; i < xy.length; i += 2) series.getData().add(new XYChart.Data<>(xy[i], xy[i + 1]));
        return series;
    }

    static XYChart.Series<Number, Number> bubbles(String name, double... xyr) {
        var series = new XYChart.Series<Number, Number>();
        series.setName(name);
        for (var i = 0; i < xyr.length; i += 3) series.getData().add(new XYChart.Data<>(xyr[i], xyr[i + 1], xyr[i + 2]));
        return series;
    }

    static <C extends Chart> C sized(C chart, String title) {
        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setMinSize(320, 240);
        chart.setPrefSize(320, 240);
        chart.setMaxSize(320, 240);
        return chart;
    }

    static <X, Y> XYChart<X, Y> filled(XYChart<X, Y> chart, String title, List<XYChart.Series<X, Y>> series) {
        chart.getXAxis().setAnimated(false);
        chart.getYAxis().setAnimated(false);
        sized(chart, title);
        chart.getData().addAll(series);
        return chart;
    }

    static void add(BiConsumer<String, Node> add) {
        add.accept("line-chart", filled(new LineChart<>(new CategoryAxis(), new NumberAxis()), "Line",
            List.of(months("Sales", 23, 35, 30, 48, 41), months("Costs", 12, 18, 25, 22, 30))));
        add.accept("area-chart", filled(new AreaChart<>(new NumberAxis(), new NumberAxis()), "Area",
            List.of(points("North", 1, 4, 2, 9, 3, 7, 4, 12, 5, 10, 6, 15), points("South", 1, 2, 2, 3, 3, 6, 4, 5, 5, 8, 6, 7))));
        var x = new CategoryAxis();
        x.setLabel("Month");
        var y = new NumberAxis();
        y.setLabel("Amount");
        add.accept("bar-chart", filled(new BarChart<>(x, y), "Bar", List.of(months("2025", 120, 180, -60, 90), months("2026", 150, 90, 70, 200))));
        var pie = new PieChart(FXCollections.observableArrayList(new PieChart.Data("Apples", 40), new PieChart.Data("Pears", 25),
            new PieChart.Data("Plums", 20), new PieChart.Data("Figs", 15)));
        add.accept("pie-chart", sized(pie, "Pie"));
        add.accept("scatter-chart", filled(new ScatterChart<>(new NumberAxis(), new NumberAxis()), "Scatter", List.of(
            points("A", 10, 20, 25, 35, 40, 30, 55, 60), points("B", 15, 50, 30, 62, 45, 48, 60, 25), points("C", 12, 8, 33, 15, 50, 12, 65, 40))));
        add.accept("bubble-chart", filled(new BubbleChart<>(new NumberAxis(0, 10, 2), new NumberAxis(0, 10, 2)), "Bubble",
            List.of(bubbles("One", 2, 3, 0.8, 5, 7, 1.2, 8, 4, 0.5), bubbles("Two", 3, 7, 0.6, 6, 3, 1, 8, 8, 0.9))));
    }
}
