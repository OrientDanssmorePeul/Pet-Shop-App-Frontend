package com.example.adurepets.adapters

import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ShopPagerAdapter(
    private val pageAdapters: List<RecyclerView.Adapter<*>>
) : RecyclerView.Adapter<ShopPagerAdapter.PageHolder>() {

    class PageHolder(val list: RecyclerView) : RecyclerView.ViewHolder(list)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageHolder {
        val density = parent.resources.displayMetrics.density
        val list = RecyclerView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            layoutManager = LinearLayoutManager(parent.context)
            clipToPadding = false
            setPadding(
                (18 * density).toInt(), (8 * density).toInt(),
                (18 * density).toInt(), (24 * density).toInt()
            )
        }
        return PageHolder(list)
    }

    override fun onBindViewHolder(holder: PageHolder, position: Int) {
        val adapter = pageAdapters[position]
        if (holder.list.adapter !== adapter) {
            holder.list.adapter = adapter
        }
    }

    override fun getItemCount() = pageAdapters.size
}