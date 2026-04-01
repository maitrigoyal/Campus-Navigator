package com.campusquest;

import java.io.*;
import java.util.*;

public class HistoryFavoritesSystem {
    // Session history using Stack (Last In, First Out)
    private Stack<String> searchHistory;

    // Favorites using LinkedList
    private LinkedList<String> favorites;
    
    // File paths for persistence
    private final String favoritesFile = "data/favorites.txt";
    private final String historyFile = "data/history.txt";

    public HistoryFavoritesSystem() {
        searchHistory = new Stack<>();
        favorites = new LinkedList<>();
        
        // Ensure data directory exists
        new File("data").mkdirs();
        
        loadFavorites();
        loadHistory();
    }

    // --- HISTORY ---
    public void addToHistory(String locationId) {
        searchHistory.push(locationId);
        saveHistory();
    }

    public List<String> getHistory() {
        // Return a copy to avoid exposing the internal stack
        List<String> histList = new ArrayList<>(searchHistory);
        Collections.reverse(histList); // Most recent first
        return histList;
    }

    private void saveHistory() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(historyFile))) {
            for (String id : searchHistory) {
                writer.println(id);
            }
        } catch (IOException e) {
            System.err.println("Error saving history: " + e.getMessage());
        }
    }

    private void loadHistory() {
        searchHistory.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(historyFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    searchHistory.push(line.trim());
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, that's fine
        } catch (IOException e) {
            System.err.println("Error loading history: " + e.getMessage());
        }
    }

    // --- FAVORITES ---
    public void addFavorite(String locationId) {
        if (!favorites.contains(locationId)) {
            favorites.add(locationId);
            saveFavorites();
        }
    }

    public void removeFavorite(String locationId) {
        if (favorites.remove(locationId)) {
            saveFavorites();
        }
    }

    public List<String> getFavorites() {
        return new ArrayList<>(favorites);
    }

    private void saveFavorites() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(favoritesFile))) {
            for (String id : favorites) {
                writer.println(id);
            }
        } catch (IOException e) {
            System.err.println("Error saving favorites: " + e.getMessage());
        }
    }

    private void loadFavorites() {
        favorites.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(favoritesFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    favorites.add(line.trim());
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, that's fine
        } catch (IOException e) {
            System.err.println("Error loading favorites: " + e.getMessage());
        }
    }
}
