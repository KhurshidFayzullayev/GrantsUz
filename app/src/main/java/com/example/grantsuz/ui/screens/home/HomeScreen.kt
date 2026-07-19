package com.example.grantsuz.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.data.model.grantCategories
import com.example.grantsuz.ui.components.*
import com.example.grantsuz.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGrantClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val filterState by viewModel.filterState.collectAsState()
    val savedIds    by viewModel.savedGrantIds.collectAsState()
    val grants: LazyPagingItems<Grant> = viewModel.grantsPaged.collectAsLazyPagingItems()

    val isRefreshing = grants.loadState.refresh is LoadState.Loading
    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { grants.refresh() },
        state = pullState,
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Hero header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Navy900, Navy800))
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(
                            start = 20.dp, end = 20.dp,
                            top = 56.dp, bottom = 28.dp
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "GrantyUz",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = White
                                )
                                Text(
                                    "Find your scholarship",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = White.copy(alpha = 0.5f)
                                )
                            }
                            // Notification bell
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(White.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    "Notifications",
                                    tint = White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatCard("1,000+", "Grants",    Modifier.weight(1f))
                            StatCard("30+",    "Countries", Modifier.weight(1f))
                            StatCard("20K+",   "Students",  Modifier.weight(1f))
                        }
                    }
                }
            }

            // Search
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SearchBar(
                        query = filterState.searchQuery,
                        onQueryChange = viewModel::onSearchQueryChange
                    )
                }
            }

            // Filters
            item {
                FilterChips(
                    categories = grantCategories,
                    selectedCategory = filterState.selectedCategory,
                    onCategorySelected = viewModel::onCategorySelected
                )
            }

            // Result count
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Blue500)
                    )
                    Text(
                        "${grants.itemCount} grants found",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Loading shimmer
            if (grants.loadState.refresh is LoadState.Loading) {
                items(5) {
                    ShimmerGrantCard(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }

            // Error state
            if (grants.loadState.refresh is LoadState.Error) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Outlined.WifiOff, null,
                                Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Couldn't load grants.\nPull down to retry.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Grant list
            items(
                count = grants.itemCount,
                key = grants.itemKey { it.id }
            ) { index ->
                grants[index]?.let { grant ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically { it / 2 }
                    ) {
                        GrantCard(
                            grant = grant,
                            isSaved = savedIds.contains(grant.id),
                            onClick = { onGrantClick(grant.id) },
                            onSaveToggle = { viewModel.toggleSaveGrant(grant.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }

            // Load more indicator
            if (grants.loadState.append is LoadState.Loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(White.copy(alpha = 0.08f))
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = White)
            Text(label, style = MaterialTheme.typography.labelMedium, color = White.copy(alpha = 0.55f))
        }
    }
}