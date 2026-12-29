# Intelligent Bus Arrival Time Prediction System

A clean, modern, locally-runnable **Java Swing** desktop application built as an engineering college mini-project. It demonstrates **simulated bus tracking** and **traffic-aware ETA (Estimated Time of Arrival) prediction** across multiple Bengaluru bus routes using pure Java and OOP principles.

> **Important Note:** Since real GPS hardware is not attached in a classroom/lab environment, bus movement is **software-simulated** using a Java Swing `Timer` along predefined stops. It does **not** use actual GPS tracking, paid APIs, or external internet services.

---

## Features

- **Modern Transportation Dashboard** (Dark Blue, White & Light Blue theme)
  - Clean left navigation panel (`Dashboard`, `Live Prediction`, `Routes & Stops`, `About Project`, `Exit`)
  - Custom Java2D vector icons and rounded KPI cards (Total Buses, Available Routes, Tracking Status, Traffic Mode)
  - Live digital clock and active simulation status badge
  - Active fleet summary with progress bars and quick **Track & Predict** shortcuts
- **Bus Selection & Dynamic Route Details**
  - Dropdown with 3 sample buses:
    - `KA 01 AB 1234` — Route **R-101**: `Majestic → Banashankari → JP Nagar → BTM Layout → AMC Engineering College` (18.0 km)
    - `KA 02 CD 5678` — Route **R-202**: `Majestic → Richmond Circle → Koramangala → Silk Board → Electronic City` (21.5 km)
    - `KA 03 EF 9012` — Route **R-303**: `Kengeri → RR Nagar → Nayandahalli → Jayanagar → Silk Board` (17.5 km)
  - Automatically updates route information, driver, capacity, and destination stop dropdown
- **Simulated Bus Tracking**
  - Animated route progress map showing the bus moving smoothly between predefined stops
  - **Start Simulation** and **Stop Simulation** buttons
  - Real-time updates for Current Location, Next Stop, Remaining Distance, and Bus Status
  - Clearly labelled as **Simulated Tracking Mode (not live GPS)**
- **Intelligent Traffic-Based ETA Prediction**
  - Real Java calculation using:
    $$\text{ETA (minutes)} = \left(\frac{\text{Remaining Distance (km)}}{\text{Estimated Speed (km/h)}}\right) \times 60$$
  - Traffic condition speed adjustments:
    | Traffic Condition | Speed Multiplier | Example (Base 40 km/h) |
    | --- | --- | --- |
    | **Low Traffic** | 100% | 40.0 km/h |
    | **Moderate Traffic** | 75% | 30.0 km/h |
    | **Heavy Traffic** | 40% | 16.0 km/h |
  - Displays Remaining Distance, Average Speed, Traffic Condition, Formula Breakdown, Predicted Arrival in Minutes, and Estimated Arrival Clock Time
  - Includes a live **Traffic Impact Comparison** bar chart for Low / Moderate / Heavy traffic
- **Validation & Controls**
  - Editable Base Speed input with full error handling (empty, non-numeric, `0`, negative, `> 120 km/h`, or already-passed stop)
  - **Reset Trip & Inputs** button
  - **Exit Application** button with confirmation dialog
  - **About Project** page explaining purpose, formula, tech stack, and class architecture

---

## Project Structure

```text
intelligent-bus-arrival-prediction/
├── .vscode/
│   ├── settings.json         # VS Code Java source/output folder config
│   └── launch.json           # One-click Run configuration for Main
├── src/
│   ├── Main.java             # Entry point; creates sample buses/routes & launches GUI
│   ├── BusStop.java          # Stores a single stop's name, distance from origin, landmark
│   ├── BusRoute.java         # Ordered list of stops, validation & path formatting helpers
│   ├── Bus.java              # Bus details & live simulated tracking position/status
│   ├── ArrivalPredictor.java # Traffic speed factor, input validation & ETA math
│   ├── BusSimulation.java    # Swing Timer driving simulated bus movement
│   └── BusTrackingGUI.java   # Modern Swing dashboard, route map & result cards
├── bin/                      # Compiled .class files
└── README.md
```

### Purpose of Each Class (Beginner-Friendly)

