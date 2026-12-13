package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.VisualKind
import com.example.domain.model.VisualSpec
import kotlin.math.min

@Composable
fun FractionVisualCard(
  visual: VisualSpec,
  hideAnswerLabel: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val emptyColor = MaterialTheme.colorScheme.surfaceVariant
  val borderColor = MaterialTheme.colorScheme.outline

  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .semantics {
          contentDescription = "Fraction diagram ${visual.numA}/${visual.denA}"
        },
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      when (visual.kind) {
        VisualKind.PIE -> {
          PieDiagram(
            numerator = visual.numA,
            denominator = visual.denA,
            filledColor = primaryColor,
            emptyColor = emptyColor,
            borderColor = borderColor,
          )
        }

        VisualKind.BAR -> {
          BarDiagram(
            numerator = visual.numA,
            denominator = visual.denA,
            filledColor = primaryColor,
            emptyColor = emptyColor,
            borderColor = borderColor,
          )
        }

        VisualKind.COMPARE_BARS -> {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "${visual.numA}/${visual.denA}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = primaryColor,
              )
              BarDiagram(
                numerator = visual.numA,
                denominator = visual.denA,
                filledColor = primaryColor,
                emptyColor = emptyColor,
                borderColor = borderColor,
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              val labelB = if (hideAnswerLabel && visual.numA.toFloat() / visual.denA == visual.numB.toFloat() / visual.denB) {
                "?/${visual.denB}"
              } else {
                "${visual.numB}/${visual.denB}"
              }
              Text(
                text = labelB,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = secondaryColor,
              )
              BarDiagram(
                numerator = if (hideAnswerLabel && visual.numA.toFloat() / visual.denA == visual.numB.toFloat() / visual.denB) 0 else visual.numB,
                denominator = visual.denB,
                filledColor = secondaryColor,
                emptyColor = emptyColor,
                borderColor = borderColor,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }

        VisualKind.ADD_BARS -> {
          AddBarDiagram(
            numA = visual.numA,
            numB = visual.numB,
            denominator = visual.denA,
            colorA = primaryColor,
            colorB = secondaryColor,
            emptyColor = emptyColor,
            borderColor = borderColor,
          )
          Spacer(Modifier.height(8.dp))
          Text(
            text = "${visual.numA}/${visual.denA}  +  ${visual.numB}/${visual.denA}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun PieDiagram(
  numerator: Int,
  denominator: Int,
  filledColor: Color,
  emptyColor: Color,
  borderColor: Color,
) {
  Canvas(modifier = Modifier.size(148.dp)) {
    val d = denominator.coerceAtLeast(1)
    val n = numerator.coerceIn(0, d)
    val diameter = min(size.width, size.height) - 8f
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    val arcSize = Size(diameter, diameter)
    val sweep = 360f / d

    for (i in 0 until d) {
      val start = -90f + i * sweep
      drawArc(
        color = if (i < n) filledColor else emptyColor,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = true,
        topLeft = topLeft,
        size = arcSize,
      )
      drawArc(
        color = borderColor,
        startAngle = start,
        sweepAngle = sweep,
        useCenter = true,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = 3f),
      )
    }
  }
}

@Composable
private fun BarDiagram(
  numerator: Int,
  denominator: Int,
  filledColor: Color,
  emptyColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(42.dp),
  ) {
    val d = denominator.coerceAtLeast(1)
    val n = numerator.coerceIn(0, d)
    val cellWidth = size.width / d
    val height = size.height

    for (i in 0 until d) {
      val x = i * cellWidth
      drawRoundRect(
        color = if (i < n) filledColor else emptyColor,
        topLeft = Offset(x + 2f, 2f),
        size = Size((cellWidth - 4f).coerceAtLeast(4f), height - 4f),
        cornerRadius = CornerRadius(8f, 8f),
      )
      drawRoundRect(
        color = borderColor,
        topLeft = Offset(x + 2f, 2f),
        size = Size((cellWidth - 4f).coerceAtLeast(4f), height - 4f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 2.5f),
      )
    }
  }
}

@Composable
private fun AddBarDiagram(
  numA: Int,
  numB: Int,
  denominator: Int,
  colorA: Color,
  colorB: Color,
  emptyColor: Color,
  borderColor: Color,
) {
  Canvas(
    modifier = Modifier
      .fillMaxWidth()
      .height(44.dp),
  ) {
    val d = denominator.coerceAtLeast(1)
    val cellWidth = size.width / d
    for (i in 0 until d) {
      val fill = when {
        i < numA -> colorA
        i < numA + numB -> colorB
        else -> emptyColor
      }
      val x = i * cellWidth
      drawRoundRect(
        color = fill,
        topLeft = Offset(x + 2f, 2f),
        size = Size((cellWidth - 4f).coerceAtLeast(4f), size.height - 4f),
        cornerRadius = CornerRadius(8f, 8f),
      )
      drawRoundRect(
        color = borderColor,
        topLeft = Offset(x + 2f, 2f),
        size = Size((cellWidth - 4f).coerceAtLeast(4f), size.height - 4f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 2.5f),
      )
    }
  }
}
