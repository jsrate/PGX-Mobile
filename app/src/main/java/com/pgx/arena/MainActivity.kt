package com.pgx.arena

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var gameData: GameData
    private lateinit var txtNc: TextView
    private lateinit var txtVs: TextView
    private lateinit var txtRd: TextView
    private lateinit var bottomNav: LinearLayout
    private lateinit var contentFrame: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameData = loadData()
        txtNc = findViewById(R.id.txtNc)
        txtVs = findViewById(R.id.txtVs)
        txtRd = findViewById(R.id.txtRd)
        contentFrame = findViewById(R.id.contentFrame)

        setupBottomNav()
        updateCurrencyUI()
        showScreen("home")
    }

    private fun setupBottomNav() {
        val btnHome = findViewById<LinearLayout>(R.id.btnHome)
        val btnStore = findViewById<LinearLayout>(R.id.btnStore)
        val btnPlay = findViewById<LinearLayout>(R.id.btnPlay)
        val btnSocial = findViewById<LinearLayout>(R.id.btnSocial)
        val btnProfile = findViewById<LinearLayout>(R.id.btnProfile)

        btnHome.setOnClickListener { showScreen("home") }
        btnStore.setOnClickListener { showScreen("store") }
        btnPlay.setOnClickListener { showScreen("queue") }
        btnSocial.setOnClickListener { showScreen("social") }
        btnProfile.setOnClickListener { showScreen("profile") }
    }

    private fun showScreen(screen: String) {
        updateNavHighlight(screen)
        when (screen) {
            "home" -> showHomeScreen()
            "store" -> showStoreScreen()
            "social" -> showSocialScreen()
            "profile" -> showProfileScreen()
            "queue" -> showQueueDialog()
        }
    }

    private fun showHomeScreen() {
        val view = layoutInflater.inflate(R.layout.screen_home, contentFrame, false)
        contentFrame.removeAllViews()
        contentFrame.addView(view)

        val txtGreeting = view.findViewById<TextView>(R.id.txtGreeting)
        val txtLevel = view.findViewById<TextView>(R.id.txtLevel)
        val txtRank = view.findViewById<TextView>(R.id.txtRank)
        val txtGames = view.findViewById<TextView>(R.id.txtGames)
        val txtWinRate = view.findViewById<TextView>(R.id.txtWinRate)
        val txtKda = view.findViewById<TextView>(R.id.txtKda)

        txtGreeting.text = "Welcome, ${gameData.player.name}"
        txtLevel.text = "Level ${gameData.player.level}"
        txtRank.text = "${gameData.player.rank} ${gameData.player.rankDiv}"
        txtGames.text = "${gameData.player.totalGames}"
        val wr = if (gameData.player.totalGames > 0) {
            (gameData.player.wins * 100 / gameData.player.totalGames)
        } else 0
        txtWinRate.text = "$wr%"
        val kda = if (gameData.player.deaths > 0) {
            String.format("%.1f", (gameData.player.kills + gameData.player.assists).toFloat() / gameData.player.deaths)
        } else "0.0"
        txtKda.text = kda

        // Mode buttons
        view.findViewById<LinearLayout>(R.id.modeRanked).setOnClickListener { showQueueDialog() }
        view.findViewById<LinearLayout>(R.id.modeDraft).setOnClickListener { showQueueDialog() }
        view.findViewById<LinearLayout>(R.id.modeTurbo).setOnClickListener { showQueueDialog() }

        // Daily reward
        val btnDaily = view.findViewById<Button>(R.id.btnDaily)
        if (gameData.player.dailyClaimed) {
            btnDaily.isEnabled = false
            btnDaily.text = "Claimed Today"
        }
        btnDaily.setOnClickListener { claimDaily(view) }
    }

    private fun showStoreScreen() {
        val view = layoutInflater.inflate(R.layout.screen_store, contentFrame, false)
        contentFrame.removeAllViews()
        contentFrame.addView(view)

        val listView = view.findViewById<ListView>(R.id.storeList)
        val adapter = StoreAdapter(this, gameData.shop, gameData) {
            updateCurrencyUI()
            showStoreScreen()
        }
        listView.adapter = adapter
    }

    private fun showSocialScreen() {
        val view = layoutInflater.inflate(R.layout.screen_social, contentFrame, false)
        contentFrame.removeAllViews()
        contentFrame.addView(view)

        val listView = view.findViewById<ListView>(R.id.friendList)
        val friends = listOf(
            Friend("NovaStar", "In Game", "🦊", true),
            Friend("CyberWolf", "In Queue", "🐺", true),
            Friend("ThunderBolt", "Online", "⚡", true),
            Friend("PixelNinja", "Idle", "🎯", false),
            Friend("StormBlade", "Online", "🗡️", true)
        )
        listView.adapter = FriendAdapter(this, friends)
    }

    private fun showProfileScreen() {
        val view = layoutInflater.inflate(R.layout.screen_profile, contentFrame, false)
        contentFrame.removeAllViews()
        contentFrame.addView(view)

        val p = gameData.player
        view.findViewById<TextView>(R.id.profileName).text = p.name
        view.findViewById<TextView>(R.id.profileTag).text = p.tag
        view.findViewById<TextView>(R.id.profileLevel).text = "Level ${p.level}"
        view.findViewById<TextView>(R.id.profileRank).text = "${p.rank} ${p.rankDiv}"
        view.findViewById<TextView>(R.id.profileLp).text = "${p.lp} / 100 LP"
        view.findViewById<TextView>(R.id.profileGames).text = "${p.totalGames}"
        val wr = if (p.totalGames > 0) (p.wins * 100 / p.totalGames) else 0
        view.findViewById<TextView>(R.id.profileWinrate).text = "$wr%"
        view.findViewById<TextView>(R.id.profileKills).text = "${p.kills}"

        // Missions
        val missionList = view.findViewById<ListView>(R.id.missionList)
        missionList.adapter = MissionAdapter(this, gameData.missions) { mission ->
            if (mission.progress >= mission.total) {
                addNC(mission.reward)
                mission.progress = 0
                toast("Claimed ${mission.reward} NovaCred!")
                showProfileScreen()
            }
        }

        // Reset button
        view.findViewById<Button>(R.id.btnReset).setOnClickListener {
            getSharedPreferences("pgx", MODE_PRIVATE).edit().clear().apply()
            gameData = GameData()
            toast("Progress reset!")
            showScreen("home")
            updateCurrencyUI()
        }
    }

    private fun showQueueDialog() {
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Finding Match...")
            .setMessage("Estimated wait: ~15s\n\nTap Cancel to simulate match")
            .setNegativeButton("Cancel") { _, _ ->
                val result = simulateMatch()
                val msg = if (result.first) "Victory!" else "Defeat!"
                val msg2 = "${result.second.k}/${result.second.d}/${result.second.a} KDA\n+${result.second.nc} NovaCred earned!"
                android.app.AlertDialog.Builder(this)
                    .setTitle(msg)
                    .setMessage(msg2)
                    .setPositiveButton("OK", null)
                    .show()
                updateCurrencyUI()
                showScreen("home")
            }
            .create()
        dialog.show()
    }

    private fun simulateMatch(): Pair<Boolean, MatchResult> {
        val won = Math.random() > 0.45
        val k = (Math.random() * 15 + 2).toInt()
        val d = (Math.random() * 10 + 1).toInt()
        val a = (Math.random() * 12 + 1).toInt()
        val nc = if (won) 50 + (Math.random() * 30).toInt() else 10
        val xp = if (won) 150 + (Math.random() * 100).toInt() else 50

        addNC(nc)
        gameData.player.kills += k
        gameData.player.deaths += d
        gameData.player.assists += a
        gameData.player.totalGames++
        if (won) gameData.player.wins++
        gameData.player.xp += xp

        if (gameData.player.xp >= gameData.player.xpMax) {
            gameData.player.xp -= gameData.player.xpMax
            gameData.player.level++
            addNC(100)
            toast("Level Up! Level ${gameData.player.level}")
        }

        // Update missions
        gameData.missions.forEach { m ->
            when {
                m.name.contains("Win") && won -> m.progress = minOf(m.progress + 1, m.total)
                m.name.contains("Eliminations") -> m.progress = minOf(m.progress + k, m.total)
                m.name.contains("Play") -> m.progress = minOf(m.progress + 1, m.total)
                m.name.contains("Damage") -> m.progress = minOf(m.progress + k * 120, m.total)
                m.name.contains("Assists") -> m.progress = minOf(m.progress + a, m.total)
            }
        }

        saveData()
        return Pair(won, MatchResult(won, k, d, a, nc))
    }

    private fun claimDaily(view: View) {
        if (gameData.player.dailyClaimed) return
        val reward = gameData.dailyRewards.getOrElse(gameData.player.dailyDay) { 100 }
        addNC(reward)
        gameData.player.dailyClaimed = true
        gameData.player.dailyDay = (gameData.player.dailyDay % 7) + 1
        saveData()
        toast("Claimed $reward NovaCred!")
        showHomeScreen()
    }

    private fun addNC(amount: Int) {
        gameData.player.nc += amount
        saveData()
        updateCurrencyUI()
    }

    private fun addVS(amount: Int) {
        gameData.player.vs += amount
        saveData()
        updateCurrencyUI()
    }

    private fun addRD(amount: Int) {
        gameData.player.rd += amount
        saveData()
        updateCurrencyUI()
    }

    private fun updateCurrencyUI() {
        txtNc.text = "${gameData.player.nc}"
        txtVs.text = "${gameData.player.vs}"
        txtRd.text = "${gameData.player.rd}"
    }

    private fun updateNavHighlight(screen: String) {
        val ids = listOf(R.id.btnHome, R.id.btnStore, R.id.btnPlay, R.id.btnSocial, R.id.btnProfile)
        val screens = listOf("home", "store", "queue", "social", "profile")
        ids.forEachIndexed { index, id ->
            val item = findViewById<LinearLayout>(id)
            val icon = item.findViewById<ImageView>(R.id.navIcon)
            val label = item.findViewById<TextView>(R.id.navLabel)
            if (screens[index] == screen) {
                icon.setColorFilter(ContextCompat.getColor(this, R.color.saffron))
                label.setTextColor(ContextCompat.getColor(this, R.color.saffron))
            } else {
                icon.setColorFilter(ContextCompat.getColor(this, R.color.gray))
                label.setTextColor(ContextCompat.getColor(this, R.color.gray))
            }
        }
    }

    private fun saveData() {
        val json = Gson().toJson(gameData)
        getSharedPreferences("pgx", MODE_PRIVATE).edit().putString("data", json).apply()
    }

    private fun loadData(): GameData {
        val json = getSharedPreferences("pgx", MODE_PRIVATE).getString("data", null)
        return if (json != null) {
            Gson().fromJson(json, GameData::class.java)
        } else {
            GameData()
        }
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    data class MatchResult(val won: Boolean, val k: Int, val d: Int, val a: Int, val nc: Int)
}
