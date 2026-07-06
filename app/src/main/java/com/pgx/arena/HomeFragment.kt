package com.pgx.arena

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    private lateinit var mainActivity: MainActivity

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mainActivity = requireActivity() as MainActivity
        setupHome(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { setupHome(it) }
    }

    private fun setupHome(view: View) {
        val gameData = mainActivity.gameData
        val p = gameData.player

        view.findViewById<TextView>(R.id.txtGreeting).text = "Welcome, ${p.name}"
        view.findViewById<TextView>(R.id.txtRank).text = "${p.rank} ${p.rankDiv}"
        view.findViewById<TextView>(R.id.txtLevel).text = "Level ${p.level}"
        view.findViewById<TextView>(R.id.txtLp).text = "${p.lp}/100 LP"
        view.findViewById<TextView>(R.id.txtGames).text = "${p.totalGames}"
        val wr = if (p.totalGames > 0) (p.wins * 100 / p.totalGames) else 0
        view.findViewById<TextView>(R.id.txtWinRate).text = "$wr%"
        val kda = if (p.deaths > 0) {
            String.format("%.1f", (p.kills + p.assists).toFloat() / p.deaths)
        } else "0.0"
        view.findViewById<TextView>(R.id.txtKda).text = kda
        view.findViewById<TextView>(R.id.txtDailyDay).text = "Day ${p.dailyDay}/7"

        view.findViewById<LinearLayout>(R.id.modeRanked).setOnClickListener {
            mainActivity.showQueueDialog()
        }
        view.findViewById<LinearLayout>(R.id.modeDraft).setOnClickListener {
            mainActivity.showQueueDialog()
        }
        view.findViewById<LinearLayout>(R.id.modeTurbo).setOnClickListener {
            mainActivity.showQueueDialog()
        }

        val btnDaily = view.findViewById<Button>(R.id.btnDaily)
        if (gameData.player.dailyClaimed) {
            btnDaily.isEnabled = false
            btnDaily.text = "Claimed Today"
        } else {
            btnDaily.isEnabled = true
            btnDaily.text = "Claim Daily Bonus"
        }
        btnDaily.setOnClickListener {
            mainActivity.claimDaily()
            setupHome(view)
        }

        view.findViewById<LinearLayout>(R.id.btnTournamentList).setOnClickListener {
            startActivity(Intent(requireContext(), TournamentListActivity::class.java))
        }
        view.findViewById<LinearLayout>(R.id.btnLeaderboard).setOnClickListener {
            startActivity(Intent(requireContext(), LeaderboardActivity::class.java))
        }
        view.findViewById<LinearLayout>(R.id.btnMatchIds).setOnClickListener {
            if (UserManager.isLoggedIn) {
                startActivity(Intent(requireContext(), MatchIdsActivity::class.java))
            } else {
                startActivity(Intent(requireContext(), AuthActivity::class.java))
            }
        }

        view.findViewById<LinearLayout>(R.id.btnChampions).setOnClickListener {
            startActivity(Intent(requireContext(), ChampionSelectActivity::class.java))
        }
        view.findViewById<LinearLayout>(R.id.btnBattlePass).setOnClickListener {
            startActivity(Intent(requireContext(), BattlePassActivity::class.java))
        }
        view.findViewById<LinearLayout>(R.id.btnInventory).setOnClickListener {
            startActivity(Intent(requireContext(), InventoryActivity::class.java))
        }

        view.findViewById<TextView>(R.id.btnViewAllNews).setOnClickListener {
            mainActivity.showNewsScreen()
        }

        val newsContainer = view.findViewById<LinearLayout>(R.id.newsPreviewContainer)
        newsContainer.removeAllViews()
        val newsList = defaultNews().take(2)
        for (news in newsList) {
            val newsView = layoutInflater.inflate(R.layout.item_news, newsContainer, false)
            newsView.findViewById<TextView>(R.id.newsTag).text = news.tag
            newsView.findViewById<TextView>(R.id.newsTitle).text = news.title
            newsView.findViewById<TextView>(R.id.newsDescription).text = news.description
            newsView.findViewById<TextView>(R.id.newsTime).text = news.time
            newsView.findViewById<TextView>(R.id.newsAuthor).text = "By ${news.author}"
            newsView.findViewById<TextView>(R.id.newsReadMore).visibility = View.GONE
            newsView.findViewById<View>(R.id.newsImagePlaceholder).visibility = View.GONE
            newsContainer.addView(newsView)
        }
    }
}
