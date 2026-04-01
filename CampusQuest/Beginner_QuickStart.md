# 🚀 CampusQuest: Beginner's Quick Start Guide

Welcome! This guide will help you run the **JavaFX Desktop App** in 3 simple steps, even if you are new to Java.

---

### Step 1: Install Java (JDK)
If you already have **BlueJ**, you might already have Java! 
- Press `Win + R`, type `cmd`, and press Enter.
- Type `java -version` and press Enter.
- If it says "1.8", you are good to go!
- If it says "command not found", download and install **JDK 17** (or higher) from [Adoptium](https://adoptium.net/).

---

### Step 2: Download JavaFX (Only for Java 11+)
If your Java version is **11, 17, or 21**, you need the JavaFX "toolset":
1.  Go to [Gluon JavaFX Downloads](https://gluonhq.com/products/javafx/).
2.  Download the **SDK** for Windows (x64).
3.  Extract the folder (unzip it) and move it to `C:\javafx-sdk-21`.
    *   *(Note: If you put it somewhere else, you must edit `run_javafx.bat` to change the path!)*

---

### Step 3: Run the App
1.  Open the `CampusQuest` folder.
2.  Find the file named `run_javafx.bat`.
3.  **Double-click it!**
4.  A black window (terminal) will open, compile the code, and then the beautiful **CampusQuest** window will pop up.

---

### 💡 Tips for Beginners
- **Can't see the Map?** Make sure the `data/` folder exists and contains `locations.txt`.
- **Error: "JavaFX not found"?** Make sure you extracted the SDK to `C:\javafx-sdk-21`.
- **Change the Map?** Edit `data/locations.txt` with a simple Notepad text editor. Each line is a building!
