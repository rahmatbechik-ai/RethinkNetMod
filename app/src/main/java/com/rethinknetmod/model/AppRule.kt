package com.rethinknetmod.model

/**
 * Per-app firewall rule (Rethink-like side).
 */
data class AppRule(
    val packageName: String,
    val uid: Int,
    val label: String,
    val allowed: Boolean = true,
    val bypassProxy: Boolean = false, // route direct instead of through V2Ray
    val blockMeteredOnly: Boolean = false
)
