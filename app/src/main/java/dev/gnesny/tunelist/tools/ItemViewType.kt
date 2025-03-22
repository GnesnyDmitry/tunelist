package dev.gnesny.tunelist.tools

sealed interface ItemViewType {
    class Track(val viewType: Int = 1): ItemViewType
}