1. **`Main.java`** — Starts the program. It builds the 3 sample routes and buses and opens the GUI safely on Swing's Event Dispatch Thread (`SwingUtilities.invokeLater`).
2. **`BusStop.java`** — Represents one bus stop (name, distance in km from the start of the route, and a short landmark). Uses private fields and public getter methods (*encapsulation*).
3. **`BusRoute.java`** — Holds an ordered list of `BusStop` objects and provides helper methods like `getOrigin()`, `getDestination()`, `getTotalDistanceKm()`, and `getFormattedPath()`.
4. **`Bus.java`** — Represents a real bus with its number, route, driver, capacity, and current simulated position. Whenever `advanceBy()` is called, it safely updates the current stop index and status.
5. **`ArrivalPredictor.java`** — Contains the core ETA prediction formula and `TrafficCondition` enum (`LOW`, `MODERATE`, `HEAVY`). Validates inputs so invalid numbers never crash the app.
6. **`BusSimulation.java`** — Uses `javax.swing.Timer` to move the active bus forward automatically at regular intervals and notifies the GUI on every tick (and when the bus reaches the final stop).
7. **`BusTrackingGUI.java`** — Builds the entire Java Swing dashboard window: sidebar navigation, KPI cards, bus/stop dropdowns, traffic buttons, animated route progress visualizer, prediction result card, comparison chart, and About Project page.

---

## Requirements

- **Java JDK 17 or later** (tested on **OpenJDK Temurin 21.0.13.1**)
- **Visual Studio Code** (recommended: *Extension Pack for Java* by Microsoft)
- **No external JARs, Python, JavaScript, HTML, or internet connection required.**

---

## How to Run in Visual Studio Code

### Option 1: Using the VS Code Run Button (Recommended)
1. Open VS Code.
2. Click **File → Open Folder…** and select `intelligent-bus-arrival-prediction`.
3. Wait a few seconds for the Java extension to load (`.vscode/settings.json` and `launch.json` are already configured).
4. Open `src/Main.java` and click **Run** above `main(String[] args)`, or press **F5**.

### Option 2: Using the VS Code Integrated Terminal
1. Open the terminal in VS Code (**Ctrl + `**).
2. Make sure you are inside the `intelligent-bus-arrival-prediction` folder:
   ```powershell
   javac -d bin src/*.java
   java -cp bin Main
   ```

---

## Suggested Demonstration Flow & Sample Outputs

Follow this sequence during your project presentation:

1. **Launch the application** → The **Dashboard** opens showing `3` buses, `3` routes (`15` stops), and fleet status.
2. Click **Open Prediction →** (or **Live Prediction** in the left menu).
3. Select **Bus**: `KA 01 AB 1234 (R-101)`.
4. Select **Destination Stop**: `AMC Engineering College` (18.0 km).
5. Confirm **Base Bus Speed**: `40` km/h.
6. Click **Start Simulation** → Watch the bus icon glide from `Majestic` → `Banashankari` → `JP Nagar` → `BTM Layout`, and notice **Remaining Distance** decreasing live.
7. Click **Stop Simulation** near `BTM Layout` (13.0 km covered, leaving **5.0 km**).
8. Compare all three traffic conditions by clicking **Traffic Condition** → **Predict Arrival Time**:

| Remaining Distance | Base Speed | Traffic Condition | Estimated Speed | Formula Calculation | Predicted Arrival (ETA) |
| --- | --- | --- | --- | --- | --- |
| 5.00 km | 40 km/h | **Low Traffic** (100%) | 40.0 km/h | `(5.00 ÷ 40.0) × 60 = 7.50 min` | **7 min 30 sec** |
| 5.00 km | 40 km/h | **Moderate Traffic** (75%) | 30.0 km/h | `(5.00 ÷ 30.0) × 60 = 10.00 min` | **10 Minutes** |
| 5.00 km | 40 km/h | **Heavy Traffic** (40%) | 16.0 km/h | `(5.00 ÷ 16.0) × 60 = 18.75 min` | **18 min 45 sec** |

9. *(Bonus Error Validation Demo)* Type `0`, `-10`, or `abc` into **Base Bus Speed** and click **Predict Arrival Time** to demonstrate clean error handling dialogs.
10. Click **Reset Trip & Inputs** to return cleanly to the origin stop.
11. Open **Routes & Stops** and **About Project** to explain the routes and OOP architecture.
12. Click **Exit Application** to close safely.

---

## Technologies Used

- Java (JDK 21)
- Java Swing (`javax.swing.*`) & Java2D (`java.awt.*`)
- Java Time API (`java.time.LocalTime`)
- Object-Oriented Programming (Classes, Objects, Encapsulation, Enums, Interfaces)
