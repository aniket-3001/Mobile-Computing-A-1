package com.example.thefirstandroidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thefirstandroidapp.ui.theme.AssignmentTheme
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AssignmentTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    Scaffold(
        containerColor = Color.White
    ) { innerPadding ->
        MainContent(Modifier.padding(innerPadding))
    }
}

@Composable
fun MainContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val stations = remember { loadStops(context).toMutableStateList() }

    // distanceUnit = true => showing Km, false => Miles
    var distanceUnit by remember { mutableStateOf(true) }

    // track which stations are reached
    val reachedStations = remember { mutableStateListOf<Int>() }

    // track distance covered
    var distanceCovered by remember { mutableDoubleStateOf(0.0) }

    // total distance is the maximum dist among all stops
    val totalDistance by remember {
        mutableDoubleStateOf(stations.maxOfOrNull { it.dist } ?: 0.0)
    }

    // progress in [0f, 1f], based on distanceCovered / totalDistance
    var progress by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MainUI(
            stops = stations,
            distanceUnit = distanceUnit,
            reachedStations = reachedStations,
            distanceCovered = distanceCovered,
            totalDistance = totalDistance,
            progress = progress
        )

        // "Reached" button
        Button(
            onClick = {
                // mark the next unreached stop as reached
                val unreachedIndex = stations.indexOfFirst { !it.hasReached }
                if (unreachedIndex != -1) {
                    stations[unreachedIndex].hasReached = true
                    reachedStations.add(unreachedIndex)
                    distanceCovered = stations[unreachedIndex].dist

                    // set progress
                    progress = if (totalDistance != 0.0) {
                        (distanceCovered / totalDistance).toFloat()
                    } else 0f
                }
            },
            modifier = Modifier
                .padding(vertical = 5.dp, horizontal = 10.dp)
                .width(380.dp),
            colors = ButtonDefaults.buttonColors(Color(0xff8095de)),
            border = BorderStroke(width = 2.dp, color = Color(0xFF4D70E9))
        ) {
            Text(
                text = "Reached",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        // Switch button for Km / Miles
        Button(
            onClick = { distanceUnit = !distanceUnit },
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .width(180.dp),
            colors = ButtonDefaults.buttonColors(Color(0xff8095de)),
            border = BorderStroke(width = 2.dp, color = Color(0xFF4D70E9))
        ) {
            Text(
                text = if (distanceUnit) "Km" else "Miles",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
    }
}

private fun reduceToNDecimalPlace(n: Double): BigDecimal =
    BigDecimal(n).setScale(2, RoundingMode.HALF_EVEN)

@Composable
fun MainUI(
    modifier: Modifier = Modifier,
    distanceUnit: Boolean = true,
    stops: List<Stop>,
    reachedStations: List<Int>,
    distanceCovered: Double,
    totalDistance: Double,
    progress: Float
) {
    Column(modifier = modifier) {
        // Top row
        Row(
            modifier = Modifier
                .background(color = Color(0xff8095de))
                .fillMaxWidth()
                .height(145.dp)
                .padding(top = 10.dp, start = 10.dp, end = 10.dp)
        ) {
            // Card for Total Distance
            Column(
                modifier = Modifier
                    .width(160.dp)
                    .height(135.dp)
                    .background(color = Color.White, shape = RoundedCornerShape(10.dp))
                    .border(
                        width = 2.dp,
                        color = Color(0xFF4D70E9),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(5.dp)
            ) {
                Text(
                    text = "Total",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 5.dp)
                )
                val totalValue = if (distanceUnit) {
                    reduceToNDecimalPlace(totalDistance).toString()
                } else {
                    val miles = totalDistance * 0.621371
                    reduceToNDecimalPlace(miles).toString()
                }
                Text(
                    text = totalValue,
                    textAlign = TextAlign.Center,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 5.dp)
                )
                Text(
                    text = if (distanceUnit) "Km" else "Miles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 5.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Distance Covered & Distance Left
            Column(modifier = Modifier.padding(start = 5.dp)) {
                // Distance Covered
                Row(
                    modifier = Modifier
                        .width(180.dp)
                        .height(65.dp)
                        .background(color = Color.White, shape = RoundedCornerShape(10.dp))
                        .border(
                            width = 2.dp,
                            color = Color(0xFF4D70E9),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(5.dp)
                ) {
                    Column {
                        Text(
                            text = "Distance Covered",
                            textAlign = TextAlign.Start,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        val coveredValue = if (distanceUnit) {
                            "${reduceToNDecimalPlace(distanceCovered)} Km"
                        } else {
                            "${reduceToNDecimalPlace(distanceCovered * 0.621371)} Miles"
                        }
                        Text(
                            text = coveredValue,
                            textAlign = TextAlign.Start,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 0.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Distance Left
                Row(
                    modifier = Modifier
                        .width(180.dp)
                        .height(65.dp)
                        .background(color = Color.White, shape = RoundedCornerShape(10.dp))
                        .border(
                            width = 2.dp,
                            color = Color(0xFF4D70E9),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(5.dp)
                ) {
                    Column {
                        Text(
                            text = "Distance Left",
                            textAlign = TextAlign.Start,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        val left = (totalDistance - distanceCovered).coerceAtLeast(0.0)
                        val leftValue = if (distanceUnit) {
                            "${reduceToNDecimalPlace(left)} Km"
                        } else {
                            "${reduceToNDecimalPlace(left * 0.621371)} Miles"
                        }
                        Text(
                            text = leftValue,
                            textAlign = TextAlign.Start,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 0.dp)
                        )
                    }
                }
            }
        }

        // Progress Bar row
        Row(
            modifier = Modifier
                .background(color = Color(0xff8095de))
                .fillMaxWidth()
                .height(40.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .width(380.dp)
                    .padding(horizontal = 10.dp, vertical = 10.dp)
                    .height(20.dp)
                    .border(
                        width = 2.dp,
                        color = Color(0xFF4D70E9),
                        shape = RoundedCornerShape(10.dp)
                    ),
                color = Color.Red,
                trackColor = Color.Green,
            )
        }

        // Header for the list
        Column(
            modifier = Modifier
                .padding(8.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(width = 2.dp, color = Color(0xff8095de), shape = RoundedCornerShape(20.dp))
        ) {
            Surface(
                color = Color.LightGray,
                modifier = Modifier
                    .width(400.dp)
                    .height(50.dp)
                    .border(width = 2.dp, color = Color(0xff8095de))
            ) {
                Row(
                    modifier = Modifier
                        .padding(start = 10.dp, end = 10.dp, top = 5.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Airports",
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Start,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Distance",
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Visa",
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Time",
                        modifier = Modifier.weight(0.25f),
                        textAlign = TextAlign.End,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            // Show either a basic Column or a LazyColumn,
            // depending on number of stops
            if (stops.size > 3) {
                StopListLazy(
                    distanceUnit = distanceUnit,
                    stops = stops,
                    reachedStations = reachedStations
                )
            } else {
                StopListBasic(
                    distanceUnit = distanceUnit,
                    stops = stops,
                    reachedStations = reachedStations
                )
            }
        }
    }
}
