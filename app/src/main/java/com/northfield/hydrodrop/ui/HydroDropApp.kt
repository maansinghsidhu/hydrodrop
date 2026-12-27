package com.northfield.hydrodrop.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.ui.screens.CompareJobsScreen
import com.northfield.hydrodrop.ui.screens.FixturesWorkbenchScreen
import com.northfield.hydrodrop.ui.screens.ImportFixtureDialog
import com.northfield.hydrodrop.ui.screens.PaywallBottomSheet
import com.northfield.hydrodrop.ui.screens.RiserWorkbenchScreen
import com.northfield.hydrodrop.ui.screens.SettingsBottomSheet
import com.northfield.hydrodrop.ui.screens.TakeoffExportScreen
import com.northfield.hydrodrop.ui.screens.TelemetryTopHeader
import com.northfield.hydrodrop.ui.screens.WorkbenchMatrixNavBar
import com.northfield.hydrodrop.ui.screens.labelRes
import com.northfield.hydrodrop.ui.theme.HydroDropTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HydroDropApp(viewModel: HydroDropViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val fixtureLabels = FixtureType.entries.associateWith { type ->
        stringResource(type.labelRes())
    }

    HydroDropEffects(
        state = state,
        snackbarHostState = snackbarHostState,
        viewModel = viewModel,
    )

    HydroDropTheme(dynamicColor = state.preferences.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TelemetryTopHeader(
                    job = state.activeJob,
                    result = state.result,
                    isPro = state.isProUnlocked,
                    onOpenPro = { viewModel.setShowPaywallSheet(true) },
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                    onJumpAi = { viewModel.selectTab(WorkbenchTab.TAKEOFF) },
                )
            },
            bottomBar = {
                WorkbenchMatrixNavBar(
                    activeTab = state.activeTab,
                    onSelectTab = viewModel::selectTab,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                HydroDropWorkbenchContent(
                    state = state,
                    fixtureLabels = fixtureLabels,
                    viewModel = viewModel,
                )
            }
        }

        HydroDropModals(state = state, viewModel = viewModel)
    }
}

@Composable
private fun HydroDropEffects(
    state: HydroDropUiState,
    snackbarHostState: SnackbarHostState,
    viewModel: HydroDropViewModel,
) {
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResume()
    }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearBanner()
    }

    LaunchedEffect(state.pendingShareText) {
        val text = state.pendingShareText ?: return@LaunchedEffect
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.app_name)))
        }
        viewModel.consumePendingShare()
    }

    LaunchedEffect(state.pendingShareFile) {
        val file = state.pendingShareFile ?: return@LaunchedEffect
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = if (file.extension.equals("pdf", ignoreCase = true)) "application/pdf" else "text/csv"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, file.name))
        }
        viewModel.consumePendingShare()
    }
}

@Composable
private fun HydroDropWorkbenchContent(
    state: HydroDropUiState,
    fixtureLabels: Map<FixtureType, String>,
    viewModel: HydroDropViewModel,
) {
    when (state.activeTab) {
        WorkbenchTab.FIXTURES -> FixturesWorkbenchScreen(
            job = state.activeJob,
            onStepFixture = viewModel::stepFixture,
            onClearFixtures = viewModel::clearFixtures,
            onLoadSample = viewModel::loadSampleBath,
            onSystemTypeChange = viewModel::setSystemType,
            onBranchTypeChange = viewModel::setBranchType,
            onUpdateLineParams = { psi, elev, len, fit ->
                viewModel.updateLineParameters(psi, elev, len, fit)
            },
            onOpenImportDialog = { viewModel.setShowImportDialog(true) },
        )

        WorkbenchTab.RISER -> RiserWorkbenchScreen(
            job = state.activeJob,
            result = state.result,
            onSelectMaterial = viewModel::setPipeMaterial,
            onSelectNominalSize = viewModel::setNominalSize,
        )

        WorkbenchTab.COMPARE -> CompareJobsScreen(
            job = state.activeJob,
            result = state.result,
            savedJobs = state.savedJobs,
            isPro = state.isProUnlocked,
            onUpdateValveCv = { cv -> viewModel.updateLineParameters(valveCv = cv) },
            onSaveJobAs = viewModel::saveJobAs,
            onLoadJob = viewModel::loadSavedJob,
            onDeleteJob = viewModel::deleteSavedJob,
            onOpenPro = { viewModel.setShowPaywallSheet(true) },
        )

        WorkbenchTab.TAKEOFF -> TakeoffExportScreen(
            job = state.activeJob,
            result = state.result,
            isPro = state.isProUnlocked,
            isAiBusy = state.isAiBusy,
            aiResult = state.aiResult,
            cloudSync = state.cloudSync,
            onShareText = { viewModel.prepareShareText(fixtureLabels) },
            onExportCsv = { viewModel.prepareCsvExport(fixtureLabels) },
            onExportPdf = { viewModel.preparePdfExport(fixtureLabels) },
            onOpenImport = { viewModel.setShowImportDialog(true) },
            onRunAiAudit = viewModel::runAiAudit,
            onSyncNow = viewModel::syncJobsToCloud,
            onOpenSettings = { viewModel.setShowSettingsSheet(true) },
        )
    }
}

@Composable
private fun HydroDropModals(
    state: HydroDropUiState,
    viewModel: HydroDropViewModel,
) {
    val context = LocalContext.current
    if (state.showPaywallSheet) {
        PaywallBottomSheet(
            billing = state.billing,
            isPro = state.isProUnlocked,
            onSelectPlan = { plan ->
                (context as? Activity)?.let { viewModel.launchPurchase(it, plan) }
            },
            onRestorePurchases = viewModel::restorePurchases,
            onDismiss = { viewModel.setShowPaywallSheet(false) },
        )
    }

    if (state.showSettingsSheet) {
        SettingsBottomSheet(
            preferences = state.preferences,
            cloudSync = state.cloudSync,
            onToggleDynamicColor = viewModel::setDynamicColor,
            onToggleDebugPro = viewModel::setDebugProPreview,
            onSignInGoogle = { viewModel.signInWithGoogle(context) },
            onSyncNow = viewModel::syncJobsToCloud,
            onSignOut = viewModel::signOutCloud,
            onOpenPrivacyPolicy = {
                val url = "https://maansinghsidhu.github.io/northfield-software-ltd/" +
                    "privacy-policy.html#hydrodrop"
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            },
            onDismiss = { viewModel.setShowSettingsSheet(false) },
        )
    }

    if (state.showImportDialog) {
        ImportFixtureDialog(
            onImport = { text -> viewModel.importFixtureText(text) },
            onDismiss = { viewModel.setShowImportDialog(false) },
        )
    }
}
