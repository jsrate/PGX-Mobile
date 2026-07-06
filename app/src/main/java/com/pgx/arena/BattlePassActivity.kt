package com.pgx.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class BattlePassActivity : AppCompatActivity() {

    private lateinit var gameData: GameData
    private var isPremium = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_battle_pass)

        gameData = loadData()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val currentTier = 15
        val xpCurrent = 3200
        val xpNeeded = 10000

        findViewById<TextView>(R.id.txtTier).text = "Tier $currentTier / 50"
        findViewById<TextView>(R.id.txtXpNeeded).text = "$xpCurrent / $xpNeeded XP to next tier"
        findViewById<ProgressBar>(R.id.progressBar).progress = (xpCurrent * 100 / xpNeeded)

        findViewById<View>(R.id.tabFree).setOnClickListener {
            isPremium = false
            setupTabs()
            loadRewards()
        }
        findViewById<View>(R.id.tabPremium).setOnClickListener {
            if (!isPremium) {
                showPremiumDialog()
            }
        }

        setupTabs()
        loadRewards()
    }

    private fun setupTabs() {
        val tabFree = findViewById<View>(R.id.tabFree)
        val tabPremium = findViewById<View>(R.id.tabPremium)

        if (isPremium) {
            tabFree.setBackgroundResource(R.drawable.card)
            tabPremium.setBackgroundResource(R.drawable.btn_orange)
        } else {
            tabFree.setBackgroundResource(R.drawable.btn_orange)
            tabPremium.setBackgroundResource(R.drawable.card)
        }
    }

    private fun showPremiumDialog() {
        AlertDialog.Builder(this)
            .setTitle("Unlock Premium Track?")
            .setMessage("Premium Battle Pass costs 750 VoidStars and includes exclusive rewards at every tier!")
            .setPositiveButton("Unlock (750 ★)") { _, _ ->
                if (gameData.player.vs >= 750) {
                    gameData.player.vs -= 750
                    isPremium = true
                    saveData()
                    setupTabs()
                    loadRewards()
                    Toast.makeText(this, "Premium track unlocked!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Not enough VoidStars!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadRewards() {
        val rewards = generateRewards()
        val list = findViewById<RecyclerView>(R.id.battlePassList)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = BattlePassAdapter(rewards, isPremium) { reward ->
            if (!reward.claimed) {
                Toast.makeText(this, "Tier ${reward.tier}: ${reward.reward}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun generateRewards(): List<BattlePassReward> {
        val freeRewards = listOf(
            BattlePassReward(1, "100 NC", "free", true),
            BattlePassReward(5, "Dragon Wings", "free", false),
            BattlePassReward(10, "300 NC", "free", false),
            BattlePassReward(15, "Thunder Effect", "free", false),
            BattlePassReward(20, "500 NC", "free", false),
            BattlePassReward(25, "Victory Dance", "free", false),
            BattlePassReward(30, "750 NC", "free", false),
            BattlePassReward(35, "Frost Aura", "free", false),
            BattlePassReward(40, "1000 NC", "free", false),
            BattlePassReward(50, "Legendary Crate", "free", false)
        )

        val premiumRewards = listOf(
            BattlePassReward(1, "Void Cloak Skin", "premium", false),
            BattlePassReward(5, "200 NC + Emote", "premium", false),
            BattlePassReward(10, "Phoenix Wings", "premium", false),
            BattlePassReward(15, "500 NC + Border", "premium", false),
            BattlePassReward(20, "Dragon Knight Skin", "premium", false),
            BattlePassReward(25, "750 NC + Announcer", "premium", false),
            BattlePassReward(30, "Crystal Staff Skin", "premium", false),
            BattlePassReward(35, "1000 NC + Icon", "premium", false),
            BattlePassReward(40, "Neon Saber Skin", "premium", false),
            BattlePassReward(50, "LEGENDARY Phoenix Lord Skin", "premium", false)
        )

        return if (isPremium) freeRewards + premiumRewards else freeRewards
    }

    private fun saveData() {
        val json = com.google.gson.Gson().toJson(gameData)
        getSharedPreferences("pgx", MODE_PRIVATE).edit().putString("data", json).apply()
    }

    private fun loadData(): GameData {
        val json = getSharedPreferences("pgx", MODE_PRIVATE).getString("data", null)
        return if (json != null) {
            try { com.google.gson.Gson().fromJson(json, GameData::class.java) } catch (e: Exception) { GameData() }
        } else GameData()
    }
}

data class BattlePassReward(
    val tier: Int,
    val reward: String,
    val track: String,
    val claimed: Boolean
)

class BattlePassAdapter(
    private val rewards: List<BattlePassReward>,
    private val isPremium: Boolean,
    private val onRewardClick: (BattlePassReward) -> Unit
) : RecyclerView.Adapter<BattlePassAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tierText: TextView = view.findViewById(R.id.bpTier)
        val rewardText: TextView = view.findViewById(R.id.bpReward)
        val trackText: TextView = view.findViewById(R.id.bpTrack)
        val statusText: TextView = view.findViewById(R.id.bpStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_battle_pass, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val reward = rewards[position]
        holder.tierText.text = "T${reward.tier}"
        holder.rewardText.text = reward.reward
        holder.trackText.text = reward.track.uppercase()

        val trackColor = if (reward.track == "premium") R.color.accent else R.color.primary
        holder.trackText.setTextColor(ContextCompat.getColor(holder.itemView.context, trackColor))

        when {
            reward.claimed -> {
                holder.statusText.text = "CLAIMED"
                holder.itemView.alpha = 0.6f
            }
            reward.tier <= 15 -> {
                holder.statusText.text = "AVAILABLE"
                holder.itemView.alpha = 1.0f
            }
            else -> {
                holder.statusText.text = "LOCKED"
                holder.itemView.alpha = 0.4f
            }
        }

        holder.itemView.setOnClickListener { onRewardClick(reward) }
    }

    override fun getItemCount() = rewards.size
}
