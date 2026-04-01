# 🏗 CampusQuest: Technical Architecture

The CampusQuest system uses a **Layered Architecture** designed for high-performance desktop navigation. Below is the breakdown of how the different components interact.

---

## 🗺 System Architecture Diagram

```mermaid
graph TD
    subgraph "Presentation Layer (JavaFX)"
        UI_App[CampusNavigatorApp] --> UI_Landing[LandingView]
        UI_App --> UI_Map[MapView]
        UI_Map -.-> UI_Styles[styles.css]
    end

    subgraph "Logic Layer (Core Java)"
        UI_Map --> Logic_Graph[Graph]
        UI_Map --> Logic_HFS[HistoryFavoritesSystem]
        Logic_Graph --> Logic_Dijkstra[Dijkstra Algorithm]
    end

    subgraph "Data Layer (Persistence)"
        Logic_Graph --> Data_Loc[locations.txt]
        Logic_Graph --> Data_Edge[edges.txt]
        Logic_HFS --> Data_Hist[history.txt]
        Logic_HFS --> Data_Fav[favorites.txt]
    end
```

---

## 1. Presentation Layer (JavaFX UI)
Located in `src/com/campusquest/ui/`, this layer handles everything the user sees and touches.
- **`CampusNavigatorApp.java`**: The entry point. It initializes the core logic and manages the transition between screens.
- **`MapView.java`**: Uses the **JavaFX Canvas API** to draw the map dynamically. It listens for mouse events to show info cards and triggers pathfinding.
- **`styles.css`**: A JavaFX-compliant stylesheet that applies the "Dark Glassmorphism" aesthetic (transparency, blurs, and neon accents).

## 2. Logic Layer (Core Java Services)
Located in `src/com/campusquest/`, this is the "Engine" of the app.
- **`Graph.java`**: Stores the campus as a mathematical graph (Nodes and Edges). It contains the **Dijkstra's Algorithm** implementation for shortest path calculation.
- **`HistoryFavoritesSystem.java`**: Manages user data using classic data structures:
    - **`Stack`**: For search history (Last-In, First-Out).
    - **`LinkedList`**: For the favorites list.
- **`Location.java` & `Edge.java`**: Simple Data Models (POJOs) that represent campus entities.

## 3. Data Layer (Persistence)
Located in the `data/` folder, this provides permanent storage without needing a heavy database engine like SQL.
- **Flat Files (`.txt`)**: All data is stored in pipe-separated format (`ID|Name|Type...`).
- **File I/O**: The Java backend reads these files on startup and writes to them whenever a user adds a favorite or visits a location.

---

## 🚀 Why this architecture?
1. **Performance**: Native JavaFX drawing is much smoother than browser-based rendering for complex maps.
2. **Simplicity**: No web server, Node.js, or complex database installation is required (Perfect for a student project).
3. **Decoupling**: You can rewrite the UI (Presentation) without touching the Dijkstra logic (Core), making the code very clean.
