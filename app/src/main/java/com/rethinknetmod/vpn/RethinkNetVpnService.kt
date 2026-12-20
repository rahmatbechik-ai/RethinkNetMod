package com.rethinknetmod.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import com.rethinknetmod.MainActivity
import com.rethinknetmod.R
import com.rethinknetmod.core.DnsFirewallEngine
import com.rethinknetmod.core.V2RayManager
import com.rethinknetmod.data.ProfileStore
import com.rethinknetmod.model.ProxyProfile
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The heart of the combined app.
 *
 * Design (v1):
 * - Establish a TUN interface via VpnService.Builder
 * - DNS/firewall decisions go through [DnsFirewallEngine] (Rethink side)
 * - Outbound tunnel/proxy goes through [V2RayManager] (NetMod/V2Ray side)
 *
 * IMPORTANT: Real packet forwarding requires a tun2socks/packet-bridge layer
 * (e.g. hev-socks5-tunnel, tun2socks, or Xray's tun inbound integration).
 * This scaffold wires lifecycle and structure; the TODO marks the bridge point.
 */
class RethinkNetVpnService : VpnService() {

    private var tunInterface: ParcelFileDescriptor? = null
    private val running = AtomicBoolean(false)
    private val dnsEngine = DnsFirewallEngine()
    private val v2ray = V2RayManager()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVpn()
                return START_NOT_STICKY
            }
            else -> {
                startVpn()
                return START_STICKY
            }
        }
    }

    private fun startVpn() {
        if (!running.compareAndSet(false, true)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, buildNotification("Connecting..."), ServiceInfo.FOREGROUND_SERVICE_TYPE_MANIFEST)
        } else {
            startForeground(NOTIF_ID, buildNotification("Connecting..."))
        }

        // 1) Start V2Ray/Xray core with active profile (supports VLESS/VMess/JSON).
        val store = ProfileStore(this)
        val profile = store.active() ?: ProxyProfile(
            id = "demo",
            name = "Demo (direct)",
            config = DEMO_V2RAY_CONFIG
        )
        val result = v2ray.start(profile)
        if (result.isFailure) {
            updateNotification("Error: ${result.exceptionOrNull()?.message ?: "V2Ray core not integrated"}")
        }

        // 2) Build TUN interface.
        val builder = Builder()
            .setSession("RethinkNetMod")
            .addAddress("10.0.0.2", 32)
            .addDnsServer("1.1.1.1")
            .addRoute("0.0.0.0", 0)
            // .addDisallowedApplication(packageName) // avoid looping our own app
            .setBlocking(true)

        try {
            builder.addDisallowedApplication(packageName)
        } catch (_: Exception) {
            // ignore on older/edge cases
        }

        tunInterface = builder.establish()
        updateNotification("Connected (DNS+Firewall + V2Ray)")

        // 3) TODO: bridge TUN <-> DNS engine <-> V2Ray
        // Options:
        // - Run a tun2socks that points to Xray's local socks inbound
        // - Use Xray tun inbound directly and let Xray own the TUN
        // - Port Rethink's Go-brave/tun2socks pipeline and add proxy upstream
        //
        // This is the main integration work. Keep this service as the owner.
    }

    private fun stopVpn() {
        running.set(false)
        v2ray.stop()
        try { tunInterface?.close() } catch (_: Exception) {}
        tunInterface = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    private fun buildNotification(text: String): Notification {
        val mgr = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "VPN", NotificationManager.IMPORTANCE_LOW)
            mgr.createNotificationChannel(ch)
        }
        val pending = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val mgr = getSystemService(NotificationManager::class.java)
        mgr.notify(NOTIF_ID, buildNotification(text))
    }

    companion object {
        const val ACTION_START = "com.rethinknetmod.action.START"
        const val ACTION_STOP = "com.rethinknetmod.action.STOP"
        private const val CHANNEL_ID = "rethinknetmod_vpn"
        private const val NOTIF_ID = 1

        // Minimal placeholder; replace with a real V2Ray/Xray config.
        private const val DEMO_V2RAY_CONFIG = """
        {
          "log": { "loglevel": "warning" },
          "inbounds": [
            { "port": 10808, "listen": "127.0.0.1", "protocol": "socks", "settings": { "udp": true } }
          ],
          "outbounds": [
            { "protocol": "freedom", "tag": "direct" }
          ]
        }
        """
    }
}
