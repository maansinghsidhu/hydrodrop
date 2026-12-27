package com.northfield.hydrodrop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.hydrodrop.ui.HydroDropApp
import com.northfield.hydrodrop.ui.HydroDropViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: HydroDropViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            dispatchIntentExtras(intent)
        }
        setContent {
            HydroDropApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        dispatchIntentExtras(intent)
    }

    private fun dispatchIntentExtras(intent: Intent?) {
        if (intent == null) return
        viewModel.setTabFromIntent(intent.getStringExtra("hydrodrop_tab"))
        if (intent.action == Intent.ACTION_SEND) {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            viewModel.handleIncomingSharedText(sharedText)
        }
    }
}
