package com.example.drawgamenumbergenerator

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.drawgamenumbergenerator.databinding.ActivityGenerateBinding // Correct import for View Binding
import com.google.android.material.navigation.NavigationView

class GenerateActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityGenerateBinding
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGenerateBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        setupNavigationDrawer()
        setupSpinner()
        setupGenerateButton()
        handlePreselection()
    }

    private fun setupNavigationDrawer() {
        drawerLayout = binding.drawerLayout
        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        binding.navView.setNavigationItemSelectedListener(this)
    }

    private fun setupSpinner() {
        val lotteries = listOf(
            LotteryItem("Eurojackpot", R.drawable.eurojackpot),
            LotteryItem("Viking lotto", R.drawable.vikinglotto)
        )
        val adapter = LotterySpinnerAdapter(this, lotteries)
        binding.lotterySpinner.adapter = adapter
    }

    private fun setupGenerateButton() {
        binding.generateButton.setOnClickListener {
            val selectedItem = binding.lotterySpinner.selectedItem as? LotteryItem
            if (selectedItem != null) {
                generateNumbers(selectedItem)
            } else {
                Toast.makeText(this, "Please select a lottery first.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handlePreselection() {
        val selectedLotteryName = intent.getStringExtra("SELECTED_LOTTERY_NAME")
        if (selectedLotteryName != null) {
            // Access the spinner from the binding object with preselected value
            val adapter = binding.lotterySpinner.adapter as LotterySpinnerAdapter
            val position = adapter.getPositionByName(selectedLotteryName)
            if (position != -1) {
                binding.lotterySpinner.setSelection(position)
                generateNumbers(adapter.getItem(position) as LotteryItem)
            }
        }
    }

    private fun generateNumbers(lottery: LotteryItem) {
        val mainNumbers: List<Int>
        val additionalNumbers: List<Int>
        val additionalLabel: String
        when {
            lottery.name.startsWith("Eurojackpot") -> {
                mainNumbers = generateUniqueNumbers(5, 50)
                additionalNumbers = generateUniqueNumbers(2, 12)
                additionalLabel = getString(R.string.results_euro_numbers)
            }
            lottery.name.startsWith("Viking") -> {
                mainNumbers = generateUniqueNumbers(6, 48)
                additionalNumbers = generateUniqueNumbers(1, 5)
                additionalLabel = getString(R.string.results_viking_number)
            }
            else -> {
                Toast.makeText(this, "Unknown lottery type selected.", Toast.LENGTH_SHORT).show()
                return
            }
        }

        with(binding) {
            mainNumbersResult.text = mainNumbers.joinToString(", ")
            additionalNumbersResult.text = additionalNumbers.joinToString(", ")
            additionalNumbersLabel.text = additionalLabel
            resultsTable.visibility = View.VISIBLE // Make the table visible
        }
    }

    private fun generateUniqueNumbers(count: Int, max: Int): List<Int> {
        return (1..max).shuffled().take(count).sorted()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            R.id.nav_generate -> { }
            R.id.nav_results -> {
                startActivity(Intent(this, ResultsActivity::class.java))
                finish()
            }
            R.id.nav_statistics -> {
                startActivity(Intent(this, StatisticsActivity::class.java))
                finish()
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }
}