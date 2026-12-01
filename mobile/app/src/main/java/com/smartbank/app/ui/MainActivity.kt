package com.smartbank.app.ui

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.smartbank.app.R
import com.smartbank.app.SmartBankApp
import com.smartbank.app.databinding.ActivityMainBinding
import com.smartbank.app.ui.auth.AuthViewModel
import com.smartbank.app.ui.common.ViewModelFactory

/**
 * Seule Activity de l'application (le reste = Fragments).
 * Elle observe l'utilisateur connecté (session) et affiche l'écran adapté.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory((application as SmartBankApp).container)
    }

    private val authScreens = setOf(R.id.loginFragment, R.id.registerFragment)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        val mainScreens = setOf(
            R.id.dashboardFragment, R.id.accountsFragment, R.id.transactionsFragment,
            R.id.budgetsFragment, R.id.alertsFragment
        )
        setupActionBarWithNavController(navController, AppBarConfiguration(mainScreens))
        binding.bottomNav.setupWithNavController(navController)

        // Pas de barre du haut ni de menu du bas sur les écrans de connexion / inscription
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isAuthScreen = destination.id in authScreens
            binding.bottomNav.isVisible = !isAuthScreen
            if (isAuthScreen) supportActionBar?.hide() else supportActionBar?.show()
        }

        // Gestion de session : on conditionne l'affichage selon l'utilisateur connecté
        authViewModel.authenticatedUser.observe(this) { user ->
            val current = navController.currentDestination?.id
            if (user == null && current !in authScreens) {
                goTo(R.id.loginFragment)
            } else if (user != null && current in authScreens) {
                goTo(R.id.dashboardFragment)
            }
        }
    }

    private fun goTo(destinationId: Int) {
        navController.navigate(destinationId, null, navOptions {
            popUpTo(navController.graph.id) { inclusive = true }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_logout) {
            authViewModel.logout()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean = navController.navigateUp() || super.onSupportNavigateUp()
}
