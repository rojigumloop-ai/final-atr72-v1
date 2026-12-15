package com.example.fuelguide.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fuelguide.probe.ProbeTraceCalculator
import com.example.fuelguide.probe.ProbeTraceResult
import com.example.fuelguide.probe.TankSide
import com.example.fuelguide.ui.theme.LocalAtrColors

@Composable
fun ProbeFinsContent(
  tank: TankSide,
  result: ProbeTraceResult?,
  onSelectTank: (TankSide) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = LocalAtrColors.current

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Tank filter + overview card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBg),
      border = BorderStroke(1.dp, colors.cardBorder),
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Cable,
            contentDescription = null,
            tint = colors.tealAccent,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Probe FINs & Wiring Reference",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = colors.inkPrimary,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text =
            "Listed in printed Loss-of chart order (columns 1–6). Each column maps to a fuel probe, harness, connector, and fuse (Probe 1 only).",
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = colors.inkSecondary,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(colors.segmentTrackBg)
              .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(10.dp))
              .padding(3.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          TankSide.entries.forEach { side ->
            val selected = tank == side
            Box(
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(7.dp))
                  .background(if (selected) colors.segmentSelectedBg else Color.Transparent)
                  .clickable { onSelectTank(side) }
                  .padding(vertical = 10.dp, horizontal = 6.dp)
                  .testTag("fins_tank_${side.code}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text =
                  buildAnnotatedString {
                    withStyle(SpanStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)) {
                      append(side.label)
                    }
                    withStyle(SpanStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold)) {
                      append(" ${side.code}")
                    }
                  },
                color = if (selected) Color.White else colors.segmentUnselectedInk,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      }
    }

    // 6 Probe FIN cards
    ProbeTraceCalculator.series.forEachIndexed { col, info ->
      val parts = info.partsFor(tank)
      val probeFin = "${tank.code}-${parts[0]}"
      val harness = parts[1]
      val connector = parts[2]
      val fuse = parts.getOrNull(3)

      val isMatched =
        result != null &&
          result.tank == tank &&
          result.matches.any { it.col == col }
      val isNearest =
        result != null &&
          result.tank == tank &&
          result.matches.isEmpty() &&
          result.nearestMatch?.col == col

      val accentColor =
        when {
          isMatched -> colors.tealAccent
          isNearest -> colors.orangeAccent
          else -> colors.cardBorder
        }

      Card(
        modifier = Modifier.fillMaxWidth().testTag("probe_fin_card_${info.number}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border =
          BorderStroke(
            width = if (isMatched || isNearest) 1.5.dp else 1.dp,
            color = if (isMatched || isNearest) accentColor else colors.cardBorder,
          ),
      ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          if (isMatched || isNearest) {
            Spacer(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor))
          }
          Column(modifier = Modifier.weight(1f).padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(6.dp))
                      .background(colors.segmentTrackBg)
                      .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(6.dp))
                      .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                  Text(
                    text = "Col ${col + 1}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.inkSecondary,
                  )
                }
                Text(
                  text = "Probe ${info.number}",
                  fontSize = 17.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.inkPrimary,
                )
              }

              when {
                isMatched ->
                  StatusPill(
                    text = "Matched",
                    bgColor = colors.mintSurface,
                    textColor = colors.mintResultInk,
                  )
                isNearest ->
                  StatusPill(
                    text = "Closest",
                    bgColor = if (colors.isDark) Color(0xFF3E261B) else Color(0xFFF6DFCE),
                    textColor = colors.orangeAccent,
                  )
                else ->
                  Text(
                    text = "${tank.code} tank",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkSecondary,
                  )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.dividerColor)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              FinFieldColumn(
                label = "Probe FIN",
                value = probeFin,
                valueColor =
                  when {
                    isMatched -> colors.mintResultInk
                    isNearest -> colors.orangeAccent
                    else -> colors.tealAccent
                  },
                modifier = Modifier.weight(1f),
              )
              FinFieldColumn(
                label = "Harness",
                value = harness,
                valueColor = colors.inkPrimary,
                modifier = Modifier.weight(1f),
              )
              FinFieldColumn(
                label = "Connector",
                value = connector,
                valueColor = colors.inkPrimary,
                modifier = Modifier.weight(1f),
              )
              if (fuse != null) {
                FinFieldColumn(
                  label = "Fuse",
                  value = fuse,
                  valueColor = colors.inkPrimary,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ProbeGuideContent(modifier: Modifier = Modifier) {
  val colors = LocalAtrColors.current

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    GuideSectionCard(
      icon = Icons.Rounded.Checklist,
      title = "How to trace a fluctuating indication",
      accentColor = colors.tealAccent,
    ) {
      GuideBullet(
        step = "1",
        title = "Select tank side",
        body = "Choose Left (LH) or Right (RH) to match the affected wing fuel tank.",
      )
      GuideBullet(
        step = "2",
        title = "Enter real & minimum quantities",
        body =
          "Enter the accurately known Real quantity (150–2,550 kg) and the Fluctuation minimum (lowest indicated kg value, not the drop size). Do not rely on MMI sticks—they are too imprecise for this chart.",
      )
      GuideBullet(
        step = "3",
        title = "Read the Loss-of columns",
        body =
          "Follow the nominal curve from Real on the left to the dashed Minimum line. Each vertical column represents one probe assembly (probe, harness, connector, and fuse on column 1).",
      )
    }

    GuideSectionCard(
      icon = Icons.Rounded.Insights,
      title = "Printed curves vs. nearest estimate",
      accentColor = colors.orangeAccent,
    ) {
      Text(
        text =
          "Printed nominal curves run from 150 to 2,550 kg in 150 kg steps. On a printed curve, every black point within ±50 kg of the minimum indication is flagged as a possible assembly.",
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = colors.inkSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text =
          "If the real quantity falls between printed curves, a dashed curve is interpolated across the shared plotted range. When no printed ±50 kg match exists, the app identifies the closest probe along the drawn curve as an orientation aid—always confirm against printed curves or ATR maintenance data.",
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = colors.inkSecondary,
      )
    }

    GuideSectionCard(
      icon = Icons.Rounded.Description,
      title = "Document sources",
      accentColor = colors.guideBlue,
    ) {
      Text(
        text = "ATR-A-28-42-XX-07003-421A-A, Issue 006",
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = colors.inkPrimary,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Sheet 1: ICN-ATR-A-284200-A-FB429-043DW-A-004-01",
        fontSize = 13.sp,
        color = colors.inkSecondary,
      )
      Text(
        text = "Sheet 2: ICN-ATR-A-284200-A-FB429-06CZA-A-003-01",
        fontSize = 13.sp,
        color = colors.inkSecondary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.noteBg)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = null,
          tint = colors.noteStripe,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text =
            "Chart-reading aid only. Confirm any suspected probe, harness, connector, or fuse fault using the applicable ATR maintenance data and fault isolation procedures.",
          fontSize = 13.sp,
          lineHeight = 18.sp,
          color = colors.noteText,
        )
      }
    }
  }
}

