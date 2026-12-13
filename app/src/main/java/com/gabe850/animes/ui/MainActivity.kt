package com.gabe850.animes.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.gabe850.animes.R
import com.gabe850.animes.databinding.ActivityMainBinding
import com.gabe850.animes.ui.home.HomeFragment

/** Única Activity da navegação principal: só troca os Fragments das abas. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_search -> PlaceholderFragment.newInstance(getString(R.string.soon_search))
                R.id.nav_favorites -> PlaceholderFragment.newInstance(getString(R.string.soon_favorites))
                else -> return@setOnItemSelectedListener false
            }
            show(fragment)
            true
        }

        // Ao girar a tela o Android recria os Fragments sozinho
        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_home
        }
    }

    private fun show(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}
