package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class TournamentListActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView
    private var tournaments = listOf<Tournament>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tournament_list)

        listView = findViewById(R.id.tournamentListView)
        progressBar = findViewById(R.id.tournamentProgress)
        emptyText = findViewById(R.id.emptyText)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        loadTournaments()

        listView.setOnItemClickListener { _, _, position, _ ->
            val t = tournaments[position]
            val intent = Intent(this, TournamentDetailActivity::class.java)
            intent.putExtra("tournament_id", t.id)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadTournaments()
    }

    private fun loadTournaments() {
        TournamentRepository.getAllTournaments { list ->
            runOnUiThread {
                tournaments = list
                progressBar.visibility = android.view.View.GONE
                if (list.isEmpty()) {
                    emptyText.visibility = android.view.View.VISIBLE
                    listView.visibility = android.view.View.GONE
                } else {
                    emptyText.visibility = android.view.View.GONE
                    listView.visibility = android.view.View.VISIBLE
                    listView.adapter = TournamentListAdapter(this, list)
                }
            }
        }
    }
}

class TournamentListAdapter(
    private val context: android.content.Context,
    private val items: List<Tournament>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
        val t = items[position]
        val view = convertView ?: android.view.LayoutInflater.from(context)
            .inflate(R.layout.item_tournament, parent, false)

        view.findViewById<TextView>(R.id.tTitle).text = t.title
        view.findViewById<TextView>(R.id.tGame).text = t.gameName
        view.findViewById<TextView>(R.id.tDate).text = t.date
        view.findViewById<TextView>(R.id.tPrize).text = t.prizePool
        view.findViewById<TextView>(R.id.tSlots).text = "${t.participants.size}/${t.slots}"
        view.findViewById<TextView>(R.id.tMode).text = t.mode

        val statusBadge = view.findViewById<TextView>(R.id.tStatus)
        statusBadge.text = t.status
        val (statusColor, bgColor) = when (t.status) {
            "Live" -> Pair(context.getColor(R.color.success), context.getColor(R.color.success_dim))
            "Upcoming" -> Pair(context.getColor(R.color.secondary), context.getColor(R.color.secondary_dim))
            else -> Pair(context.getColor(R.color.text_secondary), context.getColor(R.color.card_bg_elevated))
        }
        statusBadge.setTextColor(statusColor)
        statusBadge.background.setTint(bgColor)

        return view
    }
}
