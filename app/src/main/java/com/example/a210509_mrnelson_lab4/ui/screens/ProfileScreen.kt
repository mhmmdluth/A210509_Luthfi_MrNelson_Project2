package com.example.a210509_mrnelson_lab4.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a210509_mrnelson_lab4.R
import com.example.a210509_mrnelson_lab4.*

@Composable
fun ProfileScreen(navController: NavController, viewModel: HyPulseViewModel) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showColorDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { HyPulseBottomNav(navController, "profile") }, 
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(AvatarColors[viewModel.avatarColorIndex])
                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { showColorDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Text(viewModel.userName.take(1).uppercase(), fontSize = 48.sp, fontWeight = FontWeight.Bold, color = CharcoalBlack)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = viewModel.userName,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { showNameDialog = true }
            )
            Spacer(modifier = Modifier.height(32.dp))

            ProfileSettingItem(stringResource(R.string.profile_daily_goal_label), stringResource(R.string.profile_unit_ml, viewModel.dailyGoal)) { showGoalDialog = true }

            Spacer(modifier = Modifier.height(48.dp))
            Button(onClick = { navController.navigate("setup") }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(0.7f)), modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.profile_logout), color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showGoalDialog) {
        var tempGoal by remember { mutableStateOf(viewModel.dailyGoal.toString()) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.profile_set_goal_title), color = MaterialTheme.colorScheme.primary) },
            text = {
                OutlinedTextField(
                    value = tempGoal,
                    onValueChange = { if (it.all { char -> char.isDigit() } ) tempGoal = it },
                    label = { Text(stringResource(R.string.profile_daily_goal_hint), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.dailyGoal = tempGoal.toIntOrNull() ?: 3000
                    showGoalDialog = false
                }) {
                    Text(stringResource(R.string.profile_save), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text(stringResource(R.string.profile_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        )
    }

    if (showNameDialog) {
        var tempName by remember { mutableStateOf(viewModel.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.profile_edit_name_title), color = MaterialTheme.colorScheme.primary) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text(stringResource(R.string.profile_enter_name_hint), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempName.isNotBlank()) {
                        viewModel.updateProfile(tempName, viewModel.avatarColorIndex)
                        showNameDialog = false
                    }
                }) {
                    Text(stringResource(R.string.profile_save), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text(stringResource(R.string.profile_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        )
    }

    if (showColorDialog) {
        var tempColorIndex by remember { mutableIntStateOf(viewModel.avatarColorIndex) }
        AlertDialog(
            onDismissRequest = { showColorDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.profile_select_color_title), color = MaterialTheme.colorScheme.primary) },
            text = {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AvatarColors.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(if (tempColorIndex == index) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                .clickable { tempColorIndex = index }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateProfile(viewModel.userName, tempColorIndex)
                    showColorDialog = false
                }) {
                    Text(stringResource(R.string.profile_save), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showColorDialog = false }) {
                    Text(stringResource(R.string.profile_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                }
            }
        )
    }
}

@Composable
fun ProfileSettingItem(label: String, value: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick), 
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
            Text(value, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}
