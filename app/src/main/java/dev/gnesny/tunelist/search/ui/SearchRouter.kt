package dev.gnesny.tunelist.search.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import dev.gnesny.tunelist.domain.models.Track
import dev.gnesny.tunelist.player.ui.PlayerActivity
import dev.gnesny.tunelist.tools.TRACK_KEY

class SearchRouter(private val activity: AppCompatActivity) {

    fun openPlayerActivity(track: Track) {
        val intent = Intent(activity, PlayerActivity::class.java)
        intent.putExtra(TRACK_KEY, track)
        activity.startActivity(intent)
    }
}