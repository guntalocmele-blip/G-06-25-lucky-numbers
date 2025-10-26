package com.example.drawgamenumbergenerator

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

data class TabData(val title: String, val stats: List<NumberStat>)

class StatisticsPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    private var tabs = listOf<TabData>()

    fun submitList(newTabs: List<TabData>) {
        tabs = newTabs
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = tabs.size

    override fun createFragment(position: Int): Fragment {
        return StatisticsTabFragment.newInstance(tabs[position].stats)
    }

    fun getPageTitle(position: Int): CharSequence {
        return tabs[position].title
    }

    override fun getItemId(position: Int): Long {
        return tabs[position].hashCode().toLong()
    }

    override fun containsItem(itemId: Long): Boolean {
        return tabs.any { it.hashCode().toLong() == itemId }
    }
}