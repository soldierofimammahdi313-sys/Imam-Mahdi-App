package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FiqhSchoolId
import com.example.data.FiqhTopic
import com.example.domain.PrayerAndHijriCalculator
import com.example.ui.components.RoyalOrnamentDivider
import com.example.ui.components.SanctuaryBrandSeal
import com.example.ui.components.gildedCardOverlay
import com.example.ui.components.mihrabArchWatermark
import com.example.ui.components.royalManuscriptBackground
import com.example.ui.theme.*

@Composable
fun ComparativeFiqhScreen(
    topics: List<FiqhTopic>,
    deepLinkTopicId: String?,
    onClearDeepLink: () -> Unit,
    onAskAi: (String, String) -> Unit = { _, _ -> }
) {
    val categories = remember(topics) { listOf("All") + topics.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTopicId by remember { mutableStateOf(topics.firstOrNull()?.id ?: "") }
    var activeSchool by remember { mutableStateOf(FiqhSchoolId.HANAFI) }
    var sideBySideAllSchools by remember { mutableStateOf(true) }
    var showZakahCalculator by remember { mutableStateOf(false) }

    LaunchedEffect(deepLinkTopicId, topics) {
        if (deepLinkTopicId != null) {
            val match = topics.find { it.id == deepLinkTopicId }
            if (match != null) {
                selectedCategory = "All"
                selectedTopicId = match.id
            }
            onClearDeepLink()
        }
    }

    val filteredTopics = remember(topics, selectedCategory) {
        if (selectedCategory == "All") topics else topics.filter { it.category == selectedCategory }
    }
    val activeTopic = remember(filteredTopics, selectedTopicId) {
        filteredTopics.find { it.id == selectedTopicId } ?: filteredTopics.firstOrNull()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SanctuaryBrandSeal(size = 42.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الفقه المقارن",
                        fontFamily = AmiriFontFamily,
                        color = RoyalGold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "5-School Comparative Fiqh",
                        style = MaterialTheme.typography.titleLarge,
                        color = LuminousGold
                    )
                    Text(
                        text = "Hanafi · Ja'fari · Shafi'i · Maliki · Hanbali with Verified Sources",
                        color = SoftSageText,
                        fontSize = 12.sp
                    )
                }
                FilledTonalButton(
                    onClick = { showZakahCalculator = !showZakahCalculator },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (showZakahCalculator) RoyalGold else ElevatedEmerald,
                        contentColor = if (showZakahCalculator) MidnightEmerald else LuminousGold
                    ),
                    modifier = Modifier.testTag("toggle_zakah_calculator_button")
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = "Zakah & Khums Calculator", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Zakah/Khums", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showZakahCalculator) {
            item {
                ZakahAndKhumsCalculatorCard()
            }
        }

        // Thematic Legal Navigator Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val sel = cat == selectedCategory
                    FilterChip(
                        selected = sel,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald,
                            containerColor = CardEmerald,
                            labelColor = SoftSageText
                        )
                    )
                }
            }
        }

        // Topic Selector Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredTopics.forEach { topic ->
                    val sel = activeTopic?.id == topic.id
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedTopicId = topic.id }
                            .testTag("fiqh_topic_${topic.id}"),
                        color = if (sel) ElevatedEmerald else CardEmerald,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (sel) RoyalGold else BorderEmerald)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                            Text(topic.category, color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(topic.title, color = IvoryParchment, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (activeTopic != null) {
            item {
                Surface(
                    color = CardEmerald,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.2.dp, DeepGoldMuted),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(listOf(ElevatedEmerald.copy(alpha = 0.45f), CardEmerald, DeepSanctuary))
                            )
                            .gildedCardOverlay(20.dp)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Balance, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (activeTopic.isIjma) "Scholarly Consensus (Ijma)" else "Ikhtilaf al-Fuqaha",
                                    color = LuminousGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = activeTopic.category,
                                color = AntiqueBrass,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeTopic.arabicTitle,
                            fontFamily = AmiriFontFamily,
                            color = ShimmerGold,
                            fontSize = 20.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(activeTopic.title, color = IvoryParchment, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(activeTopic.summary, color = SoftSageText, fontSize = 13.sp, lineHeight = 19.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = DeepSanctuary,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DeepGoldMuted.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .mihrabArchWatermark(alpha = 0.14f)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = "Primary Qur'anic / Prophetic Evidence",
                                    color = AntiqueBrass,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = activeTopic.evidenceArabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 32.sp,
                                    color = IvoryParchment,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(activeTopic.evidenceTranslation, color = SoftSageText, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(activeTopic.evidenceSource, color = RoyalGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                RoyalOrnamentDivider(modifier = Modifier.padding(vertical = 2.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Juridical Rulings Across 5 Schools", color = LuminousGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    FilterChip(
                        selected = sideBySideAllSchools,
                        onClick = { sideBySideAllSchools = !sideBySideAllSchools },
                        label = { Text(if (sideBySideAllSchools) "All 5 Visible" else "Single School", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalGold,
                            selectedLabelColor = MidnightEmerald
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FiqhSchoolId.entries.forEach { school ->
                        val sel = activeSchool == school
                        FilterChip(
                            selected = sel,
                            onClick = {
                                activeSchool = school
                                sideBySideAllSchools = false
                            },
                            label = { Text("${school.label} (${school.arabicLabel})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalGold,
                                selectedLabelColor = MidnightEmerald,
                                containerColor = CardEmerald,
                                labelColor = IvoryParchment
                            ),
                            modifier = Modifier.testTag("fiqh_school_${school.id}")
                        )
                    }
                }
            }

            val schoolsToShow = if (sideBySideAllSchools) FiqhSchoolId.entries else listOf(activeSchool)
            items(schoolsToShow, key = { it.id }) { school ->
                val isSelectedSchool = school == activeSchool
                Surface(
                    color = if (isSelectedSchool) ElevatedEmerald else CardEmerald,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.1.dp, if (isSelectedSchool) RoyalGold else DeepGoldMuted.copy(alpha = 0.72f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    if (isSelectedSchool) {
                                        listOf(VelvetEmerald.copy(alpha = 0.55f), ElevatedEmerald, DeepSanctuary)
                                    } else {
                                        listOf(ElevatedEmerald.copy(alpha = 0.35f), CardEmerald, DeepSanctuary)
                                    }
                                )
                            )
                            .gildedCardOverlay(18.dp)
                            .padding(15.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${school.label} School",
                                    color = ShimmerGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(school.founder, color = AntiqueBrass, fontSize = 11.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = DeepSanctuary,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = school.arabicLabel,
                                        fontFamily = AmiriFontFamily,
                                        color = LuminousGold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(Icons.Default.Verified, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Usul Foundation: ${school.usulBasis}",
                            color = SoftSageText,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = DeepSanctuary,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderEmerald),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Core Legal Principle: ${activeTopic.corePrinciples[school].orEmpty()}",
                                color = RoyalGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = activeTopic.positions[school].orEmpty(),
                            color = IvoryParchment,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            item {
                Surface(
                    color = DeepSanctuary,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Comparative Nuance & Unity Note", color = RoyalGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${activeTopic.statusNote}\n${activeTopic.nuance}", color = SoftSageText, fontSize = 12.sp, lineHeight = 18.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onAskAi(
                                    "Compare the primary Qur'anic/Hadith evidence and classical scholarly nuances across all 5 Fiqh schools (Hanafi, Ja'fari, Shafi'i, Maliki, Hanbali) on: ${activeTopic.title}",
                                    "5-School Fiqh"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fiqh_ask_ai_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ask AI Scholar About ${activeTopic.title}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZakahAndKhumsCalculatorCard() {
    var cashStr by remember { mutableStateOf("10000") }
    var goldGramsStr by remember { mutableStateOf("0") }
    var debtsStr by remember { mutableStateOf("0") }
    var surplusStr by remember { mutableStateOf("4000") }
    var useSilverNisab by remember { mutableStateOf(false) }

    val result = remember(cashStr, goldGramsStr, debtsStr, surplusStr, useSilverNisab) {
        PrayerAndHijriCalculator.calculateZakahAndKhums(
            cashAndSavings = cashStr.toDoubleOrNull() ?: 0.0,
            goldGrams = goldGramsStr.toDoubleOrNull() ?: 0.0,
            silverGrams = 0.0,
            goldPricePerGram = 85.0,
            silverPricePerGram = 1.05,
            debtsAndLiabilities = debtsStr.toDoubleOrNull() ?: 0.0,
            annualSurplus = surplusStr.toDoubleOrNull() ?: 0.0,
            useSilverNisab = useSilverNisab
        )
    }

    Surface(
        color = CardEmerald,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, RoyalGold),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Islamic Treasury · Zakah (2.5%) & Khums (20%) Calculator",
                color = LuminousGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !useSilverNisab,
                    onClick = { useSilverNisab = false },
                    label = { Text("Gold Nisab (87.48g)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald
                    )
                )
                FilterChip(
                    selected = useSilverNisab,
                    onClick = { useSilverNisab = true },
                    label = { Text("Silver Nisab (612.36g)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald
                    )
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cashStr,
                    onValueChange = { cashStr = it },
                    label = { Text("Cash & Assets", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = goldGramsStr,
                    onValueChange = { goldGramsStr = it },
                    label = { Text("Gold (grams)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = debtsStr,
                    onValueChange = { debtsStr = it },
                    label = { Text("Short-Term Debts", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = surplusStr,
                    onValueChange = { surplusStr = it },
                    label = { Text("Annual Surplus (Khums)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                color = DeepSanctuary,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderEmerald),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Net Zakatable Wealth: ${String.format("%.2f", result.netWealth)} (Nisab: ${String.format("%.2f", result.nisabThreshold)})",
                        color = SoftSageText,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (result.isZakahDue) "Obligatory Zakah (2.5%): ${String.format("%.2f", result.zakahAmount)}" else "Zakah: Below Nisab threshold",
                        color = LuminousGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Ja'fari Khums (20% on Surplus): ${String.format("%.2f", result.khumsAmount)} (10% Sahm al-Imam + 10% Sahm al-Sadat)",
                        color = AntiqueBrass,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
