package com.pgx.arena

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView

class MissionAdapter(
    private val context: Context,
    private val missions: List<Mission>,
    private val onClaim: (Mission) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = missions.size
    override fun getItem(position: Int): Any = missions[position]
    override fun getItemId(position: Int): Long = missions[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val mission = missions[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_mission, parent, false)

        view.findViewById<TextView>(R.id.missionEmoji).text = mission.emoji
        view.findViewById<TextView>(R.id.missionName).text = mission.name
        view.findViewById<TextView>(R.id.missionProgress).text = "${mission.progress}/${mission.total}"
        view.findViewById<TextView>(R.id.missionReward).text = "+${mission.reward} ◆"

        val progressBar = view.findViewById<ProgressBar>(R.id.missionBar)
        val max = if (mission.total > 0) mission.total else 1
        progressBar.max = max
        progressBar.progress = mission.progress

        val btnClaim = view.findViewById<Button>(R.id.btnClaimMission)
        if (mission.progress >= mission.total) {
            btnClaim.isEnabled = true
            btnClaim.text = "Claim"
        } else {
            btnClaim.isEnabled = false
            btnClaim.text = "In Progress"
        }
        btnClaim.setOnClickListener { onClaim(mission) }

        return view
    }
}
