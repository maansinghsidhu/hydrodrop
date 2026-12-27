package com.northfield.hydrodrop.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.hydrodrop.data.ai.AiExtractionResult
import com.northfield.hydrodrop.data.ai.HydraulicAiExtractor
import com.northfield.hydrodrop.data.billing.BillingRepository
import com.northfield.hydrodrop.data.billing.BillingUiState
import com.northfield.hydrodrop.data.billing.ProPlan
import com.northfield.hydrodrop.data.cloud.CloudSyncState
import com.northfield.hydrodrop.data.cloud.HydroCloudSyncRepository
import com.northfield.hydrodrop.data.export.PdfTakeoffWriter
import com.northfield.hydrodrop.data.local.HydraulicJobEntity
import com.northfield.hydrodrop.data.local.HydroDropDatabase
import com.northfield.hydrodrop.data.local.HydroPreferences
import com.northfield.hydrodrop.data.local.HydroPreferencesRepository
import com.northfield.hydrodrop.data.local.JobJsonCodec
import com.northfield.hydrodrop.domain.BranchType
import com.northfield.hydrodrop.domain.FixtureImportParser
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import com.northfield.hydrodrop.domain.HydraulicSolver
import com.northfield.hydrodrop.domain.NominalPipeSize
import com.northfield.hydrodrop.domain.PipeMaterial
import com.northfield.hydrodrop.domain.SupplySystemType
import com.northfield.hydrodrop.domain.TakeoffExporter
import com.northfield.hydrodrop.widget.HydroDropWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

enum class WorkbenchTab {
    FIXTURES,
    RISER,
    COMPARE,
    TAKEOFF,
}

data class HydroDropUiState(
    val activeTab: WorkbenchTab = WorkbenchTab.FIXTURES,
    val activeJob: HydraulicJobInput = defaultSampleJob(),
    val result: HydraulicResult = HydraulicSolver.solve(defaultSampleJob()),
    val savedJobs: List<HydraulicJobEntity> = emptyList(),
    val preferences: HydroPreferences = HydroPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val isAiBusy: Boolean = false,
    val aiResult: AiExtractionResult? = null,
    val bannerMessage: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showImportDialog: Boolean = false,
    val pendingShareFile: File? = null,
    val pendingShareText: String? = null,
) {
    val isProUnlocked: Boolean
        get() = billing.isBillingProUnlocked || preferences.debugProPreview
}

fun defaultSampleJob(): HydraulicJobInput = HydraulicJobInput(
    id = "active-job",
    name = "2.5-Bath Residence",
    fixtureCounts = mapOf(
        FixtureType.LAVATORY to 3,
        FixtureType.WC_TANK to 3,
        FixtureType.SHOWER to 2,
        FixtureType.KITCHEN_SINK to 1,
        FixtureType.DISHWASHER to 1,
        FixtureType.CLOTHES_WASHER to 1,
        FixtureType.HOSE_BIBB to 2,
    ),
)

class HydroDropViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
) : AndroidViewModel(application) {

    private val db = HydroDropDatabase.getInstance(application)
    private val jobDao = db.jobDao()
    private val prefsRepo = HydroPreferencesRepository(application)
    private val billingRepo = BillingRepository(application)
    private val aiExtractor = HydraulicAiExtractor(application)
    private val cloudRepo = HydroCloudSyncRepository(application)

    private val initialTab = runCatching {
        WorkbenchTab.valueOf(savedStateHandle.get<String>(KEY_ACTIVE_TAB).orEmpty())
    }.getOrDefault(WorkbenchTab.FIXTURES)
    private val activeTabFlow = MutableStateFlow(initialTab)
    private val activeJobFlow = MutableStateFlow(defaultSampleJob())
    private val transientState = MutableStateFlow(TransientUiFlags())
    private val debugProOverride = MutableStateFlow<Boolean?>(null)
    private val dynamicColorOverride = MutableStateFlow<Boolean?>(null)

    val uiState: StateFlow<HydroDropUiState> = combine(
        activeTabFlow,
        activeJobFlow,
        jobDao.observeAll(),
        prefsRepo.preferencesFlow,
        billingRepo.state,
        cloudRepo.state,
        transientState,
        debugProOverride,
        dynamicColorOverride,
    ) { values ->
        val tab = values[0] as WorkbenchTab
        val job = values[1] as HydraulicJobInput

        @Suppress("UNCHECKED_CAST")
        val saved = values[2] as List<HydraulicJobEntity>
        val rawPrefs = values[3] as HydroPreferences
        val billing = values[4] as BillingUiState
        val cloud = values[5] as CloudSyncState
        val flags = values[6] as TransientUiFlags
        val proOverride = values[7] as Boolean?
        val dynOverride = values[8] as Boolean?
        val prefs = rawPrefs.copy(
            debugProPreview = proOverride ?: rawPrefs.debugProPreview,
            useDynamicColor = dynOverride ?: rawPrefs.useDynamicColor,
        )

        HydroDropUiState(
            activeTab = tab,
            activeJob = job,
            result = HydraulicSolver.solve(job),
            savedJobs = saved,
            preferences = prefs,
            billing = billing,
            cloudSync = cloud,
            isAiBusy = flags.isAiBusy,
            aiResult = flags.aiResult,
            bannerMessage = flags.bannerMessage,
            showPaywallSheet = flags.showPaywallSheet,
            showSettingsSheet = flags.showSettingsSheet,
            showImportDialog = flags.showImportDialog,
            pendingShareFile = flags.pendingShareFile,
            pendingShareText = flags.pendingShareText,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HydroDropUiState(),
    )

    init {
        billingRepo.connectAndRefresh()
        viewModelScope.launch {
            val snapshot = prefsRepo.getSnapshot()
            val stored = withContext(Dispatchers.IO) { jobDao.getById(snapshot.activeJobId) }
            if (stored != null) {
                JobJsonCodec.decode(stored.payloadJson)?.let { decoded ->
                    activeJobFlow.value = decoded
                }
            } else {
                persistJob(activeJobFlow.value)
            }
        }
    }

    fun selectTab(tab: WorkbenchTab) {
        savedStateHandle[KEY_ACTIVE_TAB] = tab.name
        activeTabFlow.value = tab
    }

    fun setTabFromIntent(tabName: String?) {
        val resolved = when (tabName?.lowercase(Locale.US)) {
            "riser" -> WorkbenchTab.RISER
            "compare" -> WorkbenchTab.COMPARE
            "takeoff" -> WorkbenchTab.TAKEOFF
            "fixtures" -> WorkbenchTab.FIXTURES
            else -> null
        }
        if (resolved != null) {
            selectTab(resolved)
        }
    }

    fun onResume() {
        billingRepo.reconcileOnResume()
        cloudRepo.refreshAuthState()
    }

    fun stepFixture(fixture: FixtureType, delta: Int) {
        val current = activeJobFlow.value
        val nextCount = ((current.fixtureCounts[fixture] ?: 0) + delta).coerceIn(0, 500)
        val nextMap = current.fixtureCounts.toMutableMap()
        if (nextCount == 0) {
            nextMap.remove(fixture)
        } else {
            nextMap[fixture] = nextCount
        }
        updateActiveJob(current.copy(fixtureCounts = nextMap))
    }

    fun clearFixtures() {
        updateActiveJob(activeJobFlow.value.copy(fixtureCounts = emptyMap()))
    }

    fun loadSampleBath() {
        val sample = defaultSampleJob().copy(id = activeJobFlow.value.id, name = activeJobFlow.value.name)
        updateActiveJob(sample)
    }

    fun setSystemType(type: SupplySystemType) {
        updateActiveJob(activeJobFlow.value.copy(systemType = type))
    }

    fun setBranchType(branch: BranchType) {
        updateActiveJob(activeJobFlow.value.copy(branchType = branch))
    }

    fun setPipeMaterial(material: PipeMaterial) {
        updateActiveJob(activeJobFlow.value.copy(material = material))
    }

    fun setNominalSize(size: NominalPipeSize) {
        updateActiveJob(activeJobFlow.value.copy(selectedSize = size))
    }

    fun updateLineParameters(
        staticPsi: Double? = null,
        elevationFt: Double? = null,
        lengthFt: Double? = null,
        fittingPct: Double? = null,
        valveCv: Double? = null,
    ) {
        val cur = activeJobFlow.value
        updateActiveJob(
            cur.copy(
                staticSupplyPsi = (staticPsi ?: cur.staticSupplyPsi).coerceIn(15.0, 150.0),
                elevationGainFt = (elevationFt ?: cur.elevationGainFt).coerceIn(-50.0, 300.0),
                developedLengthFt = (lengthFt ?: cur.developedLengthFt).coerceIn(5.0, 2000.0),
                fittingAllowancePct = (fittingPct ?: cur.fittingAllowancePct).coerceIn(0.0, 100.0),
                valveCv = (valveCv ?: cur.valveCv).coerceIn(2.0, 80.0),
            ),
        )
    }

    fun saveJobAs(name: String) {
        val trimmed = name.trim().take(48)
        if (trimmed.isEmpty()) return
        val newJob = activeJobFlow.value.copy(
            id = UUID.randomUUID().toString(),
            name = trimmed,
        )
        activeJobFlow.value = newJob
        viewModelScope.launch {
            prefsRepo.setActiveJobId(newJob.id)
            persistJob(newJob)
        }
    }

    fun loadSavedJob(entity: HydraulicJobEntity) {
        val decoded = JobJsonCodec.decode(entity.payloadJson) ?: return
        activeJobFlow.value = decoded
        viewModelScope.launch { prefsRepo.setActiveJobId(decoded.id) }
        activeTabFlow.value = WorkbenchTab.FIXTURES
    }

    fun deleteSavedJob(jobId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            jobDao.deleteById(jobId)
        }
    }

    fun importFixtureText(rawText: String): Int {
        val outcome = FixtureImportParser.parse(rawText)
        if (outcome.parsedCounts.isEmpty()) {
            showBanner("No matching fixture counts found in text")
            return 0
        }
        val cur = activeJobFlow.value
        val merged = cur.fixtureCounts.toMutableMap()
        outcome.parsedCounts.forEach { (k, v) ->
            merged[k] = ((merged[k] ?: 0) + v).coerceAtMost(500)
        }
        updateActiveJob(cur.copy(fixtureCounts = merged))
        transientState.update { it.copy(showImportDialog = false) }
        showBanner("Imported ${outcome.matchedEntries} fixture entries")
        return outcome.matchedEntries
    }

    fun handleIncomingSharedText(sharedText: String?) {
        if (sharedText.isNullOrBlank()) return
        val count = importFixtureText(sharedText)
        if (count > 0) {
            activeTabFlow.value = WorkbenchTab.FIXTURES
        }
    }

    fun prepareShareText(fixtureLabels: Map<FixtureType, String>) {
        val state = uiState.value
        val text = TakeoffExporter.buildTextSummary(state.activeJob, state.result, fixtureLabels)
        transientState.update { it.copy(pendingShareText = text) }
    }

    fun prepareCsvExport(fixtureLabels: Map<FixtureType, String>) {
        val state = uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            val csv = TakeoffExporter.buildCsv(state.activeJob, state.result, fixtureLabels)
            val exportDir = File(getApplication<Application>().cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "hydrodrop_takeoff.csv")
            outFile.writeText(csv)
            transientState.update { it.copy(pendingShareFile = outFile, bannerMessage = outFile.name) }
        }
    }

    fun preparePdfExport(fixtureLabels: Map<FixtureType, String>) {
        val state = uiState.value
        if (!state.isProUnlocked) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val file = PdfTakeoffWriter.writeCalculationPdf(
                context = getApplication(),
                job = state.activeJob,
                result = state.result,
                fixtureLabels = fixtureLabels,
            )
            transientState.update { it.copy(pendingShareFile = file, bannerMessage = file.name) }
        }
    }

    fun consumePendingShare() {
        transientState.update { it.copy(pendingShareFile = null, pendingShareText = null) }
    }

    fun runAiAudit(notes: String, imageUri: Uri?) {
        val state = uiState.value
        if (!state.isProUnlocked) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            transientState.update { it.copy(isAiBusy = true) }
            val res = aiExtractor.analyzeTakeoff(notes, imageUri, state.activeJob)
            if (res.extractedCounts.isNotEmpty()) {
                val cur = activeJobFlow.value
                updateActiveJob(
                    cur.copy(
                        fixtureCounts = res.extractedCounts,
                        developedLengthFt = res.suggestedLengthFt ?: cur.developedLengthFt,
                        fittingAllowancePct = res.suggestedFittingPct ?: cur.fittingAllowancePct,
                    ),
                )
            }
            transientState.update { it.copy(isAiBusy = false, aiResult = res) }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        dynamicColorOverride.value = enabled
        viewModelScope.launch { prefsRepo.setUseDynamicColor(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        debugProOverride.value = enabled
        viewModelScope.launch { prefsRepo.setDebugProPreview(enabled) }
    }

    fun launchPurchase(activity: Activity, plan: ProPlan) {
        val launched = billingRepo.launchPurchase(activity, plan)
        if (!launched) {
            showBanner("Play Billing unavailable offline — toggle Debug Pro Preview in Settings")
        }
    }

    fun restorePurchases() {
        billingRepo.reconcileOnResume()
        showBanner("Checked Play Store purchases")
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudRepo.signInWithGoogle(activityContext)
                .onFailure { err -> showBanner(err.message ?: "Sign-in unavailable") }
        }
    }

    fun syncJobsToCloud() {
        if (!uiState.value.isProUnlocked) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val jobs = uiState.value.savedJobs
            cloudRepo.syncJobs(jobs)
                .onSuccess { count -> showBanner("Synced $count job(s)") }
                .onFailure { err -> showBanner(err.message ?: "Sync unavailable") }
        }
    }

    fun signOutCloud() {
        cloudRepo.signOut()
    }

    fun setShowPaywallSheet(show: Boolean) {
        transientState.update { it.copy(showPaywallSheet = show) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        transientState.update { it.copy(showSettingsSheet = show) }
    }

    fun setShowImportDialog(show: Boolean) {
        transientState.update { it.copy(showImportDialog = show) }
    }

    fun clearBanner() {
        transientState.update { it.copy(bannerMessage = null) }
    }

    private fun showBanner(message: String) {
        transientState.update { it.copy(bannerMessage = message) }
    }

    private fun updateActiveJob(updated: HydraulicJobInput) {
        activeJobFlow.value = updated
        viewModelScope.launch {
            persistJob(updated)
        }
    }

    private suspend fun persistJob(job: HydraulicJobInput) {
        val solved = HydraulicSolver.solve(job)
        val entity = HydraulicJobEntity(
            id = job.id,
            name = job.name,
            payloadJson = JobJsonCodec.encode(job),
            totalWsfu = solved.totalWsfu,
            totalDfu = solved.totalDfu,
            recommendedSizeLabel = solved.recommendedSize.label,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        withContext(Dispatchers.IO) {
            jobDao.upsert(entity)
        }
        prefsRepo.updateWidgetTelemetry(
            wsfu = String.format(Locale.US, "%.1f", solved.totalWsfu),
            gpm = String.format(Locale.US, "%.1f", solved.demandGpm),
            pipe = "${solved.recommendedSize.label} ${job.material.displayName.substringBefore(' ')}",
        )
        runCatching {
            HydroDropWidget().updateAll(getApplication())
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingRepo.release()
    }

    companion object {
        private const val KEY_ACTIVE_TAB = "active_tab"
    }
}

private data class TransientUiFlags(
    val isAiBusy: Boolean = false,
    val aiResult: AiExtractionResult? = null,
    val bannerMessage: String? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showImportDialog: Boolean = false,
    val pendingShareFile: File? = null,
    val pendingShareText: String? = null,
)
