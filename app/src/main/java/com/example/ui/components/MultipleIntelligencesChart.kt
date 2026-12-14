package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.i18n.MultipleIntelligencesStrings
import com.example.domain.model.AppLang
import com.example.domain.model.IntelligenceProfile
import com.example.domain.model.IntelligenceType
import com.example.ui.theme.MasteryHigh
import com.example.ui.theme.MasteryHighBg
import com.example.ui.theme.MasteryMid
import com.example.ui.theme.MasteryMidBg
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultipleIntelligencesProfileCard(
  profile: IntelligenceProfile,
  lang: AppLang,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  highlightAnchor: IntelligenceType? = null,
  highlightTarget: IntelligenceType? = null,
) {
  val mi = MultipleIntelligencesStrings.ui(lang)
  val top2 = profile.topStrengths(2)
  val growth2 = profile.growthTargets(2).filter { it !in top2 }.take(2)
  val effectiveAnchor = highlightAnchor ?: top2.firstOrNull()
  val effectiveTarget = highlightTarget ?: growth2.firstOrNull()

  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mi.miSectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = mi.miRadarCaption,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Visual 8-axis Octagon Radar Chart
      MultipleIntelligencesRadar(
        profile = profile,
        topStrengths = top2.toSet(),
        anchor = effectiveAnchor,
        target = effectiveTarget,
        lang = lang,
        modifier = Modifier
          .fillMaxWidth()
          .height(if (compact) 230.dp else 270.dp),
      )

      // Strengths vs Growth summary chips
      Text(
        text = mi.miTopStrengthsTitle,
        style = MaterialTheme.typography.labelLarge,
        color = MasteryHigh,
        fontWeight = FontWeight.Bold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        top2.forEach { type ->
          Surface(shape = RoundedCornerShape(12.dp), color = MasteryHighBg) {
            Text(
              text = "${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)} · ${profile.scoreOf(type)}",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MasteryHigh,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }

      if (growth2.isNotEmpty()) {
        Text(
          text = mi.miGrowthTargetsTitle,
          style = MaterialTheme.typography.labelLarge,
          color = MasteryMid,
          fontWeight = FontWeight.Bold,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          growth2.forEach { type ->
            Surface(shape = RoundedCornerShape(12.dp), color = MasteryMidBg) {
              Text(
                text = "${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)} · ${profile.scoreOf(type)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MasteryMid,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      if (!compact) {
        Spacer(Modifier.height(2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          IntelligenceType.entries.sortedByDescending { profile.scoreOf(it) }.forEach { type ->
            val score = profile.scoreOf(type)
            val isTop = type in top2
            val isTarget = type == effectiveTarget
            val barColor = when {
              isTop -> MasteryHigh
              isTarget -> MasteryMid
              else -> MaterialTheme.colorScheme.primary
            }
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${type.emoji} ${MultipleIntelligencesStrings.intelligenceName(type, lang)}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isTop) FontWeight.Bold else FontWeight.Normal,
                )
                Text(
                  text = "$score%",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = barColor,
                )
              }
              LinearProgressIndicator(
                progress = { score / 100f },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(7.dp)
                  .clip(RoundedCornerShape(6.dp)),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun MultipleIntelligencesRadar(
  profile: IntelligenceProfile,
  topStrengths: Set<IntelligenceType>,
  anchor: IntelligenceType?,
  target: IntelligenceType?,
  lang: AppLang,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
  val types = IntelligenceType.entries
  val a11yDesc = types.joinToString(", ") {
    "${MultipleIntelligencesStrings.intelligenceName(it, lang)}: ${profile.scoreOf(it)}%"
  }

  BoxWithConstraints(
    modifier = modifier.semantics { contentDescription = a11yDesc },
    contentAlignment = Alignment.Center,
  ) {
    val density = LocalDensity.current
    val widthPx = with(density) { maxWidth.toPx() }
    val heightPx = with(density) { maxHeight.toPx() }
    val minDim = minOf(widthPx, heightPx)
    val radius = minDim * 0.31f
    val labelRadius = minDim * 0.43f
    val cx = widthPx / 2f
    val cy = heightPx / 2f

    Canvas(modifier = Modifier.fillMaxSize()) {
      val count = types.size
      val angles = List(count) { idx ->
        (-PI / 2.0 + (2.0 * PI * idx / count)).toFloat()
      }

      // Concentric octagons at 25%, 50%, 75%, 100%
      listOf(0.25f, 0.50f, 0.75f, 1.0f).forEach { ring ->
        val ringPath = Path()
        angles.forEachIndexed { idx, angle ->
          val x = cx + radius * ring * cos(angle)
          val y = cy + radius * ring * sin(angle)
          if (idx == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
        }
        ringPath.close()
        drawPath(
          path = ringPath,
          color = gridColor,
          style = Stroke(width = if (ring == 1f) 2f else 1.3f),
        )
      }

      // Axis spokes
      angles.forEach { angle ->
        drawLine(
          color = gridColor,
          start = Offset(cx, cy),
          end = Offset(cx + radius * cos(angle), cy + radius * sin(angle)),
          strokeWidth = 1.3f,
        )
      }

      // Student profile polygon
      val valuePath = Path()
      val points = types.mapIndexed { idx, type ->
        val ratio = (profile.scoreOf(type) / 100f).coerceIn(0.15f, 1f)
        val angle = angles[idx]
        Offset(cx + radius * ratio * cos(angle), cy + radius * ratio * sin(angle))
      }
      points.forEachIndexed { idx, pt ->
        if (idx == 0) valuePath.moveTo(pt.x, pt.y) else valuePath.lineTo(pt.x, pt.y)
      }
      valuePath.close()

      drawPath(
        path = valuePath,
        color = primaryColor.copy(alpha = 0.24f),
      )
      drawPath(
        path = valuePath,
        color = primaryColor,
        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )

      // Vertex dots highlighting strengths and growth target
      points.forEachIndexed { idx, pt ->
        val type = types[idx]
        val dotColor: Color
        val dotRadius: Float
        when {
          type == anchor || type in topStrengths -> {
            dotColor = MasteryHigh
            dotRadius = 7.5f
          }
          type == target -> {
            dotColor = secondaryColor
            dotRadius = 7f
          }
          else -> {
            dotColor = primaryColor
            dotRadius = 5f
          }
        }
        drawCircle(color = Color.White, radius = dotRadius + 2.5f, center = pt)
        drawCircle(color = dotColor, radius = dotRadius, center = pt)
      }
    }

    // Crisp Compose labels around the octagon vertices
    val labelWidthPx = with(density) { 86.dp.toPx() }
    val labelHeightPx = with(density) { 36.dp.toPx() }
    types.forEachIndexed { idx, type ->
      val angle = (-PI / 2.0 + (2.0 * PI * idx / types.size)).toFloat()
      val lx = cx + labelRadius * cos(angle) - labelWidthPx / 2f
      val ly = cy + labelRadius * sin(angle) - labelHeightPx / 2f
      val isTop = type in topStrengths || type == anchor
      val isTarget = type == target
      val shortLabel = MultipleIntelligencesStrings.intelligenceName(type, lang)
        .substringBefore("-")
        .take(10)

      Box(
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset { IntOffset(lx.roundToInt(), ly.roundToInt()) }
          .size(width = 86.dp, height = 36.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "${type.emoji} ${profile.scoreOf(type)}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = when {
              isTop -> MasteryHigh
              isTarget -> secondaryColor
              else -> MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.Center,
            lineHeight = 12.sp,
          )
          Text(
            text = shortLabel,
            fontSize = 9.5.sp,
            fontWeight = if (isTop) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            lineHeight = 11.sp,
          )
        }
      }
    }
  }
}
