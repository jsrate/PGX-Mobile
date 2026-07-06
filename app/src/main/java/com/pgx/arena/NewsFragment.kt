package com.pgx.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment

class NewsFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_news, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupNews(view)
    }

    private fun setupNews(view: View) {
        val listView = view.findViewById<ListView>(R.id.newsListView)
        val progressBar = view.findViewById<ProgressBar>(R.id.newsProgress)
        val emptyText = view.findViewById<TextView>(R.id.newsEmpty)

        progressBar.visibility = View.GONE
        val newsList = defaultNews()
        if (newsList.isEmpty()) {
            emptyText.visibility = View.VISIBLE
            listView.visibility = View.GONE
        } else {
            emptyText.visibility = View.GONE
            listView.visibility = View.VISIBLE
            listView.adapter = NewsAdapter(requireContext(), newsList)
        }
    }
}
