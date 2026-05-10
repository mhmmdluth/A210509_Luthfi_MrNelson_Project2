package com.example.a210509_mrnelson_lab4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.a210509_mrnelson_lab4.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// --- DATA MODELS ---
data class WaterEntry(
    val amount: Float,
    val time: String,
    val userName: String
)

data class UserData(
    val name: String = "",
    val dailyGoal: Float = 3200f,
    val currentML: Float = 0f,
    val entries: List<WaterEntry> = emptyList(),
    val avatarColorIndex: Int = 0
)

val AvatarColors = listOf(
    Color(0xFFCCFF00), // ElectricLime
    Color(0xFFFF5733), // Red-Orange
    Color(0xFF33FF57), // Bright Green
    Color(0xFF3357FF), // Blue
    Color(0xFFFF33A8)  // Pink
)

// --- VIEWMODEL ---
class HyPulseViewModel : ViewModel() {
    var userState by mutableStateOf(UserData())
        private set

    fun updateName(newName: String) {
        userState = userState.copy(name = newName)
    }

    fun updateAvatarColor(index: Int) {
        if (index in AvatarColors.indices) {
            userState = userState.copy(avatarColorIndex = index)
        }
    }

    fun addWater(amount: Float) {
        if (amount <= 0) return
        val timestamp = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val newEntry = WaterEntry(amount, timestamp, userState.name)

        userState = userState.copy(
            currentML = userState.currentML + amount,
            entries = listOf(newEntry) + userState.entries
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A210509_MrNelson_Lab4 {
                val viewModel = remember { HyPulseViewModel() }
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "setup") {
                    composable("setup") { SetupScreen(navController, viewModel) }
                    composable("dashboard") { DashboardScreen(navController, viewModel) }
                    composable("community") { CommunityScreen(navController, viewModel) }
                    composable("insights") { InsightsScreen(navController, viewModel) }
                    composable("profile") { ProfileScreen(navController, viewModel) }
                }
            }
        }
    }
}

// --- SHARED UI: AVATAR ---
@Composable
fun UserAvatar(modifier: Modifier = Modifier, name: String, avatarColorIndex: Int) {
    val color = AvatarColors.getOrElse(avatarColorIndex) { AvatarColors[0] }
    Box(
        modifier = modifier.clip(CircleShape).background(color).border(2.dp, ElectricLime, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name.take(1).uppercase(), color = CharcoalBlack, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
    }
}

// --- SCREEN 1: SETUP ---
@Composable
fun SetupScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) CharcoalBlack else CoolGray
    Scaffold(containerColor = backgroundColor) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Welcome to HYPULSE", color = ElectricLime, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MutedSlate), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = viewModel.userState.name,
                        onValueChange = { viewModel.updateName(it) },
                        label = { Text("Enter Your Name", color = TextWhite) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, focusedBorderColor = ElectricLime)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = { if(viewModel.userState.name.isNotBlank()) navController.navigate("dashboard") }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = ElectricLime)) {
                Text("GET STARTED", color = CharcoalBlack, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- SCREEN 2: DASHBOARD ---
@Composable
fun DashboardScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val user = viewModel.userState
    val progressPercentage = (user.currentML / user.dailyGoal).coerceIn(0f, 1f)
    val remaining = (user.dailyGoal - user.currentML).coerceAtLeast(0f)
    val customInput = remember { mutableStateOf("") }
    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) CharcoalBlack else CoolGray

    Scaffold(bottomBar = { HyPulseBottomNav(navController, "dashboard") }, containerColor = backgroundColor) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Good Evening, ${user.name}!", color = TextWhite.copy(alpha = 0.7f), fontSize = 16.sp)
                    Row { Text(text = "HY", color = TextWhite, fontSize = 28.sp); Text(text = "PULSE", color = ElectricLime, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold) }
                }
                Icon(Icons.Default.Star, null, tint = ElectricLime, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(32.dp))

            Card(modifier = Modifier.fillMaxWidth().animateContentSize(), shape = RoundedCornerShape(32.dp), colors = CardDefaults.cardColors(containerColor = MutedSlate)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(140.dp).clip(CircleShape).background(backgroundColor).border(2.dp, AvatarColors[user.avatarColorIndex], CircleShape), contentAlignment = Alignment.Center) {
                        Box(modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = progressPercentage, scaleY = progressPercentage).clip(CircleShape).background(AvatarColors[user.avatarColorIndex].copy(alpha = 0.4f)))
                        Icon(imageVector = if (progressPercentage >= 1f) Icons.Default.SentimentVerySatisfied else Icons.Default.Face, contentDescription = null, modifier = Modifier.size(90.dp), tint = AvatarColors[user.avatarColorIndex])
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        HyPulseStatCard(Modifier.weight(1f), "${(progressPercentage * 100).toInt()}%", "COMPLETE", ElectricLime)
                        HyPulseStatCard(Modifier.weight(1f), "${user.currentML.toInt()}ml", "LOGGED", TextWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Consumed: ${user.currentML.toInt()}ml", color = TextWhite, fontSize = 14.sp); Text("Remaining: ${remaining.toInt()}ml", color = ElectricLime, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("QUICK LOG", color = ElectricLime, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(250, 500, 1000).forEach { amount ->
                            OutlinedButton(onClick = { viewModel.addWater(amount.toFloat()) }, modifier = Modifier.weight(1f)) { Text("${amount}ml", color = ElectricLime, fontSize = 11.sp) }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("CUSTOM LOG", color = ElectricLime, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(value = customInput.value, onValueChange = { customInput.value = it }, placeholder = { Text("Amount in ml", color = TextWhite.copy(alpha = 0.3f)) }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, focusedBorderColor = ElectricLime))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.addWater(customInput.value.toFloatOrNull() ?: 0f); customInput.value = "" }, modifier = Modifier.fillMaxWidth().height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = ElectricLime)) { Text("ADD LOG", color = CharcoalBlack, fontWeight = FontWeight.Bold) }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// --- SCREEN 3: COMMUNITY ---
