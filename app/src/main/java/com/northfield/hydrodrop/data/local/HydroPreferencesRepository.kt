package com.northfield.hydrodrop.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.hydroDataStore by preferencesDataStore(name = "hydrodrop_prefs")

data class HydroPreferences(
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val activeJobId: String = "active-job",
    val widgetWsfu: String = "14.8",
    val widgetGpm: String = "18.4",
    val widgetPipe: String = "3/4\" PEX-A",
)

class HydroPreferencesRepository(private val context: Context) {

    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val ACTIVE_JOB_ID = stringPreferencesKey("active_job_id")
        val WIDGET_WSFU = stringPreferencesKey("widget_wsfu")
        val WIDGET_GPM = stringPreferencesKey("widget_gpm")
        val WIDGET_PIPE = stringPreferencesKey("widget_pipe")
    }

    val preferencesFlow: Flow<HydroPreferences> = context.hydroDataStore.data.map { mapPrefs(it) }

    suspend fun getSnapshot(): HydroPreferences = withContext(Dispatchers.IO) {
        mapPrefs(context.hydroDataStore.data.first())
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.hydroDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.hydroDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setActiveJobId(jobId: String) {
        withContext(Dispatchers.IO) {
            context.hydroDataStore.edit { it[Keys.ACTIVE_JOB_ID] = jobId }
        }
    }

    suspend fun updateWidgetTelemetry(wsfu: String, gpm: String, pipe: String) {
        withContext(Dispatchers.IO) {
            context.hydroDataStore.edit { prefs ->
                prefs[Keys.WIDGET_WSFU] = wsfu
                prefs[Keys.WIDGET_GPM] = gpm
                prefs[Keys.WIDGET_PIPE] = pipe
            }
        }
    }

    private fun mapPrefs(prefs: Preferences): HydroPreferences {
        return HydroPreferences(
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
            activeJobId = prefs[Keys.ACTIVE_JOB_ID] ?: "active-job",
            widgetWsfu = prefs[Keys.WIDGET_WSFU] ?: "14.8",
            widgetGpm = prefs[Keys.WIDGET_GPM] ?: "18.4",
            widgetPipe = prefs[Keys.WIDGET_PIPE] ?: "3/4\" PEX-A",
        )
    }
}
