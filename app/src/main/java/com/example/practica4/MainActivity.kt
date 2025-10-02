package com.example.practica4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practica4.ui.theme.Practica4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Practica4Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH
                    ) {
                        composable(Routes.SPLASH) { SplashScreen(navController) }
                        composable(Routes.CONFERENCE_SELECTOR) { ConferenceSelectorScreen(navController) }

                        composable(Routes.TEAM_LIST) { backStackEntry ->
                            val conference = backStackEntry.arguments?.getString("conference")
                            TeamListScreen(navController, conference)
                        }

                        composable(Routes.TEAM_DETAIL) { backStackEntry ->
                            val teamName = backStackEntry.arguments?.getString("teamName")
                            TeamDetailScreen(navController,teamName)
                        }
                    }
                }
            }
        }
    }
}