@Composable
fun CommunityScreen(navController: NavController, viewModel: HyPulseViewModel) {
    Scaffold(bottomBar = { HyPulseBottomNav(navController, "community") }, containerColor = CharcoalBlack) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text("Activity Feed", color = TextWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(24.dp))
            LazyColumn {
                items(viewModel.userState.entries) { entry ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate), shape = RoundedCornerShape(0.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UserAvatar(modifier = Modifier.size(44.dp), name = entry.userName, avatarColorIndex = viewModel.userState.avatarColorIndex)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column { Text(entry.userName, color = TextWhite, fontWeight = FontWeight.Bold); Text("${entry.time} • Sepang, Selangor", color = TextWhite.copy(alpha = 0.5f), fontSize = 12.sp) }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Hydration Session", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${entry.amount.toInt()}ml Logged", color = ElectricLime, fontSize = 14.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

// --- SCREEN 4: INSIGHTS (With Prominent Progress Bar) ---
@Composable
fun InsightsScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val user = viewModel.userState
    val remaining = (user.dailyGoal - user.currentML).coerceAtLeast(0f)
    val progress = (user.currentML / user.dailyGoal).coerceIn(0f, 1f)

    Scaffold(bottomBar = { HyPulseBottomNav(navController, "insights") }, containerColor = CharcoalBlack) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp)) {
            Text("Insights", color = ElectricLime, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("CONSUMED", color = TextWhite.copy(alpha = 0.5f), fontSize = 10.sp); Text("${user.currentML.toInt()} ml", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
                        Column(horizontalAlignment = Alignment.End) { Text("REMAINING", color = ElectricLime.copy(alpha = 0.7f), fontSize = 10.sp); Text("${remaining.toInt()} ml", color = ElectricLime, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold) }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // REINTEGRATED PROGRESS BAR (Linear Style)
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape),
                        color = ElectricLime,
                        trackColor = CharcoalBlack
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${(progress * 100).toInt()}% of daily goal reached", color = TextWhite.copy(alpha = 0.4f), fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("LOG HISTORY", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(user.entries) { entry ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate)) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Logged at ${entry.time}", color = TextWhite); Text("+${entry.amount.toInt()}ml", color = ElectricLime, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 5: PROFILE ---
@Composable
fun ProfileScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val user = viewModel.userState
    var selectedView by remember { mutableStateOf("Activity") }
    Scaffold(bottomBar = { HyPulseBottomNav(navController, "profile") }, containerColor = CharcoalBlack) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                UserAvatar(modifier = Modifier.size(80.dp), name = user.name, avatarColorIndex = user.avatarColorIndex)
                Spacer(modifier = Modifier.height(12.dp))
                Text(user.name, color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Edit", "Activity", "Settings").forEach { option ->
                    val isSelected = selectedView == option
                    Button(onClick = { selectedView = option }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) ElectricLime else MutedSlate, contentColor = if (isSelected) CharcoalBlack else TextWhite), shape = RoundedCornerShape(12.dp)) { Text(option, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                when (selectedView) {
                    "Edit" -> EditProfileView(viewModel)
                    "Activity" -> ActivityListView(user.entries)
                    "Settings" -> SettingsListView()
                }
            }
        }
    }
}

