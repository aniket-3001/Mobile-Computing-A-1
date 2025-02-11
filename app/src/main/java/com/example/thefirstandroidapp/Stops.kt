package com.example.thefirstandroidapp

import android.content.Context

data class Stop(
    val name: String,
    val dist: Double,
    val country: String,
    var hasReached: Boolean = false
)

/**
 * Reads the stops from a text file in res/raw/stops.txt.
 * Each line in the file should be in the format:
 *    Airport Name,Distance,Country
 */

fun loadStops(context: Context): List<Stop> {
    val inputStream = context.resources.openRawResource(R.raw.stops)

    return inputStream.bufferedReader().useLines { lines ->
        lines
            .filter { it.isNotBlank() }
            .map { line ->
                val parts = line.split(",")
                val airportName = parts[0].trim()
                val distance = parts[1].trim().toDouble()
                val country = parts[2].trim()

                Stop(
                    name = airportName,
                    dist = distance,
                    country = country
                )
            }

            .toList()
    }
}
