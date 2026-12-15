package com.example.fuelguide.ui

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fuelguide.ui.theme.LocalAtrColors

@Composable
fun WingReferenceCard(modifier: Modifier = Modifier) {
  val colors = LocalAtrColors.current
  val schematicBg = if (colors.isDark) Color(0xFF152933) else Color(0xFFEDF3F1)
  val schematicTitleColor =
    if (colors.isDark) android.graphics.Color.parseColor("#E5F1ED")
    else android.graphics.Color.parseColor("#102E36")
  val schematicSubtitleColor =
    if (colors.isDark) android.graphics.Color.parseColor("#9FBAB3")
    else android.graphics.Color.parseColor("#4C6463")

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
    border = BorderStroke(1.dp, colors.cardBorder),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(6.dp))
            .background(colors.noteBg),
      ) {
        Spacer(modifier = Modifier.width(3.dp).fillMaxHeight().background(colors.noteStripe))
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
          Text(
            text = "Note",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.noteText,
          )
          Spacer(modifier = Modifier.height(5.dp))
          Text(
            text = "The precision of this procedure is ± 200 L (53 USgal).",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.noteText,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              buildAnnotatedString {
                append("Make sure that the fuel electric pumps are ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("OFF") }
                append(" for a minimum of ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("5 min") }
                append(".")
              },
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.noteText,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(720f / 306f)
            .semantics {
              contentDescription =
                "Front-view schematic of the wing. The inner MMI is toward the fuselage and the outer MMI is toward the wingtip. Both indicators are read from below the wing."
            },
      ) {
        val sx = size.width / 720f
        val sy = size.height / 306f
        val s = minOf(sx, sy)

        drawRoundRect(
          color = schematicBg,
          topLeft = Offset.Zero,
          size = Size(720f * s, 306f * s),
          cornerRadius = CornerRadius(20f * s, 20f * s),
        )

        val textPaint =
          AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = schematicTitleColor
            textSize = 28f * s
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
          }
        drawContext.canvas.nativeCanvas.drawText("MMI positions", 24f * s, 39f * s, textPaint)

        textPaint.color = schematicSubtitleColor
        textPaint.textSize = 20f * s
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textAlign = AndroidPaint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText("Front view · schematic", 696f * s, 37f * s, textPaint)

        val skinBrush =
          Brush.verticalGradient(
            colors = listOf(Color.White, Color(0xFFDBE6E4)),
            startY = 60f * s,
            endY = 128f * s,
          )
        val bodyBrush =
          Brush.horizontalGradient(
            colors = listOf(Color.White, Color(0xFFF1F5F1), Color(0xFFC2D2CE)),
            startX = 32f * s,
            endX = 142f * s,
          )

        translate(left = 0f, top = 55f * s) {
          val stubWing =
            Path().apply {
              moveTo(0f, 43f * s)
              lineTo(83f * s, 46f * s)
              lineTo(85f * s, 70f * s)
              lineTo(0f, 57f * s)
              close()
            }
          drawPath(stubWing, brush = skinBrush)
          drawPath(stubWing, color = Color(0xFF607C7A), style = Stroke(width = 1.8f * s))

          val mainWing =
            Path().apply {
              moveTo(109f * s, 44f * s)
              lineTo(254f * s, 44f * s)
              lineTo(360f * s, 38f * s)
              lineTo(680f * s, 18f * s)
              quadraticTo(691f * s, 17f * s, 696f * s, 20f * s)
              quadraticTo(687f * s, 26f * s, 672f * s, 29f * s)
              lineTo(369f * s, 58f * s)
              quadraticTo(237f * s, 66f * s, 107f * s, 71f * s)
              close()
            }
          drawPath(mainWing, brush = skinBrush)
          drawPath(
            mainWing,
            color = Color(0xFF607C7A),
            style = Stroke(width = 2.2f * s, join = StrokeJoin.Round),
          )

          val wingSeam =
            Path().apply {
              moveTo(128f * s, 61f * s)
              quadraticTo(267f * s, 57f * s, 365f * s, 50f * s)
              lineTo(675f * s, 24f * s)
            }
          drawPath(wingSeam, color = Color(0xFFB3C8C0), style = Stroke(width = 2f * s))

          val fuselage =
            Path().apply {
              moveTo(86f * s, 7f * s)
              cubicTo(109f * s, 7f * s, 133f * s, 23f * s, 137f * s, 54f * s)
              cubicTo(142f * s, 83f * s, 135f * s, 106f * s, 118f * s, 122f * s)
              cubicTo(88f * s, 145f * s, 57f * s, 123f * s, 57f * s, 123f * s)
              cubicTo(37f * s, 108f * s, 31f * s, 81f * s, 34f * s, 55f * s)
              cubicTo(38f * s, 26f * s, 60f * s, 7f * s, 86f * s, 7f * s)
              close()
            }
          drawPath(fuselage, brush = bodyBrush)
          drawPath(fuselage, color = Color(0xFF69827F), style = Stroke(width = 2.2f * s))

          val leftGlass =
            Path().apply {
              moveTo(44f * s, 43f * s)
              quadraticTo(63f * s, 28f * s, 84f * s, 28f * s)
              lineTo(83f * s, 42f * s)
              quadraticTo(61f * s, 41f * s, 44f * s, 49f * s)
              close()
            }
          val rightGlass =
            Path().apply {
              moveTo(89f * s, 28f * s)
              quadraticTo(112f * s, 29f * s, 126f * s, 44f * s)
              lineTo(126f * s, 50f * s)
              quadraticTo(108f * s, 43f * s, 90f * s, 42f * s)
              close()
            }
          drawPath(leftGlass, color = Color(0xFF54716F))
          drawPath(rightGlass, color = Color(0xFF54716F))

          val bellyHighlight =
            Path().apply {
              moveTo(45f * s, 88f * s)
              quadraticTo(53f * s, 118f * s, 77f * s, 123f * s)
            }
          drawPath(
            bellyHighlight,
            color = Color(0xFFD2DFD9),
            style = Stroke(width = 2f * s, cap = StrokeCap.Round),
          )

          val nacelle =
            Path().apply {
              moveTo(342f * s, 45f * s)
              quadraticTo(332f * s, 55f * s, 332f * s, 76f * s)
              quadraticTo(336f * s, 100f * s, 356f * s, 100f * s)
              quadraticTo(379f * s, 98f * s, 381f * s, 76f * s)
              quadraticTo(382f * s, 57f * s, 371f * s, 45f * s)
              close()
            }
          drawPath(nacelle, brush = bodyBrush)
          drawPath(nacelle, color = Color(0xFF718B88), style = Stroke(width = 1.8f * s))

          val blade =
            Path().apply {
              moveTo(-3f * s, -8f * s)
              quadraticTo(-9f * s, -25f * s, -7f * s, -50f * s)
              quadraticTo(-4f * s, -54f * s, -2f * s, -52f * s)
              quadraticTo(2f * s, -30f * s, 3f * s, -8f * s)
              close()
            }
          translate(left = 356f * s, top = 70f * s) {
            for (angle in listOf(16f, 76f, 136f, 196f, 256f, 316f)) {
              rotate(degrees = angle, pivot = Offset.Zero) {
                drawPath(blade, color = Color(0xFF768B88))
                drawPath(blade, color = Color(0xFF657C79), style = Stroke(width = 0.7f * s))
              }
            }
            drawCircle(color = Color(0xFFDCE6DF), radius = 11f * s, center = Offset.Zero)
            drawCircle(color = Color(0xFF8DA39C), radius = 4f * s, center = Offset.Zero)
          }

          val innerColor = Color(0xFFA9481E)
          drawLine(
            color = innerColor,
            start = Offset(221f * s, 65f * s),
            end = Offset(221f * s, 93f * s),
            strokeWidth = 6f * s,
          )
          drawLine(
            color = Color(0xFF823A1B),
            start = Offset(214f * s, 66f * s),
            end = Offset(228f * s, 66f * s),
            strokeWidth = 4f * s,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = Color(0xFFF9D4B5),
            start = Offset(221f * s, 74f * s),
            end = Offset(225f * s, 74f * s),
            strokeWidth = 2f * s,
          )
          drawLine(
            color = Color(0xFFF9D4B5),
            start = Offset(221f * s, 82f * s),
            end = Offset(225f * s, 82f * s),
            strokeWidth = 2f * s,
          )
          drawCircle(color = Color(0xFFFFF7EF), radius = 8f * s, center = Offset(221f * s, 98f * s))
          drawCircle(
            color = innerColor,
            radius = 8f * s,
            center = Offset(221f * s, 98f * s),
            style = Stroke(width = 4f * s),
          )
          drawLine(
            color = innerColor,
            start = Offset(221f * s, 107f * s),
            end = Offset(221f * s, 145f * s),
            strokeWidth = 2f * s,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s), 0f),
          )

          val outerColor = Color(0xFF007E7A)
          drawLine(
            color = outerColor,
            start = Offset(522f * s, 45f * s),
            end = Offset(522f * s, 73f * s),
            strokeWidth = 6f * s,
          )
          drawLine(
            color = Color(0xFF075B59),
            start = Offset(515f * s, 45f * s),
            end = Offset(529f * s, 45f * s),
            strokeWidth = 4f * s,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = Color(0xFFB3E3DC),
            start = Offset(522f * s, 55f * s),
            end = Offset(526f * s, 55f * s),
            strokeWidth = 2f * s,
          )
          drawLine(
            color = Color(0xFFB3E3DC),
            start = Offset(522f * s, 63f * s),
            end = Offset(526f * s, 63f * s),
            strokeWidth = 2f * s,
          )
          val diamond =
            Path().apply {
              moveTo(522f * s, 71f * s)
              lineTo(530f * s, 79f * s)
              lineTo(522f * s, 87f * s)
              lineTo(514f * s, 79f * s)
              close()
            }
          drawPath(diamond, color = Color(0xFFEEFFFA))
          drawPath(
            diamond,
            color = outerColor,
            style = Stroke(width = 4f * s, join = StrokeJoin.Round),
          )
          drawLine(
            color = outerColor,
            start = Offset(522f * s, 89f * s),
            end = Offset(522f * s, 145f * s),
            strokeWidth = 2f * s,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f * s, 4f * s), 0f),
          )
        }

        drawRoundRect(
          color = if (colors.isDark) Color(0xFF3E261B) else Color(0xFFF6DFCE),
          topLeft = Offset(133f * s, 199f * s),
          size = Size(176f * s, 43f * s),
          cornerRadius = CornerRadius(14f * s, 14f * s),
        )
        drawRoundRect(
          color = if (colors.isDark) Color(0xFF143734) else Color(0xFFCEEAE3),
          topLeft = Offset(432f * s, 199f * s),
          size = Size(180f * s, 43f * s),
          cornerRadius = CornerRadius(14f * s, 14f * s),
        )

        textPaint.textAlign = AndroidPaint.Align.CENTER
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.textSize = 28f * s
        textPaint.color =
          if (colors.isDark) android.graphics.Color.parseColor("#F4B183")
          else android.graphics.Color.parseColor("#843712")
        drawContext.canvas.nativeCanvas.drawText("Inner MMI", 221f * s, 229f * s, textPaint)

        textPaint.color =
          if (colors.isDark) android.graphics.Color.parseColor("#7FE3D5")
          else android.graphics.Color.parseColor("#045953")
        drawContext.canvas.nativeCanvas.drawText("Outer MMI", 522f * s, 229f * s, textPaint)

        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textSize = 22f * s
        textPaint.color =
          if (colors.isDark) android.graphics.Color.parseColor("#D4E6E1")
          else android.graphics.Color.parseColor("#2D4949")
        drawContext.canvas.nativeCanvas.drawText("Toward the fuselage", 221f * s, 269f * s, textPaint)
        drawContext.canvas.nativeCanvas.drawText("Toward the wingtip", 522f * s, 269f * s, textPaint)

        textPaint.textSize = 16f * s
        textPaint.color =
          if (colors.isDark) android.graphics.Color.parseColor("#9FBAB3")
          else android.graphics.Color.parseColor("#4E6663")
        drawContext.canvas.nativeCanvas.drawText(
          "Read both indicators from below the wing.",
          360f * s,
          296f * s,
          textPaint,
        )
      }
    }
  }
}
