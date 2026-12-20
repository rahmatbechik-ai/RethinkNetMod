package com.rethinknetmod.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FirewallScreen() {
    val blockAds = remember { mutableStateOf(true) }
    val blockTrackers = remember { mutableStateOf(true) }
    val blockNewApps = remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("DNS & Firewall (Rethink-style)", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleRow("Block ads", blockAds.value) { blockAds.value = it }
                ToggleRow("Block trackers", blockTrackers.value) { blockTrackers.value = it }
                ToggleRow("Block newly installed apps (default)", blockNewApps.value) { blockNewApps.value = it }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Per-app rules (TODO)", style = MaterialTheme.typography.titleMedium)
                Text("List installed apps with UID, allow/block, and bypass-proxy toggle.")
                Text("Wire to DnsFirewallEngine.setRule(...) and enforce in VPN service.")
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
