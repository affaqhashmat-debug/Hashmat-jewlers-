package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.GoldDesignCatalog
import com.example.model.BespokeOrderInquiry
import com.example.model.DailyGoldRates
import com.example.model.GoldDesignItem
import com.example.model.JewelryCategory
import com.example.model.JewelryCollection
import com.example.model.KaratPurity
import com.example.model.PakistanCity
import com.example.ui.components.KaratBadgeChip
import com.example.ui.theme.LocalGoldColors
import com.example.ui.theme.NumericTextStyle
import com.example.util.formatGrams
import com.example.util.formatPkr
import com.example.util.formatTolaDecimal
import com.example.util.gramsToTolaMashaRattiText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignsScreen(
    rates: DailyGoldRates?,
    wishlistIds: Set<String>,
    selectedCity: PakistanCity,
    onToggleWishlist: (String) -> Unit,
    onEstimateInCalculator: (GoldDesignItem) -> Unit,
    onSubmitOrderInquiry: (BespokeOrderInquiry) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(JewelryCategory.ALL) }
    var onlySaved by remember { mutableStateOf(false) }
    var selectedCollection by remember { mutableStateOf<JewelryCollection?>(null) }
    var selectedKarat by remember { mutableStateOf<KaratPurity?>(null) }
    var activeDesign by remember { mutableStateOf<GoldDesignItem?>(null) }

    val filteredDesigns = remember(
        searchQuery,
        selectedCategory,
        onlySaved,
        selectedCollection,
        selectedKarat,
        wishlistIds
    ) {
        GoldDesignCatalog.items.filter { item ->
            val matchesCat = selectedCategory == JewelryCategory.ALL || item.category == selectedCategory
            val matchesSaved = !onlySaved || wishlistIds.contains(item.id)
            val matchesCollection = selectedCollection == null || item.collection == selectedCollection
            val matchesKarat = selectedKarat == null || item.karat == selectedKarat
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.traditionalTitle.contains(q, ignoreCase = true) ||
                item.category.label.contains(q, ignoreCase = true) ||
                item.collection.label.contains(q, ignoreCase = true)
            matchesCat && matchesSaved && matchesCollection && matchesKarat && matchesQuery
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 960.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }
        val rows = remember(filteredDesigns, columns) { filteredDesigns.chunked(columns) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("designs_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BoutiqueDesignsHeroBanner(
                    totalDesigns = GoldDesignCatalog.items.size,
                    savedCount = wishlistIds.size
                )
            }

            item {
                CollectionsSpotlightRow(
                    selectedCollection = selectedCollection,
                    onSelectCollection = { col ->
                        selectedCollection = if (selectedCollection == col) null else col
                    }
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    placeholder = { Text("Search Bangles, Haar, Rings, Jhumkas, Polki...") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("designs_search_input")
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JewelryCategory.entries.forEach { category ->
                            FilterChip(
                                selected = !onlySaved && selectedCategory == category,
                                onClick = {
                                    onlySaved = false
                                    selectedCategory = category
                                },
                                label = { Text(category.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("cat_chip_${category.name.lowercase()}")
                            )
                        }
                        FilterChip(
                            selected = onlySaved,
                            onClick = { onlySaved = !onlySaved },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            label = { Text("Saved (${wishlistIds.size})") },
                            modifier = Modifier.testTag("cat_chip_saved")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedKarat == null,
                            onClick = { selectedKarat = null },
                            label = { Text("All Karats") }
                        )
                        KaratPurity.entries.forEach { karat ->
                            FilterChip(
                                selected = selectedKarat == karat,
                                onClick = {
                                    selectedKarat = if (selectedKarat == karat) null else karat
                                },
                                label = { Text(karat.shortLabel) },
                                modifier = Modifier.testTag("design_karat_${karat.karat}k")
                            )
                        }
                    }
                }
            }

            if (rows.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Diamond,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "No matching gold designs",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Clear filters or search another category like Bangles, Necklace, Rings, or Earrings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategory = JewelryCategory.ALL
                                    selectedCollection = null
                                    selectedKarat = null
                                    onlySaved = false
                                }
                            ) {
                                Text("Reset Filters")
                            }
                        }
                    }
                }
            } else {
                items(rows, key = { row -> row.joinToString("-") { it.id } }) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            GoldDesignCard(
                                item = item,
                                rates = rates,
                                isSaved = wishlistIds.contains(item.id),
                                onToggleSave = { onToggleWishlist(item.id) },
                                onClick = { activeDesign = item },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    val selectedItem = activeDesign
    if (selectedItem != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeDesign = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DesignDetailAndOrderSheet(
                item = selectedItem,
                rates = rates,
                selectedCity = selectedCity,
                isSaved = wishlistIds.contains(selectedItem.id),
                onToggleSave = { onToggleWishlist(selectedItem.id) },
                onEstimateInCalculator = {
                    activeDesign = null
                    onEstimateInCalculator(selectedItem)
                },
                onSubmitOrder = { inquiry ->
                    onSubmitOrderInquiry(inquiry)
                    val msg = buildString {
                        appendLine("HASHMAT ZARGARI HOUSE - Custom Design Inquiry")
                        appendLine("Design: ${inquiry.designName} (${inquiry.sku})")
                        appendLine("Purity: ${inquiry.karat.label}")
                        appendLine("Live Estimate: ${formatPkr(inquiry.estimatedTotalPkr)}")
                        appendLine("Customer: ${inquiry.customerName} (${inquiry.customerPhone})")
                        appendLine("Showroom: ${inquiry.preferredCity.displayName} • ${inquiry.visitType}")
                        if (inquiry.sizeOrNotes.isNotBlank()) {
                            append("Size / Notes: ${inquiry.sizeOrNotes}")
                        }
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, msg)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Send Order to Hashmat Zargari House"))
                },
                onDismiss = { activeDesign = null }
            )
        }
    }
}

