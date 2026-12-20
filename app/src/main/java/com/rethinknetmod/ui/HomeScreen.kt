package com.rethinknetmod.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val tab = remember { mutableStateOf(HomeTab.HOME) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("RethinkNetMod", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Combine: Rethink DNS/Firewall + NetMod-style V2Ray proxy",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { tab.value = HomeTab.HOME }) { Text("Home") }
            OutlinedButton(onClick = { tab.value = HomeTab.FIREWALL }) { Text("Firewall") }
            OutlinedButton(onClick = { tab.value = HomeTab.PROXY }) { Text("Proxy") }
        }

        when (tab.value) {
            HomeTab.HOME -> HomeTabContent(onConnect, onDisconnect)
            HomeTab.FIREWALL -> FirewallScreen()
            HomeTab.PROXY -> ProxyScreen()
        }
    }
}

@Composable
private fun HomeTabContent(onConnect: () -> Unit, onDisconnect: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Status", style = MaterialTheme.typography.titleMedium)
            Text("VPN: scaffold (wire real state from VpnController/Service)")
            Text("DNS: DoH + blocklist hook (DnsFirewallEngine)")
            Text("Tunnel: V2Ray/Xray manager hook (V2RayManager)")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onConnect) { Text("Connect") }
                OutlinedButton(onClick = onDisconnect) { Text("Disconnect") }
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("What’s included in this scaffold", style = MaterialTheme.typography.titleMedium)
            Text("- Android VPN service skeleton (TUN owner)")
            Text("- DNS/firewall engine interface (Rethink side)")
            Text("- V2Ray manager interface (NetMod side)")
            Text("- Compose UI tabs for Firewall and Proxy profiles")
            Text("- Clear TODO for tun2socks/Xray TUN bridge")
        }
    }
}

private enum class HomeTab { HOME, FIREWALL, PROXY }
