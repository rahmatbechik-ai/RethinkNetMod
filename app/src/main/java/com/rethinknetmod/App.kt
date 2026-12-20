package com.rethinknetmod

import android.app.Application
import com.rethinknetmod.core.VpnController

class App : Application() {
    lateinit var vpnController: VpnController
        private set

    override fun onCreate() {
        super.onCreate()
        vpnController = VpnController(this)
    }
}
