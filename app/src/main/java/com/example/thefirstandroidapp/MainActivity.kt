package com.example.thefirstandroidapp

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var recyclerViewStops: RecyclerView
    private lateinit var btnReached: Button
    private lateinit var btnSwitch: Button
    private lateinit var tvTotalValue: TextView
    private lateinit var tvTotalUnit: TextView
    private lateinit var tvDistanceCovered: TextView
    private lateinit var tvDistanceLeft: TextView
    private lateinit var progressBar: ProgressBar

    private var distanceUnit: Boolean = true // true for Km; false for Miles
    private var distanceCovered: Double = 0.0
    private lateinit var stops: MutableList<Stop>
    private var totalDistance: Double = 0.0
    private lateinit var adapter: StopAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find views by ID.
        recyclerViewStops = findViewById(R.id.recyclerViewStops)
        btnReached = findViewById(R.id.btnReached)
        btnSwitch = findViewById(R.id.btnSwitch)
        tvTotalValue = findViewById(R.id.tvTotalValue)
        tvTotalUnit = findViewById(R.id.tvTotalUnit)
        tvDistanceCovered = findViewById(R.id.tvDistanceCovered)
        tvDistanceLeft = findViewById(R.id.tvDistanceLeft)
        progressBar = findViewById(R.id.progressBar)

        // Load stops from the raw resource file.
        stops = StopsUtils.loadStops(this).toMutableList()
        totalDistance = stops.maxByOrNull { it.dist }?.dist ?: 0.0

        updateTotalUI()
        updateDistanceUI()
        updateProgressBar()

        // Set up the RecyclerView with a LinearLayoutManager and the custom adapter.
        adapter = StopAdapter(this, stops, distanceUnit)
        recyclerViewStops.layoutManager = LinearLayoutManager(this)
        recyclerViewStops.adapter = adapter

        // "Reached" button marks the next unreached stop as reached.
        btnReached.setOnClickListener {
            val nextIndex = stops.indexOfFirst { !it.hasReached }
            if (nextIndex != -1) {
                stops[nextIndex].hasReached = true
                distanceCovered = stops[nextIndex].dist
                updateDistanceUI()
                updateProgressBar()
                adapter.notifyDataSetChanged()
            }
        }

        // "Switch" button toggles between Km and Miles.
        btnSwitch.setOnClickListener {
            distanceUnit = !distanceUnit
            updateTotalUI()
            updateDistanceUI()
            adapter.distanceUnit = distanceUnit
            adapter.notifyDataSetChanged()
            btnSwitch.text = if (distanceUnit) "Km" else "Miles"
        }
    }

    private fun updateTotalUI() {
        val totalText = if (distanceUnit) {
            String.format(Locale.getDefault(), "%.2f", totalDistance)
        } else {
            String.format(Locale.getDefault(), "%.2f", totalDistance * 0.621371)
        }
        tvTotalValue.text = totalText
        tvTotalUnit.text = if (distanceUnit) "Km" else "Miles"
    }

    private fun updateDistanceUI() {
        val coveredText = if (distanceUnit) {
            String.format(Locale.getDefault(), "%.2f Km", distanceCovered)
        } else {
            String.format(Locale.getDefault(), "%.2f Miles", distanceCovered * 0.621371)
        }
        tvDistanceCovered.text = coveredText

        val left = (totalDistance - distanceCovered).coerceAtLeast(0.0)
        val leftText = if (distanceUnit) {
            String.format(Locale.getDefault(), "%.2f Km", left)
        } else {
            String.format(Locale.getDefault(), "%.2f Miles", left * 0.621371)
        }
        tvDistanceLeft.text = leftText
    }

    private fun updateProgressBar() {
        val progressPercent = if (totalDistance > 0) (distanceCovered / totalDistance * 100).toInt() else 0
        progressBar.progress = progressPercent
    }
}
