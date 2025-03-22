package dev.gnesny.tunelist.search.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.ui.PlayerActivity
import dev.gnesny.tunelist.tools.TRACK_KEY

class SearchRouter(private val frag: Fragment) {

    fun openPlayerActivity(track: Track) {
        val context = frag.requireContext()
        val intent = Intent(context, PlayerActivity::class.java)
        intent.putExtra(TRACK_KEY, track)
        context.startActivity(intent)
    }
}