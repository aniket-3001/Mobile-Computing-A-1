// File: StopsUtils.kt
package com.example.thefirstandroidapp

import android.content.Context

object StopsUtils {
    fun loadStops(context: Context): List<Stop> {
        val inputStream = context.resources.openRawResource(R.raw.stops)
        return inputStream.bufferedReader().useLines { lines ->
            lines.filter { it.isNotBlank() }
                .map { line ->
                    val parts = line.split(",")
                    val airportName = parts[0].trim()
                    val distance = parts[1].trim().toDouble()
                    val country = parts[2].trim()
                    Stop(name = airportName, dist = distance, country = country)
                }
                .toList()
        }
    }
}
