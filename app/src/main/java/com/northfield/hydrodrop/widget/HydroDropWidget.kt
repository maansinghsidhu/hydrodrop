package com.northfield.hydrodrop.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.hydrodrop.MainActivity
import com.northfield.hydrodrop.R
import com.northfield.hydrodrop.data.local.HydroPreferencesRepository

class HydroDropWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = HydroPreferencesRepository(context).getSnapshot()
        val title = context.getString(R.string.app_name)
        val openLabel = context.getString(R.string.widget_open_cta)
        provideContent {
            HydroWidgetCard(
                title = title,
                wsfu = prefs.widgetWsfu,
                gpm = prefs.widgetGpm,
                recommendedPipe = prefs.widgetPipe,
                openLabel = openLabel,
            )
        }
    }
}

@Composable
private fun HydroWidgetCard(
    title: String,
    wsfu: String,
    gpm: String,
    recommendedPipe: String,
    openLabel: String,
) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF0B1922)))
            .cornerRadius(16.dp)
            .padding(12.dp)
            .clickable(actionStartActivity<MainActivity>()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF4FC3F7)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = openLabel,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF00BFA5)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = recommendedPipe,
            style = TextStyle(
                color = ColorProvider(Color.White),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "$wsfu WSFU  •  $gpm GPM",
            style = TextStyle(
                color = ColorProvider(Color(0xFF9FC0D1)),
                fontSize = 12.sp,
            ),
        )
    }
}

class HydroDropWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HydroDropWidget()
}
