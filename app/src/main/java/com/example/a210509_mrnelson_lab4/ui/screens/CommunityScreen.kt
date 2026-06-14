package com.example.a210509_mrnelson_lab4.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.a210509_mrnelson_lab4.R
import com.example.a210509_mrnelson_lab4.*
import com.example.a210509_mrnelson_lab4.data.CommunityPost
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

@SuppressLint("MissingPermission")
@Composable
fun CommunityScreen(navController: NavController, viewModel: HyPulseViewModel) {
    val posts by viewModel.communityPosts.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    // viewModel.showAddPostDialog is now the single source of truth

    val gpsLockedMsg = stringResource(R.string.community_gps_locked)
    val gpsSyncedMsg = stringResource(R.string.community_gps_synced)
    val addressResolvedMsg = stringResource(R.string.community_address_resolved)
    val locationNotFoundMsg = stringResource(R.string.community_location_not_found)
    val acquireLocationErrorMsg = stringResource(R.string.community_acquire_location_error)
    val uploadErrorPrefix = stringResource(R.string.community_error_prefix)

    val isMapView = viewModel.isCommunityMapView
    val cameraPositionState = rememberCameraPositionState()

    // Location Sensor Setup (Fused Location Client)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // --- INSERT THIS INTERCEPTOR BLOCK RIGHT ABOVE YOUR SCAFFOLD LAYOUT BLOCK ---
    val currentBackStackEntry = navController.currentBackStackEntry
    val liveCameraPhotoUriStr = currentBackStackEntry?.savedStateHandle?.get<String>("captured_fountain_uri")

    LaunchedEffect(liveCameraPhotoUriStr) {
        liveCameraPhotoUriStr?.let { uriString ->
            viewModel.selectedFountainImageUri = Uri.parse(uriString)
            viewModel.showAddPostDialog = true // Automatically re-opens upload configuration window with image pre-loaded
            currentBackStackEntry.savedStateHandle.remove<String>("captured_fountain_uri") // Clean out channel pipeline
        }
    }

    LaunchedEffect(posts) {
        if (posts.isNotEmpty()) {
            val nearestWaterAccess = LatLng(
                posts.first().latitude, 
                posts.first().longitude
            )
            cameraPositionState.position = CameraPosition.fromLatLngZoom(
                nearestWaterAccess, 
                15f
            )
        }
    }

    Scaffold(
        bottomBar = { HyPulseBottomNav(navController, "community") },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!isMapView) {
                FloatingActionButton(
                    onClick = { viewModel.showAddPostDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = stringResource(R.string.community_upload_desc), tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { viewModel.isCommunityMapView = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMapView) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isMapView) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.community_map_view), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { viewModel.isCommunityMapView = false },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isMapView) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (!isMapView) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.community_list_view), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                if (isMapView) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState
                    ) {
                        posts.forEach { post ->
                            Marker(
                                state = rememberMarkerState(
                                    position = LatLng(post.latitude, post.longitude)
                                ),
                                title = post.locationName,
                                snippet = stringResource(R.string.community_snippet_verified, post.userName)
                            )
                        }
                    }
                } else {
                    if (posts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.community_no_posts), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            items(posts) { post ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(), 
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column {
                                        if (post.imageUrl.isNotEmpty()) {
                                            AsyncImage(
                                                model = post.imageUrl,
                                                contentDescription = stringResource(R.string.community_fountain_asset_desc),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(140.dp)
                                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(0.1f)), 
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.WaterDrop, contentDescription = null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                                            }
                                        }
                                        
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                                    Text(post.userName.take(1).uppercase(), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(post.userName, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(post.locationName, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), fontSize = 14.sp)
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            
                                            Button(
                                                onClick = {
                                                    val gmmIntentUri = "geo:${post.latitude},${post.longitude}?q=${post.locationName}".toUri()
                                                    val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                                    mapIntent.setPackage("com.google.android.apps.maps")
                                                    context.startActivity(mapIntent)
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Directions, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(stringResource(R.string.community_route_button), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (viewModel.showAddPostDialog) {
        var locationName by remember { mutableStateOf("") }
        var inputMode by remember { mutableStateOf("GPS") } // Options: "GPS", "ADDRESS" (MANUAL REMOVED)
        var addressStr by remember { mutableStateOf("") }
        var resolvedLat by remember { mutableDoubleStateOf(0.0) }
        var resolvedLng by remember { mutableDoubleStateOf(0.0) }
        var isSearchingAddress by remember { mutableStateOf(false) }
        val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { viewModel.selectedFountainImageUri = it }

        val gpsLabel = stringResource(R.string.community_gps_mode)
        val addressLabel = stringResource(R.string.community_address_mode)

        val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                // FIXED: Requests an active high-accuracy fresh location stream if the cached profile registry is completely empty
                fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { loc ->
                    if (loc != null) { resolvedLat = loc.latitude; resolvedLng = loc.longitude; Toast.makeText(context, gpsLockedMsg, Toast.LENGTH_SHORT).show() }
                }
            }
        }

        LaunchedEffect(viewModel.uploadError) {
            viewModel.uploadError?.let { Toast.makeText(context, uploadErrorPrefix.format(it), Toast.LENGTH_LONG).show(); viewModel.uploadError = null }
        }

        AlertDialog(
            onDismissRequest = { viewModel.showAddPostDialog = false }, containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.community_share_title), color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(
                        value = locationName, onValueChange = { locationName = it }, label = { Text(stringResource(R.string.community_location_label), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)).padding(2.dp)) {
                        listOf(gpsLabel, addressLabel).forEach { mode -> // MANUAL REMOVED HERE
                            val isSelected = inputMode == (if (mode == gpsLabel) "GPS" else "ADDRESS")
                            Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent).clickable { inputMode = if (mode == gpsLabel) "GPS" else "ADDRESS" }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(text = mode, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    when (inputMode) {
                        "GPS" -> {
                            Button(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                                        fusedLocationClient.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener { loc ->
                                            if (loc != null) { resolvedLat = loc.latitude; resolvedLng = loc.longitude; Toast.makeText(context, gpsSyncedMsg, Toast.LENGTH_SHORT).show() }
                                        }
                                    } else { locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.MyLocation, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp)); Text(stringResource(R.string.community_gps_button), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            if (resolvedLat != 0.0) {
                                Text(stringResource(R.string.community_coordinates_locked, String.format(Locale.US, "%.4f", resolvedLat), String.format(Locale.US, "%.4f", resolvedLng)), color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                            }
                        }
                        "ADDRESS" -> {
                            OutlinedTextField(
                                value = addressStr, onValueChange = { addressStr = it }, label = { Text(stringResource(R.string.community_address_label), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) },
                                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, focusedBorderColor = MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (addressStr.isNotBlank()) {
                                        coroutineScope.launch {
                                            isSearchingAddress = true
                                            // FIXED: Offloaded to IO scope with accurate multi-catch handles to address emulator search engine system blockades
                                            val location = withContext(Dispatchers.IO) {
                                                try {
                                                    val geocoder = Geocoder(context, Locale.getDefault())
                                                    val addresses = geocoder.getFromLocationName(addressStr, 1)
                                                    if (!addresses.isNullOrEmpty()) LatLng(addresses[0].latitude, addresses[0].longitude) else null
                                                } catch (e: Exception) { null }
                                            }
                                            isSearchingAddress = false
                                            if (location != null) {
                                                resolvedLat = location.latitude; resolvedLng = location.longitude
                                                Toast.makeText(context, addressResolvedMsg, Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, locationNotFoundMsg, Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                },
                                enabled = !isSearchingAddress, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary), modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isSearchingAddress) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                                else Text(stringResource(R.string.community_address_resolve), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    // --- REPLACE THE OLD SINGLE PHOTO BUTTON INSIDE THE DIALOG WITH THIS ROW GRID ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GALLERY", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { 
                                viewModel.showAddPostDialog = false // Drops current modal scope to cleanly route onto active viewfinder layout
                                viewModel.isCommunityMapView = false // Force List View so we come back to the right screen state
                                navController.navigate("scanner") 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("TAKE SNAP", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                        }
                    }
                    
                    if (viewModel.selectedFountainImageUri != null) {
                        Text(
                            text = "✓ Fountain Image Attached", 
                            color = MaterialTheme.colorScheme.primary, 
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (locationName.isNotBlank() && resolvedLat != 0.0) {
                            val newPost = CommunityPost(
                                id = UUID.randomUUID().toString(), userName = viewModel.userName, imageUrl = "",
                                locationName = locationName, latitude = resolvedLat, longitude = resolvedLng, timestamp = System.currentTimeMillis()
                            )
                            viewModel.addCommunityPost(newPost, viewModel.selectedFountainImageUri)
                            viewModel.showAddPostDialog = false
                        } else if (resolvedLat == 0.0) {
                            Toast.makeText(context, acquireLocationErrorMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !viewModel.isUploading
                ) {
                    if (viewModel.isUploading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp)
                    else Text(stringResource(R.string.community_share_confirm), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { viewModel.showAddPostDialog = false }) { Text(stringResource(R.string.community_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) } }
        )
    }
}
