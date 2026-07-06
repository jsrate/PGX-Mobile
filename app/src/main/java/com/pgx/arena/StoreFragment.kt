package com.pgx.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ListView
import androidx.fragment.app.Fragment

class StoreFragment : Fragment() {

    private lateinit var mainActivity: MainActivity

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_store, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mainActivity = requireActivity() as MainActivity
        setupStore(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let { setupStore(it) }
    }

    private fun setupStore(view: View) {
        val listView = view.findViewById<ListView>(R.id.storeList)
        val adapter = StoreAdapter(requireContext(), mainActivity.gameData.shop, mainActivity.gameData) {
            mainActivity.updateCurrencyUI()
            setupStore(view)
        }
        listView.adapter = adapter
    }
}
