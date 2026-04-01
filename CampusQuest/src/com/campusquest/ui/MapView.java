package com.campusquest.ui;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;

import com.campusquest.*;
import java.util.*;

/**
 * MapView is the "Main" screen where the actual magic happens.
 * It contains the interactive map, the sidebars, and the pathfinding controls.
 * 
 * Think of this as the "Dashboard".
 */
public class MapView {

    // --- Design Constants ---
    // These colors and sizes define how the app looks (Dark Glassmorphism)
    private static final int   NODE_RADIUS   = 14;              // Size of the building dots
    private static final Color BG_COLOR      = Color.web("#0d0d1a"); // Deep navy background
    private static final Color NODE_COLOR    = Color.web("#6c63ff"); // Purple for buildings
    private static final Color PATH_COLOR    = Color.web("#38ef7d"); // Bright green for the route
    private static final Color LABEL_COLOR   = Color.web("#c0c0e0"); // Soft white for text


    // Scale factor to map data coords → canvas pixels
    // Data X range: 100–700, Y range: 200–550 → we'll use a 700×500 canvas
    private static final double SCALE_X = 1.0;
    private static final double SCALE_Y = 1.0;
    private static final double OFFSET_X = 20;
    private static final double OFFSET_Y = 20;

    private final Stage stage;
    private final Graph graph;
    private final HistoryFavoritesSystem hfs;

    // UI refs
    private Canvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;
    private Label distanceLabel;
    private ListView<String> historyList;
    private ListView<String> favoritesList;

    // State
    private Location hoveredLocation = null;
    private Location selectedLocation = null;
    private List<Location> currentPath = new ArrayList<>();
    private int pathDistance = 0;
    private Popup infoPopup = null;

    // Map: locationId → ComboBox display string (and reverse)
    private List<Location> locationList;

    public MapView(Stage stage, Graph graph, HistoryFavoritesSystem hfs) {
        this.stage = stage;
        this.graph = graph;
        this.hfs = hfs;
        this.locationList = new ArrayList<>(graph.getAllLocations());
        // Sort alphabetically for comfortable UX
        locationList.sort(Comparator.comparing(Location::getName));
    }

    // ── Build Scene ─────────────────────────────────────────────────────────
    public Scene buildScene() {
        BorderPane root = new BorderPane();

        // Header
        root.setTop(buildHeader());

        // Left sidebar (History + Favorites)
        root.setLeft(buildLeftSidebar());

        // Right panel (path selector)
        root.setRight(buildRightPanel());

        // Canvas map (centre)
        root.setCenter(buildMapPane());

        // Status bar
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1100, 680);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        // Initial render
        drawMap();
        refreshHistory();
        refreshFavorites();

