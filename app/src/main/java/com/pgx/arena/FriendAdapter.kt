package com.pgx.arena

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView

class FriendAdapter(
    private val context: Context,
    private val friends: List<Friend>
) : BaseAdapter() {

    override fun getCount(): Int = friends.size
    override fun getItem(position: Int): Any = friends[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val friend = friends[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_friend, parent, false)

        view.findViewById<TextView>(R.id.friendEmoji).text = friend.emoji
        view.findViewById<TextView>(R.id.friendName).text = friend.name
        view.findViewById<TextView>(R.id.friendStatus).text = friend.status

        val dot = view.findViewById<View>(R.id.friendDot)
        val dotBg = if (friend.online) R.drawable.dot_green else R.drawable.dot_yellow
        dot.setBackgroundResource(dotBg)

        val btnAction = view.findViewById<Button>(R.id.btnFriendAction)
        btnAction.text = if (friend.status.contains("Game")) "Spectate" else "Invite"
        btnAction.setOnClickListener {
            android.widget.Toast.makeText(context, "Invite sent to ${friend.name}!", android.widget.Toast.LENGTH_SHORT).show()
        }

        return view
    }
}
