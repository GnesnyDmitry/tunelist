package dev.gnesny.tunelist.main

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import dev.gnesny.tunelist.R

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.container_view) as NavHostFragment
        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomNavigationView.visibility = if (destination.id in HIDDEN_NAV_DESTINATIONS) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
    }

    private companion object {
        val HIDDEN_NAV_DESTINATIONS = setOf(
            R.id.albumFragment,
            R.id.editPlaylistFragment,
            R.id.playlistFragment,
        )
    }
}
