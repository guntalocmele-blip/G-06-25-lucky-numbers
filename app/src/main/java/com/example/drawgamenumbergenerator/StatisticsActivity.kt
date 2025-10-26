package com.example.drawgamenumbergenerator

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.util.Pair
import androidx.core.view.GravityCompat
import com.example.drawgamenumbergenerator.databinding.ActivityWithDrawerBinding // Binding for the outer layout
import com.example.drawgamenumbergenerator.databinding.ActivityStatisticsBinding // Binding for the inner layout
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.navigation.NavigationView
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class StatisticsActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var drawerBinding: ActivityWithDrawerBinding
    private lateinit var contentBinding: ActivityStatisticsBinding

    private var allDrawResults = listOf<DrawResult>()
    private var selectedLottery: String? = null
    private var startDate: Long = 0
    private var endDate: Long = 0
    private lateinit var pagerAdapter: StatisticsPagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        drawerBinding = ActivityWithDrawerBinding.inflate(layoutInflater)
        setContentView(drawerBinding.root)

        contentBinding = ActivityStatisticsBinding.inflate(layoutInflater)

        drawerBinding.contentFrame.addView(contentBinding.root)

        setSupportActionBar(contentBinding.toolbar)
        supportActionBar?.title = getString(R.string.menu_statistics)

        setupNavigationDrawer()

        setupTabs()
        setupLotteryDropdown()
        setupDatePicker()

        fetchAllDrawData()
    }

    private fun setupNavigationDrawer() {
        drawerBinding.navView.setNavigationItemSelectedListener(this)
        val toggle = ActionBarDrawerToggle(
            this,
            drawerBinding.drawerLayout,
            contentBinding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerBinding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
    }

    private fun setupTabs() {
        pagerAdapter = StatisticsPagerAdapter(this)
        contentBinding.viewPager.adapter = pagerAdapter
        TabLayoutMediator(contentBinding.tabLayout, contentBinding.viewPager) { tab, position ->
            tab.text = pagerAdapter.getPageTitle(position)
        }.attach()
    }

    private fun setupLotteryDropdown() {
        val lotteries = arrayOf("Eurojackpot", "Vikinglotto")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, lotteries)
        contentBinding.lotteryAutoCompleteTextView.setAdapter(adapter)

        contentBinding.lotteryAutoCompleteTextView.setOnItemClickListener { _, _, position, _ ->
            selectedLottery = lotteries[position]
            updateLotteryLogo()
            calculateAndDisplayStatistics()
        }
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        endDate = calendar.timeInMillis
        calendar.add(Calendar.YEAR, -1)
        startDate = calendar.timeInMillis
        updateDateRangeText()

        contentBinding.dateRangeEditText.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText("Izvēlies intervālu")
                .setSelection(Pair(startDate, endDate))
                .build()
            datePicker.addOnPositiveButtonClickListener { selection ->
                startDate = selection.first
                endDate = selection.second
                updateDateRangeText()
                calculateAndDisplayStatistics()
            }
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }
    }

    private fun updateLotteryLogo() {
        contentBinding.lotteryLogo.visibility = View.VISIBLE
        when (selectedLottery) {
            "Eurojackpot" -> contentBinding.lotteryLogo.setImageResource(R.drawable.eurojackpot)
            "Vikinglotto" -> contentBinding.lotteryLogo.setImageResource(R.drawable.vikinglotto)
            else -> contentBinding.lotteryLogo.visibility = View.GONE
        }
    }

    private fun updateDateRangeText() {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        contentBinding.dateRangeEditText.setText("${sdf.format(Date(startDate))} - ${sdf.format(Date(endDate))}")
    }

    private fun fetchAllDrawData() {
        val databaseRoot = FirebaseDatabase.getInstance().getReference("draw_results")
        databaseRoot.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val results = mutableListOf<DrawResult>()
                if (snapshot.exists()) {
                    for (lotterySnapshot in snapshot.children) {
                        val lotteryName = lotterySnapshot.key ?: "Unknown"
                        for (dateSnapshot in lotterySnapshot.children) {
                            val drawResult = dateSnapshot.getValue(DrawResult::class.java)
                            if (drawResult != null) {
                                drawResult.lotteryName = lotteryName
                                drawResult.drawDate = dateSnapshot.key ?: "Unknown Date"
                                results.add(drawResult)
                            }
                        }
                    }
                }
                allDrawResults = results
                Toast.makeText(this@StatisticsActivity, "Rezultāti ielādēti.", Toast.LENGTH_SHORT).show()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@StatisticsActivity, "Kļūda ielādējot datus: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun calculateAndDisplayStatistics() {
        if (selectedLottery == null) return

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val filteredResults = allDrawResults.filter { result ->
            val resultDate = try { sdf.parse(result.drawDate)?.time ?: 0 } catch (e: Exception) { 0 }
            result.lotteryName.equals(selectedLottery, ignoreCase = true) && resultDate in startDate..endDate
        }

        if (filteredResults.isEmpty()) {
            Toast.makeText(this, "Šajā laika periodā nav datu.", Toast.LENGTH_SHORT).show()
            pagerAdapter.submitList(emptyList())
            return
        }

        val mainNumberFreq = mutableMapOf<Long, Int>()
        val extraNumberFreq = mutableMapOf<Long, Int>()
        for (result in filteredResults) {
            result.main_numbers.forEach { mainNumberFreq[it] = mainNumberFreq.getOrDefault(it, 0) + 1 }
            result.extra_numbers.forEach { extraNumberFreq[it] = extraNumberFreq.getOrDefault(it, 0) + 1 }
        }

        val sortedMainStats = mainNumberFreq.map { NumberStat(it.key, it.value) }.sortedByDescending { it.count }
        val sortedExtraStats = extraNumberFreq.map { NumberStat(it.key, it.value) }.sortedByDescending { it.count }

        val mainNumbersTitle = "Pamatskaitļi"
        val extraNumbersTitle = when (selectedLottery) {
            "Eurojackpot" -> "Papildskaitļi"
            "Vikinglotto" -> "Viking skaitlis"
            else -> "Papildskaitļi"
        }

        val tabsData = listOf(
            TabData(mainNumbersTitle, sortedMainStats),
            TabData(extraNumbersTitle, sortedExtraStats)
        )

        pagerAdapter.submitList(tabsData)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        drawerBinding.drawerLayout.closeDrawer(GravityCompat.START)
        drawerBinding.drawerLayout.postDelayed({
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                R.id.nav_generate -> {
                    startActivity(Intent(this, GenerateActivity::class.java))
                    finish()
                }
                R.id.nav_results -> {
                    startActivity(Intent(this, ResultsActivity::class.java))
                    finish()
                }
                R.id.nav_statistics -> { /* Already here, do nothing */ }
            }
        }, 200)
        return true
    }

    override fun onBackPressed() {
        if (drawerBinding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerBinding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}