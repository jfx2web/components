package jfx2web.demo;

import javafx.scene.chart.AreaChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.Chart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.StackedAreaChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;

import javafx.collections.FXCollections;
import jfx2web.*;

/** The six charts that look-check also draws with JavaFX (the same data there), and the two stacked ones. */
final class GraphicsCharts {
    private GraphicsCharts() {}

    static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May"};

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

    static <C extends Chart> C sized(C chart, String id, String title) {
        chart.setId(id);
        chart.setTitle(title);
        chart.setAnimated(false);
        chart.setPrefSize(320, 240);
        return chart;
    }

    static LineChart<String, Number> line() {
        var chart = sized(new LineChart<>(new CategoryAxis(), new NumberAxis()), "line-chart", "Line");
        chart.getData().add(months("Sales", 23, 35, 30, 48, 41));
        chart.getData().add(months("Costs", 12, 18, 25, 22, 30));
        return chart;
    }

    static AreaChart<Number, Number> area() {
        var chart = sized(new AreaChart<>(new NumberAxis(), new NumberAxis()), "area-chart", "Area");
        chart.getData().add(points("North", 1, 4, 2, 9, 3, 7, 4, 12, 5, 10, 6, 15));
        chart.getData().add(points("South", 1, 2, 2, 3, 3, 6, 4, 5, 5, 8, 6, 7));
        return chart;
    }

    static BarChart<String, Number> bar() {
        var x = new CategoryAxis();
        x.setLabel("Month");
        var y = new NumberAxis();
        y.setLabel("Amount");
        var chart = sized(new BarChart<>(x, y), "bar-chart", "Bar");
        chart.getData().add(months("2025", 120, 180, -60, 90));
        chart.getData().add(months("2026", 150, 90, 70, 200));
        return chart;
    }

    static PieChart pie() {
        var chart = new PieChart(FXCollections.observableArrayList(
            new PieChart.Data("Apples", 40), new PieChart.Data("Pears", 25), new PieChart.Data("Plums", 20), new PieChart.Data("Figs", 15)));
        return sized(chart, "pie-chart", "Pie");
    }

    static ScatterChart<Number, Number> scatter() {
        var chart = sized(new ScatterChart<>(new NumberAxis(), new NumberAxis()), "scatter-chart", "Scatter");
        chart.getData().add(points("A", 10, 20, 25, 35, 40, 30, 55, 60));
        chart.getData().add(points("B", 15, 50, 30, 62, 45, 48, 60, 25));
        chart.getData().add(points("C", 12, 8, 33, 15, 50, 12, 65, 40));
        return chart;
    }

    static BubbleChart<Number, Number> bubble() {
        var chart = sized(new BubbleChart<>(new NumberAxis(0, 10, 2), new NumberAxis(0, 10, 2)), "bubble-chart", "Bubble");
        var first = new XYChart.Series<Number, Number>();
        first.setName("One");
        first.getData().addAll(new XYChart.Data<>(2, 3, 0.8), new XYChart.Data<>(5, 7, 1.2), new XYChart.Data<>(8, 4, 0.5));
        var second = new XYChart.Series<Number, Number>();
        second.setName("Two");
        second.getData().addAll(new XYChart.Data<>(3, 7, 0.6), new XYChart.Data<>(6, 3, 1), new XYChart.Data<>(8, 8, 0.9));
        chart.getData().add(first);
        chart.getData().add(second);
        return chart;
    }

    static StackedAreaChart<String, Number> stackedArea() {
        var chart = sized(new StackedAreaChart<>(new CategoryAxis(), new NumberAxis()), "stacked-area", "Stacked area");
        chart.getData().add(months("First", 10, 20, 15, 30, 25));
        chart.getData().add(months("Second", 5, 10, 20, 10, 15));
        return chart;
    }

    /** Horizontal bars. */
    static StackedBarChart<Number, String> stackedBar() {
        var chart = sized(new StackedBarChart<>(new NumberAxis(), new CategoryAxis()), "stacked-bar", "Stacked bar");
        for (var k = 1; k <= 2; k++) {
            var series = new XYChart.Series<Number, String>();
            series.setName("Part " + k);
            for (var i = 0; i < 3; i++) series.getData().add(new XYChart.Data<>(10 * k + i * 5, MONTHS[i]));
            chart.getData().add(series);
        }
        return chart;
    }
}
