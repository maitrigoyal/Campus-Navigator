# CampusQuest: Project Defense & Viva Study Guide

This document contains a comprehensive summary of the architecture, design decisions, and common examiner questions regarding the **CampusQuest** navigation application.

---

## 1. Project Architecture & Languages
**Q: In which language is this project written?**
* **JavaScript (Backend - Node.js):** Handles the File I/O for the database, runs Dijkstra's Algorithm, and operates the local API server on Port 9000.
* **JavaScript (Frontend - Vanilla JS):** Captures mouse clicks, fetches search results from the backend, and draws the glowing SVG path lines.
* **HTML & CSS:** Builds the physical structure (`index.html`, `landing.html`) and applies the modern "frosted glass" (Glassmorphism) UI effects over the college background image.
* **Java (Original Backup):** The core logic was originally designed in Java (`src/com/campusquest/`) to fulfill the backend requirements before being ported to Node.js for easier local execution.

---

## 2. The Database System (`data/` Folder)
**Q: What language are the files in the `data/` folder written in?**
None! They are plain `.txt` files containing raw information separated by a "Pipe" symbol (`|`). They contain no executable code.

**Q: Explain the use of the 4 files in the `data/` folder.**
1. **`locations.txt` (Nodes):** Defines every physical spot on the map. Contains exactly where the browser should draw the dots (X and Y coordinates) and the metadata for the popup cards (Timings, Capacity). Is loaded into a `HashMap` on startup.
2. **`edges.txt` (Paths):** Defines which buildings are connected and the exact distance in meters between them. Used by Dijkstra to find the fastest route.
3. **`history.txt` (Activity Log):** A chronological log (`Stack` implementation) of recently clicked locations. 
4. **`favorites.txt` (Bookmarks):** A unique list (`LinkedList/Set` implementation) of starred locations, ensuring user data survives a server restart.

**Q: If `edges.txt` already mentions the locations, why do we need a separate `locations.txt`?**
For Data Normalization. If we put "Timings" and "Capacity" directly into `edges.txt`, we would have to duplicate that massive amount of data every single time a building connects to another path. `locations.txt` acts as the single "Source of Truth". Also, `locations.txt` contains the vital X/Y map coordinates without which the frontend cannot draw the map!

---

## 3. Real-World Practicality & Features
**Q: Why display Capacity and Timings along with the location?**
This fulfills the core proposal goal! Google Maps is great for outdoor navigation but typically lacks indoor facility details. Adding timings ensures that Dijkstra’s algorithm doesn't just guide a student to a destination, but guides them to an *open* and *available* destination, making the app a "Smart" campus companion.

**Q: The Real-Time Tracking Gap: The "Capacity: 500" shows maximum limit. How would you upgrade the app to show *live, real-time* crowds?**
An app-only GPS approach cannot track live crowds if seniors/faculty aren't using the app. To track real-time occupancy, we would need to integrate the backend with campus hardware:
1. **RFID Scanners:** Monitoring ID card swipes at the library doors.
2. **College Wi-Fi Routers:** Tracking how many devices are actively connected in a specific zone.

---

## 4. Personalization & Scaling Up
**Q: Is the History/Favorites list personalized per student, or common to everyone?**
Currently, because it relies on simple backend File I/O (`favorites.txt`) without a login system, the list is **common to everyone** connected to the server. Right now, it acts as a personalized app for the single student running the localhost server.

**Q: How would you upgrade it to be personalized for a public 5,000-student deployment?**
We could shift the History and Favorites storage entirely to the frontend using the browser's `localStorage` API, saving the data uniquely on each student's personal phone.

**Q: Is there any alternative to using the `data/` text folders for storage?**
Yes. To scale up for 5,000 students simultaneously:
1. **Relational Database (SQL):** MySQL/PostgreSQL.
2. **Document Database (NoSQL):** MongoDB.
3. **Graph Database (Best Fit):** **Neo4j**, which is built specifically for holding Nodes/Edges and natively runs pathfinding algorithms instantly.
4. **The Cloud:** We would stop running the database on our local laptop and rent Database-as-a-Service (DBaaS) from Amazon Web Services (AWS) or Google Cloud to host the data securely over the internet.

---

## 5. Global Positioning System (GPS)
**Q: What is GPS and why doesn't your app automatically use it to find the start point?**
GPS stands for **Global Positioning System**, a network of orbiting satellites. Your phone calculates the time delay of signals received from at least 4 satellites to mathematically pinpoint your location. Our app uses a manual "From:" dropdown menu because getting an accurate GPS signal *indoors* inside dense concrete college buildings is notoriously difficult and unreliable.
