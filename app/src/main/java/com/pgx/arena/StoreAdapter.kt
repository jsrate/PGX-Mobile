package com.pgx.arena

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView

class StoreAdapter(
    private val context: Context,
    private val items: List<ShopItem>,
    private val gameData: GameData,
    private val onPurchase: () -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = items[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_shop, parent, false)

        view.findViewById<TextView>(R.id.itemEmoji).text = item.emoji
        view.findViewById<TextView>(R.id.itemName).text = item.name
        val priceText = "${item.price} ${if (item.currency == "vs") "★" else "◆"}"
        view.findViewById<TextView>(R.id.itemPrice).text = priceText

        val discountText = view.findViewById<TextView>(R.id.itemDiscount)
        if (item.discount > 0) {
            discountText.visibility = View.VISIBLE
            discountText.text = "-${item.discount}%"
        } else {
            discountText.visibility = View.GONE
        }

        val btnBuy = view.findViewById<Button>(R.id.btnBuy)
        btnBuy.setOnClickListener {
            val success = when (item.currency) {
                "vs" -> {
                    if (gameData.player.vs >= item.price) {
                        gameData.player.vs -= item.price
                        true
                    } else false
                }
                else -> {
                    val finalPrice = if (item.discount > 0) {
                        item.price * (100 - item.discount) / 100
                    } else item.price
                    if (gameData.player.nc >= finalPrice) {
                        gameData.player.nc -= finalPrice
                        true
                    } else false
                }
            }
            if (success) {
                android.widget.Toast.makeText(context, "${item.name} purchased!", android.widget.Toast.LENGTH_SHORT).show()
                onPurchase()
            } else {
                android.widget.Toast.makeText(context, "Not enough currency!", android.widget.Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
