package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson

class MainActivity : AppCompatActivity() {

    lateinit var gameData: GameData
    private lateinit var txtNc: TextView
    private lateinit var txtVs: TextView
    private lateinit var txtRd: TextView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameData = loadData()
        txtNc = findViewById(R.id.txtNc)
        txtVs = findViewById(R.id.txtVs)
        txtRd = findViewById(R.id.txtRd)
        bottomNav = findViewById(R.id.bottomNav)

        setupBottomNav()
        updateCurrencyUI()

        if (savedInstanceState == null) {
            showFragment(HomeFragment())
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    override fun onResume() {
        super.onResume()
        gameData = loadData()
        updateCurrencyUI()
    }

    private fun setupBottomNav() {
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showFragment(HomeFragment())
                    true
                }
                R.id.nav_store -> {
                    showFragment(StoreFragment())
                    true
                }
                R.id.nav_play -> {
                    showQueueDialog()
                    false
                }
                R.id.nav_social -> {
                    showFragment(SocialFragment())
                    true
                }
                R.id.nav_profile -> {
                    showFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun showNewsScreen() {
        bottomNav.selectedItemId = R.id.nav_social
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragmentContainer, NewsFragment())
            .commit()
    }

    fun showQueueDialog() {
        if (!UserManager.isLoggedIn) {
            startActivity(Intent(this, AuthActivity::class.java))
            return
        }

        val loadingDialog = android.app.AlertDialog.Builder(this)
            .setTitle("Joining Tournament...")
            .setMessage("Finding live tournament and auto-joining...")
            .setCancelable(false)
            .create()
        loadingDialog.show()

        TournamentRepository.autoJoinLiveTournament { success, message ->
            runOnUiThread {
                loadingDialog.dismiss()
                android.app.AlertDialog.Builder(this)
                    .setTitle(if (success) "Success!" else "Join Tournament")
                    .setMessage(message ?: "Unknown result")
                    .setPositiveButton("OK") { _, _ ->
                        if (success) {
                            startActivity(Intent(this, MatchIdsActivity::class.java))
                        }
                    }
                    .setNeutralButton("Browse All") { _, _ ->
                        startActivity(Intent(this, TournamentListActivity::class.java))
                    }
                    .setNegativeButton("Leaderboard") { _, _ ->
                        startActivity(Intent(this, LeaderboardActivity::class.java))
                    }
                    .show()
            }
        }
    }

    fun claimDaily() {
        if (gameData.player.dailyClaimed) return
        val reward = gameData.dailyRewards.getOrElse(gameData.player.dailyDay) { 100 }
        gameData.player.nc += reward
        gameData.player.dailyClaimed = true
        gameData.player.dailyDay = (gameData.player.dailyDay % 7) + 1
        saveData()
        updateCurrencyUI()
        android.widget.Toast.makeText(this, "Claimed $reward NovaCred!", android.widget.Toast.LENGTH_SHORT).show()
        syncGameDataToFirebase()
    }

    fun addNC(amount: Int) {
        gameData.player.nc += amount
        saveData()
        updateCurrencyUI()
    }

    fun addVS(amount: Int) {
        gameData.player.vs += amount
        saveData()
        updateCurrencyUI()
    }

    fun updateCurrencyUI() {
        txtNc.text = "${gameData.player.nc}"
        txtVs.text = "${gameData.player.vs}"
        txtRd.text = "${gameData.player.rd}"
    }

    fun saveData() {
        val json = Gson().toJson(gameData)
        getSharedPreferences("pgx", MODE_PRIVATE).edit().putString("data", json).apply()
        syncGameDataToFirebase()
    }

    fun loadData(): GameData {
        val json = getSharedPreferences("pgx", MODE_PRIVATE).getString("data", null)
        return if (json != null) {
            try {
                Gson().fromJson(json, GameData::class.java)
            } catch (e: Exception) {
                GameData()
            }
        } else {
            GameData()
        }
    }

    private fun syncGameDataToFirebase() {
        if (!UserManager.isLoggedIn) return
        UserManager.syncGameData(gameData) {}
    }
}
