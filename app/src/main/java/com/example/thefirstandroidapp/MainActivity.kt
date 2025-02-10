package com.example.thefirstandroidapp

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.thefirstandroidapp.databinding.ActivityMainBinding
import com.example.thefirstandroidapp.databinding.ListItemStopBinding
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    // We'll use view binding for the main layout as well
    private lateinit var binding: ActivityMainBinding

    private val stops = mutableListOf<Stop>()
    private var isKm = true
    private var distanceCovered = 0.0
    private var totalDistance = 0.0f  // store as float for convenience with progress
    private var adapter: StopAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Use view binding for activity_main.xml
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load stops from raw
        stops.addAll(loadStopsFromRaw(this))

        // Compute total distance as the max dist among stops
        val maxDist = stops.maxOfOrNull { it.dist } ?: 0.0
        totalDistance = maxDist.toFloat()

        // Initialize UI
        initUI()
    }

    private fun initUI() {
        // Set up default “Total” info
        updateTopRow()

        // Check how many stops
        if (stops.size > 3) {
            // Show the header row
            binding.headerRow.visibility = View.VISIBLE

            // Show the RecyclerView
            binding.recyclerStops.visibility = View.VISIBLE
            binding.containerSmallList.visibility = View.GONE

            // Setup the recycler
            binding.recyclerStops.layoutManager = LinearLayoutManager(this)
            adapter = StopAdapter(stops) { isKm }  // pass a lambda returning isKm
            binding.recyclerStops.adapter = adapter

        } else {
            // For 3 or fewer stops, use a traditional approach
            binding.headerRow.visibility = View.VISIBLE
            binding.recyclerStops.visibility = View.GONE
            binding.containerSmallList.visibility = View.VISIBLE
            populateSmallList()
        }

        // Handle “Reached” button
        binding.btnReached.setOnClickListener {
            markNextStopAsReached()
        }

        // Handle “Switch” button
        binding.btnSwitchUnit.setOnClickListener {
            isKm = !isKm
            // If we are in Km mode, show "Km" on the button, otherwise "Miles"
            binding.btnSwitchUnit.text = if (isKm) "Km" else "Miles"
            updateTopRow()

            // If using RecyclerView, notify adapter
            adapter?.notifyDataSetChanged()

            // If we have the small list container, re-populate
            if (stops.size <= 3) {
                populateSmallList()
            }
        }
    }

    /**
     * For 3 or fewer stops, we inflate list_item_stop.xml into containerSmallList
     */
    private fun populateSmallList() {
        binding.containerSmallList.removeAllViews()

        val inflater = LayoutInflater.from(this)
        val speedInKmPerHour = 100.0

        for (i in stops.indices) {
            val stop = stops[i]
            val nextStop = stops.getOrNull(i + 1)

            // Inflate the row
            val rowBinding = ListItemStopBinding.inflate(inflater, binding.containerSmallList, false)

            // Background color
            val bgColor = if (stop.hasReached) Color.RED else Color.GREEN
            rowBinding.itemContainer.setBackgroundColor(bgColor)

            // Airport name
            rowBinding.tvAirport.text = stop.name

            // Distance
            val distanceValue = if (isKm) {
                BigDecimal(stop.dist).setScale(2, RoundingMode.HALF_EVEN).toString()
            } else {
                val miles = stop.dist * 0.621371
                BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN).toString()
            }
            rowBinding.tvDistance.text = distanceValue

            // Visa
            val visaText = if (nextStop != null) {
                if (stop.country == nextStop.country) "✖" else "✔"
            } else {
                "End"
            }
            rowBinding.tvVisa.text = visaText

            // Time
            val timeText = if (nextStop != null) {
                val diff = (nextStop.dist - stop.dist).coerceAtLeast(0.0)
                val hours = diff / speedInKmPerHour
                val hrVal = BigDecimal(hours).setScale(2, RoundingMode.HALF_EVEN)
                "$hrVal hrs"
            } else {
                "End"
            }
            rowBinding.tvTime.text = timeText

            // Add to container
            binding.containerSmallList.addView(rowBinding.root)
        }
    }

    /**
     * Mark the next “unreached” stop as reached, update distance covered, progress
     */
    private fun markNextStopAsReached() {
        val nextIndex = stops.indexOfFirst { !it.hasReached }
        if (nextIndex != -1) {
            stops[nextIndex].hasReached = true
            distanceCovered = stops[nextIndex].dist
            updateTopRow()

            // update progress bar
            val fraction = if (totalDistance > 0f) (distanceCovered / totalDistance) else 0.0
            binding.progressBar.progress = (fraction * 100).toInt()

            // refresh the adapter or the small list
            adapter?.notifyDataSetChanged()
            if (stops.size <= 3) {
                populateSmallList()
            }
        }
    }

    /**
     * Update top row (total, covered, left, etc.)
     */
    private fun updateTopRow() {
        // totalDistance is stored as float. Convert to double for consistent formatting
        val totalDouble = totalDistance.toDouble()

        // compute text for total
        val totalVal = if (isKm) {
            BigDecimal(totalDouble).setScale(2, RoundingMode.HALF_EVEN).toString()
        } else {
            val miles = totalDouble * 0.621371
            BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN).toString()
        }
        binding.textTotalValue.text = totalVal
        binding.textTotalUnit.text = if (isKm) "Km" else "Miles"

        // covered
        val coveredVal = if (isKm) {
            val bd = BigDecimal(distanceCovered).setScale(2, RoundingMode.HALF_EVEN)
            "$bd Km"
        } else {
            val miles = distanceCovered * 0.621371
            val bd = BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN)
            "$bd Miles"
        }
        binding.textCoveredValue.text = coveredVal

        // left
        val left = (totalDouble - distanceCovered).coerceAtLeast(0.0)
        val leftVal = if (isKm) {
            val bd = BigDecimal(left).setScale(2, RoundingMode.HALF_EVEN)
            "$bd Km"
        } else {
            val miles = left * 0.621371
            val bd = BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN)
            "$bd Miles"
        }
        binding.textLeftValue.text = leftVal

        // also update progressBar if we want it in sync here
        val fraction = if (totalDistance > 0f) (distanceCovered / totalDistance) else 0.0
        binding.progressBar.progress = (fraction * 100).toInt()
    }
}
