package com.example.drawgamenumbergenerator

import java.io.Serializable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class NumberStat(val number: Long, val count: Int) : Serializable

class StatisticsAdapter(private val stats: List<NumberStat>) :
    RecyclerView.Adapter<StatisticsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val numberTextView: TextView = view.findViewById(R.id.numberTextView)
        val frequencyTextView: TextView = view.findViewById(R.id.frequencyTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_statistic, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stat = stats[position]
        holder.numberTextView.text = stat.number.toString()
        holder.frequencyTextView.text = stat.count.toString()
    }

    override fun getItemCount() = stats.size
}