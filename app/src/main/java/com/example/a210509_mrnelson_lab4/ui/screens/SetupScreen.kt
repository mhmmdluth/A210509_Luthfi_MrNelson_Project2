package com.example.a210509_mrnelson_lab4.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a210509_mrnelson_lab4.*

@Composable
fun SetupScreen(navController: NavController, viewModel: HyPulseViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp), 
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "HYPULSE", 
                color = MaterialTheme.colorScheme.primary, 
                fontSize = 48.sp, 
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Smart Hydration Tracker", 
                color = MaterialTheme.colorScheme.onBackground, 
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            OutlinedTextField(
                value = viewModel.userName,
                onValueChange = { viewModel.userName = it },
                label = { Text("Enter Your Name", color = MaterialTheme.colorScheme.primary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { if(viewModel.userName.isNotBlank()) navController.navigate("dashboard") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("START JOURNEY", fontWeight = FontWeight.Bold)
            }
        }
    }
}
