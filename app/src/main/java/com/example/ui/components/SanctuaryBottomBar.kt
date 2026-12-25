package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedLabels
import com.example.ui.theme.*

data class NavTabItem(
    val index: Int,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val tag: String
)

fun sanctuaryNavItems(labels: LocalizedLabels): List<NavTabItem> = listOf(
    NavTabItem(0, labels.tabSanctuary, Icons.Filled.Home, Icons.Outlined.Home, "nav_tab_home"),
    NavTabItem(1, labels.tabQuran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_tab_quran"),
    NavTabItem(2, labels.tabFiqh, Icons.Filled.Balance, Icons.Outlined.Balance, "nav_tab_fiqh"),
    NavTabItem(3, labels.tabLibrary, Icons.AutoMirrored.Filled.LibraryBooks, Icons.AutoMirrored.Outlined.LibraryBooks, "nav_tab_library"),
    NavTabItem(4, labels.tabAi, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tab_ai")
)

@Composable
fun SanctuaryBottomBar(
    selectedTab: Int,
    labels: LocalizedLabels,
    onSelectTab: (Int) -> Unit
) {
    val tabs = sanctuaryNavItems(labels)

    Surface(
        color = ObsidianSanctuary,
        tonalElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(DeepSanctuary, MidnightEmerald))
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                RoyalGold.copy(alpha = 0.45f),
                                LuminousGold.copy(alpha = 0.7f),
                                RoyalGold.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = selectedTab == tab.index
                    val pillWidth by animateDpAsState(
                        targetValue = if (isSelected) 36.dp else 0.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_pill"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelectTab(tab.index) }
                            .testTag(tab.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(3.dp)
                                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(RoyalGold, ShimmerGold, RoyalGold))
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) RoyalGold.copy(alpha = 0.16f) else Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                                contentDescription = tab.label,
                                tint = if (isSelected) ShimmerGold else MutedSageText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) ShimmerGold else SoftSageText,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SanctuaryNavigationRail(
    selectedTab: Int,
    labels: LocalizedLabels,
    onSelectTab: (Int) -> Unit
) {
    val tabs = sanctuaryNavItems(labels)

    Row(modifier = Modifier.fillMaxHeight()) {
        NavigationRail(
            containerColor = DeepSanctuary,
            contentColor = IvoryParchment,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            tabs.forEach { tab ->
                val isSelected = selectedTab == tab.index
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelectTab(tab.index) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = MidnightEmerald,
                        selectedTextColor = RoyalGold,
                        indicatorColor = RoyalGold,
                        unselectedIconColor = MutedSageText,
                        unselectedTextColor = SoftSageText
                    ),
                    modifier = Modifier.testTag("rail_${tab.tag}")
                )
            }
        }
        VerticalDivider(color = BorderEmerald, thickness = 1.dp)
    }
}
