package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ChampionSelectActivity : AppCompatActivity() {

    private lateinit var gameData: GameData
    private lateinit var championGrid: RecyclerView
    private lateinit var adapter: ChampionAdapter
    private var selectedRole = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_champion_select)

        gameData = loadData()
        championGrid = findViewById(R.id.championGrid)
        championGrid.layoutManager = GridLayoutManager(this, 2)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        setupRoleFilters()
        updateNcDisplay()
        loadChampions()
    }

    private fun setupRoleFilters() {
        val container = findViewById<LinearLayout>(R.id.roleFilters)
        container.removeAllViews()
        val roles = listOf("All", "Assassin", "Tank", "Mage", "Fighter", "Marksman")

        for (role in roles) {
            val btn = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                setPadding(24, 12, 24, 12)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = 8
                layoutParams = params
                background = if (role == selectedRole) {
                    ContextCompat.getDrawable(context, R.drawable.btn_orange)
                } else {
                    ContextCompat.getDrawable(context, R.drawable.card)
                }
            }

            val tv = TextView(this).apply {
                text = role
                textSize = 12f
                setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            btn.addView(tv)
            btn.setOnClickListener {
                selectedRole = role
                setupRoleFilters()
                loadChampions()
            }
            container.addView(btn)
        }
    }

    private fun loadChampions() {
        val filtered = if (selectedRole == "All") {
            gameData.champions
        } else {
            gameData.champions.filter { it.role == selectedRole }
        }
        adapter = ChampionAdapter(filtered, gameData.player.nc) { champion ->
            if (champion.owned) {
                Toast.makeText(this, "${champion.name} already owned!", Toast.LENGTH_SHORT).show()
            } else {
                showPurchaseDialog(champion)
            }
        }
        championGrid.adapter = adapter
    }

    private fun showPurchaseDialog(champion: Champion) {
        val currentNc = gameData.player.nc
        if (currentNc < champion.cost) {
            Toast.makeText(this, "Not enough NovaCred! Need ${champion.cost} NC", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Unlock ${champion.name}?")
            .setMessage("Cost: ${champion.cost} NovaCred\nYou have: $currentNc NC\n\nRole: ${champion.role}")
            .setPositiveButton("Unlock") { _, _ ->
                gameData.player.nc -= champion.cost
                val index = gameData.champions.indexOfFirst { it.id == champion.id }
                if (index >= 0) {
                    gameData.champions[index].owned = true
                }
                saveData()
                updateNcDisplay()
                loadChampions()
                Toast.makeText(this, "${champion.name} unlocked!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateNcDisplay() {
        findViewById<TextView>(R.id.txtNc).text = "◆ ${gameData.player.nc}"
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

class ChampionAdapter(
    private val champions: List<Champion>,
    private val currentNc: Int,
    private val onChampionClick: (Champion) -> Unit
) : RecyclerView.Adapter<ChampionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emojiText: TextView = view.findViewById(R.id.championEmoji)
        val nameText: TextView = view.findViewById(R.id.championName)
        val roleText: TextView = view.findViewById(R.id.championRole)
        val costText: TextView = view.findViewById(R.id.championCost)
        val statusText: TextView = view.findViewById(R.id.championStatus)
        val card: View = view.findViewById(R.id.championCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_champion, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val champion = champions[position]
        holder.emojiText.text = champion.emoji
        holder.nameText.text = champion.name
        holder.roleText.text = champion.role

        if (champion.owned) {
            holder.costText.text = "OWNED"
            holder.statusText.text = "${champion.wins}W / ${champion.losses}L"
            holder.card.alpha = 1.0f
        } else {
            holder.costText.text = "◆ ${champion.cost}"
            val canAfford = currentNc >= champion.cost
            holder.statusText.text = if (canAfford) "Tap to unlock" else "Need ${champion.cost - currentNc} more NC"
            holder.card.alpha = if (canAfford) 1.0f else 0.6f
        }

        holder.card.setOnClickListener { onChampionClick(champion) }
    }

    override fun getItemCount() = champions.size
}
