# 🚀 CampusQuest: Project Flow & Module Breakdown

This document explains exactly how the app starts, how data moves through it, and what each part (module) does.

---

## 🔄 Project Execution Flow
This is the step-by-step journey from double-clicking the icon to finding a path.

```mermaid
sequenceDiagram
    participant User
    participant App as CampusNavigatorApp
    participant Data as Data Files (.txt)
    participant Landing as LandingView
    participant Map as MapView
    participant Logic as Graph (Dijkstra)

    User->>App: Runs run_javafx.bat
    App->>Data: Reads locations.txt & edges.txt
    App->>Landing: Shows Splash Screen
    User->>Landing: Clicks "Start Navigating"
    Landing->>Map: Switches Scene
    User->>Map: Interacts with Canvas
    Map->>Logic: Calls findShortestPath()
    Logic-->>Map: Returns PathResult
    Map->>Map: Draws glowing line on Canvas
```

---

## 📦 Module-wise Breakdown

### 1. **The UI Module (`com.campusquest.ui`)**
This is the "Skin & Eyes" of the project.
- **`styles.css`**: The design system. It uses JavaFX CSS to create the dark theme, rounded corners, and glowing effects.
- **`LandingView.java`**: Handles the entry logic. It uses **Animations** (Fade, Pulse) to make the app feel premium.
- **`MapView.java`**: The most important UI file.
    - **Canvas Engine**: Directly draws the pixel-perfect map.
    - **Event Handling**: Detects mouse clicks on buildings.
    - **State Management**: Keeps track of which location you currently have selected.

### 2. **The Intelligence Module (`com.campusquest`)**
This is the "Brain" of the project.
- **`Graph.java`**: Holds the campus layout. Its most critical feature is the **Dijkstra Implementation**. It uses a `PriorityQueue` to find the shortest distance between two points mathematically.
- **`Location.java`**: A simple class that acts as a container for building properties (Name, Type, X/Y coordinates).
- **`Edge.java`**: Stores the connections (roads) between buildings and their distances in meters.

### 3. **The Memory Module (`com.campusquest`)**
This is the "Long-term Memory".
- **`HistoryFavoritesSystem.java`**: Manages your data.
    - **History**: Uses a `Stack` (LIFO) so that your most recently visited building is always at the top.
    - **Favorites**: Uses a `LinkedList` for easy adding/removing of bookmarks.
    - **File I/O**: It automatically saves all changes to `data/favorites.txt` and `data/history.txt` so your data is there even after you restart the app.

---

## 🛠 How it all works together
1.  **Start**: The `App` loads the "Intelligence" (Graph) and "Memory" (HFS) first.
2.  **Display**: It then wraps that intelligence inside the "UI" (LandingView).
3.  **Action**: When you click on the map, the "UI" asks the "Intelligence" for a path.
4.  **Result**: The "Intelligence" returns the math, and the "UI" paints it as a pretty green line for the user to see.
