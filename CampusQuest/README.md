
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
