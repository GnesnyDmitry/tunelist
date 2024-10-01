package dev.gnesny.tunelist.adapter

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dev.gnesny.tunelist.TrackViewHolder
import dev.gnesny.tunelist.model.Track

class TrackAdapter(
    private val action: (Track) -> Unit
) : RecyclerView.Adapter<TrackViewHolder>() {


    var trackList = ArrayList<Track>()


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder =
        TrackViewHolder(parent, action)


    override fun getItemCount(): Int = trackList.size


    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) =
        holder.bind(trackList[position])
}