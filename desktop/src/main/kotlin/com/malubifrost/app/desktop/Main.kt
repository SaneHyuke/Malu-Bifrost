package com.malubifrost.app.desktop

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.malubifrost.app.AppRoot

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Malu Bifrost",
        icon = painterResource("drawable/logo.png"),
        state = rememberWindowState(width = 980.dp, height = 760.dp)
    ) {
        AppRoot()
    }
}
