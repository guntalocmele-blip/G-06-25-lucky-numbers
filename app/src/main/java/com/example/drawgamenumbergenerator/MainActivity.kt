package com.example.drawgamenumbergenerator

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.drawgamenumbergenerator.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var lotteryAdapter: LotteryAdapter
    private val lotteriesList = mutableListOf<Lottery>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)
        supportActionBar?.title = getString(R.string.app_name)

        setupNavigationDrawer()

        setupRecyclerView()

        fetchLotteryData()
    }

    private fun setupNavigationDrawer() {
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.appBarMain.toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
        binding.navView.setNavigationItemSelectedListener(this)
    }

    private fun setupRecyclerView() {
        lotteryAdapter = LotteryAdapter(lotteriesList)
        // Access the RecyclerView through the nested binding objects
        val recyclerView = binding.appBarMain.contentMain.lotteriesRecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = lotteryAdapter
    }

    private fun fetchLotteryData() {
        val database = FirebaseDatabase.getInstance().getReference("lotteries")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                lotteriesList.clear()
                if (snapshot.exists()) {
                    for (lotterySnapshot in snapshot.children) {
                        val lottery = lotterySnapshot.getValue(Lottery::class.java)
                        if (lottery != null) {
                            lotteriesList.add(lottery)
                        }
                    }
                    lotteriesList.sortBy { it.name }
                    lotteryAdapter.updateData(lotteriesList)
                } else {
                    // Handle case where the 'lotteries' node doesn't exist
                    Toast.makeText(this@MainActivity, "Lottery data not found in database.", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Kļūda ielādējot datus.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> { /* Already here */ }
            R.id.nav_generate -> startActivity(Intent(this, GenerateActivity::class.java))
            R.id.nav_results -> startActivity(Intent(this, ResultsActivity::class.java))
            R.id.nav_statistics -> startActivity(Intent(this, StatisticsActivity::class.java))
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}