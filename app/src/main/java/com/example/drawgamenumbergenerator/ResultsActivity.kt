package com.example.drawgamenumbergenerator

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.drawgamenumbergenerator.databinding.ActivityResultsMainBinding // IMPORTANT: Change binding class
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ResultsActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityResultsMainBinding
    private lateinit var drawerLayout: DrawerLayout

    private lateinit var resultsRecyclerView: RecyclerView
    private lateinit var resultsList: ArrayList<DrawResult>
    private lateinit var resultsAdapter: DrawResultsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultsMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.appBarResults.toolbarResults
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Draw Results"

        drawerLayout = binding.drawerLayoutResults
        val navView: NavigationView = binding.navViewResults

        val toggle = ActionBarDrawerToggle(
            this, drawerLayout, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        navView.setNavigationItemSelectedListener(this)

        resultsRecyclerView = binding.appBarResults.resultsRecyclerView
        resultsRecyclerView.layoutManager = LinearLayoutManager(this)
        resultsRecyclerView.setHasFixedSize(true)

        resultsList = arrayListOf()
        resultsAdapter = DrawResultsAdapter(resultsList)
        resultsRecyclerView.adapter = resultsAdapter

        fetchAllResultsData()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                finish()
            }
            R.id.nav_generate -> {
                startActivity(Intent(this, GenerateActivity::class.java))
                finish()
            }
            R.id.nav_results -> { }
            R.id.nav_statistics -> {
                startActivity(Intent(this, StatisticsActivity::class.java))
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onResume() {
        super.onResume()
        // Set the "Results" item as selected when the activity is active
        binding.navViewResults.setCheckedItem(R.id.nav_results)
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    private fun fetchAllResultsData() {
        // ... your existing fetchAllResultsData function remains exactly the same ...
        val databaseRoot = FirebaseDatabase.getInstance().getReference("draw_results")

        databaseRoot.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                resultsList.clear()
                if (snapshot.exists()) {
                    for (lotterySnapshot in snapshot.children) {
                        val lotteryName = lotterySnapshot.key ?: "Unknown Lottery"
                        for (dateSnapshot in lotterySnapshot.children) {
                            val drawResult = dateSnapshot.getValue(DrawResult::class.java)
                            if (drawResult != null) {
                                drawResult.lotteryName = lotteryName.replaceFirstChar { it.titlecase() }
                                drawResult.drawDate = dateSnapshot.key ?: "Unknown Date"
                                resultsList.add(drawResult)
                            }
                        }
                    }
                    resultsList.sortByDescending { it.drawDate }
                    resultsAdapter.notifyDataSetChanged()
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ResultsActivity, "Failed to load results: ${error.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}