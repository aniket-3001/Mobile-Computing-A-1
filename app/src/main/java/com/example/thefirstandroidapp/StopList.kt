package com.example.thefirstandroidapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * A "traditional" Column approach, used if there are <= 3 stops
 */
@Composable
fun StopListBasic(
    distanceUnit: Boolean,
    stops: List<Stop>,
    reachedStations: List<Int>
) {
    val speedInKmPerHour = 100.0

    Column(
        modifier = Modifier
            .width(400.dp)
            .height(350.dp)
    ) {
        stops.forEachIndexed { index, stop ->
            val backgroundColor = if (index in reachedStations) Color.Green else Color(0xFF90EE90)
            val nextStop = stops.getOrNull(index + 1)

            val visaText = if (nextStop != null) {
                if (stop.country == nextStop.country) "✖" else "✔"
            } else {
                "End" // no next stop
            }

            // Time difference
            val timeToNext = if (nextStop != null) {
                val diff = (nextStop.dist - stop.dist).coerceAtLeast(0.0)
                diff / speedInKmPerHour
            } else {
                0.0
            }

            val timeText = if (nextStop != null) {
                val bd = BigDecimal(timeToNext).setScale(2, RoundingMode.HALF_EVEN)
                "$bd hrs"
            } else {
                "End"
            }

            // Distance text with two decimals for both km and miles
            val distanceText = if (distanceUnit) {
                BigDecimal(stop.dist).setScale(2, RoundingMode.HALF_EVEN).toString()
            } else {
                val miles = stop.dist * 0.621371
                BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN).toString()
            }

            Surface(color = backgroundColor, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    Text(
                        text = stop.name,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Start,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = distanceText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = visaText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                    Text(
                        text = timeText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.End,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

/**
 * A LazyColumn approach, used if there are > 3 stops
 */
@Composable
fun StopListLazy(
    distanceUnit: Boolean,
    stops: List<Stop>,
    reachedStations: List<Int>
) {
    val speedInKmPerHour = 100.0

    LazyColumn(
        modifier = Modifier
            .width(400.dp)
            .height(350.dp)
    ) {
        itemsIndexed(stops) { index, stop ->
            val backgroundColor = if (index in reachedStations) Color.Green else Color(0xFF90EE90)
            val nextStop = stops.getOrNull(index + 1)

            val visaText = if (nextStop != null) {
                if (stop.country == nextStop.country) "✖" else "✔"
            } else {
                "End"
            }

            val timeToNext = if (nextStop != null) {
                val diff = (nextStop.dist - stop.dist).coerceAtLeast(0.0)
                diff / speedInKmPerHour
            } else {
                0.0
            }

            val timeText = if (nextStop != null) {
                val bd = BigDecimal(timeToNext).setScale(2, RoundingMode.HALF_EVEN)
                "$bd hrs"
            } else {
                "End"
            }

            val distanceText = if (distanceUnit) {
                BigDecimal(stop.dist).setScale(2, RoundingMode.HALF_EVEN).toString()
            } else {
                val miles = stop.dist * 0.621371
                BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN).toString()
            }

            Surface(color = backgroundColor, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                    Text(
                        text = stop.name,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Start,
                        fontSize = 14.sp,
                        color = Color.Black
                    )

                    Text(
                        text = distanceText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = Color.Black
                    )

                    Text(
                        text = visaText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = Color.Black
                    )

                    Text(
                        text = timeText,
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.End,
                        fontSize = 14.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}
