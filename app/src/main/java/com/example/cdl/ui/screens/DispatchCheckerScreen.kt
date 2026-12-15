package com.example.cdl.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlaylistAddCheck
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.cdl.data.DispatchEvaluation
import com.example.cdl.data.DispatchStatus
import com.example.cdl.ui.components.AtaCodeBadge
import com.example.cdl.ui.components.EmptyStateCard
import com.example.cdl.ui.components.StatusPill
import com.example.cdl.ui.theme.LocalCdlSemanticColors

@Composable
fun DispatchCheckerScreen(
  evaluation: DispatchEvaluation,
  onBrowseCatalog: () -> Unit,
  onOpenItemDetail: (String) -> Unit,
  onRemoveItem: (String) -> Unit,
  onResetAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalCdlSemanticColors.current

  Column(modifier = modifier.fillMaxSize()) {
    // Top Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = stringResource(R.string.checker_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Validate combinations per Section 2.01 Limitations",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      if (evaluation.selectedItems.isNotEmpty()) {
        TextButton(
          onClick = onResetAll,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("checker_reset_button"),
        ) {
          Text(
            text = stringResource(R.string.checker_reset),
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }

    if (evaluation.status == DispatchStatus.IDLE) {
      Column(modifier = Modifier.padding(16.dp)) {
        EmptyStateCard(
          icon = Icons.Outlined.PlaylistAddCheck,
          title = stringResource(R.string.checker_empty_title),
          subtitle = stringResource(R.string.checker_empty_subtitle),
          action = {
            Button(
              onClick = onBrowseCatalog,
              modifier = Modifier.height(48.dp).testTag("empty_checker_browse_button"),
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
              Text(stringResource(R.string.checker_btn_browse))
            }
          },
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Dispatch Result Banner
        item {
          val isAllowed = evaluation.status == DispatchStatus.ALLOWED
          val bannerBg = if (isAllowed) semantic.okContainer else semantic.dangerContainer
          val bannerFg = if (isAllowed) semantic.okContent else semantic.dangerContent
          val statusIcon = if (isAllowed) Icons.Outlined.CheckCircle else Icons.Outlined.Block
          val statusTitle =
            if (isAllowed) stringResource(R.string.status_allowed)
            else stringResource(R.string.status_prohibited)
          val statusDesc =
            if (isAllowed) {
              "Item combination meets Section 2.01 limits. Ensure all per-item conditions are satisfied."
            } else {
              "Combination exceeds CDL limits. Dispatch is prohibited until rectified."
            }

          Surface(
            modifier = Modifier.fillMaxWidth().testTag("dispatch_status_banner"),
            shape = RoundedCornerShape(16.dp),
            color = bannerBg,
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = statusIcon,
                contentDescription = null,
                tint = bannerFg,
                modifier = Modifier.size(26.dp),
              )
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = statusTitle,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = bannerFg,
                )
                Text(
                  text = statusDesc,
                  style = MaterialTheme.typography.bodySmall,
                  color = bannerFg,
                )
              }
            }
          }
        }

        // Section 2.01 Rules Check Card
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = semantic.cardSurface,
            border = BorderStroke(1.dp, semantic.subtleBorder),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              RuleCheckRow(
                title = stringResource(R.string.rule_max_total_title),
                detail = "${evaluation.countedTotalItems} / 2 items counted",
                passed = evaluation.maxTotalOk,
              )

              HorizontalDivider(color = semantic.subtleBorder)

              val ataDetail =
                if (evaluation.maxPerAtaOk) {
                  "Within per-chapter limit"
                } else {
                  "Conflict in ATA ${evaluation.violatingChapters.joinToString(", ") { it.code }}"
                }
              RuleCheckRow(
                title = stringResource(R.string.rule_max_ata_title),
                detail = ataDetail,
                passed = evaluation.maxPerAtaOk,
              )

              // Special CDL Exceptions Applied
              val exceptions = buildList {
                if (evaluation.staticDischargerExemptUsed) {
                  add("23.01 Static Dischargers are exempt from both limitations (Section 2.01).")
                }
                if (evaluation.mainGearCombinedUsed) {
                  add("32.01 + 32.02 count as 1 item (associated foldable doors must be removed).")
                }
                if (evaluation.navCombinedRuleUsed) {
                  add("Combination of CDL-34 items is permitted per Chapter 34 Note.")
                }
              }
              if (exceptions.isNotEmpty()) {
                HorizontalDivider(color = semantic.subtleBorder)
                exceptions.forEach { note ->
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Info,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(16.dp).padding(top = 2.dp),
                    )
                    Text(
                      text = note,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }
          }
        }

        // Aggregated Active Operational Constraints
        val hasOperationalLimits =
          evaluation.maxSpeedKt != null ||
            evaluation.noIcing ||
            evaluation.noRain ||
            evaluation.gearDownOnly ||
            evaluation.placardItems.isNotEmpty() ||
            evaluation.operationalReminders.isNotEmpty()

        if (hasOperationalLimits) {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(14.dp),
              color = semantic.cardSurface,
              border = BorderStroke(1.dp, semantic.subtleBorder),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = stringResource(R.string.section_active_limits),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )

                val limitBullets = buildList {
                  evaluation.maxSpeedKt?.let { add("Maximum speed: $it kt") }
                  if (evaluation.noIcing && evaluation.noRain) {
                    add("Flight into known/forecast icing or rain prohibited")
                  } else if (evaluation.noIcing) {
                    add("Flight into known/forecast icing prohibited")
                  }
                  if (evaluation.gearDownOnly) {
                    add("Landing Gear Down flight required (Refer to DEV.2.12.1)")
                  }
                  if (evaluation.placardItems.isNotEmpty()) {
                    val codes = evaluation.placardItems.joinToString(", ") { it.id }
                    add("Cockpit Placard required for item(s): $codes")
                  }
                }

                limitBullets.forEach { bullet ->
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.WarningAmber,
                      contentDescription = null,
                      tint = semantic.warnContent,
                      modifier = Modifier.size(16.dp).padding(top = 2.dp),
                    )
                    Text(
                      text = bullet,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }

                if (evaluation.operationalReminders.isNotEmpty()) {
                  if (limitBullets.isNotEmpty()) {
                    HorizontalDivider(
                      color = semantic.subtleBorder,
                      modifier = Modifier.padding(vertical = 2.dp),
                    )
                  }
                  evaluation.operationalReminders.forEach { (code, reminder) ->
                    Row(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalAlignment = Alignment.Top,
                    ) {
                      AtaCodeBadge(code = code)
                      Text(
                        text = reminder,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        // Selected Items Table Header Label
        item {
          Text(
            text = stringResource(R.string.section_selected_items, evaluation.selectedItems.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        // Selected Items 4-Column Table
        item {
          val headerColor = MaterialTheme.colorScheme.primary
          val headerContentColor = MaterialTheme.colorScheme.onPrimary
          val headerDividerColor = headerContentColor.copy(alpha = 0.25f)
          val gridBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

          Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
              shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
              color = headerColor,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                CheckerHeaderCell(
                  text = stringResource(R.string.cdl_col_code),
                  contentColor = headerContentColor,
                  modifier = Modifier.weight(0.17f),
                )
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))
                CheckerHeaderCell(
                  text = stringResource(R.string.cdl_col_designation),
                  contentColor = headerContentColor,
                  modifier = Modifier.weight(0.49f),
                )
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))
                CheckerHeaderCell(
                  text = stringResource(R.string.cdl_col_ninr),
                  contentColor = headerContentColor,
                  modifier = Modifier.weight(0.18f),
                )
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))
                CheckerHeaderCell(
                  text = stringResource(R.string.cdl_col_remove),
                  contentColor = headerContentColor,
                  modifier = Modifier.weight(0.16f),
                )
              }
            }

            evaluation.selectedItems.forEachIndexed { index, item ->
              val isLast = index == evaluation.selectedItems.lastIndex
              val rowBg =
                if (index % 2 == 0) semantic.cardSurface
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
              val rowShape =
                if (isLast) RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                else RectangleShape

              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(rowShape)
                    .background(rowBg)
                    .clickable { onOpenItemDetail(item.id) },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

                  Box(
                    modifier =
                      Modifier.weight(0.17f)
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = item.id,
                      style = MaterialTheme.typography.bodySmall,
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.5.sp,
                      color = MaterialTheme.colorScheme.secondary,
                      textDecoration = TextDecoration.Underline,
                      maxLines = 1,
                      softWrap = false,
                      textAlign = TextAlign.Center,
                    )
                  }

                  Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

                  Column(
                    modifier =
                      Modifier.weight(0.49f)
                        .defaultMinSize(minHeight = 48.dp)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.Center,
                  ) {
                    Text(
                      text = item.title,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.5.sp,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (item.placardRequired) {
                      Spacer(modifier = Modifier.height(4.dp))
                      StatusPill(
                        text = stringResource(R.string.badge_placard),
                        containerColor = semantic.warnContainer,
                        contentColor = semantic.warnContent,
                      )
                    }
                  }

                  Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

                  Box(
                    modifier =
                      Modifier.weight(0.18f)
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "${item.ni}/${item.nr}",
                      style = MaterialTheme.typography.bodySmall,
                      fontFamily = FontFamily.Monospace,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      softWrap = false,
                      textAlign = TextAlign.Center,
                    )
                  }

                  Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

                  Box(
                    modifier =
                      Modifier.weight(0.16f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center,
                  ) {
                    IconButton(
                      onClick = { onRemoveItem(item.id) },
                      modifier =
                        Modifier.minimumInteractiveComponentSize().testTag("remove_checked_${item.id}"),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_remove_item),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }

                  Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
                }

                HorizontalDivider(thickness = 1.dp, color = gridBorderColor)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CheckerHeaderCell(
  text: String,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(horizontal = 4.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontSize = 11.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.4.sp,
      color = contentColor,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun RuleCheckRow(
  title: String,
  detail: String,
  passed: Boolean,
) {
  val semantic = LocalCdlSemanticColors.current
  val iconColor = if (passed) semantic.okContent else semantic.dangerContent
  val icon = if (passed) Icons.Outlined.CheckCircle else Icons.Outlined.Block

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = detail,
        style = MaterialTheme.typography.bodySmall,
        color = if (passed) MaterialTheme.colorScheme.onSurfaceVariant else semantic.dangerContent,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconColor,
      modifier = Modifier.size(22.dp),
    )
  }
}
