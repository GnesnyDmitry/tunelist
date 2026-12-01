package dev.gnesny.tunelist.adapters

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.gnesny.tunelist.domain.models.Playlist
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.util.ItemViewType

abstract class BaseAdapter<T, VH : BaseViewHolder<T>> : RecyclerView.Adapter<VH>() {

    var items = mutableListOf<T>()
    var action: ((T) -> Unit)? = null

    override fun getItemViewType(position: Int): Int {
        val item = items[position]
        return when (item) {
            is Track -> ItemViewType.Track().viewType
            is Playlist -> ItemViewType.Playlist().viewType
            else -> throw IllegalArgumentException("Unknown item type")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return when (viewType) {
            ItemViewType.Track().viewType -> TrackViewHolder(parent, action as? (Track) -> Unit) as VH
            ItemViewType.Playlist().viewType -> PlaylistsViewHolder(parent, action as? (Playlist) -> Unit) as VH
            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
}
