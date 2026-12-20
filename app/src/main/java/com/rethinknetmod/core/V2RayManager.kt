package com.rethinknetmod.core

import com.rethinknetmod.model.ProxyProfile

/**
 * NetMod-like V2Ray/Xray integration point.
 *
 * Real implementation options:
 * - Use an Xray/libv2ray AAR (JNI) and feed JSON config
 * - Or bundle a core process/binary (less common on modern Android)
 *
 * Keep start/stop idempotent; VPN service lifecycle owns this.
 */
class V2RayManager {
    @Volatile private var running = false
    @Volatile var activeProfile: ProxyProfile? = null
        private set

    fun start(profile: ProxyProfile): Result<Unit> {
        activeProfile = profile
        // TODO: initialize Xray core with profile.config (JSON)
        // e.g. Libv2ray.startV2Ray(configJson) depending on chosen AAR
        running = true
        return Result.success(Unit)
    }

    fun stop() {
        if (!running) return
        // TODO: Libv2ray.stopV2Ray()
        running = false
    }

    fun isRunning(): Boolean = running
}
