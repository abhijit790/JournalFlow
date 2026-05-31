package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.JournalRepository
import com.example.ui.AuthViewModel
import com.example.ui.JournalViewModel
import com.example.ui.JournalViewModelFactory
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BiometricLockOverlay
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.CustomerJournalScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Local SQLite Database and Repository Instantiation
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = JournalRepository(database.journalDao())

        setContent {
            // ViewModels initialization
            val authViewModel: AuthViewModel = viewModel()
            val journalViewModel: JournalViewModel = viewModel(
                factory = JournalViewModelFactory(repository)
            )

            // Dynamic states
            val isDarkMode by journalViewModel.isDarkMode.collectAsStateWithLifecycle()
            val isLocked by authViewModel.isLocked.collectAsStateWithLifecycle()

            MyApplicationTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Main Route NavHost
                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(
                                navController = navController,
                                authViewModel = authViewModel
                            )
                        }
                        composable("login") {
                            AuthScreen(
                                navController = navController,
                                authViewModel = authViewModel
                            )
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                navController = navController,
                                authViewModel = authViewModel,
                                journalViewModel = journalViewModel
                            )
                        }
                        composable("customer_journal") {
                            CustomerJournalScreen(
                                navController = navController,
                                journalViewModel = journalViewModel
                            )
                        }
                    }

                    // Secure Overlay Biometric Shield when Locked
                    if (isLocked) {
                        BiometricLockOverlay(
                            authViewModel = authViewModel,
                            onSuccessUnlock = {
                                // Handled internally in model, trigger UI flow
                            }
                        )
                    }
                }
            }
        }
    }
}
