package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Listing
import com.example.ui.GooidaViewModel
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.TextGray
import com.example.ui.util.Localization

@Composable
fun AdminScreen(
    viewModel: GooidaViewModel,
    modifier: Modifier = Modifier
) {
    val lang = viewModel.currentLanguage
    val rawListings = viewModel.filteredListings

    val approvedListings = rawListings.filter { it.isApproved }
    val moderationQueue = rawListings.filter { !it.isApproved }

    val totalRevenueSimulated = approvedListings.count { it.isPremium } * 149.0 + 85.0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // ADMIN EMBLEM
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Admin Security Shield",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = Localization.get("admin_title", lang),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Authorized Admin Access Level",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ANALYTICS CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Localization.get("stats", lang),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Analytics",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // CUSTOM GRADIENT CHART
                    AdminAnalyticsChart(
                        listingsCount = approvedListings.size,
                        premiumCount = approvedListings.count { it.isPremium },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("analytics_canvas_chart")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        MetricLegendItem(label = "Total Active", count = approvedListings.size, color = MaterialTheme.colorScheme.primary)
                        MetricLegendItem(label = "VIP Premium", count = approvedListings.count { it.isPremium }, color = GoldPremium)
                        MetricLegendItem(label = "Simulated Cash", count = totalRevenueSimulated.toInt(), color = MaterialTheme.colorScheme.secondary, isCurrency = true)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // MODERATION QUEUE SUB TITLE
            Text(
                text = "Moderation Verification Queue (${moderationQueue.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (moderationQueue.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nice job! Moderation queue is currently empty.",
                        fontSize = 12.sp,
                        color = TextGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                moderationQueue.forEach { item ->
                    ModerationQueueItemCard(
                        listing = item,
                        onApprove = { viewModel.approveUserPost(item.id) },
                        onReject = { viewModel.rejectAndDeleteUserPost(item.id) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun MetricLegendItem(
    label: String,
    count: Int,
    color: Color,
    isCurrency: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isCurrency) "$$count" else "$count",
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AdminAnalyticsChart(
    listingsCount: Int,
    premiumCount: Int,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.primary
    val premiumColor = GoldPremium
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Canvas(modifier = modifier) {
        val linesCount = 4
        val stepY = size.height / linesCount
        for (i in 0..linesCount) {
            drawLine(
                color = gridColor,
                start = Offset(0f, i * stepY),
                end = Offset(size.width, i * stepY),
                strokeWidth = 2f
            )
        }

        val totalBars = 3
        val spacing = size.width / (totalBars + 1)
        val barWidth = 36.dp.toPx()

        // Bar 1 - Listings Count
        val listingsRatio = (listingsCount.toFloat() / 12f).coerceIn(0.1f, 1f)
        val h1 = size.height * listingsRatio
        drawRect(
            color = barColor,
            topLeft = Offset(spacing - barWidth / 2, size.height - h1),
            size = Size(barWidth, h1)
        )

        // Bar 2 - Premium Count
        val premiumRatio = (premiumCount.toFloat() / 12f).coerceIn(0.1f, 1f)
        val h2 = size.height * premiumRatio
        drawRect(
            color = premiumColor,
            topLeft = Offset(spacing * 2 - barWidth / 2, size.height - h2),
            size = Size(barWidth, h2)
        )

        // Bar 3 - Revenue Metric Representation
        val revenueRatio = 0.65f
        val h3 = size.height * revenueRatio
        drawRect(
            color = Color(0xFF3DDC84),
            topLeft = Offset(spacing * 3 - barWidth / 2, size.height - h3),
            size = Size(barWidth, h3)
        )
    }
}

@Composable
fun ModerationQueueItemCard(
    listing: Listing,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mod_queue_item_${listing.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = listing.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = listing.category.uppercase(),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = listing.description,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${listing.currency}${listing.price.toInt()} • Regional Location: ${listing.location}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )

                Row {
                    IconButton(
                        onClick = onReject,
                        modifier = Modifier
                            .background(Color.Red.copy(alpha = 0.1f), CircleShape)
                            .size(32.dp)
                            .testTag("mod_reject_btn_${listing.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Reject",
                            tint = Color.Red,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(
                        onClick = onApprove,
                        modifier = Modifier
                            .background(Color(0xFF3DDC84).copy(alpha = 0.1f), CircleShape)
                            .size(32.dp)
                            .testTag("mod_approve_btn_${listing.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Approve",
                            tint = Color(0xFF3DDC84),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
