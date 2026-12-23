package com.malubifrost.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.malubifrost.app.about.AboutPage
import com.malubifrost.app.components.MaluHeader
import com.malubifrost.app.decrypt.DecryptPage
import com.malubifrost.app.download.DownloadPage
import com.malubifrost.app.history.HistoryPage
import com.malubifrost.app.settings.SettingsPage

@Composable
fun AppRoot() {
    var darkTheme by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val titles = listOf("Baixar", "Criptografia", "Histórico", "Ajustes", "Sobre")

    MaluTheme(darkTheme) {
        Scaffold(
            topBar = { MaluHeader() },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    titles.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            selectedContentColor = MaterialTheme.colorScheme.primary,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }
                Box(Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        0 -> DownloadPage()
                        1 -> DecryptPage()
                        2 -> HistoryPage()
                        3 -> SettingsPage(darkTheme) { darkTheme = it }
                        4 -> AboutPage()
                    }
                }
            }
        }
    }
}
