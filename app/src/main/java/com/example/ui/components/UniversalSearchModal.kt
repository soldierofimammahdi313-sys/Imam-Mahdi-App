package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.LocalizedLabels
import com.example.data.UniversalSearchResult
import com.example.ui.theme.*

@Composable
fun UniversalSearchModal(
    query: String,
    results: List<UniversalSearchResult>,
    labels: LocalizedLabels,
    onQueryChange: (String) -> Unit,
    onSelectResult: (UniversalSearchResult) -> Unit,
    onAskAi: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var categoryFilter by remember { mutableStateOf("All") }
    val filteredResults = remember(results, categoryFilter) {
        when (categoryFilter) {
            "Qur'an" -> results.filter { it.targetTab == 1 }
            "Fiqh" -> results.filter { it.targetTab == 2 }
            "Hadith & Classics" -> results.filter { it.targetTab == 3 }
            "History & Names" -> results.filter { it.targetTab == 0 }
            else -> results
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .royalManuscriptBackground(),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Universal Sanctuary Search",
                            style = MaterialTheme.typography.titleLarge,
                            color = LuminousGold
                        )
                        Text(
                            text = "100% Offline ONNX + FTS4 · 9 Classical Corpora",
                            color = SoftSageText,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Search", tint = RoyalGold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(labels.searchPlaceholder, color = MutedSageText, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = RoyalGold) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear Query", tint = SoftSageText)
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("universal_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = BorderEmerald,
                        focusedContainerColor = CardEmerald.copy(alpha = 0.72f),
                        unfocusedContainerColor = DeepSanctuary.copy(alpha = 0.78f),
                        focusedTextColor = IvoryParchment,
                        unfocusedTextColor = IvoryParchment
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                if (query.trim().length >= 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("All", "Qur'an", "Fiqh", "Hadith & Classics", "History & Names").forEach { cat ->
                            FilterChip(
                                selected = categoryFilter == cat,
                                onClick = { categoryFilter = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalGold,
                                    selectedLabelColor = MidnightEmerald,
                                    containerColor = CardEmerald,
                                    labelColor = SoftSageText
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { onAskAi(query.trim()) },
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("universal_search_ask_ai")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ShimmerGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask AI Scholar about \"${query.trim().take(28)}\"", color = LuminousGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (query.trim().length < 2) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = DeepGoldMuted, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Search across 114 Surahs, 10 Hadith Compendiums, 5-School Fiqh, Nahj al-Balagha, Sahifa Sajjadiyya, Historical Battles, Duas & 99 Names in English, Urdu, Arabic, or Persian.",
                                color = SoftSageText,
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                } else if (filteredResults.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No matches found in $categoryFilter for \"$query\".", color = SoftSageText)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredResults, key = { it.id }) { hit ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectResult(hit) },
                                color = CardEmerald,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, BorderEmerald)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .gildedCardOverlay(14.dp)
                                        .padding(14.dp)
                                ) {
                                    Text(hit.type, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (hit.arabicSnippet.isNotBlank()) {
                                        Text(
                                            text = hit.arabicSnippet,
                                            fontFamily = AmiriFontFamily,
                                            color = LuminousGold,
                                            fontSize = 18.sp,
                                            modifier = Modifier.fillMaxWidth(),
                                            textAlign = TextAlign.End
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Text(hit.title, color = IvoryParchment, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    if (hit.subtitle.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(hit.subtitle, color = SoftSageText, fontSize = 12.sp, maxLines = 2)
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
