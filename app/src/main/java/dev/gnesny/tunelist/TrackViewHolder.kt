package dev.gnesny.tunelist

import android.view.ViewGroup
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.tools.BaseViewHolder
import dev.gnesny.tunelist.tools.Debouncer

class TrackViewHolder(
    parent: ViewGroup,
    private val debouncer: Debouncer,
    private val action: ((Track) -> Unit)
) : BaseViewHolder(parent, debouncer, action)
