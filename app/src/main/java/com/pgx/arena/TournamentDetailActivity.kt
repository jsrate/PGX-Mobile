package com.pgx.arena

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class TournamentDetailActivity : AppCompatActivity() {

    private lateinit var tournamentId: String
    private lateinit var titleText: TextView
    private lateinit var gameText: TextView
    private lateinit var dateText: TextView
    private lateinit var prizeText: TextView
    private lateinit var slotsText: TextView
    private lateinit var modeText: TextView
    private lateinit var statusText: TextView
    private lateinit var participantsList: ListView
    private lateinit var matchesList: ListView
    private lateinit var btnJoin: Button
    private lateinit var btnWithdraw: Button
    private lateinit var teamNameInput: EditText
    private lateinit var inGameNameInput: EditText
    private lateinit var gameIdInput: EditText
    private lateinit var tabInfo: TextView
    private lateinit var tabParticipants: TextView
    private lateinit var tabMatches: TextView
    private lateinit var contentInfo: ScrollView
    private lateinit var contentParticipants: ScrollView
    private lateinit var contentMatches: ScrollView
    private lateinit var registrationForm: LinearLayout
    private var currentTournament: Tournament? = null
    private var matches = listOf<MatchData>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tournament_detail)

        tournamentId = intent.getStringExtra("tournament_id") ?: ""
        if (tournamentId.isEmpty()) {
            finish()
            return
        }

        titleText = findViewById(R.id.dTitle)
        gameText = findViewById(R.id.dGame)
        dateText = findViewById(R.id.dDate)
        prizeText = findViewById(R.id.dPrize)
        slotsText = findViewById(R.id.dSlots)
        modeText = findViewById(R.id.dMode)
        statusText = findViewById(R.id.dStatus)
        participantsList = findViewById(R.id.dParticipantsList)
        matchesList = findViewById(R.id.dMatchesList)
        btnJoin = findViewById(R.id.btnJoin)
        btnWithdraw = findViewById(R.id.btnWithdraw)
        teamNameInput = findViewById(R.id.inputTeamName)
        inGameNameInput = findViewById(R.id.inputInGameName)
        gameIdInput = findViewById(R.id.inputGameId)
        tabInfo = findViewById<TextView>(R.id.tabInfo)
        tabParticipants = findViewById<TextView>(R.id.tabParticipants)
        tabMatches = findViewById<TextView>(R.id.tabMatches)
        contentInfo = findViewById(R.id.contentInfo)
        contentParticipants = findViewById(R.id.contentParticipants)
        contentMatches = findViewById(R.id.contentMatches)
        registrationForm = findViewById(R.id.registrationForm)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        tabInfo.setOnClickListener { showTab("info") }
        tabParticipants.setOnClickListener { showTab("participants") }
        tabMatches.setOnClickListener { showTab("matches") }

        btnJoin.setOnClickListener { joinTournament() }
        btnWithdraw.setOnClickListener { withdrawTournament() }

        showTab("info")
        loadData()
    }

    private fun showTab(tab: String) {
        contentInfo.visibility = if (tab == "info") android.view.View.VISIBLE else android.view.View.GONE
        contentParticipants.visibility = if (tab == "participants") android.view.View.VISIBLE else android.view.View.GONE
        contentMatches.visibility = if (tab == "matches") android.view.View.VISIBLE else android.view.View.GONE

        tabInfo.setTextColor(getColor(if (tab == "info") R.color.primary else R.color.text_secondary))
        tabParticipants.setTextColor(getColor(if (tab == "participants") R.color.primary else R.color.text_secondary))
        tabMatches.setTextColor(getColor(if (tab == "matches") R.color.primary else R.color.text_secondary))
    }

    private fun loadData() {
        TournamentRepository.getTournament(tournamentId) { t ->
            runOnUiThread {
                currentTournament = t
                if (t != null) {
                    titleText.text = t.title
                    gameText.text = t.gameName
                    dateText.text = t.date
                    prizeText.text = t.prizePool
                    slotsText.text = "${t.participants.size}/${t.slots}"
                    modeText.text = t.mode
                    statusText.text = t.status

                    val isRegistered = t.participants.containsKey(UserManager.currentUserId)
                    val isFull = t.participants.size >= (t.slots.toIntOrNull() ?: 100)
                    val canJoin = UserManager.isLoggedIn && !isRegistered && !isFull && t.status == "Live"

                    btnJoin.visibility = if (canJoin) android.view.View.VISIBLE else android.view.View.GONE
                    btnWithdraw.visibility = if (isRegistered) android.view.View.VISIBLE else android.view.View.GONE
                    registrationForm.visibility = if (canJoin || isRegistered) android.view.View.VISIBLE else android.view.View.GONE

                    if (isRegistered) {
                        val p = t.participants[UserManager.currentUserId]
                        teamNameInput.setText(p?.teamName ?: "")
                        inGameNameInput.setText(p?.inGameName ?: "")
                        gameIdInput.setText(p?.gameId ?: "")
                    } else {
                        UserManager.getProfile { profile ->
                            runOnUiThread {
                                if (profile != null) {
                                    teamNameInput.setText(profile.displayName)
                                    inGameNameInput.setText(profile.inGameName)
                                    gameIdInput.setText(profile.gameId)
                                }
                            }
                        }
                    }

                    val participantAdapter = ParticipantListAdapter(this, t.participants)
                    participantsList.adapter = participantAdapter
                }
            }
        }

        TournamentRepository.getMatchesForTournament(tournamentId) { list ->
            runOnUiThread {
                matches = list
                if (list.isEmpty()) {
                    matchesList.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, listOf("No match IDs yet"))
                } else {
                    matchesList.adapter = MatchListAdapter(this, list)
                }
            }
        }
    }

    private fun joinTournament() {
        val t = currentTournament ?: return
        val teamName = teamNameInput.text.toString().trim()
        val inGameName = inGameNameInput.text.toString().trim()
        val gameId = gameIdInput.text.toString().trim()

        if (teamName.isEmpty() || inGameName.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val modeStr = t.mode.lowercase()
        val format = when {
            modeStr.contains("squad") -> "Squad"
            modeStr.contains("duo") -> "Duo"
            else -> "Solo"
        }

        val participant = Participant(
            uid = UserManager.currentUserId ?: "",
            teamName = teamName,
            players = listOf("$inGameName $gameId"),
            format = format,
            inGameName = inGameName,
            gameId = gameId,
            registeredAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                .format(java.util.Date())
        )

        btnJoin.isEnabled = false
        TournamentRepository.joinTournament(tournamentId, participant) { success ->
            runOnUiThread {
                btnJoin.isEnabled = true
                if (success) {
                    Toast.makeText(this, "Joined tournament!", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this, "Failed to join", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun withdrawTournament() {
        TournamentRepository.withdrawFromTournament(tournamentId) { success ->
            runOnUiThread {
                if (success) {
                    Toast.makeText(this, "Withdrawn from tournament", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(this, "Failed to withdraw", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

class ParticipantListAdapter(
    private val context: android.content.Context,
    private val participants: Map<String, Participant>
) : BaseAdapter() {
    private val entries = participants.entries.toList()

    override fun getCount(): Int = entries.size
    override fun getItem(position: Int): Any = entries[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
        val entry = entries[position]
        val view = convertView ?: android.view.LayoutInflater.from(context)
            .inflate(R.layout.item_participant, parent, false)

        view.findViewById<TextView>(R.id.pTeamName).text = entry.value.teamName
        view.findViewById<TextView>(R.id.pPlayers).text = entry.value.players.joinToString(" | ")
        val isMe = entry.key == UserManager.currentUserId
        view.findViewById<TextView>(R.id.pBadge).visibility = if (isMe) android.view.View.VISIBLE else android.view.View.GONE

        return view
    }
}
