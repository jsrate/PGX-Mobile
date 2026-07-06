package com.pgx.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InventoryActivity : AppCompatActivity() {

    private lateinit var gameData: GameData

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)

        gameData = loadData()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.txtItemCount).text = "${gameData.inventory.size} items"

        val grid = findViewById<RecyclerView>(R.id.inventoryGrid)
        grid.layoutManager = GridLayoutManager(this, 3)
        grid.adapter = InventoryAdapter(gameData.inventory)
    }

    private fun loadData(): GameData {
        val json = getSharedPreferences("pgx", MODE_PRIVATE).getString("data", null)
        return if (json != null) {
            try { com.google.gson.Gson().fromJson(json, GameData::class.java) } catch (e: Exception) { GameData() }
        } else GameData()
    }
}

class InventoryAdapter(private val items: MutableList<InventoryItem>) : RecyclerView.Adapter<InventoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emojiText: TextView = view.findViewById(R.id.itemEmoji)
        val nameText: TextView = view.findViewById(R.id.itemName)
        val rarityText: TextView = view.findViewById(R.id.itemRarity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inventory, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.emojiText.text = item.emoji
        holder.nameText.text = item.name
        holder.rarityText.text = item.rarity.uppercase()

        val rarityColor = when (item.rarity.lowercase()) {
            "legendary" -> R.color.accent
            "epic" -> R.color.secondary
            "rare" -> R.color.primary
            else -> R.color.text_secondary
        }
        holder.rarityText.setTextColor(ContextCompat.getColor(holder.itemView.context, rarityColor))
    }

    override fun getItemCount() = items.size
}
