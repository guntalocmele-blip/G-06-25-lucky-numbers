package com.example.drawgamenumbergenerator

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DrawResultsAdapter(private val resultsList: List<DrawResult>) :
    RecyclerView.Adapter<DrawResultsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val lotteryLogo: ImageView = view.findViewById(R.id.lotteryLogo)
        val lotteryName: TextView = view.findViewById(R.id.lotteryName)
        val drawDate: TextView = view.findViewById(R.id.drawDate)
        val mainNumbers: TextView = view.findViewById(R.id.mainNumbers)
        // This label is already defined in the layout, we just need a reference
        val additionalNumbersLabel: TextView = view.findViewById(R.id.additionalNumbersLabel) // <-- ADD THIS
        val additionalNumbers: TextView = view.findViewById(R.id.additionalNumbers)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_draw_result, parent, false)
        return ViewHolder(view)
    }

     override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = resultsList[position]

        // Set the static data
        holder.lotteryName.text = result.lotteryName
        holder.drawDate.text = result.drawDate
        holder.mainNumbers.text = result.main_numbers.joinToString(", ")
        holder.additionalNumbers.text = result.extra_numbers.joinToString(", ")

        // Set the logo and the correct label for additional numbers
        when {
            result.lotteryName.startsWith("Eurojackpot") -> {
                holder.lotteryLogo.setImageResource(R.drawable.eurojackpot)
                holder.additionalNumbersLabel.text = holder.itemView.context.getString(R.string.results_euro_numbers)
            }
            result.lotteryName.startsWith("Viking") -> {
                holder.lotteryLogo.setImageResource(R.drawable.vikinglotto)
                holder.additionalNumbersLabel.text = holder.itemView.context.getString(R.string.results_viking_number)
            }
            else -> {
                // Handle other lotteries or provide a default
                holder.lotteryLogo.setImageResource(R.drawable.ic_launcher_foreground) // Default image
                holder.additionalNumbersLabel.text = "Papildskaitļi:" // Default text
            }
        }
    }

    override fun getItemCount() = resultsList.size
}