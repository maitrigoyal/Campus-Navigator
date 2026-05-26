package com.campusquest.ui;

import javafx.application-.Application;
import javafx.stage.Stage;
import com.campusquest.*;
import java.io.*; 
public class CampusNavigatorApp extends Application {
    private Graph graph;
    private HistoryFavoritesSystem hfs;
    @Override
    public void init() {
        graph = new Graph();
        SearchSystem searchSystem = new SearchSystem();
        hfs = new HistoryFavoritesSystem();

        loadData(graph, searchSystem);
        System.out.println("[CampusQuest] Loaded " + graph.getAllLocations().size() + " locations and "
                           + graph.getAllEdges().size() + " edges.");
    }

    @Override
    public void start(Stage primaryStage) {
        // Set the title that appears at the top of the window
        primaryStage.setTitle("CampusQuest – Smart Campus Navigator");
        primaryStage.setResizable(true);
        try {
            primaryStage.getIcons().add(
                new javafx.scene.image.Image(
                    getClass().getResourceAsStream("/icon.png")));
        } catch (Exception ignored) {
        }

        LandingView landing = new LandingView(primaryStage, graph, hfs);
        primaryStage.setScene(landing.buildScene());
        primaryStage.setWidth(860);
        primaryStage.setHeight(600);
        
        primaryStage.centerOnScreen();
        
    
        primaryStage.show();
    }

    private void loadData(Graph graph, SearchSystem searchSystem) {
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

    public static void main(String[] args) {
        launch(args);
    }
}
