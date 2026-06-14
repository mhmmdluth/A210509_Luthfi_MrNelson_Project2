package com.example.a210509_mrnelson_lab4

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a210509_mrnelson_lab4.data.local.AppDatabase
import com.example.a210509_mrnelson_lab4.ui.screens.*
import com.example.a210509_mrnelson_lab4.ui.theme.A210509_MrNelson_Lab4
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth

// --- COLORS & THEME ---
val ElectricLime = Color(0xFFCCFF00)
val CharcoalBlack = Color(0xFF121212)
val MutedSlate = Color(0xFF2C2C2E)
val CoolGray = Color(0xFFA9A9A9)
val TextWhite = Color(0xFFFFFFFF)
val AvatarColors = listOf(Color(0xFFCCFF00), Color(0xFFFF5733), Color(0xFF33FF57), Color(0xFF3357FF), Color(0xFFFF33A8))

// --- MAIN ACTIVITY ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        val firebaseAppCheck = FirebaseAppCheck.getInstance()
        firebaseAppCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        FirebaseAuth.getInstance().signInAnonymously()
            .addOnSuccessListener { Log.d("MainActivity", "Auth: Signed in anonymously") }
            .addOnFailureListener { e -> Log.e("MainActivity", "Auth: Sign in failed", e) }

        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val viewModel = ViewModelProvider(this, HyPulseViewModelFactory(database))[HyPulseViewModel::class.java]

        setContent {
            A210509_MrNelson_Lab4 {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "setup") {
                    composable("setup") { SetupScreen(navController, viewModel) }
                    composable("dashboard") { DashboardScreen(navController, viewModel) }
                    composable("scanner") { ScannerScreen(navController, viewModel) }
                    composable("history") { HistoryScreen(navController, viewModel) }
                    composable("community") { CommunityScreen(navController, viewModel) }
                    composable("tips") { TipsScreen(navController, viewModel) }
                    composable("profile") { ProfileScreen(navController, viewModel) }
                }
            }
        }
    }
}

@Composable
fun HyPulseBottomNav(navController: NavController, currentRoute: String) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.primary
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Dashboard, null) },
            selected = currentRoute == "dashboard",
            onClick = { navController.navigate("dashboard") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.History, null) },
            selected = currentRoute == "history",
            onClick = { navController.navigate("history") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Lightbulb, null) },
            selected = currentRoute == "tips",
            onClick = { navController.navigate("tips") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Groups, null) },
            selected = currentRoute == "community",
            onClick = { navController.navigate("community") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, null) },
            selected = currentRoute == "profile",
            onClick = { navController.navigate("profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            )
        )
    }
}
