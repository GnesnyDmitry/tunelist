package dev.gnesny.tunelist

import android.view.ViewGroup
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.tools.BaseAdapter
import dev.gnesny.tunelist.tools.Debouncer

open class TrackAdapter: BaseAdapter<Track, TrackViewHolder>()