package com.pgx.arena

data class Tournament(
    val id: String = "",
    val title: String = "",
    val gameName: String = "",
    val gameType: String = "all",
    val mode: String = "Squad",
    val status: String = "Upcoming",
    val date: String = "",
    val matchDate: String = "",
    val bannerUrl: String = "",
    val prizePool: String = "",
    val entryFee: String = "Free",
    val slots: String = "100",
    val participants: Map<String, Participant> = emptyMap()
)

data class Participant(
    val uid: String = "",
    val teamName: String = "",
    val players: List<String> = emptyList(),
    val format: String = "Solo",
    val inGameName: String = "",
    val gameId: String = "",
    val registeredAt: String = ""
)

data class MatchData(
    val id: String = "",
    val tournamentId: String = "",
    val gname: String = "",
    val matchid: String = "",
    val matchpassword: String = ""
)

data class LeaderboardEntry(
    val id: String = "",
    val player: String = "",
    val team: String = "",
    val kills: Int = 0,
    val points: Int = 0
)

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val inGameName: String = "",
    val gameId: String = "",
    val phone: String = ""
)
