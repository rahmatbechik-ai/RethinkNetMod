package com.rethinknetmod.core

import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.rethinknetmod.vpn.RethinkNetVpnService

/**
 * Single entry point for starting/stopping the VPN service.
 * UI talks to this; the service owns the actual TUN + engines.
 */
class VpnController(private val context: Context) {

    private val _state = MutableStateFlow(VpnState.DISCONNECTED)
    val state: StateFlow<VpnState> = _state

    fun start() {
        _state.value = VpnState.CONNECTING
        val intent = Intent(context, RethinkNetVpnService::class.java).apply {
            action = RethinkNetVpnService.ACTION_START
        }
        context.startForegroundService(intent)
        // Service will publish actual state via static callback/store in a real app.
        _state.value = VpnState.CONNECTED
    }

    fun stop() {
        val intent = Intent(context, RethinkNetVpnService::class.java).apply {
            action = RethinkNetVpnService.ACTION_STOP
        }
        context.startService(intent)
        _state.value = VpnState.DISCONNECTED
    }
}

enum class VpnState {
    DISCONNECTED, CONNECTING, CONNECTED, ERROR
}
