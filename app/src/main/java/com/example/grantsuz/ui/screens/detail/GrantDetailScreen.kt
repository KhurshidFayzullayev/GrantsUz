package com.example.grantsuz.ui.screens.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.grantsuz.ui.components.LoadingIndicator
import com.example.grantsuz.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrantDetailScreen(
    grantId: String,
    onBack: () -> Unit,
    viewModel: GrantDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(grantId) { viewModel.loadGrant(grantId) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            uiState.grant?.let { grant ->
                Surface(
                    shadowElevation = 16.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.toggleSave() },
                            modifier = Modifier
                                .weight(0.4f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                if (uiState.isSaved) Icons.Outlined.Bookmark
                                else Icons.Outlined.BookmarkBorder,
                                null,
                                Modifier.size(18.dp)
                            )
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(grant.link))
                                context.startActivity(intent)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue600)
                        ) {
                            Icon(Icons.Outlined.OpenInNew, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Apply Now", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingIndicator(modifier = Modifier.padding(padding))
        } else {
            uiState.grant?.let { grant ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(Navy900, Navy800)))
                            .padding(horizontal = 20.dp)
                            .padding(top = 52.dp, bottom = 28.dp)
                    ) {
                        Column {
                            IconButton(onClick = onBack) {
                                Icon(
                                    Icons.Outlined.ArrowBack,
                                    "Back",
                                    tint = White.copy(alpha = 0.8f)
                                )
                            }
                            Spacer(Modifier.height(12.dp))

                            // Badges
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Badge(grant.category, Blue400, Navy700)
                                if (grant.isVerified) {
                                    Badge("✓ Verified", Green500, Green50.copy(alpha = 0.15f))
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            Text(
                                grant.title,
                                style = MaterialTheme.typography.displayMedium,
                                color = White
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                grant.organization,
                                style = MaterialTheme.typography.bodyLarge,
                                color = White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    // Info grid
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InfoTile(
                                icon = Icons.Outlined.LocationOn,
                                label = "Country",
                                value = grant.country,
                                modifier = Modifier.weight(1f)
                            )
                            InfoTile(
                                icon = Icons.Outlined.School,
                                label = "Degree",
                                value = grant.degree,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        InfoTile(
                            icon = Icons.Outlined.CalendarMonth,
                            label = "Application deadline",
                            value = grant.deadline
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            "About this grant",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                            grant.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Badge(text: String, textColor: androidx.compose.ui.graphics.Color, bgColor: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = textColor)
    }
}

@Composable
private fun InfoTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                icon, null,
                Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}