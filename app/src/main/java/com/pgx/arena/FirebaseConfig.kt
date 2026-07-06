package com.pgx.arena

import com.google.firebase.database.FirebaseDatabase

object FirebaseConfig {
    private const val DB_URL = "https://playchampion-13026-default-rtdb.firebaseio.com"

    val database: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DB_URL)
    }

    val db get() = database.reference

    const val PATH_TOURNAMENTS = "tournaments"
    const val PATH_MATCHES = "matches"
    const val PATH_LEADERBOARD = "leaderboard"
    const val PATH_USERS = "users"
}
