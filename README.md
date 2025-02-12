# Flight Journey Tracker (XML & Kotlin)

## Overview

The **Flight Journey Tracker** app helps users monitor their flight journey with multiple stops. It displays essential details such as:
- **Total distance** of the journey
- **Distance covered** and **distance left** (in kilometers or miles)
- **List of stops** with airport names, visa requirement indicators, and estimated travel time to the next stop
- **Progress bar** showing overall journey progress

This version of the app uses traditional XML layouts and Kotlin for the implementation, and now leverages **RecyclerView** for efficient, lazy-loaded stop listing.

## Features

- **Journey Summary**:  
  Displays total distance, current distance covered, and remaining distance with easy-to-read cards.
  
- **Dynamic Unit Conversion**:  
  A toggle button allows switching between kilometers and miles. All relevant measurements update accordingly.
  
- **Stop List with Details**:  
  A **RecyclerView** presents each stop (loaded from a text resource) along with:
  - **Airport name**
  - **Distance** (converted as needed)
  - **Visa requirement indicator** (a checkmark for transit visa need based on country differences)
  - **Time to next stop** (calculated assuming a fixed speed)
  - Efficient lazy loading ensures smooth performance even with a long list of stops.
  
- **Progress Updates**:  
  - A **"ADVANCE" button** marks the next unreached stop as reached.
  - A **progress bar** visually indicates the percentage of the journey completed.

- **Resource Loading**:  
  The app reads the list of stops from a text file resource, making it scalable for journeys with more than three stops.

## Implementation Details

- **XML Layouts**:
  - **`activity_main.xml`**:  
    Defines the main screen, including:
    - The top section with total distance and individual distance cards
    - The progress bar row
    - A header for the stops list
    - A **RecyclerView** for displaying stop details
    - Buttons for marking stops as reached and toggling distance units
  - **`list_item_stop.xml`**:  
    Defines the layout for each item in the stops list, showing airport name, distance, visa requirement, and time to next stop.

- **Data Model**:
  - **`Stop.kt`**:  
    A simple data class representing each stop with properties for the airport name, distance, country, and a flag indicating whether the stop has been reached.

- **Utility Class**:
  - **`StopsUtils.kt`**:  
    Contains a function to load stops from a raw text file, processing each line to create a list of `Stop` objects.

- **Custom Adapter**:
  - **`StopAdapter.kt`**:  
    A custom **RecyclerView adapter** that:
    - Inflates the `list_item_stop.xml` layout for each stop using the ViewHolder pattern for efficiency.
    - Handles distance conversion based on the selected unit (km or miles).
    - Determines the visa requirement by comparing the country of the current stop with the next stop.
    - Calculates the estimated time to the next stop (assuming a speed of 100 km/hr).
    - Utilizes lazy loading to efficiently handle large lists of stops.

- **Main Activity**:
  - **`MainActivity.kt`**:  
    - Initializes UI components by linking XML elements to Kotlin code.
    - Loads the list of stops and computes the total distance.
    - Updates the UI (total distance, covered distance, distance left, and progress bar) dynamically as the user marks stops as reached.
    - Provides a unit toggle to switch between kilometers and miles, updating both the display and internal calculations.
    - Sets up the **RecyclerView** with the custom `StopAdapter` to manage the stop list efficiently.

## How to Use the App

1. **Marking Stops**:  
   Tap the **"Reached"** button to mark the next stop in your journey as reached. The app will update:
   - The distance covered
   - The progress bar
   - The background color of the stop (indicating its reached status)

2. **Switching Distance Units**:  
   Use the **"Km/Miles"** button to toggle between kilometers and miles. All distance values (total, covered, and left) will update accordingly.

3. **Viewing Stop Details**:  
   Scroll through the **RecyclerView** to see detailed information about each stop:
   - **Airport Name**
   - **Distance** (converted to the selected unit)
   - **Visa Requirement** (a check mark indicates the need for a transit visa if the country differs from the next stop)
   - **Time to Next Stop** (displayed in hours)

## Running the App

- **Device/Emulator Support**:  
  The app is designed to run on both an Android device and the Android emulator.

- **Building and Packaging**:  
  - Open the project in Android Studio.
  - Build the APK using the provided build configurations.
  - Deploy the app to your device or emulator.

- **Branch Information**:  
  This branch uses XML layouts and Kotlin, with enhanced performance thanks to the integration of **RecyclerView** for lazy loading. The Jetpack Compose version is available on a separate branch.

## Conclusion

The Flight Journey Tracker app (XML & Kotlin version) offers a simple and interactive way to track your travel progress. With features like dynamic unit conversion, real-time progress updates, detailed stop information, and efficient lazy loading via **RecyclerView**, it serves as a useful tool for anyone planning a journey with multiple stops.