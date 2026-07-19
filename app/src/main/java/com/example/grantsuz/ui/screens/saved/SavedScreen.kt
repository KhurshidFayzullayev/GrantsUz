package com.example.grantsuz.ui.screens.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.grantsuz.ui.components.GrantCard
import com.example.grantsuz.ui.components.LoadingIndicator
import com.example.grantsuz.ui.theme.*

@Composable
fun SavedScreen(
    onGrantClick: (String) -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {
    val savedGrants by viewModel.savedGrants.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val savedIds by viewModel.savedIds.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Navy900, Navy800)))
                .padding(horizontal = 20.dp)
                .padding(top = 52.dp, bottom = 28.dp)
        ) {
            Column {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Saved Grants",
                    style = MaterialTheme.typography.displayMedium,
                    color = White
                )
                Text(
                    "${savedGrants.size} saved",
                    style = MaterialTheme.typography.bodyMedium,
                    color = White.copy(alpha = 0.55f)
                )
            }
        }

        if (isLoading) {
            LoadingIndicator()
        } else if (savedGrants.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(24.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.BookmarkBorder,
                            null,
                            Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "No saved grants yet",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Tap the bookmark icon on any grant\nto save it here for later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(savedGrants, key = { it.id }) { grant ->
                    GrantCard(
                        grant = grant,
                        isSaved = savedIds.contains(grant.id),
                        onClick = { onGrantClick(grant.id) },
                        onSaveToggle = { viewModel.toggleSave(grant.id) }
                    )
                }
            }
        }
    }
}