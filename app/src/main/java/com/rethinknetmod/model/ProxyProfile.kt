package com.rethinknetmod.model

/**
 * Represents a proxy/tunnel profile (NetMod-like side).
 * For v1 we target V2Ray/Xray JSON configs.
 */
data class ProxyProfile(
    val id: String,
    val name: String,
    val type: ProxyType = ProxyType.V2RAY,
    val config: String, // raw JSON (V2Ray/Xray) or profile payload
    val enabled: Boolean = true
)

enum class ProxyType {
    V2RAY,
    // Future: SSH, OPENVPN, WIREGUARD
}
