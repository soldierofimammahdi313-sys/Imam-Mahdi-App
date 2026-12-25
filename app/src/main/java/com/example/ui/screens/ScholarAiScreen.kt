package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.GroundedScholarComposer
import com.example.data.HardwareExecutionProfile
import com.example.data.ScholarCitation
import com.example.data.ScholarMessage
import com.example.ui.components.RoyalOrnamentDivider
import com.example.ui.components.SanctuaryBrandSeal
import com.example.ui.components.drawCelestialMandala
import com.example.ui.components.gildedCardOverlay
import com.example.ui.components.royalManuscriptBackground
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScholarAiScreen(
    messages: List<ScholarMessage>,
    isBusy: Boolean,
    errorMessage: String?,
    hardwareProfile: HardwareExecutionProfile = HardwareExecutionProfile(),
    onSendMessage: (String, String) -> Unit,
    onStopStreaming: () -> Unit = {},
    onClearConversation: () -> Unit,
    onPlayText: (String, String, String) -> Unit = { _, _, _ -> },
    onCitationClick: (ScholarCitation) -> Unit = {}
) {
    var inputText by remember { mutableStateOf("") }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }
    var activeScholarMode by remember { mutableStateOf("General Scholar") }
    val listState = rememberLazyListState()

    val scholarModes = remember {
        listOf("General Scholar", "Tafsir & Qur'an", "5-School Fiqh", "Hadith Verification", "History & Seerah")
    }

    val quickPrompts = remember {
        listOf(
            "Explain Ayat al-Kursi",
            "Comparative Fiqh on Wudu",
            "Event of Ghadir & Hadith al-Thaqalayn",
            "Economic Justice in Islam"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    fun submitPrompt(prompt: String) {
        val cleaned = prompt.trim()
        if (cleaned.isBlank() || isBusy) return
        lastFailedPrompt = cleaned
        onSendMessage(cleaned, activeScholarMode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .royalManuscriptBackground()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            color = CardEmerald,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.2.dp, DeepGoldMuted),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(listOf(ElevatedEmerald.copy(alpha = 0.6f), CardEmerald, DeepSanctuary))
                    )
                    .gildedCardOverlay(18.dp)
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SanctuaryBrandSeal(size = 44.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المحقق الذكي",
                        fontFamily = AmiriFontFamily,
                        color = ShimmerGold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Offline ONNX AI Scholar",
                        color = LuminousGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Mode: $activeScholarMode · ${hardwareProfile.backend.label} · 100% Offline",
                        color = SoftSageText,
                        fontSize = 10.5.sp
                    )
                }
                IconButton(
                    onClick = onClearConversation,
                    enabled = !isBusy,
                    modifier = Modifier.testTag("ai_clear_button")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "New Research Session", tint = AntiqueBrass)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Scholar Lens Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            scholarModes.forEach { mode ->
                FilterChip(
                    selected = activeScholarMode == mode,
                    onClick = { activeScholarMode = mode },
                    label = { Text(mode, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalGold,
                        selectedLabelColor = MidnightEmerald,
                        containerColor = CardEmerald,
                        labelColor = SoftSageText
                    )
                )
            }
        }

        // Quick Inquiry Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickPrompts.forEachIndexed { index, prompt ->
                AssistChip(
                    onClick = { submitPrompt(prompt) },
                    label = { Text(prompt, fontSize = 11.sp, color = LuminousGold) },
                    border = BorderStroke(1.dp, DeepGoldMuted),
                    colors = AssistChipDefaults.assistChipColors(containerColor = DeepSanctuary),
                    modifier = Modifier.testTag("ai_quick_chip_$index")
                )
            }
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = CrimsonAlert.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CrimsonAlert),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage,
                        color = IvoryParchment,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    lastFailedPrompt?.let { retryPrompt ->
                        TextButton(onClick = { submitPrompt(retryPrompt) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Retry", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Retry", color = RoyalGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .drawBehind {
                    val r = size.minDimension * 0.42f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RoyalGold.copy(alpha = 0.06f), androidx.compose.ui.graphics.Color.Transparent),
                            center = center,
                            radius = r * 1.15f
                        ),
                        radius = r * 1.15f,
                        center = center
                    )
                    drawCircle(
                        color = RoyalGold.copy(alpha = 0.075f),
                        radius = r * 0.92f,
                        center = center,
                        style = Stroke(width = 0.9.dp.toPx())
                    )
                    drawCelestialMandala(radius = r * 0.85f, color = RoyalGold.copy(alpha = 0.065f))
                }
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ScholarMessageBubble(
                        message = msg,
                        onClickSuggestion = { suggestion -> submitPrompt(suggestion) },
                        onClickCitation = onCitationClick,
                        onPlayAnswer = { text, lang ->
                            val spoken = GroundedScholarComposer.stripMarkdownForSpeech(text)
                            onPlayText("Al-Muhaqqiq al-Dhaki", spoken, if (lang in listOf("ar", "ur", "fa", "en")) lang else "en")
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        RoyalOrnamentDivider(modifier = Modifier.padding(bottom = 6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask in English, اردو, العربية or فارسی...", color = MutedSageText, fontSize = 12.sp, maxLines = 1) },
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = RoyalGold.copy(alpha = 0.42f),
                    focusedContainerColor = CardEmerald.copy(alpha = 0.78f),
                    unfocusedContainerColor = DeepSanctuary.copy(alpha = 0.85f),
                    focusedTextColor = IvoryParchment,
                    unfocusedTextColor = IvoryParchment
                ),
                shape = RoundedCornerShape(24.dp)
            )
            FilledIconButton(
                onClick = {
                    if (isBusy) {
                        onStopStreaming()
                    } else {
                        val toSend = inputText
                        inputText = ""
                        submitPrompt(toSend)
                    }
                },
                enabled = isBusy || inputText.isNotBlank(),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (isBusy) CrimsonAlert else RoyalGold,
                    contentColor = if (isBusy) IvoryParchment else MidnightEmerald,
                    disabledContainerColor = CardEmerald,
                    disabledContentColor = MutedSageText
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_send_button")
            ) {
                if (isBusy) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop Streaming")
                } else {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Inquiry")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScholarMessageBubble(
    message: ScholarMessage,
    onClickSuggestion: (String) -> Unit,
    onClickCitation: (ScholarCitation) -> Unit,
    onPlayAnswer: (String, String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val isRtlMessage = !message.isUser && message.detectedLang in listOf("ar", "ur", "fa")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (message.isUser) ElevatedEmerald else CardEmerald,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp
            ),
            border = BorderStroke(1.dp, if (message.isUser) RoyalGold else DeepGoldMuted.copy(alpha = 0.7f)),
            modifier = Modifier.widthIn(max = 368.dp)
        ) {
            Column(
                modifier = Modifier
                    .gildedCardOverlay(18.dp)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (message.isUser) "You" else "Al-Muhaqqiq al-Dhaki",
                        color = if (message.isUser) ShimmerGold else LuminousGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!message.isUser && !message.isStreaming && message.text.isNotBlank()) {
                        Row {
                            IconButton(
                                onClick = { onPlayAnswer(message.text, message.detectedLang) }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to Response", tint = RoyalGold, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { clipboard.setText(AnnotatedString(message.text)) }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Response", tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${message.text}\n\n— Al-Muhaqqiq al-Dhaki · Imam Mahdi Civilizition")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Scholarly Answer"))
                                }
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Share Response", tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (!message.isUser && !message.telemetryBadge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Surface(
                        color = DeepSanctuary.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(0.8.dp, BorderEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = message.telemetryBadge,
                                color = AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                if (message.text.isBlank() && message.isStreaming) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = RoyalGold, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Running on-device ONNX + FTS4 retrieval...", color = SoftSageText, fontSize = 12.sp)
                    }
                } else {
                    val formatted = remember(message.text, message.isStreaming) {
                        buildScholarAnnotatedText(
                            raw = if (message.isStreaming) "${message.text} ▌" else message.text
                        )
                    }
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isRtlMessage) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = formatted,
                            color = IvoryParchment,
                            fontSize = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                }

                if (!message.isUser && !message.isStreaming && message.citations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Verified Sources (Tap to Open)",
                        color = AntiqueBrass,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.citations.forEachIndexed { cIdx, cite ->
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onClickCitation(cite) }
                                    .testTag("ai_citation_${message.id}_$cIdx"),
                                color = DeepSanctuary,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = RoyalGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = cite.label,
                                        color = LuminousGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!message.isUser && !message.isStreaming && message.suggestedInquiries.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Suggested Inquiries",
                color = AntiqueBrass,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                message.suggestedInquiries.forEachIndexed { idx, inquiry ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onClickSuggestion(inquiry) }
                            .testTag("ai_suggestion_${message.id}_$idx"),
                        color = DeepSanctuary.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.72f))
                    ) {
                        Text(
                            text = "✦ $inquiry",
                            color = LuminousGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .gildedCardOverlay(12.dp)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun buildScholarAnnotatedText(raw: String): AnnotatedString = buildAnnotatedString {
    val lines = raw.lines()
    lines.forEachIndexed { idx, originalLine ->
        var line = originalLine
        when {
            line.startsWith("### ") -> {
                withStyle(SpanStyle(color = ShimmerGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)) {
                    append(line.removePrefix("### ").trim())
                }
            }
            line.startsWith("## ") -> {
                withStyle(SpanStyle(color = ShimmerGold, fontWeight = FontWeight.Bold, fontSize = 15.sp)) {
                    append(line.removePrefix("## ").trim())
                }
            }
            line.trimStart().startsWith("> ") -> {
                withStyle(SpanStyle(color = ShimmerGold, fontFamily = AmiriFontFamily, fontSize = 15.sp)) {
                    append(line.trimStart().removePrefix("> ").trim())
                }
            }
            else -> {
                if (line.trimStart().startsWith("* ") || line.trimStart().startsWith("- ")) {
                    val indent = line.length - line.trimStart().length
                    line = " ".repeat(indent) + "✦ " + line.trimStart().drop(2)
                }
                var cursor = 0
                val boldRegex = Regex("\\*\\*(.+?)\\*\\*")
                for (match in boldRegex.findAll(line)) {
                    if (match.range.first > cursor) {
                        append(line.substring(cursor, match.range.first))
                    }
                    withStyle(SpanStyle(color = LuminousGold, fontWeight = FontWeight.Bold)) {
                        append(match.groupValues[1])
                    }
                    cursor = match.range.last + 1
                }
                if (cursor < line.length) {
                    append(line.substring(cursor))
                }
            }
        }
        if (idx < lines.lastIndex) append('\n')
    }
}
