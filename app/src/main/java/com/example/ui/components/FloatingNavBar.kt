package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.viewmodel.AppTab

private fun tabIcons(tab: AppTab): Pair<ImageVector, ImageVector> = when (tab) {
    AppTab.TODAY -> Icons.Filled.Home to Icons.Outlined.Home
    AppTab.WORKOUT -> Icons.Filled.FitnessCenter to Icons.Outlined.FitnessCenter
    AppTab.CALENDAR -> Icons.Filled.CalendarMonth to Icons.Outlined.CalendarMonth
    AppTab.PROGRESS -> Icons.Filled.Insights to Icons.Outlined.Insights
    AppTab.NUTRITION -> Icons.Filled.Restaurant to Icons.Outlined.Restaurant
}

@Composable
fun FloatingGlassNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = LocalLiquidGlass.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(activeTab).coerceAtLeast(0)
    val pillShape = RoundedCornerShape(32.dp)

    val bgBrush = if (cfg.isDark) {
        Brush.linearGradient(
            listOf(
                Color(0xFF1A2236).copy(alpha = 0.86f),
                Color(0xFF0E1422).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFFF3F6FC).copy(alpha = 0.88f)
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = if (cfg.isDark) 0.34f else 0.9f),
            cfg.accentPrimary.copy(alpha = 0.25f),
            Color.White.copy(alpha = if (cfg.isDark) 0.12f else 0.4f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = if (cfg.isDark) 18.dp else 14.dp,
                    shape = pillShape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = cfg.accentPrimary.copy(alpha = 0.18f)
                )
                .clip(pillShape)
                .background(bgBrush)
                .border(0.9.dp, borderBrush, pillShape)
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val itemWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "nav_pill_offset"
            )

            // Sliding frosted selection indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                cfg.accentPrimary.copy(alpha = if (cfg.isDark) 0.26f else 0.20f),
                                cfg.accentSecondary.copy(alpha = if (cfg.isDark) 0.22f else 0.16f)
                            )
                        )
                    )
                    .border(
                        0.75.dp,
                        cfg.accentPrimary.copy(alpha = 0.42f),
                        RoundedCornerShape(26.dp)
                    )
            )

            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                tabs.forEach { tab ->
                    val isSelected = tab == activeTab
                    val (filledIcon, outlinedIcon) = tabIcons(tab)
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) cfg.accentPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "tab_tint"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(26.dp))
                            .testTag("nav_tab_${tab.name.lowercase()}")
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
