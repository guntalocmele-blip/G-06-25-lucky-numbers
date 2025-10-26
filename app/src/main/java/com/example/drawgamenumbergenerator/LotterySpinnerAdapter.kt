package com.example.drawgamenumbergenerator

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class LotterySpinnerAdapter(context: Context, lotteryList: List<LotteryItem>) :
    ArrayAdapter<LotteryItem>(context, 0, lotteryList) {
    fun getPositionByName(lotteryName: String): Int {
        for (i in 0 until count) {
            val item = getItem(i)
            if (item is LotteryItem && item.name.equals(lotteryName, ignoreCase = true)) {
                return i
            }
        }
        return -1
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createItemView(position, convertView, parent)
    }

    private fun createItemView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.spinner_item_with_logo, parent, false)

        val item = getItem(position)

        val logo = view.findViewById<ImageView>(R.id.lotteryLogo)
        val name = view.findViewById<TextView>(R.id.lotteryName)

        if (item != null) {
            logo.setImageResource(item.logoResId)
            name.text = item.name
        }

        return view
    }
}
