package com.campusquest.ui;

import javafx.application.Application;
import javafx.stage.Stage;

import com.campusquest.*;
import java.io.*;

/**
 * CampusNavigatorApp is the 'Entry Point' of our application.
 * In a JavaFX application, we extend 'Application' and override its methods.
 * 
 * Think of this as the "Brain" that starts everything up.
 */
public class CampusNavigatorApp extends Application {

    // These are the core data structures that hold our campus information.
    private Graph graph;
    private HistoryFavoritesSystem hfs;

    /**
     * init() runs FIRST, before the window even opens.
     * We use this to load our data from text files into memory.
     */
    @Override
    public void init() {
        // Load all data before the UI starts
        graph = new Graph();
        SearchSystem searchSystem = new SearchSystem();
        hfs = new HistoryFavoritesSystem();

        loadData(graph, searchSystem);
        System.out.println("[CampusQuest] Loaded " + graph.getAllLocations().size() + " locations and "
                           + graph.getAllEdges().size() + " edges.");
    }

    /**
     * start() runs SECOND. This is where we actually create the window (the Stage).
     */
    @Override
    public void start(Stage primaryStage) {
        // Set the title that appears at the top of the window
        primaryStage.setTitle("CampusQuest – Smart Campus Navigator");
        primaryStage.setResizable(true);

        // Try to set a window icon (the little picture in the taskbar)
        try {
            primaryStage.getIcons().add(
                new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/icon.png")));
        } catch (Exception ignored) {
            // It's okay if the icon is missing, the app will still work!
        }

        // We start by showing the 'LandingView' (the welcome screen).
        // A 'Scene' is like a single screen in our app.
        LandingView landing = new LandingView(primaryStage, graph, hfs);
        primaryStage.setScene(landing.buildScene());
        
        // Set the initial size of the window
        primaryStage.setWidth(860);
        primaryStage.setHeight(600);
        
        // Center the window on the user's screen
        primaryStage.centerOnScreen();
        
        // IMPORTANT: Without show(), the window stays hidden!
        primaryStage.show();
    }

    // ── Data Loading (same logic as CampusApp.java) ─────────────────────────
    private void loadData(Graph graph, SearchSystem searchSystem) {
        // Try to read relative to working directory (where you launch the app)
        String locFile  = "data/locations.txt";
        String edgeFile = "data/edges.txt";

        // Load Locations
        try (BufferedReader br = new BufferedReader(new FileReader(locFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    Location loc = new Location(
                        parts[0].trim(), parts[1].trim(), parts[2].trim(),
                        parts[3].trim(), Integer.parseInt(parts[4].trim()),
                        parts[5].trim(),
                        Integer.parseInt(parts[6].trim()),
                        Integer.parseInt(parts[7].trim())
                    );
                    graph.addLocation(loc);
                    searchSystem.addLocation(loc);
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not load locations: " + e.getMessage());
        }

        // Load Edges
        try (BufferedReader br = new BufferedReader(new FileReader(edgeFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    graph.addEdge(parts[0].trim(), parts[1].trim(),
                                  Integer.parseInt(parts[2].trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not load edges: " + e.getMessage());
        }
    }

    /** Standard Java entry point — delegates to JavaFX launch() */
    public static void main(String[] args) {
        launch(args);
    }
}