        return scene;
    }

    // ── Header ──────────────────────────────────────────────────────────────
    private Node buildHeader() {
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
            "-fx-background-color: rgba(13,13,40,0.92);" +
            "-fx-border-color: rgba(108,99,255,0.25);" +
            "-fx-border-width: 0 0 1 0;" +
            "-fx-padding: 10 18 10 18;"
        );

        Button backBtn = new Button("← Landing");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setOnAction(e -> goBackToLanding());

        Label title = new Label("🏫  CampusQuest  —  Campus Map");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label hint = new Label("Click a node to view info  ·  Use panel to find shortest path");
        hint.setStyle("-fx-font-size: 12px; -fx-text-fill: #505070;");

        header.getChildren().addAll(backBtn, title, spacer, hint);
        return header;
    }

    // ── Left Sidebar ─────────────────────────────────────────────────────────
    private Node buildLeftSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("side-panel");
        sidebar.setPrefWidth(210);

        // History section
        Label histTitle = new Label("🕐  Recent Visits");
        histTitle.getStyleClass().add("section-title");

        historyList = new ListView<>();
        historyList.setPrefHeight(160);
        historyList.setPlaceholder(new Label("No history yet"));
        historyList.getStyleClass().add("list-view");

        historyList.setOnMouseClicked(e -> {
            String selected = historyList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Location loc = findLocationByName(selected);
                if (loc != null) selectLocation(loc);
            }
        });

        Separator sep = new Separator();

        // Favorites section
        Label favTitle = new Label("⭐  Favourites");
        favTitle.getStyleClass().add("section-title");

        favoritesList = new ListView<>();
        favoritesList.setPrefHeight(160);
        favoritesList.setPlaceholder(new Label("No favourites yet"));
        favoritesList.getStyleClass().add("list-view");

        favoritesList.setOnMouseClicked(e -> {
            String selected = favoritesList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String displayName = selected.replace("⭐ ", "");
                Location loc = findLocationByName(displayName);
                if (loc != null) selectLocation(loc);
            }
        });

        // Clear buttons
        Button clearHistory = new Button("Clear History");
        clearHistory.getStyleClass().add("btn-secondary");
        clearHistory.setMaxWidth(Double.MAX_VALUE);
        clearHistory.setOnAction(e -> {
            // We can't clear from HistoryFavoritesSystem (no clearAll), so just refresh UI
            historyList.getItems().clear();
            setStatus("History cleared from view.");
        });

        sidebar.getChildren().addAll(
            histTitle, historyList,
            sep,
            favTitle, favoritesList,
            clearHistory
        );
        return sidebar;
    }

    // ── Right Panel ───────────────────────────────────────────────────────────
    private Node buildRightPanel() {
        VBox panel = new VBox(10);
        panel.getStyleClass().add("side-panel");
        panel.setStyle(
            "-fx-background-color: rgba(13,13,40,0.85);" +
            "-fx-border-color: rgba(108,99,255,0.2);" +
            "-fx-border-width: 0 0 0 1;" +
            "-fx-padding: 16 14 16 14;" +
            "-fx-min-width: 210; -fx-max-width: 210;"
        );

        Label routeTitle = new Label("🗺  Find Shortest Path");
        routeTitle.getStyleClass().add("section-title");
        routeTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #c0c0ff;");

        // From
        Label fromLbl = new Label("From:");
        fromLbl.getStyleClass().add("label");
        fromLbl.setStyle("-fx-font-size:12px; -fx-text-fill:#a0a0c0;");

        ComboBox<String> fromBox = new ComboBox<>();
        fromBox.getStyleClass().add("combo-box");
        fromBox.setMaxWidth(Double.MAX_VALUE);
        fromBox.setPromptText("Select start...");
        locationList.forEach(l -> fromBox.getItems().add(l.getName()));

        // To
        Label toLbl = new Label("To:");
        toLbl.getStyleClass().add("label");
        toLbl.setStyle("-fx-font-size:12px; -fx-text-fill:#a0a0c0;");

        ComboBox<String> toBox = new ComboBox<>();
        toBox.getStyleClass().add("combo-box");
        toBox.setMaxWidth(Double.MAX_VALUE);
        toBox.setPromptText("Select destination...");
        locationList.forEach(l -> toBox.getItems().add(l.getName()));

        // Find Path button
        Button findBtn = new Button("⚡  Find Path");
        findBtn.getStyleClass().add("btn-find-path");
        findBtn.setMaxWidth(Double.MAX_VALUE);

        // Distance label
        distanceLabel = new Label();
        distanceLabel.getStyleClass().add("distance-label");
        distanceLabel.setMaxWidth(Double.MAX_VALUE);
        distanceLabel.setAlignment(Pos.CENTER);
        distanceLabel.setVisible(false);

        // Route steps list
        Label routeStepsTitle = new Label("Route Steps:");
        routeStepsTitle.setStyle("-fx-font-size:12px; -fx-text-fill:#a0a0c0;");

        ListView<String> routeSteps = new ListView<>();
        routeSteps.getStyleClass().add("list-view");
        routeSteps.setPrefHeight(180);
        routeSteps.setPlaceholder(new Label("No route yet"));

        // Separator & all-locations search
        Separator sep2 = new Separator();
        Label searchTitle = new Label("🔍  All Locations");
        searchTitle.getStyleClass().add("section-title");

        ListView<String> allLocs = new ListView<>();
        allLocs.getStyleClass().add("list-view");
        locationList.forEach(l -> allLocs.getItems().add(l.getName()));
        allLocs.setPrefHeight(130);
        allLocs.setOnMouseClicked(e -> {
            String sel = allLocs.getSelectionModel().getSelectedItem();
            if (sel != null) {
                Location loc = findLocationByName(sel);
                if (loc != null) selectLocation(loc);
            }
        });

        // Find path handler
        findBtn.setOnAction(e -> {
            String fromName = fromBox.getValue();
            String toName   = toBox.getValue();
            if (fromName == null || toName == null) {
                setStatus("⚠  Please select both start and destination.");
                return;
            }
            Location from = findLocationByName(fromName);
            Location to   = findLocationByName(toName);
            if (from == null || to == null) return;

            if (from.getId().equals(to.getId())) {
                setStatus("⚠  Start and destination are the same location.");
                return;
            }

            Graph.PathResult result = graph.findShortestPath(from.getId(), to.getId());
            if (result == null) {
                currentPath.clear();
                pathDistance = 0;
                distanceLabel.setText("No path found between these locations.");
                distanceLabel.setVisible(true);
                setStatus("No path found between " + fromName + " → " + toName);
            } else {
                currentPath = result.path;
                pathDistance = result.totalDistance;

                distanceLabel.setText("📏  Total distance: " + pathDistance + " m  (" + currentPath.size() + " stops)");
                distanceLabel.setVisible(true);

                routeSteps.getItems().clear();
                for (int i = 0; i < currentPath.size(); i++) {
                    routeSteps.getItems().add((i + 1) + ".  " + currentPath.get(i).getName());
                }

                // Add source to history
                hfs.addToHistory(from.getId());
                hfs.addToHistory(to.getId());
                refreshHistory();

                setStatus("✅  Path found: " + fromName + " → " + toName + "  (" + pathDistance + " m)");
            }
            drawMap();
        });

        panel.getChildren().addAll(
            routeTitle, fromLbl, fromBox, toLbl, toBox,
            findBtn, distanceLabel, routeStepsTitle, routeSteps,
            sep2, searchTitle, allLocs
        );

        ScrollPane scroll = new ScrollPane(panel);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        scroll.setPrefWidth(220);
        return scroll;
    }

    // ── Canvas Map Pane ───────────────────────────────────────────────────────
    private Node buildMapPane() {
        canvas = new Canvas(740, 580);
        gc = canvas.getGraphicsContext2D();

        // Mouse move for hover
        canvas.setOnMouseMoved(e -> {
            Location prev = hoveredLocation;
            hoveredLocation = getLocationAt(e.getX(), e.getY());
            if (hoveredLocation != prev) {
                drawMap();
                if (hoveredLocation != null) {
                    canvas.setCursor(javafx.scene.Cursor.HAND);
                    setStatus("📍  " + hoveredLocation.getName() + "  ·  " + hoveredLocation.getType()
                              + "  ·  Capacity: " + hoveredLocation.getCapacity());
                } else {
                    canvas.setCursor(javafx.scene.Cursor.DEFAULT);
                    setStatus("Click a node to view details");
                }
            }
        });

        // Mouse click
        canvas.setOnMouseClicked(e -> {
            Location loc = getLocationAt(e.getX(), e.getY());
            if (loc != null) {
                selectLocation(loc);
            } else {
                // Click on empty space: dismiss popup & deselect path
                closeInfoPopup();
                selectedLocation = null;
                drawMap();
            }
        });

        StackPane wrapper = new StackPane(canvas);
        wrapper.setStyle("-fx-background-color: #0d0d1a;");
        return wrapper;
    }

    // ── Status Bar ──────────────────────────────────────────────────────────
    private Node buildStatusBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("status-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Welcome to CampusQuest! Click a node or find a path.");
        statusLabel.getStyleClass().add("status-label");

        bar.getChildren().add(statusLabel);
        return bar;
    }

    /**
     * drawMap() is called many times (like a video game loop).
     * It clears the canvas and redraws everything from scratch.
     */
    private void drawMap() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        gc.clearRect(0, 0, w, h); // Wipe the old drawings

        // 1. Draw the grid and background
        drawGrid(w, h);

        // 2. Draw the normal paths (edges) between buildings
        drawEdges();

        // 3. If a path was found, highlight it in green!
        if (!currentPath.isEmpty()) {
            drawPath();
        }

        // 4. Draw the building dots (nodes) on top
        drawNodes();
    }

    private void drawGrid(double w, double h) {
        gc.setStroke(GRID_COLOR);
        gc.setLineWidth(0.5);
        gc.setLineDashes(4, 8);
        for (double x = 0; x < w; x += 60) {
            gc.strokeLine(x, 0, x, h);
        }
        for (double y = 0; y < h; y += 60) {
            gc.strokeLine(0, y, w, y);
        }
        gc.setLineDashes(null);
    }

    private void drawEdges() {
        gc.setStroke(EDGE_COLOR);
        gc.setLineWidth(2);
        for (Graph.EdgeData edge : graph.getAllEdges()) {
            Location src  = graph.getLocation(edge.source);
            Location dest = graph.getLocation(edge.target);
            if (src == null || dest == null) continue;

            double x1 = canvasX(src);
            double y1 = canvasY(src);
            double x2 = canvasX(dest);
            double y2 = canvasY(dest);

            gc.setStroke(EDGE_COLOR);
            gc.setLineWidth(2);
            gc.strokeLine(x1, y1, x2, y2);

            // Distance label at midpoint
            double mx = (x1 + x2) / 2;
            double my = (y1 + y2) / 2;
            gc.setFill(Color.web("#404060"));
            gc.setFont(Font.font("Segoe UI", 10));
            gc.fillText(edge.distance + "m", mx + 4, my - 3);
        }
    }

    private void drawPath() {
        gc.setStroke(PATH_COLOR);
        gc.setLineWidth(5);
        gc.setLineDashes(null);

        // Glow effect via multiple strokes
        for (int i = 0; i < currentPath.size() - 1; i++) {
            Location a = currentPath.get(i);
            Location b = currentPath.get(i + 1);

            double x1 = canvasX(a), y1 = canvasY(a);
            double x2 = canvasX(b), y2 = canvasY(b);

            // Outer glow
            gc.setStroke(Color.web("#38ef7d", 0.25));
            gc.setLineWidth(14);
            gc.strokeLine(x1, y1, x2, y2);

            // Inner bright line
            gc.setStroke(PATH_COLOR);
            gc.setLineWidth(4);
            gc.strokeLine(x1, y1, x2, y2);
        }
    }

    private void drawNodes() {
        Collection<Location> locations = graph.getAllLocations();
        Set<String> pathIds = new HashSet<>();
        for (Location l : currentPath) pathIds.add(l.getId());

        for (Location loc : locations) {
            double cx = canvasX(loc);
            double cy = canvasY(loc);
            boolean isHovered  = loc.equals(hoveredLocation);
            boolean isSelected = loc.equals(selectedLocation);
            boolean isOnPath   = pathIds.contains(loc.getId());
            boolean isStart    = !currentPath.isEmpty() && currentPath.get(0).getId().equals(loc.getId());
            boolean isEnd      = currentPath.size() > 1 && currentPath.get(currentPath.size() - 1).getId().equals(loc.getId());

            Color fillColor;
            if (isStart) fillColor = Color.web("#3dd68c");
            else if (isEnd) fillColor = Color.web("#ef4444");
            else if (isOnPath) fillColor = Color.web("#a8ff78");
            else if (isSelected) fillColor = SELECTED_COLOR;
            else if (isHovered) fillColor = NODE_HOVER;
            else fillColor = NODE_COLOR;

            double r = isHovered || isSelected ? NODE_RADIUS + 3 : NODE_RADIUS;

            // Outer glow
            RadialGradient glow = new RadialGradient(0, 0, 0.5, 0.5, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, fillColor.deriveColor(0, 1, 1, 0.3)),
                new Stop(1, Color.TRANSPARENT));
            gc.setFill(glow);
            gc.fillOval(cx - r * 2, cy - r * 2, r * 4, r * 4);

            // Ring
            gc.setFill(fillColor.deriveColor(0, 1, 0.4, 1));
            gc.fillOval(cx - r, cy - r, r * 2, r * 2);

            // Inner bright dot
            gc.setFill(fillColor);
            gc.fillOval(cx - r * 0.6, cy - r * 0.6, r * 1.2, r * 1.2);

            // Node label
            gc.setFill(LABEL_COLOR);
            gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 11));
            String name = loc.getName();
            // Abbreviate long names
            if (name.length() > 14) name = name.substring(0, 12) + "…";
            gc.fillText(name, cx - r, cy + r + 14);

            // Type icon above node
            gc.setFont(Font.font(10));
            gc.setFill(Color.web("#6c63ff", 0.7));
            gc.fillText(typeIcon(loc.getType()), cx - 6, cy - r - 4);
        }
    }

    // ── Info Card Popup ──────────────────────────────────────────────────────
    private void selectLocation(Location loc) {
        selectedLocation = loc;
        hfs.addToHistory(loc.getId());
        refreshHistory();
        drawMap();
        showInfoPopup(loc);
        setStatus("📍  " + loc.getName() + "  ·  " + loc.getTimings() + "  ·  Cap: " + loc.getCapacity());
    }

    private void showInfoPopup(Location loc) {
        closeInfoPopup();

        VBox card = new VBox(8);
        card.getStyleClass().add("info-card");
        card.setMaxWidth(280);

        // Header row
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        Label iconLbl = new Label(typeIcon(loc.getType()));
        iconLbl.setStyle("-fx-font-size: 22px;");
        VBox nameBox = new VBox(2);
        Label nameLbl = new Label(loc.getName());
        nameLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label typeLbl = new Label(loc.getType());
        typeLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #6c63ff;");
        nameBox.getChildren().addAll(nameLbl, typeLbl);
        header.getChildren().addAll(iconLbl, nameBox);

        Separator sep = new Separator();

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(6);
        addInfoRow(grid, 0, "🕐 Timings",  loc.getTimings());
        addInfoRow(grid, 1, "👥 Capacity", String.valueOf(loc.getCapacity()) + " people");
        addInfoRow(grid, 2, "📞 Contact",  loc.getContact());

        // Favourite toggle
        boolean isFav = hfs.getFavorites().contains(loc.getId());
        Button favBtn = new Button(isFav ? "⭐  Remove Favourite" : "☆  Add to Favourites");
        favBtn.getStyleClass().add(isFav ? "btn-secondary" : "btn-find-path");
        favBtn.setStyle(favBtn.getStyle() + "-fx-font-size:12px; -fx-padding: 7 14 7 14;");
        favBtn.setMaxWidth(Double.MAX_VALUE);
        favBtn.setOnAction(e -> {
            if (hfs.getFavorites().contains(loc.getId())) {
                hfs.removeFavorite(loc.getId());
            } else {
                hfs.addFavorite(loc.getId());
            }
            refreshFavorites();
            closeInfoPopup();
            showInfoPopup(loc);
        });

        Button closeBtn = new Button("✕  Close");
        closeBtn.getStyleClass().add("btn-secondary");
        closeBtn.setMaxWidth(Double.MAX_VALUE);
        closeBtn.setOnAction(e -> {
            closeInfoPopup();
            selectedLocation = null;
            drawMap();
        });

        card.getChildren().addAll(header, sep, grid, favBtn, closeBtn);

        infoPopup = new Popup();
        infoPopup.setAutoHide(false);
        infoPopup.getContent().add(card);

        // Position near top-right area of the window
        infoPopup.show(stage, stage.getX() + stage.getWidth() - 340, stage.getY() + 90);

        // Fade in the card
        FadeTransition ft = new FadeTransition(Duration.millis(200), card);
        ft.setFromValue(0); ft.setToValue(1);
        ft.play();
    }

    private void addInfoRow(GridPane grid, int row, String key, String value) {
        Label k = new Label(key);
        k.setStyle("-fx-font-size: 11px; -fx-text-fill: #707090;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 12px; -fx-text-fill: #d0d0f0; -fx-wrap-text: true;");
        v.setMaxWidth(160);
        grid.add(k, 0, row);
        grid.add(v, 1, row);
    }

    private void closeInfoPopup() {
        if (infoPopup != null) {
            infoPopup.hide();
            infoPopup = null;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private double canvasX(Location loc) {
        return OFFSET_X + loc.getX() * SCALE_X;
    }

    private double canvasY(Location loc) {
        return OFFSET_Y + loc.getY() * SCALE_Y;
    }

    private Location getLocationAt(double mx, double my) {
        for (Location loc : graph.getAllLocations()) {
            double cx = canvasX(loc);
            double cy = canvasY(loc);
            double dx = mx - cx;
            double dy = my - cy;
            if (Math.sqrt(dx * dx + dy * dy) <= NODE_RADIUS + 6) {
                return loc;
            }
        }
        return null;
    }

    private Location findLocationByName(String name) {
        for (Location loc : graph.getAllLocations()) {
            if (loc.getName().equalsIgnoreCase(name)) return loc;
        }
        return null;
    }

    private String typeIcon(String type) {
        if (type == null) return "📍";
        switch (type.toLowerCase()) {
            case "entrance":      return "🚪";
            case "admin":         return "🏢";
            case "academic":      return "📚";
            case "food":          return "🍽";
            case "event":         return "🎭";
            case "recreation":    return "⚽";
            case "accommodation": return "🏠";
            default:              return "📍";
        }
    }

    private void refreshHistory() {
        if (historyList == null) return;
        historyList.getItems().clear();
        for (String id : hfs.getHistory()) {
            Location loc = graph.getLocation(id);
            if (loc != null) historyList.getItems().add(loc.getName());
        }
    }

    private void refreshFavorites() {
        if (favoritesList == null) return;
        favoritesList.getItems().clear();
        for (String id : hfs.getFavorites()) {
            Location loc = graph.getLocation(id);
            if (loc != null) favoritesList.getItems().add("⭐ " + loc.getName());
        }
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }

    private void goBackToLanding() {
        closeInfoPopup();
        LandingView landing = new LandingView(stage, graph, hfs);
        Scene sc = landing.buildScene();
        stage.setScene(sc);
        stage.setMaximized(false);
        stage.setWidth(860);
        stage.setHeight(600);
        stage.centerOnScreen();
    }
}
