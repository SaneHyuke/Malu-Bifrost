package com.malubifrost.app.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.malubifrost.app.AppRoot
import com.malubifrost.app.Res
import com.malubifrost.app.logo
import org.jetbrains.compose.resources.painterResource

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Malu Bifrost",
        icon = painterResource(Res.drawable.logo),
        state = rememberWindowState(width = 980.dp, height = 760.dp)
    ) {
        AppRoot()
    }
}
