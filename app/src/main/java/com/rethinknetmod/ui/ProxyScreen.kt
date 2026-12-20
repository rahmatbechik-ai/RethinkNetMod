package com.rethinknetmod.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rethinknetmod.core.ConfigParser
import com.rethinknetmod.data.ProfileStore

@Composable
fun ProxyScreen() {
    val context = LocalContext.current
    val store = remember { ProfileStore(context) }
    val name = remember { mutableStateOf("My VLESS") }
    val config = remember { mutableStateOf("vless://") }
    val status = remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Proxy / Tunnel (NetMod-style)", style = MaterialTheme.typography.titleLarge)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name.value,
                    onValueChange = { name.value = it },
                    label = { Text("Profile name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = config.value,
                    onValueChange = { config.value = it },
                    label = { Text("VLESS / VMess / Xray JSON config") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 8
                )
                Button(onClick = {
                    status.value = try {
                        val profile = ConfigParser.parse(config.value, name.value)
                        store.save(profile)
                        store.setActive(profile.id)
                        "Saved: ${profile.name} (${profile.id.take(8)})"
                    } catch (e: Exception) {
                        "Error: ${e.message}"
                    }
                }) {
                    Text("Save & set active")
                }
                if (status.value.isNotBlank()) {
                    Text(status.value, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Integration notes", style = MaterialTheme.typography.titleMedium)
                Text("- Supports Xray JSON, vmess://, and vless:// (VLESS) import via ConfigParser.")
                Text("- Use a libXray/Xray-core AAR for start/stop from V2RayManager.")
                Text("- Route TUN traffic to local SOCKS inbound (10808) via tun2socks bridge.")
            }
        }
    }
}
