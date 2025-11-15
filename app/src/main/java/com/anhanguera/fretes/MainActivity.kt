package com.anhanguera.fretes

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.NavController
import androidx.navigation.NavGraph
import androidx.navigation.NavInflater
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.anhanguera.fretes.databinding.ActivityMainBinding
import android.widget.Toast
import android.view.MenuItem
import androidx.appcompat.content.res.AppCompatResources

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            var fragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
            if (fragment == null) {
                fragment = NavHostFragment.create(R.navigation.nav_graph)
                supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment, fragment)
                    .setPrimaryNavigationFragment(fragment)
                    .commitNow()
            }
            val navController = fragment.navController
            setSupportActionBar(binding.toolbar)
            appBarConfiguration = AppBarConfiguration(setOf(R.id.homeFragment, R.id.freightListFragment))
            setupActionBarWithNavController(navController, appBarConfiguration)
            binding.bottomNavigation.setupWithNavController(navController)
            navController.addOnDestinationChangedListener { _, destination, _ ->
                if (destination.id == R.id.freightDetailFragment || destination.id == R.id.addEditFreightFragment) {
                    binding.toolbar.navigationIcon = null
                    binding.toolbar.setNavigationOnClickListener(null)
                }
            }
        } catch (e: Throwable) {
            Toast.makeText(this, "Startup error: " + e.message, Toast.LENGTH_LONG).show()
            com.anhanguera.fretes.monitor.CrashLogger.logStartupCrash(this, e)
            startActivity(android.content.Intent(this, com.anhanguera.fretes.StartupErrorActivity::class.java))
            finish()
        }

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) {
                val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                prefs.edit().clear().apply()
                startActivity(android.content.Intent(this, LoginActivity::class.java))
                finish()
                true
            } else false
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        val fragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
        val navController = fragment?.navController
        return if (navController != null) {
            androidx.navigation.ui.NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp()
        } else super.onSupportNavigateUp()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onSupportNavigateUp()
        } else super.onOptionsItemSelected(item)
    }
}