@Composable
private fun BoutiqueDesignsHeroBanner(
    totalDesigns: Int,
    savedCount: Int
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_jewelry_bangles_necklace),
                contentDescription = "Hashmat Zargari House Bridal Bangles and Necklaces",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xEB100D08),
                                Color(0xB8100D08),
                                Color(0x44100D08)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color(0x38E6B84C),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, Color(0x88E6B84C))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFFE08D),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "HASHMAT ZARGARI ATELIER",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE08D)
                        )
                    }
                }

                Column {
                    Text(
                        text = "Signature Gold Designs",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bangles • Necklaces • Rings • Earrings — priced live on today's Pakistan gold rate.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE4DAC6)
                    )
                }

                Text(
                    text = "$totalDesigns Hallmarked Designs • $savedCount Saved in Wishlist",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFE08D)
                )
            }
        }
    }
}

@Composable
private fun CollectionsSpotlightRow(
    selectedCollection: JewelryCollection?,
    onSelectCollection: (JewelryCollection) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Signature House Collections",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            JewelryCollection.entries.forEach { collection ->
                val isSelected = selectedCollection == collection
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .width(185.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelectCollection(collection) }
                        .testTag("collection_card_${collection.name.lowercase()}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = collection.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = collection.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoldDesignCard(
    item: GoldDesignItem,
    rates: DailyGoldRates?,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldColors = LocalGoldColors.current
    val pricing = rates?.let { item.calculatePricing(it) }
    val drawableRes = when {
        item.karat == KaratPurity.K24 -> R.drawable.img_gold_bullion_hero
        item.category == JewelryCategory.BANGLES || item.category == JewelryCategory.NECKLACE ->
            R.drawable.img_jewelry_bangles_necklace
        else -> R.drawable.img_jewelry_rings_earrings
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("design_card_${item.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x55000000), Color.Transparent, Color(0xBB100D08))
                            )
                        )
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xCC14110C),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${item.karat.shortLabel} • ${item.category.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFE08D),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0x9914110C),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.testTag("wishlist_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from wishlist" else "Save to wishlist",
                            tint = if (isSaved) goldColors.bearish else Color.White
                        )
                    }
                }

                Text(
                    text = item.collection.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFE08D),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.traditionalTitle} • ${item.stoneAccent}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "${formatGrams(item.weightGrams)} (${formatTolaDecimal(item.weightGrams)})",
                            style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "SKU: ${item.sku}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Live Estimate",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = pricing?.let { formatPkr(it.totalPkr) } ?: "--",
                            style = NumericTextStyle.copy(
                                fontSize = MaterialTheme.typography.titleMedium.fontSize,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesignDetailAndOrderSheet(
    item: GoldDesignItem,
    rates: DailyGoldRates?,
    selectedCity: PakistanCity,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onEstimateInCalculator: () -> Unit,
    onSubmitOrder: (BespokeOrderInquiry) -> Unit,
    onDismiss: () -> Unit
) {
    val goldColors = LocalGoldColors.current
    val pricing = rates?.let { item.calculatePricing(it) }
    var showBookingForm by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var sizeNotes by remember { mutableStateOf("") }
    var visitType by remember { mutableStateOf("Showroom Appointment") }
    var orderConfirmed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.collection.label} • ${item.sku}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Save design",
                    tint = if (isSaved) goldColors.bearish else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KaratBadgeChip(karat = item.karat, selected = true)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = goldColors.bullish,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Hallmark ${item.karat.hallmarkStamp}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Text(
            text = item.craftDetails,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DetailRow("Weight", "${formatGrams(item.weightGrams)} (${gramsToTolaMashaRattiText(item.weightGrams)})")
                DetailRow("Available Sizes", item.availableSizes)
                DetailRow("Finish / Stone", item.stoneAccent)
                if (pricing != null) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DetailRow("Pure Gold Value", formatPkr(pricing.goldCostPkr))
                    DetailRow("Wastage / Kaat (${item.wastagePercent.toInt()}%)", formatPkr(pricing.wastagePkr))
                    DetailRow("Making (Mazdoori)", formatPkr(pricing.makingPkr))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Live Total (${selectedCity.displayName})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = formatPkr(pricing.totalPkr),
                            style = NumericTextStyle.copy(
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (!showBookingForm) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onEstimateInCalculator,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("design_to_calc_button")
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Customize Weight")
                }
                Button(
                    onClick = { showBookingForm = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_custom_order_button")
                ) {
                    Icon(Icons.Filled.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Book / Order")
                }
            }
        } else if (orderConfirmed) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = goldColors.bullish.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, goldColors.bullish),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = goldColors.bullish
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Order inquiry saved in Hashmat Zargari House! You can review all bookings in the House tab.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Done")
            }
        } else {
            Text(
                text = "Bespoke Zargari Order / Showroom Booking",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Your Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("Mobile / WhatsApp Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = sizeNotes,
                onValueChange = { sizeNotes = it },
                label = { Text("Bangle/Ring Size or Custom Weight Note") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Showroom Appointment", "WhatsApp Order").forEach { mode ->
                    FilterChip(
                        selected = visitType == mode,
                        onClick = { visitType = mode },
                        label = { Text(mode) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showBookingForm = false },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }
                Button(
                    onClick = {
                        onSubmitOrder(
                            BespokeOrderInquiry(
                                designName = item.name,
                                sku = item.sku,
                                karat = item.karat,
                                estimatedTotalPkr = pricing?.totalPkr ?: 0.0,
                                customerName = customerName.ifBlank { "Valued Guest" },
                                customerPhone = customerPhone.ifBlank { "Not provided" },
                                preferredCity = selectedCity,
                                sizeOrNotes = sizeNotes,
                                visitType = visitType
                            )
                        )
                        orderConfirmed = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("submit_order_inquiry_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Confirm & Share")
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = NumericTextStyle.copy(
                fontSize = MaterialTheme.typography.bodySmall.fontSize,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
