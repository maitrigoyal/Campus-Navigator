package com.campusquest;

import java.util.*;

public class SearchSystem {
    // HashMap for fast O(1) lookups by ID
    private Map<String, Location> locationMap;

    public SearchSystem() {
        locationMap = new HashMap<>();
    }

    public void addLocation(Location location) {
        locationMap.put(location.getId(), location);
    }

    // Search by partial name (Autocomplete logic)
    public List<Location> search(String query) {
        List<Location> results = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }

        String lowerQuery = query.toLowerCase();
        for (Location loc : locationMap.values()) {
            if (loc.getName().toLowerCase().contains(lowerQuery) || 
                loc.getType().toLowerCase().contains(lowerQuery)) {
                results.add(loc);
            }
        }
        return results;
    }
}
