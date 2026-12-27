package com.northfield.hydrodrop

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.northfield.hydrodrop.data.ai.HydraulicAiExtractor
import com.northfield.hydrodrop.data.billing.BillingRepository
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.domain.HydraulicJobInput
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-420dpi")
class HydroDropUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun matrixWorkbenchRendersAndStepsFixturesAcrossTabs() {
        composeRule.onNodeWithTag("kpi_wsfu_dfu").assertIsDisplayed()
        composeRule.onNodeWithTag("fixtures_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("fix_plus_LAVATORY").performClick()
        composeRule.onNodeWithTag("nav_riser").performClick()
        composeRule.onNodeWithTag("riser_schematic_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("size_chip_ONE").performClick()
        composeRule.onNodeWithTag("riser_selected_size").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_compare").performClick()
        composeRule.onNodeWithTag("input_job_name").performTextInput("Unit B")
        composeRule.onNodeWithTag("btn_save_job").performClick()
        composeRule.onNodeWithTag("nav_takeoff").performClick()
        composeRule.onNodeWithTag("takeoff_pipe_summary").assertIsDisplayed()
    }

    @Test
    fun debugProPreviewUnlocksAiAuditWorkflow() {
        composeRule.onNodeWithTag("btn_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_pro_preview")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_pro_preview").assertIsOn()
        composeRule.onNodeWithTag("btn_close_settings")
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNodeWithTag("badge_tier").assertTextEquals("PRO")
        composeRule.onNodeWithTag("nav_takeoff").performClick()
        composeRule.onNodeWithTag("takeoff_list").performScrollToIndex(1)
        composeRule.onNodeWithTag("input_ai_notes").performTextInput("Lavatory x2, Shower x1")
        composeRule.onNodeWithTag("btn_ai_run_audit").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("ai_result_box").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_result_box").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun offlineAiExtractorFallsBackDeterministicallyWithoutFirebase() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val extractor = HydraulicAiExtractor(app)
        val res = extractor.analyzeTakeoff(
            notes = "Lavatory x2, Shower x2, Water Closet x2",
            imageUri = null,
            currentJob = HydraulicJobInput(),
        )
        assertFalse(res.usedLiveGemini)
        assertTrue((res.extractedCounts[FixtureType.LAVATORY] ?: 0) == 2)
        assertTrue(res.auditSummary.isNotBlank())
    }

    @Test
    fun billingRepositoryInitializesSafelyInJvmTestEnvironment() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = BillingRepository(app)
        assertFalse(repo.state.value.isBillingProUnlocked)
        repo.release()
    }
}
