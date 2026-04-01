package com.campusquest;

public class Edge {
    private String targetId;
    private int distance;

    public Edge(String targetId, int distance) {
        this.targetId = targetId;
        this.distance = distance;
    }

    public String getTargetId() {
        return targetId;
    }

    public int getDistance() {
        return distance;
    }
}
