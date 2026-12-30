package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.battery.BatteryAdvisor
import com.auraisland.core.battery.BatteryRating
import com.auraisland.core.model.AuraSettings
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun BatteryRecommendationsScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors
    val assessment = BatteryAdvisor.evaluate(settings)

    val (ratingText, ratingColor) = when (assessment.rating) {
        BatteryRating.EXCELLENT -> (if (isTurkish) "Mükemmel" else "Excellent") to c.green
        BatteryRating.GOOD -> (if (isTurkish) "Uygun" else "Good") to c.orange
        BatteryRating.HIGH_DRAIN -> (if (isTurkish) "Yüksek Tüketim" else "High Drain") to c.red
    }

    CupertinoScaffold(
        title = if (isTurkish) "Pil Önerileri" else "Battery Tips",
        subtitle = if (isTurkish) "Aktif ayarlarınıza göre canlı pil analizi" else "Live battery score based on your active settings",
        backLabel = if (isTurkish) "Ada" else "Island",
        onBack = onBack
    ) {
        // Score card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(c.card)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isTurkish) "Pil Verimliliği Puanı" else "Battery Efficiency Score",
                        color = c.secondaryLabel,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = ratingText,
                        color = ratingColor,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(ratingColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${assessment.score}",
                        color = ratingColor,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { assessment.score / 100f },
                color = ratingColor,
                trackColor = ratingColor.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            // 1-Tap OLED Eco Mode button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.green)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onUpdate { BatteryAdvisor.applyOledEcoPreset(it) } }
                    .padding(vertical = 13.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.BatterySaver, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isTurkish) "Pil Dostu OLED Moduna Geç" else "Switch to OLED Eco Mode",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isTurkish) {
                    "Saf Siyah OLED + Blur Kapalı + Boşta Gizli + Kenar ışığı yalnızca aktifken açık."
                } else {
                    "Pure Black OLED + Blur Off + Idle Hidden + Border glow active-only."
                },
                color = c.secondaryLabel,
                fontSize = 12.sp
            )
        }

        // Factor breakdown
        CupertinoGroupedSection(header = if (isTurkish) "Aktif Etki Analizi" else "Active Factors") {
            assessment.tips.forEachIndexed { idx, tip ->
                if (idx > 0) CupertinoDivider(startIndentDp = 50)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (tip.isOptimal) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (tip.isOptimal) c.green else c.orange,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isTurkish) tip.titleTr else tip.titleEn,
                        color = c.label,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (!tip.isOptimal) {
                        Text(
                            text = "${tip.impactPoints}",
                            color = c.orange,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
