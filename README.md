# Flight Journey Tracker – Jetpack Compose Version

## Overview

The **Flight Journey Tracker** app helps you monitor your flight journey with multiple stops along the way. In this Jetpack Compose version, the app displays:

- **Total Distance** of the journey
- **Distance Covered** and **Distance Left** (in kilometers or miles)
- A **List of Stops** with details including:
  - Airport name
  - Distance to each stop (with unit conversion)
  - Visa requirement indicator
  - Estimated time to the next stop
- A **Progress Bar** showing the overall journey progress

This version leverages **Jetpack Compose** for building a modern, declarative user interface.

## Key Features

- **Modern UI with Jetpack Compose**:  
  Uses Compose components like `Column`, `Row`, `LazyColumn`, and `Surface` to build the interface.

- **Dynamic Unit Conversion**:  
  A switch button allows toggling between kilometers and miles. All distance values update immediately when the unit changes.

- **Journey Progress Tracking**:  
  - The **"Reached" button** marks the next stop as reached, updating the covered distance and progress.
  - A **LinearProgressIndicator** displays the journey’s progress in real-time.

- **Flexible Stop List Display**:  
  Depending on the number of stops:
  - If there are **3 or fewer stops**, a basic `Column` layout (`StopListBasic`) is used.
  - For **more than 3 stops**, a `LazyColumn` (`StopListLazy`) is used for efficient scrolling.

## Implementation Details

### Data Model & Resource Loading

- **Stops.kt**:  
  - Defines the `Stop` data class representing each stop.
  - Implements the `loadStops` function, which reads stop data from a text file (placed in `res/raw/stops.txt`).  
  - Each line in the file follows the format:  
    ```
    Airport Name,Distance,Country
    ```

### Composable Stop List

- **StopList.kt**:  
  Contains two composable functions for displaying the list of stops:
  - **`StopListBasic`**:  
    Uses a simple `Column` to list stops when there are 3 or fewer.
  - **`StopListLazy`**:  
    Uses a `LazyColumn` for improved performance when the list contains more than 3 stops.

  In both cases, each stop shows:
  - **Airport name**
  - **Distance** (formatted based on the selected unit)
  - **Visa indicator** (a checkmark or cross based on country comparison)
  - **Time to the next stop** (calculated assuming a fixed speed of 100 km/hr)

### Main Screen and User Interaction

- **MainActivity.kt**:  
  Sets up the Compose UI and overall state management. Key points include:

  - **MainScreen & MainContent**:  
    - Uses `Scaffold` for basic layout structure.
    - Loads the stops and manages UI state (like the current distance unit, reached stations, and progress).
    - Displays the top section showing **Total Distance**, **Distance Covered**, and **Distance Left** using Compose layout components.
  
  - **Interactive Buttons**:
    - **Reached Button**:  
      On click, marks the next unreached stop as reached, updates the covered distance, and recalculates the progress.
    - **Unit Switch Button**:  
      Toggles between kilometers and miles, updating all related values instantly.

  - **Progress Indicator**:  
    A `LinearProgressIndicator` shows how much of the journey is completed, dynamically updating as stops are marked reached.

  - **Responsive UI**:  
    The app adapts its layout based on the number of stops, ensuring a smooth and clear display on both small and large lists.

## How to Run the App

1. **Clone the Repository**:  
   Ensure you have the Jetpack Compose branch checked out.

2. **Open in Android Studio**:  
   Use Android Studio (version 4.2 or later with Compose support) to open the project.

3. **Build and Run**:  
   - Build the project and run it on an Android device or emulator.
   - The app will load the stops from the resource file and present the interactive UI built with Compose.

## Conclusion

The Flight Journey Tracker (Jetpack Compose version) demonstrates a modern approach to building Android apps. With a clean, declarative UI and interactive components, it provides users with a clear view of their journey progress and details at each stop. Whether you're marking stops as reached or switching between distance units, the app responds in real-time, thanks to the power of Compose.
