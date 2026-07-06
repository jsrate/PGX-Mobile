package com.pgx.arena

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        listView = findViewById(R.id.lbListView)
        progressBar = findViewById(R.id.lbProgress)
        emptyText = findViewById(R.id.lbEmpty)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        TournamentRepository.getLeaderboard { entries ->
            runOnUiThread {
                progressBar.visibility = android.view.View.GONE
                if (entries.isEmpty()) {
                    emptyText.visibility = android.view.View.VISIBLE
                    listView.visibility = android.view.View.GONE
                } else {
                    emptyText.visibility = android.view.View.GONE
                    listView.visibility = android.view.View.VISIBLE
                    listView.adapter = LeaderboardListAdapter(this, entries)
                }
            }
        }
    }
}

class LeaderboardListAdapter(
    private val context: android.content.Context,
    private val items: List<LeaderboardEntry>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
        val item = items[position]
        val view = convertView ?: android.view.LayoutInflater.from(context)
            .inflate(R.layout.item_leaderboard, parent, false)

        val rank = position + 1
        view.findViewById<TextView>(R.id.lbRank).text = "#$rank"
        view.findViewById<TextView>(R.id.lbPlayer).text = item.player
        view.findViewById<TextView>(R.id.lbTeam).text = item.team
        view.findViewById<TextView>(R.id.lbKills).text = "${item.kills}"
        view.findViewById<TextView>(R.id.lbPoints).text = "${item.points}"

        val rankColor = when (rank) {
            1 -> 0xFFFFD700.toInt()
            2 -> 0xFFC0C0C0.toInt()
            3 -> 0xFFCD7F32.toInt()
            else -> context.getColor(R.color.text_secondary)
        }
        view.findViewById<TextView>(R.id.lbRank).setTextColor(rankColor)

        return view
    }
}
