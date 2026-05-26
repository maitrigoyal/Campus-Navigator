# CampusQuest | Premium Campus Navigator

CampusQuest is a high-fidelity campus navigation system that helps students and visitors find the shortest paths between various campus locations. It features a modern web interface with a real-time interactive map and a robust Java backend.

## 🏗️ Project Architecture

The project is divided into four primary modules:

### 1. 📂 Location Module
This module manages the data integrity and retrieval of campus landmarks.
- **`Location.java`**: The core data model representing a campus spot (coordinates, timings, capacity, etc.).
- **`SearchSystem.java`**: Logic for searching and filtering locations based on user queries.
- **`data/locations.txt`**: The "source of truth" for all campus landmarks.
- **`data/edges.txt`**: Defines the physical connections (paths) between locations.
- **`CampusQuestServer.java#ApiLocationsHandler`**: Exposes location data via RESTful API.

### 2. ⚡ Calculation of Shortest Distance
The engine responsible for pathfinding and graph management.
- **`Graph.java`**: Implements the Graph data structure and **Dijkstra’s Algorithm** to calculate the most efficient route between any two points.
- **`Edge.java`**: Represents a connection between two nodes in the graph with an associated distance/weight.
- **`CampusQuestServer.java#ApiPathHandler`**: Provides an endpoint for the frontend to request path calculations.

### 3. 🎨 Frontend Module
A premium, responsive web interface for user interaction.
- **`index.html`**: The structural foundation of the web app.
- **`styles.css`**: Advanced Glassmorphism UI/UX design, including responsive layouts for mobile and desktop.
- **`app.js`**: The frontend "brain" that handles:
    - Real-time Canvas map rendering.
    - Pan/Zoom and Auto-fit map logic.
    - Fetching data from the Java backend APIs.
- **`CampusQuestServer.java#StaticFileHandler`**: Serves the web assets to the browser.

### 4. 📊 History and Analytics
Tracks user engagement and frequent destinations.
- **`HistoryFavoritesSystem.java`**: Manages the persistence of user search history and favorite locations.
- **`data/history.txt` & `data/favorites.txt`**: Filesystem storage for user-specific data.
- **`CampusQuestServer.java#ApiHistoryHandler`**: API for retrieving and updating the user's activity log.

---

## 🚀 Getting Started

### Prerequisites
- Java Development Kit (JDK 17 or higher)

### Running the Application
1. **Compile**: Compile the Java source files.
   ```powershell
   javac -d bin src/com/campusquest/*.java
   ```
2. **Launch**: Start the backend server.
   ```powershell
   java -cp bin com.campusquest.CampusApp
   ```
3. **Explore**: Open your browser and navigate to `http://localhost:9000`.

## 🛠️ Technology Stack
- **Backend**: Java (Standard SE, `HttpServer`)
- **Frontend**: HTML5, Vanilla CSS3 (Custom Variables, Grid/Flexbox), Javascript (ES6+, Canvas API)
- **Data Persistence**: Flat-file database system (.txt)
