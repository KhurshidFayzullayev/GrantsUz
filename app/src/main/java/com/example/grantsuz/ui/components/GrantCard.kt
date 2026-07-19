package com.example.grantsuz.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.grantsuz.data.model.Grant
import com.example.grantsuz.ui.theme.*

@Composable
fun GrantCard(
    grant: Grant,
    isSaved: Boolean,
    onClick: () -> Unit,
    onSaveToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryColor = when (grant.category) {
        "Full Funding"    -> Pair(Green500, Green50)
        "Partial Funding" -> Pair(Gold500,  Gold100)
        "Research"        -> Pair(Blue500,  Blue50)
        else              -> Pair(Blue500,  Blue50)
    }
    val deadlineInfo = calculateDeadline(grant.deadline)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = if (deadlineInfo.isUrgent) 1.5.dp else 1.dp,
            color = if (deadlineInfo.isUrgent) deadlineInfo.color.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column {
            // Gradient top accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        if (deadlineInfo.isUrgent)
                            Brush.horizontalGradient(listOf(deadlineInfo.color, deadlineInfo.color.copy(alpha = 0.5f)))
                        else
                            Brush.horizontalGradient(listOf(Blue600, Blue400))
                    )
            )

            Column(modifier = Modifier.padding(18.dp)) {
                // Top row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(categoryColor.second)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                grant.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = categoryColor.first
                            )
                        }
                        if (grant.isVerified) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Blue50)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Outlined.Verified, null, Modifier.size(10.dp), tint = Blue600)
                                    Text("VERIFIED", style = MaterialTheme.typography.labelSmall, color = Blue600)
                                }
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSaved) Blue50
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable(onClick = onSaveToggle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            "Save",
                            Modifier.size(16.dp),
                            tint = if (isSaved) Blue600 else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    grant.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    grant.organization,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(14.dp))

                // Deadline countdown badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Outlined.LocationOn, null, Modifier.size(11.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(grant.country, style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Outlined.School, null, Modifier.size(11.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(grant.degree, style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    DeadlineCountdownBadge(grant.deadline)
                }
            }
        }
    }
}