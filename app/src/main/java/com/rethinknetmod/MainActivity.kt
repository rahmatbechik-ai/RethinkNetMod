package com.rethinknetmod

import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.rethinknetmod.ui.HomeScreen

class MainActivity : ComponentActivity() {

    private val vpnPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            // If granted, start VPN. If denied, UI should reflect disconnected state.
            if (result.resultCode == RESULT_OK) {
                app().vpnController.start()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    HomeScreen(
                        onConnect = { requestVpnAndConnect() },
                        onDisconnect = { app().vpnController.stop() }
                    )
                }
            }
        }
    }

    private fun requestVpnAndConnect() {
        val prepare = VpnService.prepare(this)
        if (prepare != null) {
            vpnPermissionLauncher.launch(prepare)
        } else {
            app().vpnController.start()
        }
    }

    private fun app(): App = application as App
}
