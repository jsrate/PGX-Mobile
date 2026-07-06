package com.pgx.arena

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener

object UserManager {
    private val auth = FirebaseAuth.getInstance()

    val currentUserId: String? get() = auth.currentUser?.uid
    val currentUserEmail: String? get() = auth.currentUser?.email
    val isLoggedIn: Boolean get() = auth.currentUser != null

    fun register(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        val profile = UserProfile(
                            uid = uid,
                            email = email
                        )
                        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
                            .child(uid)
                            .setValue(profile)
                    }
                    onComplete(true, null)
                } else {
                    onComplete(false, task.exception?.message)
                }
            }
    }

    fun login(email: String, password: String, onComplete: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    setOnlineStatus(true)
                }
                onComplete(task.isSuccessful, if (task.isSuccessful) null else task.exception?.message)
            }
    }

    fun logout() {
        setOnlineStatus(false)
        auth.signOut()
    }

    fun saveProfile(profile: UserProfile, onComplete: (Boolean) -> Unit = {}) {
        val uid = currentUserId ?: return
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .setValue(profile)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun getProfile(onResult: (UserProfile?) -> Unit) {
        val uid = currentUserId ?: run {
            onResult(null)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    onResult(snapshot.getValue(UserProfile::class.java))
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(null)
                }
            })
    }

    fun setOnlineStatus(isOnline: Boolean) {
        val uid = currentUserId ?: return
        val statusMap = mapOf(
            "online" to isOnline,
            "lastSeen" to ServerValue.TIMESTAMP
        )
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .child("status")
            .setValue(statusMap)

        if (isOnline) {
            val userStatusRef = FirebaseConfig.db.child(FirebaseConfig.PATH_USERS).child(uid).child("status")
            userStatusRef.onDisconnect().updateChildren(mapOf(
                "online" to false,
                "lastSeen" to ServerValue.TIMESTAMP
            ))
        }
    }

    fun syncGameData(gameData: GameData, onComplete: (Boolean) -> Unit) {
        val uid = currentUserId ?: run {
            onComplete(false)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .child("gameData")
            .setValue(gameData)
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }

    fun loadGameData(onResult: (GameData?) -> Unit) {
        val uid = currentUserId ?: run {
            onResult(null)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .child("gameData")
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val data = snapshot.getValue(GameData::class.java)
                    onResult(data)
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(null)
                }
            })
    }

    fun addFriend(email: String, onComplete: (Boolean) -> Unit) {
        val uid = currentUserId ?: run {
            onComplete(false)
            return
        }

        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .orderByChild("email")
            .equalTo(email)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        for (child in snapshot.children) {
                            val friendUid = child.key ?: continue
                            if (friendUid != uid) {
                                val friendData = mapOf(
                                    "uid" to friendUid,
                                    "email" to email,
                                    "addedAt" to System.currentTimeMillis()
                                )
                                FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
                                    .child(uid)
                                    .child("friends")
                                    .child(friendUid)
                                    .setValue(friendData)
                                    .addOnCompleteListener { onComplete(it.isSuccessful) }
                                return
                            }
                        }
                        onComplete(false)
                    } else {
                        onComplete(false)
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    onComplete(false)
                }
            })
    }

    fun getFriends(onResult: (List<Friend>) -> Unit) {
        val uid = currentUserId ?: run {
            onResult(emptyList())
            return
        }

        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .child("friends")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val friendsList = mutableListOf<Friend>()
                    val friendKeys = mutableListOf<String>()

                    for (child in snapshot.children) {
                        val friendUid = child.key ?: continue
                        friendKeys.add(friendUid)
                    }

                    if (friendKeys.isEmpty()) {
                        onResult(emptyList())
                        return
                    }

                    var loaded = 0
                    for (friendUid in friendKeys) {
                        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
                            .child(friendUid)
                            .addListenerForSingleValueEvent(object : ValueEventListener {
                                override fun onDataChange(userSnapshot: DataSnapshot) {
                                    val displayName = userSnapshot.child("displayName").getValue(String::class.java)
                                        ?: userSnapshot.child("email").getValue(String::class.java)
                                        ?: "Unknown"
                                    val online = userSnapshot.child("status").child("online").getValue(Boolean::class.java) ?: false

                                    friendsList.add(Friend(
                                        name = displayName,
                                        status = if (online) "Online" else "Offline",
                                        emoji = if (online) "🟢" else "⚫",
                                        online = online
                                    ))

                                    loaded++
                                    if (loaded == friendKeys.size) {
                                        onResult(friendsList)
                                    }
                                }
                                override fun onCancelled(error: DatabaseError) {
                                    loaded++
                                    if (loaded == friendKeys.size) {
                                        onResult(friendsList)
                                    }
                                }
                            })
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    onResult(emptyList())
                }
            })
    }

    fun removeFriend(friendUid: String, onComplete: (Boolean) -> Unit) {
        val uid = currentUserId ?: run {
            onComplete(false)
            return
        }
        FirebaseConfig.db.child(FirebaseConfig.PATH_USERS)
            .child(uid)
            .child("friends")
            .child(friendUid)
            .removeValue()
            .addOnCompleteListener { onComplete(it.isSuccessful) }
    }
}
