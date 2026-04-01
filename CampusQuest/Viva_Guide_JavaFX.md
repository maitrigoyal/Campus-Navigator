# 🎓 Viva Guide: JavaFX Edition

Use this guide to answer questions about the new desktop interface during your project defense.

### 1. The Technology Shift
**Q: Why did you move from HTML/CSS to JavaFX?**
*   **Answer:** "JavaFX allows us to build a **Native Desktop Application**. It gives us better performance for drawing complex graphics (like the map) and allows the UI to talk directly to our Java backend classes without needing a separate web server or local API."

### 2. The Graphics (Canvas)
**Q: How is the map drawn?**
*   **Answer:** "We use the **JavaFX Canvas API**. In `MapView.java`, we have a `drawMap()` method that acts as a 'render loop'. It takes the coordinates from our `locations.txt` file and draws them as glowing 'circles' (nodes) and connecting 'lines' (edges) on the screen."

### 3. Interactive UI
**Q: How do you handle mouse clicks on the map?**
*   **Answer:** "We added a **Mouse Listener** to the Canvas. When a user clicks, we calculate the distance between the mouse click and the nearest node. If it's close enough, we show a **Popup Info Card** with details like timings and capacity."

### 4. Pathfinding Visuals
**Q: How is the shortest path shown in the new UI?**
*   **Answer:** "When the user clicks 'Find Path', we run **Dijkstra's Algorithm** from our `Graph` class. The resulting list of locations is then passed to our drawing engine, which draws a thick, glowing green line connecting those specific nodes on the map."

### 5. Persistence
**Q: How do Favorites and History work now?**
*   **Answer:** "They still use the `HistoryFavoritesSystem.java`. When a user stars a location in the UI, we call `hfs.addFavorite()`, which writes the location ID to `data/favorites.txt`. The UI then refreshes the sidebar automatically."
