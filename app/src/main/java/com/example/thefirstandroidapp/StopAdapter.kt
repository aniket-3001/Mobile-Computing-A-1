package com.example.thefirstandroidapp

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class StopAdapter(
    private val context: Context,
    private var stops: List<Stop>,
    var distanceUnit: Boolean  // true for Km; false for Miles
) : RecyclerView.Adapter<StopAdapter.StopViewHolder>() {

    inner class StopViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAirportName: TextView = itemView.findViewById(R.id.tvAirportName)
        val tvDistance: TextView = itemView.findViewById(R.id.tvDistance)
        val tvVisa: TextView = itemView.findViewById(R.id.tvVisa)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StopViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.list_item_stop, parent, false)
        return StopViewHolder(view)
    }

    override fun onBindViewHolder(holder: StopViewHolder, position: Int) {
        val stop = stops[position]

        // Set airport name
        holder.tvAirportName.text = stop.name

        // Format the distance based on the selected unit.
        val distanceText = if (distanceUnit) {
            String.format(Locale.getDefault(), "%.2f", stop.dist)
        } else {
            String.format(Locale.getDefault(), "%.2f", stop.dist * 0.621371)
        }
        holder.tvDistance.text = distanceText

        // Determine visa approval indicator.
        val nextStop = if (position < stops.size - 1) stops[position + 1] else null
        val visaText = if (nextStop != null) {
            if (stop.country == nextStop.country) "✖" else "✔"
        } else {
            "End"
        }
        holder.tvVisa.text = visaText

        // Calculate time to next stop assuming a speed of 100 km/hr.
        val timeText = if (nextStop != null) {
            val time = (nextStop.dist - stop.dist).coerceAtLeast(0.0) / 100.0
            String.format(Locale.getDefault(), "%.2f hrs", time)
        } else {
            "End"
        }
        holder.tvTime.text = timeText

        // Set background color based on whether the stop has been reached.
        holder.itemView.setBackgroundColor(
            if (stop.hasReached) Color.GREEN else Color.parseColor("#90EE90")
        )
    }

    override fun getItemCount(): Int = stops.size

    // Optional: If you want to update the entire list later
    fun updateStops(newStops: List<Stop>) {
        stops = newStops
        notifyDataSetChanged()
    }
}
