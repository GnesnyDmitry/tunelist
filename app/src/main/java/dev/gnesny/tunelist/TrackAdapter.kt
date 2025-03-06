package dev.gnesny.tunelist

import android.view.ViewGroup
import dev.gnesny.tunelist.tools.BaseAdapter
import dev.gnesny.tunelist.tools.Debouncer

class TrackAdapter(
    private val debouncer: Debouncer,
) : BaseAdapter<TrackViewHolder>(debouncer) {

    override fun createViewHolder(parent: ViewGroup): TrackViewHolder {
        return  TrackViewHolder(parent, debouncer, action!!)
    }
}