package com.campusquest;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class CampusApp {
    
    public static void main(String[] args) {
        System.out.println("Initializing CampusQuest...");

        Graph graph = new Graph();
        SearchSystem searchSystem = new SearchSystem();
        HistoryFavoritesSystem historySystem = new HistoryFavoritesSystem();

        loadData(graph, searchSystem);

        try {
            CampusQuestServer server = new CampusQuestServer(9000, graph, searchSystem, historySystem);
            server.start();
            System.out.println("Open your browser and navigate to http://localhost:9000/");
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }

    private static void loadData(Graph graph, SearchSystem searchSystem) {
        try (BufferedReader br = new BufferedReader(new FileReader("data/locations.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    Location loc = new Location(parts[0], parts[1], parts[2], parts[3], 
                            Integer.parseInt(parts[4]), parts[5], Integer.parseInt(parts[6]), Integer.parseInt(parts[7]));
                    graph.addLocation(loc);
                    searchSystem.addLocation(loc);
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading locations: " + e.getMessage());
        }

        try (BufferedReader br = new BufferedReader(new FileReader("data/edges.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    graph.addEdge(parts[0], parts[1], Integer.parseInt(parts[2]));
                }
            }
        } catch (Exception e) {
             System.err.println("Error loading edges: " + e.getMessage());
        }
    }
}
