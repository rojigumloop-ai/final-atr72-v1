package com.example.cdl.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.cdl.data.CdlItem
import com.example.cdl.ui.components.AtaCodeBadge
import com.example.cdl.ui.components.MetricTile
import com.example.cdl.ui.components.StatusPill
import com.example.cdl.ui.theme.LocalCdlSemanticColors

@Composable
fun DetailScreen(
  item: CdlItem,
  isChecked: Boolean,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onToggleCheck: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalCdlSemanticColors.current

  Column(modifier = modifier.fillMaxSize()) {
    // Top Header Bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (showBackButton) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("detail_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
          )
        }
      } else {
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = "ATA ${item.chapter.code} · ${item.chapter.title}",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Column(
      modifier =
        Modifier.weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Title & Metadata Badges
      Column {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AtaCodeBadge(code = item.id, highlighted = true)
          if (item.revisionTag != null) {
            StatusPill(
              text = item.revisionTag,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
          StatusPill(
            text = item.approvalStatus,
            containerColor = semantic.okContainer,
            contentColor = semantic.okContent,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = item.title,
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text =
            "${stringResource(R.string.label_effectivity)}: ${item.effectivity}  ·  " +
              "${stringResource(R.string.label_approved_date)}: ${item.approvalDate}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // 4-Column NI / NR / PLACARD / M Strip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetricTile(
          label = stringResource(R.string.label_ni),
          value = item.ni,
          modifier = Modifier.weight(1f),
        )
        MetricTile(
          label = stringResource(R.string.label_nr),
          value = item.nr,
          modifier = Modifier.weight(1f),
        )
        MetricTile(
          label = stringResource(R.string.label_placard),
          value =
            if (item.placardRequired) stringResource(R.string.value_yes)
            else stringResource(R.string.value_no),
          containerColor =
            if (item.placardRequired) semantic.warnContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          contentColor =
            if (item.placardRequired) semantic.warnContent
            else MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.weight(1f),
        )
        MetricTile(
          label = stringResource(R.string.label_maint),
          value =
            if (item.maintenanceRequired) stringResource(R.string.value_yes)
            else stringResource(R.string.value_no),
          modifier = Modifier.weight(1f),
        )
      }

      // Quick Operational Badges if any limitations apply
      val operationalTags = buildList {
        item.maxSpeedKt?.let { add("Max. Speed $it kt") }
        if (item.noIcing && item.noRain) add("No Icing / Rain")
        else if (item.noIcing) add("No Icing")
        if (item.gearDownOnly) add("Gear Down Required (DEV.2.12.1)")
      }
      if (operationalTags.isNotEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = semantic.warnContainer,
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.WarningAmber,
              contentDescription = null,
              tint = semantic.warnContent,
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.section_quick_action),
                style = MaterialTheme.typography.labelLarge,
                color = semantic.warnContent,
              )
              Text(
                text = operationalTags.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = semantic.warnContent,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }

      // Dispatch Conditions Card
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
            text = stringResource(R.string.section_dispatch_conditions),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = item.summaryCondition,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          item.conditions.forEach { condition ->
            Text(
              text = condition,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 6.dp),
            )
          }
        }
      }

      // Notes Card
      if (item.notes.isNotEmpty()) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = stringResource(R.string.section_notes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              item.notes.forEach { note ->
                Text(
                  text = "• $note",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }

    // Bottom Primary Action Button
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.background,
      border = BorderStroke(1.dp, semantic.subtleBorder),
    ) {
      Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        if (isChecked) {
          OutlinedButton(
            onClick = onToggleCheck,
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .testTag("detail_toggle_check_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
            colors =
              ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.secondary
              ),
          ) {
            Icon(
              imageVector = Icons.Outlined.Check,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_remove_from_checker))
          }
        } else {
          Button(
            onClick = onToggleCheck,
            modifier =
              Modifier.fillMaxWidth()
                .height(48.dp)
                .testTag("detail_toggle_check_button"),
            shape = RoundedCornerShape(12.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
          ) {
            Icon(
              imageVector = Icons.Outlined.Add,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.btn_add_to_checker))
          }
        }
      }
    }
  }
}
