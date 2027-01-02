package com.malubifrost.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.malubifrost.app.about.AboutPage
import com.malubifrost.app.decrypt.DecryptPage
import com.malubifrost.app.download.DownloadPage
import com.malubifrost.app.history.HistoryPage
import com.malubifrost.app.settings.SettingsPage
import org.jetbrains.compose.resources.painterResource

private val TABS = listOf("Baixar", "Criptografia", "Histórico", "Ajustes", "Sobre")

@Composable
fun AppRoot() {
    var darkTheme by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }

    MaluTheme(darkTheme) {
        BoxWithConstraints(
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
            if (maxWidth >= 780.dp) {
                Row(Modifier.fillMaxSize()) {
                    StudioSidebar(selectedTab, darkTheme, { selectedTab = it }) { darkTheme = it }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    StudioBody(selectedTab, darkTheme, { darkTheme = it }, Modifier.weight(1f).fillMaxHeight())
                }
            } else {
                Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
                    Column(Modifier.fillMaxSize().padding(innerPadding)) {
                        CompactBrandHeader(darkTheme) { darkTheme = it }
                        ScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            edgePadding = 12.dp,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            TABS.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { Text(title, maxLines = 1) },
                                )
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            TabContent(selectedTab, darkTheme) { darkTheme = it }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSidebar(
    selectedTab: Int,
    darkTheme: Boolean,
    onSelectTab: (Int) -> Unit,
    onDarkThemeChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(232.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 20.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = BuildInfo.APP_NAME,
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)),
            )
            Column {
                Text(BuildInfo.APP_NAME, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Samsung FUS · ${BuildInfo.VERSION}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(20.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TABS.forEachIndexed { index, title ->
                val active = selectedTab == index
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .clickable { onSelectTab(index) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(Modifier.height(12.dp))
        Text("Pasta de saída", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp))
        Text(BuildInfo.DEFAULT_OUTPUT_FOLDER, style = MaterialTheme.typography.bodySmall, maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Modo escuro", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
        }
    }
}

@Composable
private fun CompactBrandHeader(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(painter = painterResource(Res.drawable.logo), contentDescription = BuildInfo.APP_NAME, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)))
                Column {
                    Text(BuildInfo.APP_NAME, fontWeight = FontWeight.Bold)
                    Text("Samsung FUS · ${BuildInfo.VERSION}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
        }
    }
}

@Composable
private fun StudioBody(
    selectedTab: Int,
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text(TABS[selectedTab], style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    text = when (selectedTab) {
                        0 -> "Consulta automática FOTA Samsung com download e descriptografia AES-128-ECB"
                        1 -> "Descriptografia de pacotes .enc4 e .enc5"
                        2 -> "Consultas e downloads recentes"
                        3 -> "Preferências de tema e download"
                        else -> "Créditos, versão e licença MIT"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            TabContent(selectedTab, darkTheme, onDarkThemeChange)
        }
    }
}

@Composable
private fun TabContent(selectedTab: Int, darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    when (selectedTab) {
        0 -> DownloadPage()
        1 -> DecryptPage()
        2 -> HistoryPage()
        3 -> SettingsPage(darkTheme) { onDarkThemeChange(it) }
        4 -> AboutPage()
    }
}
