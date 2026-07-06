package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private lateinit var mainActivity: MainActivity

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mainActivity = requireActivity() as MainActivity
        setupProfile(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { setupProfile(it) }
    }

    private fun setupProfile(view: View) {
        val gameData = mainActivity.gameData
        val p = gameData.player

        view.findViewById<TextView>(R.id.profileName).text = p.name
        view.findViewById<TextView>(R.id.profileTag).text = p.tag
        view.findViewById<TextView>(R.id.profileLevel).text = "Level ${p.level}"
        view.findViewById<TextView>(R.id.profileRank).text = "${p.rank} ${p.rankDiv}"
        view.findViewById<TextView>(R.id.profileLp).text = "${p.lp} / 100 LP"
        view.findViewById<TextView>(R.id.profileGames).text = "${p.totalGames}"
        val wr = if (p.totalGames > 0) (p.wins * 100 / p.totalGames) else 0
        view.findViewById<TextView>(R.id.profileWinrate).text = "$wr%"
        val kda = if (p.deaths > 0) {
            String.format("%.1f", (p.kills + p.assists).toFloat() / p.deaths)
        } else "0.0"
        view.findViewById<TextView>(R.id.profileKda).text = kda
        view.findViewById<TextView>(R.id.profileKills).text = "${p.kills}"
        view.findViewById<TextView>(R.id.profileStreak).text = "${p.streak}"

        val missionList = view.findViewById<ListView>(R.id.missionList)
        missionList.adapter = MissionAdapter(requireContext(), gameData.missions) { mission ->
            if (mission.progress >= mission.total) {
                mainActivity.addNC(mission.reward)
                mission.progress = 0
                mainActivity.saveData()
                setupProfile(view)
            }
        }

        view.findViewById<Button>(R.id.btnReset).setOnClickListener {
            requireContext().getSharedPreferences("pgx", android.content.Context.MODE_PRIVATE).edit().clear().apply()
            mainActivity.gameData = GameData()
            mainActivity.saveData()
            mainActivity.updateCurrencyUI()
            setupProfile(view)
        }

        view.findViewById<Button>(R.id.btnAuth).setOnClickListener {
            if (UserManager.isLoggedIn) {
                UserManager.logout()
                android.widget.Toast.makeText(requireContext(), "Logged out", android.widget.Toast.LENGTH_SHORT).show()
                setupProfile(view)
            } else {
                startActivity(Intent(requireContext(), AuthActivity::class.java))
            }
        }

        val authBtn = view.findViewById<Button>(R.id.btnAuth)
        authBtn.text = if (UserManager.isLoggedIn) "Logout" else "Login / Register"
    }
}
