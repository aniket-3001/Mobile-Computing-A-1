package com.example.thefirstandroidapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.thefirstandroidapp.databinding.ListItemStopBinding
import java.math.BigDecimal
import java.math.RoundingMode

class StopAdapter(
    private val stops: List<Stop>,
    private val isKmMode: () -> Boolean  // pass a lambda that returns whether we are in Km or not
) : RecyclerView.Adapter<StopAdapter.StopViewHolder>() {

    companion object {
        private const val SPEED_KM_PER_HOUR = 100.0
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StopViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemStopBinding.inflate(inflater, parent, false)
        return StopViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StopViewHolder, position: Int) {
        val stop = stops[position]
        val nextStop = stops.getOrNull(position + 1)

        // background color
        if (stop.hasReached) {
            holder.binding.itemContainer.setBackgroundColor(Color.RED)
        } else {
            holder.binding.itemContainer.setBackgroundColor(Color.GREEN)
        }

        // airport name
        holder.binding.tvAirport.text = stop.name

        // distance (km or miles)
        val distanceText = if (isKmMode()) {
            // show 2 decimals
            val kmVal = BigDecimal(stop.dist).setScale(2, RoundingMode.HALF_EVEN)
            kmVal.toString()
        } else {
            val miles = stop.dist * 0.621371
            val miVal = BigDecimal(miles).setScale(2, RoundingMode.HALF_EVEN)
            miVal.toString()
        }
        holder.binding.tvDistance.text = distanceText

        // visa
        val visaText = if (nextStop != null) {
            if (stop.country == nextStop.country) "✖" else "✔"
        } else {
            "End"
        }
        holder.binding.tvVisa.text = visaText

        // time to next
        val timeText = if (nextStop != null) {
            val diff = (nextStop.dist - stop.dist).coerceAtLeast(0.0)
            val hours = diff / SPEED_KM_PER_HOUR
            val hrVal = BigDecimal(hours).setScale(2, RoundingMode.HALF_EVEN)
            "$hrVal hrs"
        } else {
            "End"
        }
        holder.binding.tvTime.text = timeText
    }

    override fun getItemCount(): Int = stops.size

    inner class StopViewHolder(val binding: ListItemStopBinding) : RecyclerView.ViewHolder(binding.root)
}
