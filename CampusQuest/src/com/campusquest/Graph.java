package com.campusquest;

import java.util.*;

public class Graph {
    // Map of Location ID to Location object
    private Map<String, Location> locations;
    
    // Adjacency list: Map of Location ID to List of Edges (connected locations and distances)
    private Map<String, List<Edge>> adjacencyList;

    public Graph() {
        locations = new HashMap<>();
        adjacencyList = new HashMap<>();
    }

    public void addLocation(Location location) {
        locations.put(location.getId(), location);
        adjacencyList.putIfAbsent(location.getId(), new ArrayList<>());
    }

    public void addEdge(String srcId, String destId, int distance) {
        adjacencyList.get(srcId).add(new Edge(destId, distance));
        // Assuming undirected graph for campus walking paths
        adjacencyList.get(destId).add(new Edge(srcId, distance));
    }

    public Location getLocation(String id) {
        return locations.get(id);
    }
    
    public Collection<Location> getAllLocations() {
        return locations.values();
    }

    public List<EdgeData> getAllEdges() {
        List<EdgeData> all = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String src : adjacencyList.keySet()) {
            for (Edge e : adjacencyList.get(src)) {
                String id1 = src;
                String id2 = e.getTargetId();
                if (id1.compareTo(id2) > 0) {
                    String temp = id1; id1 = id2; id2 = temp;
                }
                String key = id1 + "-" + id2;
                if (!seen.contains(key)) {
                    seen.add(key);
                    all.add(new EdgeData(src, e.getTargetId(), e.getDistance()));
                }
            }
        }
        return all;
    }

    // Dijkstra's Algorithm for Shortest Path
    public PathResult findShortestPath(String startId, String endId) {
        if (!locations.containsKey(startId) || !locations.containsKey(endId)) {
            return null; // Invalid locations
        }

        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingInt(nd -> nd.distance));

        for (String id : locations.keySet()) {
            distances.put(id, Integer.MAX_VALUE);
        }

        distances.put(startId, 0);
        pq.add(new NodeDistance(startId, 0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            String currId = current.id;

            if (currId.equals(endId)) {
                break; // Found shortest path to destination
            }

            if (current.distance > distances.get(currId)) {
                continue; // Stale entry in PriorityQueue
            }

            for (Edge edge : adjacencyList.getOrDefault(currId, new ArrayList<>())) {
                String neighborId = edge.getTargetId();
                int newDist = distances.get(currId) + edge.getDistance();

                if (newDist < distances.get(neighborId)) {
                    distances.put(neighborId, newDist);
                    previous.put(neighborId, currId);
                    pq.add(new NodeDistance(neighborId, newDist));
                }
            }
        }

        // Reconstruct path
        List<Location> path = new ArrayList<>();
        String currentId = endId;
        
        if (distances.get(endId) == Integer.MAX_VALUE) {
            return null; // No path found
        }
        
        while (currentId != null) {
            path.add(0, locations.get(currentId));
            currentId = previous.get(currentId);
        }

        return new PathResult(path, distances.get(endId));
    }

    // Helper class for Priority Queue
    private static class NodeDistance {
        String id;
        int distance;

        NodeDistance(String id, int distance) {
            this.id = id;
            this.distance = distance;
        }
    }

    public static class EdgeData {
        public String source;
        public String target;
        public int distance;
        public EdgeData(String source, String target, int distance) {
            this.source = source;
            this.target = target;
            this.distance = distance;
        }
    }

    public static class PathResult {
        public List<Location> path;
        public int totalDistance;

        public PathResult(List<Location> path, int totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
    }
}
