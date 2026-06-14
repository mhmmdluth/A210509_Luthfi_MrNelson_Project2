package com.example.a210509_mrnelson_lab4.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a210509_mrnelson_lab4.R
import com.example.a210509_mrnelson_lab4.*

@Composable
fun DashboardScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val total by viewModel.todayTotal.collectAsState(0)
    val progress = (total.toFloat() / viewModel.dailyGoal).coerceIn(0f, 1f)
    var customAmountStr by remember { mutableStateOf("") }
    val context = LocalContext.current
    val invalidAmountMsg = stringResource(R.string.dashboard_invalid_amount_error)

    val dynamicFaceIcon = when {
        progress >= 1f -> Icons.Default.SentimentVerySatisfied
        progress >= 0.4f -> Icons.Default.SentimentSatisfied
        else -> Icons.Default.SentimentVeryDissatisfied
    }

    Scaffold(
        bottomBar = { HyPulseBottomNav(navController, "dashboard") },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(24.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(R.string.dashboard_greeting, viewModel.userName), color = MaterialTheme.colorScheme.onBackground, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(24.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primary, strokeWidth = 12.dp, trackColor = MaterialTheme.colorScheme.surface)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(imageVector = dynamicFaceIcon, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stringResource(R.string.dashboard_progress_percentage, (progress * 100).toInt()), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.dashboard_intake_target, total, viewModel.dailyGoal), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        QuickAddButton(250) { viewModel.addWater(250) }
                        QuickAddButton(500) { viewModel.addWater(500) }
                        QuickAddButton(1000) { viewModel.addWater(1000) }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(stringResource(R.string.dashboard_custom_intake), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.align(Alignment.Start))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = customAmountStr,
                            onValueChange = { if (it.all { char -> char.isDigit() }) customAmountStr = it },
                            placeholder = { Text(stringResource(R.string.dashboard_volume_placeholder), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )
                        Button(
                            onClick = {
                                val amount = customAmountStr.toIntOrNull() ?: 0
                                if (amount in 1..5000) { // Limit manual inputs to a maximum of 5 Liters per log
                                    viewModel.addWater(amount)
                                    customAmountStr = ""
                                } else if (amount > 5000) {
                                    Toast.makeText(context, invalidAmountMsg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(stringResource(R.string.dashboard_add_button), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(stringResource(R.string.dashboard_health_tips), color = MaterialTheme.colorScheme.onBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(12.dp))
            val tips by viewModel.tips.collectAsState()
            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                items(tips) { tip ->
                    Card(modifier = Modifier.width(280.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(tip.title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(tip.content, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAddButton(amount: Int, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, 
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(stringResource(R.string.dashboard_quick_add, amount), fontSize = 12.sp)
    }
}
