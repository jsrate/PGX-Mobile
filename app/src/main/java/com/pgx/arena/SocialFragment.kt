package com.pgx.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SocialFragment : Fragment() {

    private lateinit var mainActivity: MainActivity
    private lateinit var friendsRecyclerView: RecyclerView
    private lateinit var friendAdapter: FriendAdapter
    private val friendsList = mutableListOf<Friend>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_social, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mainActivity = requireActivity() as MainActivity

        friendsRecyclerView = view.findViewById(R.id.friendsRecyclerView)
        friendsRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        view.findViewById<LinearLayout>(R.id.btnAddFriend).setOnClickListener {
            showAddFriendDialog()
        }

        view.findViewById<LinearLayout>(R.id.btnNewsTab).setOnClickListener {
            mainActivity.showNewsScreen()
        }

        loadFriends()
    }

    private fun loadFriends() {
        if (!UserManager.isLoggedIn) {
            friendsList.clear()
            friendsList.add(Friend("Login to see friends", "", "", false))
            setupAdapter()
            return
        }

        UserManager.getFriends { friends ->
            requireActivity().runOnUiThread {
                friendsList.clear()
                if (friends.isEmpty()) {
                    friendsList.add(Friend("No friends yet", "Tap + to add", "", false))
                } else {
                    friendsList.addAll(friends)
                }
                setupAdapter()
            }
        }
    }

    private fun setupAdapter() {
        friendAdapter = FriendAdapter(requireContext(), friendsList)
        friendsRecyclerView.adapter = friendAdapter
    }

    private fun showAddFriendDialog() {
        if (!UserManager.isLoggedIn) {
            Toast.makeText(requireContext(), "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        val input = EditText(requireContext())
        input.hint = "Enter friend's email"
        input.setPadding(48, 32, 48, 32)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Friend")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val email = input.text.toString().trim()
                if (email.isNotEmpty()) {
                    UserManager.addFriend(email) { success ->
                        requireActivity().runOnUiThread {
                            if (success) {
                                Toast.makeText(requireContext(), "Friend request sent!", Toast.LENGTH_SHORT).show()
                                loadFriends()
                            } else {
                                Toast.makeText(requireContext(), "User not found", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