@Composable
fun EditProfileView(viewModel: HyPulseViewModel) {
    val user = viewModel.userState
    var showPictureEditor by remember { mutableStateOf(false) }
    Column {
        Text("EDIT PROFILE", color = ElectricLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate)) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                    UserAvatar(modifier = Modifier.size(80.dp), name = user.name, avatarColorIndex = user.avatarColorIndex)
                    Box(modifier = Modifier.align(Alignment.BottomEnd).size(28.dp).clip(CircleShape).background(CharcoalBlack.copy(alpha = 0.6f)).clickable { showPictureEditor = !showPictureEditor }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Edit, null, tint = ElectricLime, modifier = Modifier.size(16.dp))
                    }
                }
                if (showPictureEditor) {
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(AvatarColors) { index, color ->
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(color).border(if (user.avatarColorIndex == index) 3.dp else 1.dp, if (user.avatarColorIndex == index) ElectricLime else Color.White.copy(alpha = 0.5f), CircleShape).clickable { viewModel.updateAvatarColor(index) })
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("PERSONAL DETAILS", color = ElectricLime, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = viewModel.userState.name,
            onValueChange = { viewModel.updateName(it) },
            label = { Text("Display Name", color = TextWhite) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextWhite, unfocusedTextColor = TextWhite, unfocusedBorderColor = TextWhite, focusedBorderColor = ElectricLime)
        )
    }
}

@Composable
fun ActivityListView(entries: List<WaterEntry>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(entries) { entry ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate)) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(entry.time, color = TextWhite); Text("+${entry.amount.toInt()}ml", color = ElectricLime, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsListView() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Notifications", "Dark Mode", "Privacy").forEach { setting ->
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MutedSlate)) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(setting, color = TextWhite); Switch(checked = true, onCheckedChange = {})
                }
            }
        }
    }
}

@Composable
fun HyPulseBottomNav(navController: NavController, currentRoute: String) {
    NavigationBar(containerColor = MutedSlate) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Home") }, selected = currentRoute == "dashboard", onClick = { navController.navigate("dashboard") })
        NavigationBarItem(icon = { Icon(Icons.Default.Groups, null) }, label = { Text("Feed") }, selected = currentRoute == "community", onClick = { navController.navigate("community") })
        NavigationBarItem(icon = { Icon(Icons.Default.BarChart, null) }, label = { Text("Insights") }, selected = currentRoute == "insights", onClick = { navController.navigate("insights") })
        NavigationBarItem(icon = { Icon(Icons.Default.AccountCircle, null) }, label = { Text("Profile") }, selected = currentRoute == "profile", onClick = { navController.navigate("profile") })
    }
}

@Composable
fun HyPulseStatCard(modifier: Modifier, label: String, subLabel: String, color: Color) {
    Column(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.2f)).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text(text = subLabel, color = TextWhite.copy(alpha = 0.4f), fontSize = 10.sp)
    }
}

val ElectricLime = Color(0xFFCCFF00); val CharcoalBlack = Color(0xFF121212); val MutedSlate = Color(0xFF2C2C2E); val CoolGray = Color(0xFFA9A9A9); val TextWhite = Color(0xFFFFFFFF)