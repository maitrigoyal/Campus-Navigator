package com.campusquest;

public class Location {
    private String id;
    private String name;
    private String type;
    private String timings;
    private int capacity;
    private String contact;
    private int x;
    private int y;

    public Location(String id, String name, String type, String timings, int capacity, String contact, int x, int y) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.timings = timings;
        this.capacity = capacity;
        this.contact = contact;
        this.x = x;
        this.y = y;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getTimings() { return timings; }
    public int getCapacity() { return capacity; }
    public String getContact() { return contact; }
    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "Location{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", timings='" + timings + '\'' +
                ", capacity=" + capacity +
                ", contact='" + contact + '\'' +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
