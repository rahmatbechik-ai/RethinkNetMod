package com.rethinknetmod.core

import com.rethinknetmod.model.AppRule
import java.util.concurrent.ConcurrentHashMap

/**
 * Rethink-style DNS + firewall decision point.
 *
 * Real implementation options:
 * - Embed Rethink's DNS engine (Intra/Go-based) via AAR/JNI
 * - Or implement a local DNS resolver + blocklist matcher
 *
 * This scaffold keeps the interface clear so the VPN service can consult it.
 */
class DnsFirewallEngine {

    private val rulesByUid = ConcurrentHashMap<Int, AppRule>()
    @Volatile var dnsEndpoint: String = "https://cloudflare-dns.com/dns-query" // default DoH
    @Volatile var blockAds: Boolean = true
    @Volatile var blockTrackers: Boolean = true

    fun setRule(rule: AppRule) {
        rulesByUid[rule.uid] = rule
    }

    fun isUidAllowed(uid: Int): Boolean = rulesByUid[uid]?.allowed ?: true

    fun shouldBypassProxy(uid: Int): Boolean = rulesByUid[uid]?.bypassProxy ?: false

    /**
     * Return true if the domain should be blocked by DNS/firewall policy.
     * Hook blocklists (Rethink-style) here.
     */
    fun shouldBlockDomain(domain: String, uid: Int?): Boolean {
        if (uid != null && !isUidAllowed(uid)) return true
        val d = domain.lowercase()
        // TODO: replace with real blocklist lookup (local DB / bloom filter / trie).
        if (blockAds && d.contains("doubleclick")) return true
        if (blockTrackers && d.contains("tracker")) return true
        return false
    }
}
