package com.example.thefirstandroidapp

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.util.Locale

class StopAdapter(
    private val context: Context,
    private var stops: List<Stop>,
    var distanceUnit: Boolean  // true for Km; false for Miles
) : BaseAdapter() {

    override fun getCount(): Int = stops.size

    override fun getItem(position: Int): Any = stops[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        // Inflate the list_item_stop.xml layout
        val view: View = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_stop, parent, false)

        // Get references to the TextViews from the XML
        val tvAirportName = view.findViewById<TextView>(R.id.tvAirportName)
        val tvDistance = view.findViewById<TextView>(R.id.tvDistance)
        val tvVisa = view.findViewById<TextView>(R.id.tvVisa)
        val tvTime = view.findViewById<TextView>(R.id.tvTime)

        val stop = stops[position] // get the current Stop item

        tvAirportName.text = stop.name // set the airport name

        val distanceText = if (distanceUnit) {
            String.format(Locale.getDefault(), "%.2f", stop.dist)
        } else {
            String.format(Locale.getDefault(), "%.2f", stop.dist * 0.621371)
        }

        tvDistance.text = distanceText

        val nextStop = if (position < stops.size - 1) stops[position + 1] else null

        val visaText = if (nextStop != null) {
            if (stop.country == nextStop.country) "✖" else "✔"
        } else {
            "End"
        }

        tvVisa.text = visaText

        // Calculate time to next stop assuming a speed of 100 km/hr
        val timeText = if (nextStop != null) {
            val time = (nextStop.dist - stop.dist).coerceAtLeast(0.0) / 100.0
            String.format(Locale.getDefault(), "%.2f hrs", time)
        } else {
            "End"
        }

        tvTime.text = timeText

        view.setBackgroundColor(if (stop.hasReached) Color.GREEN else Color.parseColor("#90EE90"))

        return view
    }
}
