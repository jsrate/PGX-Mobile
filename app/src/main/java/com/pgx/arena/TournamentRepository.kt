package com.pgx.arena

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

object TournamentRepository {

    fun getLiveTournaments(onResult: (List<Tournament>) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Tournament>()
                    for (child in snapshot.children) {
                        val t = child.getValue(Tournament::class.java)
                        if (t != null && t.status == "Live") {
                            list.add(t.copy(id = child.key ?: ""))
                        }
                    }
                    onResult(list)
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun getAllTournaments(onResult: (List<Tournament>) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<Tournament>()
                    for (child in snapshot.children) {
                        val t = child.getValue(Tournament::class.java)
                        if (t != null) {
                            list.add(t.copy(id = child.key ?: ""))
                        }
                    }
                    onResult(list)
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun getTournament(id: String, onResult: (Tournament?) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .child(id)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val t = snapshot.getValue(Tournament::class.java)
                    onResult(t?.copy(id = snapshot.key ?: ""))
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(null)
                }
            })
    }

    fun joinTournament(tournamentId: String, participant: Participant, onComplete: (Boolean) -> Unit) {
        val uid = UserManager.currentUserId ?: run {
            onComplete(false)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .child(tournamentId)
            .child("participants")
            .child(uid)
            .setValue(participant)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun joinTournamentTeam(tournamentId: String, teamOwnerId: String, playerName: String, onComplete: (Boolean) -> Unit) {
        val teamRef = FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .child(tournamentId)
            .child("participants")
            .child(teamOwnerId)

        teamRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val team = snapshot.getValue(Participant::class.java)
                if (team != null) {
                    val updatedPlayers = team.players + playerName
                    teamRef.child("players").setValue(updatedPlayers)
                        .addOnCompleteListener { onComplete(it.isSuccessful) }
                } else {
                    onComplete(false)
                }
            }
            override fun onCancelled(error: DatabaseError) {
                onComplete(false)
            }
        })
    }

    fun withdrawFromTournament(tournamentId: String, onComplete: (Boolean) -> Unit) {
        val uid = UserManager.currentUserId ?: run {
            onComplete(false)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_TOURNAMENTS)
            .child(tournamentId)
            .child("participants")
            .child(uid)
            .removeValue()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun getMatchesForTournament(tournamentId: String, onResult: (List<MatchData>) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_MATCHES)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<MatchData>()
                    for (child in snapshot.children) {
                        val m = child.getValue(MatchData::class.java)
                        if (m != null && m.tournamentId == tournamentId) {
                            list.add(m.copy(id = child.key ?: ""))
                        }
                    }
                    onResult(list)
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun getAllMatches(onResult: (List<MatchData>) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_MATCHES)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<MatchData>()
                    for (child in snapshot.children) {
                        val m = child.getValue(MatchData::class.java)
                        if (m != null) {
                            list.add(m.copy(id = child.key ?: ""))
                        }
                    }
                    onResult(list)
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun addMatch(match: MatchData, onComplete: (Boolean) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_MATCHES)
            .push()
            .setValue(match)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun updateMatch(matchId: String, data: Map<String, Any>, onComplete: (Boolean) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_MATCHES)
            .child(matchId)
            .updateChildren(data)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun deleteMatch(matchId: String, onComplete: (Boolean) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_MATCHES)
            .child(matchId)
            .removeValue()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun getLeaderboard(onResult: (List<LeaderboardEntry>) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_LEADERBOARD)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = mutableListOf<LeaderboardEntry>()
                    for (child in snapshot.children) {
                        val e = child.getValue(LeaderboardEntry::class.java)
                        if (e != null) {
                            list.add(e.copy(id = child.key ?: ""))
                        }
                    }
                    onResult(list.sortedByDescending { it.points })
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun addLeaderboardEntry(entry: LeaderboardEntry, onComplete: (Boolean) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_LEADERBOARD)
            .push()
            .setValue(entry)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun deleteLeaderboardEntry(entryId: String, onComplete: (Boolean) -> Unit) {
        FirebaseConfig.db.child(FirebaseConfig.PATH_LEADERBOARD)
            .child(entryId)
            .removeValue()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun autoJoinLiveTournament(onResult: (Boolean, String?) -> Unit) {
        if (!UserManager.isLoggedIn) {
            onResult(false, "Login required")
            return
        }
        UserManager.getProfile { profile ->
            if (profile == null || profile.inGameName.isBlank()) {
                onResult(false, "Complete your profile first")
                return@getProfile
            }
            getLiveTournaments { tournaments ->
                if (tournaments.isEmpty()) {
                    onResult(false, "No live tournaments")
                    return@getLiveTournaments
                }
                val tournament = tournaments.first()
                val alreadyJoined = tournament.participants.containsKey(UserManager.currentUserId)
                if (alreadyJoined) {
                    onResult(true, "Already joined: ${tournament.title}")
                    return@getLiveTournaments
                }
                val isFull = tournament.participants.size >= (tournament.slots.toIntOrNull() ?: 100)
                if (isFull) {
                    onResult(false, "Tournament is full")
                    return@getLiveTournaments
                }
                val modeStr = tournament.mode.lowercase()
                val format = when {
                    modeStr.contains("squad") -> "Squad"
                    modeStr.contains("duo") -> "Duo"
                    else -> "Solo"
                }
                val participant = Participant(
                    uid = UserManager.currentUserId ?: "",
                    teamName = profile.displayName,
                    players = listOf("${profile.inGameName} ${profile.gameId}"),
                    format = format,
                    inGameName = profile.inGameName,
                    gameId = profile.gameId,
                    registeredAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
                        .format(java.util.Date())
                )
                joinTournament(tournament.id, participant) { success ->
                    onResult(success, if (success) "Joined: ${tournament.title}" else "Failed to join")
                }
            }
        }
    }
}
