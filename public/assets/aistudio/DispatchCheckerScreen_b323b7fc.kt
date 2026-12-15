package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flight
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DispatchEvaluation
import com.example.data.DispatchStatus
import com.example.ui.components.AtaCodeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCdlSemanticColors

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
          text = "Validasi kombinasi sesuai Section 2.01 Limitations",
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
              "Kombinasi item memenuhi batasan Section 2.01. Pastikan seluruh syarat per item terpenuhi."
            } else {
              "Kombinasi melebihi batas CDL. Dispatch tidak diizinkan sebelum perbaikan dilakukan."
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
                detail = "${evaluation.countedTotalItems} / 2 item dihitung",
                passed = evaluation.maxTotalOk,
              )

              HorizontalDivider(color = semantic.subtleBorder)

              val ataDetail =
                if (evaluation.maxPerAtaOk) {
                  "Memenuhi batas per chapter"
                } else {
                  "Konflik pada ATA ${evaluation.violatingChapters.joinToString(", ") { it.code }}"
                }
              RuleCheckRow(
                title = stringResource(R.string.rule_max_ata_title),
                detail = ataDetail,
                passed = evaluation.maxPerAtaOk,
              )

              // Special CDL Exceptions Applied
              val exceptions = buildList {
                if (evaluation.staticDischargerExemptUsed) {
                  add("23.01 Static Dischargers tidak dihitung dalam kedua batasan (Section 2.01).")
                }
                if (evaluation.mainGearCombinedUsed) {
                  add("32.01 + 32.02 dihitung sebagai 1 item (associated foldable doors wajib dilepas).")
                }
                if (evaluation.navCombinedRuleUsed) {
                  add("Kombinasi sesama item CDL-34 diizinkan sesuai Note pada Chapter 34.")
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
                  evaluation.maxSpeedKt?.let { add("Kecepatan maksimum: $it kt") }
                  if (evaluation.noIcing && evaluation.noRain) {
                    add("Dilarang terbang ke kondisi known/forecast icing atau rain")
                  } else if (evaluation.noIcing) {
                    add("Dilarang terbang ke kondisi known/forecast icing")
                  }
                  if (evaluation.gearDownOnly) {
                    add("Penerbangan wajib Landing Gear Down (Refer to DEV.2.12.1)")
                  }
                  if (evaluation.placardItems.isNotEmpty()) {
                    val codes = evaluation.placardItems.joinToString(", ") { it.id }
                    add("Wajib pasang Cockpit Placard untuk item: $codes")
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

        // Selected Items List Header
        item {
          Text(
            text = stringResource(R.string.section_selected_items, evaluation.selectedItems.size),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }

        // Selected Items Cards
        items(evaluation.selectedItems, key = { it.id }) { item ->
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onOpenItemDetail(item.id) },
            shape = RoundedCornerShape(12.dp),
            color = semantic.cardSurface,
            border = BorderStroke(1.dp, semantic.subtleBorder),
          ) {
            Row(
              modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AtaCodeBadge(code = item.id, highlighted = true)
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = item.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(top = 2.dp),
                ) {
                  Text(
                    text = "NI ${item.ni} · NR ${item.nr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  if (item.placardRequired) {
                    StatusPill(
                      text = stringResource(R.string.badge_placard),
                      containerColor = semantic.warnContainer,
                      contentColor = semantic.warnContent,
                    )
                  }
                }
              }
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
          }
        }
      }
    }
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