@Composable
private fun GuideSectionCard(
  icon: ImageVector,
  title: String,
  accentColor: Color,
  content: @Composable () -> Unit,
) {
  val colors = LocalAtrColors.current
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
    border = BorderStroke(1.dp, colors.cardBorder),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Spacer(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor))
      Column(modifier = Modifier.weight(1f).padding(18.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = colors.inkPrimary,
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
      }
    }
  }
}

@Composable
private fun GuideBullet(step: String, title: String, body: String) {
  val colors = LocalAtrColors.current
  Row(
    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier =
        Modifier.size(24.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(colors.mintSurface),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = step,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = colors.mintResultInk,
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = colors.inkPrimary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = body,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = colors.inkSecondary,
      )
    }
  }
}

@Composable
private fun FinFieldColumn(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val colors = LocalAtrColors.current
  Column(modifier = modifier) {
    Text(text = label, fontSize = 11.sp, color = colors.inkSecondary)
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      fontSize = 15.sp,
      fontWeight = FontWeight.Bold,
      color = valueColor,
    )
  }
}

@Composable
private fun StatusPill(text: String, bgColor: Color, textColor: Color) {
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(50))
        .background(bgColor)
        .padding(horizontal = 10.dp, vertical = 4.dp),
  ) {
    Text(
      text = text,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = textColor,
    )
  }
}
