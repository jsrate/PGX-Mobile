package com.pgx.arena

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class NewsAdapter(
    private val context: Context,
    private val items: List<NewsItem>
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = items[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val item = items[position]
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_news, parent, false)

        view.findViewById<TextView>(R.id.newsTag).text = item.tag
        view.findViewById<TextView>(R.id.newsTitle).text = item.title
        view.findViewById<TextView>(R.id.newsDescription).text = item.description
        view.findViewById<TextView>(R.id.newsTime).text = item.time
        view.findViewById<TextView>(R.id.newsAuthor).text = "By ${item.author}"

        val tagColor = when (item.tag) {
            "UPDATE" -> context.getColor(R.color.primary)
            "NEW" -> context.getColor(R.color.success)
            "EVENT" -> context.getColor(R.color.secondary)
            "PATCH" -> context.getColor(R.color.warning)
            "RESULTS" -> context.getColor(R.color.accent)
            "NOTICE" -> context.getColor(R.color.danger)
            else -> context.getColor(R.color.primary)
        }
        view.findViewById<TextView>(R.id.newsTag).setBackgroundColor(tagColor)

        return view
    }
}
