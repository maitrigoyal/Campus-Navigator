package com.campusquest.ui;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import com.campusquest.Graph;
import com.campusquest.HistoryFavoritesSystem;


public class LandingView {

    private final Stage stage;       
    private final Graph graph;       
    private final HistoryFavoritesSystem hfs; 

    public LandingView(Stage stage, Graph graph, HistoryFavoritesSystem hfs) {
        this.stage = stage;
        this.graph = graph;
        this.hfs = hfs;
    }

    
    public Scene buildScene() {
        StackPane root = new StackPane();
        root.getStyleClass().add("landing-root");

    
        Pane decorLayer = buildDecorLayer();

        VBox content = new VBox(18); 
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(500);

        Label icon = new Label("🏫");
        icon.setStyle("-fx-font-size: 64px;");
        
        DropShadow iconGlow = new DropShadow(30, Color.web("#6c63ff"));
        icon.setEffect(iconGlow);

        Label title = new Label("CampusQuest");
        title.getStyleClass().add("title-label");

        Label subtitle = new Label("Smart Campus Navigation System");
        subtitle.getStyleClass().add("subtitle-label");

        Label tagline = new Label("Find the fastest path between any two locations on campus");
        tagline.getStyleClass().add("landing-tagline");
        tagline.setWrapText(true);
        tagline.setTextAlignment(TextAlignment.CENTER);

        HBox stats = buildStatsRow();

        Separator sep = new Separator();
        sep.setMaxWidth(280);

        Button startBtn = new Button("🗺  Start Navigating");
        startBtn.getStyleClass().add("btn-primary");
        
        startBtn.setOnAction(e -> launchMapView());

        ScaleTransition pulse = new ScaleTransition(Duration.millis(1200), startBtn);
        pulse.setFromX(1.0); pulse.setToX(1.04);
        pulse.setFromY(1.0); pulse.setToY(1.04);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        content.getChildren().addAll(icon, title, subtitle, tagline, stats, sep, startBtn);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), content);
        fadeIn.setFromValue(0); fadeIn.setToValue(1);
        fadeIn.play();

        root.getChildren().addAll(decorLayer, content);

        Scene scene = new Scene(root, 860, 600);
        
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        return scene;
    }

    private Pane buildDecorLayer() {
        Pane pane = new Pane();
        pane.setMouseTransparent(true);

        double[][] circles = {
            {-60, 100, 220, 0.12},
            {700, -40, 280, 0.09},
            {300, 480, 180, 0.08},
            {600, 350, 140, 0.07},
            {80,  420, 120, 0.06},
        };

        for (double[] c : circles) {
            Circle circle = new Circle(c[2] / 2);
            circle.setLayoutX(c[0] + c[2] / 2);
            circle.setLayoutY(c[1] + c[2] / 2);
            circle.setFill(Color.web("#6c63ff", c[3]));
            circle.setStroke(Color.web("#6c63ff", c[3] * 2));
            circle.setStrokeWidth(1.5);

            // Gentle pulse
            ScaleTransition sc = new ScaleTransition(
                Duration.millis(3000 + (int)(Math.random() * 2000)), circle);
            sc.setFromX(1.0); sc.setToX(1.15);
            sc.setFromY(1.0); sc.setToY(1.15);
            sc.setAutoReverse(true);
            sc.setCycleCount(Animation.INDEFINITE);
            sc.play();

            pane.getChildren().add(circle);
        }
        return pane;
    }

    // ── Small statistics strip ──────────────────────────────────────────────
    private HBox buildStatsRow() {
        HBox row = new HBox(30);
        row.setAlignment(Pos.CENTER);

        int locCount = graph.getAllLocations().size();
        int edgeCount = graph.getAllEdges().size();

        row.getChildren().addAll(
            statBox("📍", String.valueOf(locCount), "Locations"),
            statBox("🔗", String.valueOf(edgeCount), "Connections"),
            statBox("⚡", "Dijkstra", "Algorithm")
        );
        return row;
    }

    private VBox statBox(String emoji, String value, String label) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("glass-panel");
        box.setStyle("-fx-padding: 10 18 10 18; -fx-min-width: 90;");

        Label e = new Label(emoji);
        e.setStyle("-fx-font-size: 20px;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #6c63ff;");
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 11px; -fx-text-fill: #707090;");

        box.getChildren().addAll(e, v, l);
        return box;
    }

    // ── Transition to Map ───────────────────────────────────────────────────
    private void launchMapView() {
        MapView mapView = new MapView(stage, graph, hfs);
        Scene mapScene = mapView.buildScene();

        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), stage.getScene().getRoot());
        fadeOut.setFromValue(1); fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            stage.setScene(mapScene);
            stage.setMaximized(true);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(400), mapScene.getRoot());
            fadeIn.setFromValue(0); fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();
    }
}
