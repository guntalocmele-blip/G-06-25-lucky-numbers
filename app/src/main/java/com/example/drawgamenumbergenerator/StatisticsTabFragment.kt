package com.example.drawgamenumbergenerator

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.Serializable

class StatisticsTabFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private var statsList: List<NumberStat> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            @Suppress("UNCHECKED_CAST")
            statsList = it.getSerializable(ARG_STATS_LIST) as? List<NumberStat> ?: emptyList()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_statistics_tab, container, false)
        recyclerView = view.findViewById(R.id.statisticsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = StatisticsAdapter(statsList)
        return view
    }

    companion object {
        private const val ARG_STATS_LIST = "stats_list"

        fun newInstance(stats: List<NumberStat>): StatisticsTabFragment {
            val fragment = StatisticsTabFragment()
            val args = Bundle()
            args.putSerializable(ARG_STATS_LIST, stats as Serializable)
            fragment.arguments = args
            return fragment
        }
    }
}