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

/**
 * LandingView is the FIRST SCREEN the user sees.
 * It's like the "Welcome" page of a website.
 */
public class LandingView {

    private final Stage stage;       // The main window
    private final Graph graph;       // Our campus data
    private final HistoryFavoritesSystem hfs; // Persistence system

    public LandingView(Stage stage, Graph graph, HistoryFavoritesSystem hfs) {
        this.stage = stage;
        this.graph = graph;
        this.hfs = hfs;
    }

    /**
     * This method builds the whole UI for this screen and returns it as a 'Scene'.
     */
    public Scene buildScene() {
        // ── Root stack (canvas background + content overlay) ──────────────
        // A StackPane allows us to layer things on top of each other.
        StackPane root = new StackPane();
        root.getStyleClass().add("landing-root");

        // Background decorative circles
        Pane decorLayer = buildDecorLayer();

        // ── Centre content VBox ────────────────────────────────────────────
        // A VBox stacks elements vertically (one after another).
        VBox content = new VBox(18); // 18 is the spacing between elements
        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(500);

        // Icon / emoji at the top
        Label icon = new Label("🏫");
        icon.setStyle("-fx-font-size: 64px;");
        
        // Let's make the building glow!
        DropShadow iconGlow = new DropShadow(30, Color.web("#6c63ff"));
        icon.setEffect(iconGlow);

        // Name of the app
        Label title = new Label("CampusQuest");
        title.getStyleClass().add("title-label");

        Label subtitle = new Label("Smart Campus Navigation System");
        subtitle.getStyleClass().add("subtitle-label");

        Label tagline = new Label("Find the fastest path between any two locations on campus");
        tagline.getStyleClass().add("landing-tagline");
        tagline.setWrapText(true);
        tagline.setTextAlignment(TextAlignment.CENTER);

        // Small boxes showing the number of locations/connections
        HBox stats = buildStatsRow();

        // A thin line to separate text from the button
        Separator sep = new Separator();
        sep.setMaxWidth(280);

        // THE MAIN BUTTON: "Start Navigating"
        Button startBtn = new Button("🗺  Start Navigating");
        startBtn.getStyleClass().add("btn-primary");
        
        // This is what happens when someone clicks the button
        startBtn.setOnAction(e -> launchMapView());

        // Make the button pulse slightly so it looks 'alive'
        ScaleTransition pulse = new ScaleTransition(Duration.millis(1200), startBtn);
        pulse.setFromX(1.0); pulse.setToX(1.04);
        pulse.setFromY(1.0); pulse.setToY(1.04);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();

        // Add everything to the vertical stack
        content.getChildren().addAll(icon, title, subtitle, tagline, stats, sep, startBtn);

        // Make the whole screen fade in smoothly when it opens
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), content);
        fadeIn.setFromValue(0); fadeIn.setToValue(1);
        fadeIn.play();

        root.getChildren().addAll(decorLayer, content);

        // Create the Scene with a specific width/height
        Scene scene = new Scene(root, 860, 600);
        
        // Apply our custom CSS styles (like colors and rounded corners)
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        return scene;
    }

    // ── Animated background circles ────────────────────────────────────────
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
