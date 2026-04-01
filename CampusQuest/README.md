# CampusQuest

CampusQuest is a lightweight web application designed to help students navigate their campus efficiently. It features a complete Java backend implementation of campus graph logic, shortest path computation, and an HTML/CSS/JS frontend UI for interactive mapping.

## Features

1. **Shortest Path Finder:** Uses Dijkstra's Algorithm (PriorityQueue) to compute and visualize the shortest walking path between locations.
2. **Search with Autocomplete:** Fast `HashMap`-based frontend search that suggests locations dynamically as you type.
3. **Favorites:** Keep track of your frequently visited locations (backed by Java `LinkedList` and File I/O).
4. **Recent History:** Logs recently viewed locations (backed by Java `Stack` and File I/O).
5. **Interactive Map:** Modern glassmorphism UI that visually renders nodes and connecting edges via JS.

## Project Structure

* `src/com/campusquest/`: Core Java Application
  * `Graph.java`: Core data structure and Dijkstra's algorithm.
  * `Location.java`: Data model for a location on campus.
  * `SearchSystem.java`: HashMap lookup implementation.
  * `HistoryFavoritesSystem.java`: Stack, LinkedList, and file persistence.
  * `CampusQuestServer.java`: Lightweight HTTP server (no external libraries).
  * `CampusApp.java`: Main bootstrap class.
* `public/`: Web Frontend (HTML, CSS, JS)
* `data/`: Local storage for locations, edges, history, and favorites.

## How to Run (Java Backend)

1. Open a terminal or IDE in the root `CampusQuest` directory.
2. Compile the Java files:
   ```bash
   javac -d bin src/com/campusquest/*.java
   ```
3. Run the compiled application:
   ```bash
   java -cp bin com.campusquest.CampusApp
   ```

## How to Run (Node.js Alternative)

Because Java was not present on your system, the backend logic was also ported entirely to standard JavaScript (No external libraries required).

1. In the `CampusQuest` directory, run:
   ```bash
   node server.js
   ```

## Access the App

Open your web browser and navigate to:
**http://localhost:9000**

## Data Format

The `data/locations.txt` uses the `ID|Name|Type|Timings|Capacity|Contact|X|Y` format, and `data/edges.txt` uses `ID1|ID2|Distance`. Feel free to augment these files with real-world dimensions for your college map.
