package com.malubifrost.app

import androidx.compose.ui.window.ComposeUIViewController

object IosEntryPoint {
    fun mainViewController() = ComposeUIViewController {
        AppRoot()
    }
}
