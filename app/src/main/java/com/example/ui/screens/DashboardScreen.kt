package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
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
fun DashboardScreen(
    viewModel: GooidaViewModel,
    modifier: Modifier = Modifier
) {
    val lang = viewModel.currentLanguage
    val rawListings = viewModel.filteredListings

    // Config for responsive tablet check
    val configuration = LocalConfiguration.current
    val screenWidthDp = configuration.screenWidthDp
    val isTablet = screenWidthDp > 600

    var showFiltersDetail by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // SPONSORED AD ROTATOR BAND AT THE VERY TOP
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                    .padding(vertical = 8.dp, horizontal = 16.dp)
                    .testTag("ad_slot_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Ad logo",
                        tint = GoldPremium,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.advertisements[viewModel.activeAdIndex],
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // HEADER SECTION
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "gooida",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = (-1).sp
                    )
                    Text(
                        text = "🔒 " + Localization.get("offline_mode", lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Security indicator
                Row(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AES-256 SECURED",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                }
            }

            // ROBUST QUERY SEARCH FILTER SECTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = viewModel.searchQuery,
                        onValueChange = { viewModel.searchQuery = it },
                        placeholder = { Text(Localization.get("search_hint", lang), fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Query",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showFiltersDetail = !showFiltersDetail },
                                modifier = Modifier.testTag("filter_tune_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Tune",
                                    tint = if (showFiltersDetail) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("global_search_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                // SLIDERS & ADVANCED POPUP FILTERS
                AnimatedVisibility(visible = showFiltersDetail) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .testTag("advanced_filters_card"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Advanced Directory Filters",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Switch Premium
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.filterOnlyPremium = !viewModel.filterOnlyPremium },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = viewModel.filterOnlyPremium,
                                    onCheckedChange = { viewModel.filterOnlyPremium = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = GoldPremium
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = Localization.get("filter_premium", lang),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Slider for price limits
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = Localization.get("max_price", lang),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "$${viewModel.priceFilterMax.toInt()} USD",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Slider(
                                value = viewModel.priceFilterMax.toFloat(),
                                onValueChange = { viewModel.priceFilterMax = it.toDouble() },
                                valueRange = 50f..100000f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("price_filter_slider")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // HORIZONTAL CATEGORIES BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val cats = listOf(
                    "all" to Localization.get("all", lang),
                    "hotel" to Localization.get("hotels", lang),
                    "car" to Localization.get("cars", lang),
                    "house" to Localization.get("houses", lang),
                    "job" to Localization.get("jobs", lang),
                    "service" to Localization.get("services", lang),
                    "item" to Localization.get("items", lang)
                )

                cats.forEach { (catKey, displayName) ->
                    val isSelected = viewModel.selectedCategoryFilter == catKey
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectedCategoryFilter = catKey }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("category_pill_$catKey")
                    ) {
                        Text(
                            text = displayName,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // GRID / LIST DIRECTORY CARDS (RESPONSIVE)
            if (rawListings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Void",
                            tint = TextGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = Localization.get("no_results", lang),
                            fontSize = 13.sp,
                            color = TextGray
                        )
                    }
                }
            } else {
                if (isTablet) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("listings_grid_tablet"),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(items = rawListings, key = { it.id }) { listing ->
                            ListingRowItem(listing = listing, onClick = {
                                viewModel.navigateToDetail(listing.id)
                            })
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("listings_list_mobile"),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(items = rawListings, key = { it.id }) { listing ->
                            ListingRowItem(listing = listing, onClick = {
                                viewModel.navigateToDetail(listing.id)
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListingRowItem(
    listing: Listing,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("listing_item_card_${listing.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Offline dynamic procedural canvas
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        MaterialTheme.colorScheme.background,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                ListingProceduralCover(
                    category = listing.category,
                    index = listing.imageAssetIndex,
                    modifier = Modifier.fillMaxSize()
                )

                // Category mini floating pill
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = listing.category.uppercase(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = listing.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (listing.isPremium) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Featured",
                            tint = GoldPremium,
                            modifier = Modifier
                                .size(18.dp)
                                .testTag("premium_vip_badge_${listing.id}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = listing.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Cost tag
                    val priceLabel = if (listing.category == "job") {
                        "${listing.currency}${listing.price.toInt()}/yr"
                    } else if (listing.category == "service") {
                        "${listing.currency}${listing.price.toInt()}/hr"
                    } else if (listing.category == "house") {
                        "${listing.currency}${listing.price.toInt()}/mo"
                    } else {
                        "${listing.currency}${listing.price.toInt()}"
                    }
                    Text(
                        text = priceLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = if (listing.isPremium) GoldPremium else MaterialTheme.colorScheme.primary
                    )

                    // Rating
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = GoldPremium,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = listing.rating.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Procedural Cover Drawing
 */
@Composable
fun ListingProceduralCover(
    category: String,
    index: Int,
    modifier: Modifier = Modifier
) {
    val baseColor = when (category) {
        "hotel" -> Color(0xFF00C9FF) // Cyan
        "car" -> Color(0xFFFF2F5F)   // Red
        "house" -> Color(0xFF3DDC84) // Emerald
        "job" -> Color(0xFF8A2BE2)   // Purple Blue
        "service" -> Color(0xFFFFB300) // Gold Yellow
        else -> Color(0xFF00FFCC)     // Mint
    }

    Canvas(modifier = modifier) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(baseColor.copy(alpha = 0.8f), baseColor.copy(alpha = 0.25f)),
                center = Offset(size.width / 2, size.height / 2),
                radius = size.width
            )
        )

        when (category) {
            "hotel" -> {
                val w = size.width * 0.4f
                val h = size.height * 0.7f
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset((size.width - w) / 2, size.height * 0.2f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 3f)
                )
                drawRect(
                    color = Color.White,
                    topLeft = Offset((size.width - 15f) / 2, size.height * 0.75f),
                    size = Size(15f, 15f)
                )
                drawCircle(Color.White.copy(alpha = 0.7f), 3f, Offset(size.width * 0.45f, size.height * 0.35f))
                drawCircle(Color.White.copy(alpha = 0.7f), 3f, Offset(size.width * 0.55f, size.height * 0.35f))
            }
            "car" -> {
                drawArc(
                    color = Color.White,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.2f, size.height * 0.3f),
                    size = Size(size.width * 0.6f, size.height * 0.4f),
                    style = Stroke(width = 4f)
                )
                drawCircle(Color.White, 7f, Offset(size.width * 0.35f, size.height * 0.65f))
                drawCircle(Color.White, 7f, Offset(size.width * 0.65f, size.height * 0.65f))
                drawLine(
                    Color.White,
                    Offset(size.width * 0.15f, size.height * 0.65f),
                    Offset(size.width * 0.85f, size.height * 0.65f),
                    strokeWidth = 3f
                )
            }
            "house" -> {
                drawRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset(size.width * 0.25f, size.height * 0.35f),
                    size = Size(size.width * 0.5f, size.height * 0.45f)
                )
                drawLine(
                    Color.White,
                    Offset(size.width * 0.2f, size.height * 0.38f),
                    Offset(size.width * 0.5f, size.height * 0.18f),
                    strokeWidth = 4f
                )
                drawLine(
                    Color.White,
                    Offset(size.width * 0.5f, size.height * 0.18f),
                    Offset(size.width * 0.8f, size.height * 0.38f),
                    strokeWidth = 4f
                )
                drawCircle(Color.White, 8f, Offset(size.width * 0.5f, size.height * 0.42f))
            }
            "job" -> {
                drawCircle(Color.White.copy(alpha = 0.2f), size.width * 0.3f, Offset(size.width * 0.5f, size.height * 0.5f))
                drawCircle(Color.White, 10f, Offset(size.width * 0.5f, size.height * 0.5f))
                drawCircle(Color.White, 6f, Offset(size.width * 0.3f, size.height * 0.3f))
                drawCircle(Color.White, 6f, Offset(size.width * 0.7f, size.height * 0.3f))
                drawLine(Color.White, Offset(size.width * 0.3f, size.height * 0.3f), Offset(size.width * 0.5f, size.height * 0.5f), strokeWidth = 2f)
                drawLine(Color.White, Offset(size.width * 0.7f, size.height * 0.3f), Offset(size.width * 0.5f, size.height * 0.5f), strokeWidth = 2f)
            }
            "service" -> {
                drawCircle(
                    color = Color.White,
                    radius = 24f,
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    style = Stroke(width = 3f)
                )
                drawCircle(Color.White, 6f, Offset(size.width * 0.5f, size.height * 0.5f))
                for (angle in 0 until 360 step 45) {
                    val rad = Math.toRadians(angle.toDouble())
                    val startX = (size.width * 0.5f + Math.cos(rad) * 24f).toFloat()
                    val startY = (size.height * 0.5f + Math.sin(rad) * 24f).toFloat()
                    val endX = (size.width * 0.5f + Math.cos(rad) * 32f).toFloat()
                    val endY = (size.height * 0.5f + Math.sin(rad) * 32f).toFloat()
                    drawLine(Color.White, Offset(startX, startY), Offset(endX, endY), strokeWidth = 5f)
                }
            }
            else -> {
                drawRect(
                    color = Color.White,
                    topLeft = Offset(size.width * 0.35f, size.height * 0.35f),
                    size = Size(size.width * 0.3f, size.height * 0.3f),
                    style = Stroke(width = 4f)
                )
                drawCircle(Color.White.copy(alpha = 0.5f), 4f, Offset(size.width * 0.25f, size.height * 0.25f))
                drawCircle(Color.White.copy(alpha = 0.5f), 6f, Offset(size.width * 0.75f, size.height * 0.25f))
            }
        }
    }
}


