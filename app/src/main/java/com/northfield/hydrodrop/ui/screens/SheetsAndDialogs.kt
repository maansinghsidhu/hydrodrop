package com.northfield.hydrodrop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.data.billing.BillingUiState
import com.northfield.hydrodrop.data.billing.ProPlan
import com.northfield.hydrodrop.data.cloud.CloudSyncState
import com.northfield.hydrodrop.data.local.HydroPreferences
import com.northfield.hydrodrop.ui.theme.HydroNumericStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallBottomSheet(
    billing: BillingUiState,
    isPro: Boolean,
    onSelectPlan: (ProPlan) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedPlanName by rememberSaveable { mutableStateOf(ProPlan.YEARLY.name) }
    val selectedPlan = ProPlan.valueOf(selectedPlanName)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PaywallHeaderSection(billing = billing, isPro = isPro, onDismiss = onDismiss)
            PlanOptionCard(
                title = stringResource(R.string.plan_yearly),
                price = stringResource(R.string.plan_yearly_price),
                selected = selectedPlan == ProPlan.YEARLY,
                tag = "plan_yearly",
                onClick = { selectedPlanName = ProPlan.YEARLY.name },
            )
            PlanOptionCard(
                title = stringResource(R.string.plan_monthly),
                price = stringResource(R.string.plan_monthly_price),
                selected = selectedPlan == ProPlan.MONTHLY,
                tag = "plan_monthly",
                onClick = { selectedPlanName = ProPlan.MONTHLY.name },
            )
            PlanOptionCard(
                title = stringResource(R.string.plan_lifetime),
                price = stringResource(R.string.plan_lifetime_price),
                selected = selectedPlan == ProPlan.LIFETIME,
                tag = "plan_lifetime",
                onClick = { selectedPlanName = ProPlan.LIFETIME.name },
            )
            if (!billing.isStoreConnected) {
                Text(
                    text = stringResource(R.string.billing_offline_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = { onSelectPlan(selectedPlan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_paywall_continue"),
            ) {
                Text(stringResource(R.string.action_subscribe))
            }
            TextButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PaywallHeaderSection(
    billing: BillingUiState,
    isPro: Boolean,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.paywall_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("btn_close_paywall"),
        ) {
            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_cancel))
        }
    }
    Text(
        text = stringResource(R.string.paywall_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    ProFeatureBullet(stringResource(R.string.paywall_feature_ai))
    ProFeatureBullet(stringResource(R.string.paywall_feature_pdf))
    ProFeatureBullet(stringResource(R.string.paywall_feature_matrix))
    ProFeatureBullet(stringResource(R.string.paywall_feature_sync))
    if (billing.pendingPurchase) {
        Text(
            text = stringResource(R.string.billing_pending),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.tertiary,
        )
    }
    if (isPro) {
        Text(
            text = stringResource(R.string.billing_active, billing.activePlanLabel ?: "Pro"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun ProFeatureBullet(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = price, style = HydroNumericStyle.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsBottomSheet(
    preferences: HydroPreferences,
    cloudSync: CloudSyncState,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_settings"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.action_cancel))
                }
            }
            SettingSwitchRow(
                title = stringResource(R.string.setting_dynamic_color),
                subtitle = stringResource(R.string.setting_dynamic_color_desc),
                checked = preferences.useDynamicColor,
                tag = "switch_dynamic_color",
                onCheckedChange = onToggleDynamicColor,
            )
            SettingSwitchRow(
                title = stringResource(R.string.setting_pro_preview),
                subtitle = stringResource(R.string.setting_pro_preview_desc),
                checked = preferences.debugProPreview,
                tag = "switch_pro_preview",
                onCheckedChange = onToggleDebugPro,
            )
            CloudSyncSettingsSection(
                cloudSync = cloudSync,
                onSignInGoogle = onSignInGoogle,
                onSyncNow = onSyncNow,
                onSignOut = onSignOut,
            )
            TextButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.testTag("btn_privacy_policy"),
            ) {
                Text(stringResource(R.string.privacy_policy_label))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CloudSyncSettingsSection(
    cloudSync: CloudSyncState,
    onSignInGoogle: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.sync_section_title),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = if (cloudSync.signedInEmail != null) {
                    stringResource(R.string.sync_signed_in, cloudSync.signedInEmail)
                } else {
                    stringResource(R.string.sync_signed_out)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!cloudSync.isFirebaseConfigured) {
                Text(
                    text = stringResource(R.string.sync_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (cloudSync.signedInEmail == null) {
                    Button(
                        onClick = onSignInGoogle,
                        enabled = !cloudSync.isBusy,
                        modifier = Modifier.testTag("btn_google_signin"),
                    ) {
                        Text(stringResource(R.string.action_google_signin))
                    }
                } else {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSync.isBusy,
                        modifier = Modifier.testTag("btn_cloud_sync"),
                    ) {
                        Text(stringResource(R.string.action_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("btn_sign_out"),
                    ) {
                        Text(stringResource(R.string.action_sign_out))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ImportFixtureDialog(
    onImport: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var inputText by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.import_dialog_title)) },
        text = {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                minLines = 3,
                maxLines = 6,
                label = { Text(stringResource(R.string.import_dialog_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_import_text"),
            )
        },
        confirmButton = {
            Button(
                onClick = { onImport(inputText) },
                enabled = inputText.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_import"),
            ) {
                Text(stringResource(R.string.action_parse_import))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
