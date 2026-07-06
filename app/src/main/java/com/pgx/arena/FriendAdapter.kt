package com.pgx.arena

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class FriendAdapter(
    private val context: android.content.Context,
    private val friends: List<Friend>
) : RecyclerView.Adapter<FriendAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val emojiText: TextView = view.findViewById(R.id.friendEmoji)
        val nameText: TextView = view.findViewById(R.id.friendName)
        val statusText: TextView = view.findViewById(R.id.friendStatus)
        val dot: View = view.findViewById(R.id.friendDot)
        val btnAction: Button = view.findViewById(R.id.btnFriendAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_friend, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val friend = friends[position]
        holder.emojiText.text = friend.emoji
        holder.nameText.text = friend.name
        holder.statusText.text = friend.status

        val dotBg = if (friend.online) R.drawable.dot_green else R.drawable.dot_yellow
        holder.dot.setBackgroundResource(dotBg)

        holder.btnAction.text = if (friend.online) "Invite" else "Offline"
        holder.btnAction.isEnabled = friend.online
        holder.btnAction.setOnClickListener {
            Toast.makeText(context, "Invite sent to ${friend.name}!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = friends.size
}
