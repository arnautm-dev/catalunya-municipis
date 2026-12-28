package com.arnautmdev.rodamon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnautmdev.rodamon.data.model.Achievement
import com.arnautmdev.rodamon.ui.components.AchievementGlyph
import com.arnautmdev.rodamon.ui.theme.RodamonThemeTokens

@Composable
fun AchievementsScreen(
    achievements: List<Achievement>,
    modifier: Modifier = Modifier
) {
    val colors = RodamonThemeTokens.colors
    val unlockedCount = achievements.count { it.isUnlocked }
    val totalCount = achievements.size
    val progress = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp)
    ) {
        Text(
            text = "Assoliments",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Petits reptes del teu viatge.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Summary card matching "03 · Assoliments"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.primary)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "DESBLOQUEJATS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.onPrimary.copy(alpha = 0.78f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$unlockedCount de $totalCount",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colors.onPrimary.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors.onPrimary)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(achievements, key = { it.id }) { achievement ->
                AchievementCard(achievement = achievement)
            }
        }
    }
}

@Composable
private fun AchievementCard(achievement: Achievement) {
    val colors = RodamonThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (achievement.isUnlocked) colors.achievedBg else colors.pendingIconBg),
            contentAlignment = Alignment.Center
        ) {
            AchievementGlyph(
                type = achievement.iconType,
                color = if (achievement.isUnlocked) colors.achievedIcon else colors.textSecondary.copy(alpha = 0.7f),
                size = 22.dp
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                if (!achievement.isUnlocked && achievement.progressText.isNotBlank()) {
                    Text(
                        text = achievement.progressText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
            if (achievement.isUnlocked) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "DESBLOQUEJAT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = colors.primary
                )
            }
        }
    }
}
