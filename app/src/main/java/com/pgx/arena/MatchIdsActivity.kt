package com.pgx.arena

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MatchIdsActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var filterSpinner: Spinner
    private var allMatches = listOf<MatchData>()
    private var tournaments = listOf<Tournament>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_match_ids)

        listView = findViewById(R.id.matchListView)
        progressBar = findViewById(R.id.matchProgress)
        emptyText = findViewById(R.id.matchEmpty)
        filterSpinner = findViewById(R.id.tournamentFilter)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        if (!UserManager.isLoggedIn) {
            Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadData()
    }

    private fun loadData() {
        TournamentRepository.getAllTournaments { tList ->
            tournaments = tList.filter { it.status == "Live" }
            TournamentRepository.getAllMatches { mList ->
                runOnUiThread {
                    allMatches = mList
                    progressBar.visibility = android.view.View.GONE
                    setupFilter()
                    filterMatches()
                }
            }
        }
    }

    private fun setupFilter() {
        val names = mutableListOf("All Live")
        names.addAll(tournaments.map { it.title })
        filterSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, pos: Int, id: Long) {
                filterMatches()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filterMatches() {
        val selectedPos = filterSpinner.selectedItemPosition
        val filtered = if (selectedPos == 0) {
            allMatches.filter { m -> tournaments.any { it.id == m.tournamentId } }
        } else {
            val tId = tournaments[selectedPos - 1].id
            allMatches.filter { it.tournamentId == tId }
        }

        if (filtered.isEmpty()) {
            emptyText.visibility = android.view.View.VISIBLE
            listView.visibility = android.view.View.GONE
        } else {
            emptyText.visibility = android.view.View.GONE
            listView.visibility = android.view.View.VISIBLE
            listView.adapter = MatchListAdapter(this, filtered)
        }
    }
}

class MatchListAdapter(
    private val context: Context,
    private val items: List<MatchData>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val m = items[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_match_id, parent, false)

        view.findViewById<TextView>(R.id.mGameName).text = m.gname
        view.findViewById<TextView>(R.id.mMatchId).text = m.matchid
        view.findViewById<TextView>(R.id.mMatchPass).text = m.matchpassword

        view.findViewById<TextView>(R.id.btnCopyId).setOnClickListener {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Room ID", m.matchid)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Room ID copied!", Toast.LENGTH_SHORT).show()
        }

        view.findViewById<TextView>(R.id.btnCopyPass).setOnClickListener {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Room Password", m.matchpassword)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Password copied!", Toast.LENGTH_SHORT).show()
        }

        return view
    }
}
