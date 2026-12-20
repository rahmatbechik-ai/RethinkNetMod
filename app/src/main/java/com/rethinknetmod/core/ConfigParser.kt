package com.rethinknetmod.core

import android.net.Uri
import android.util.Base64
import com.rethinknetmod.model.ProxyProfile
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Minimal V2Ray/Xray link/config parser for the scaffold.
 * Supports:
 * - raw JSON (Xray/V2Ray config)
 * - vmess:// (base64 JSON, common v2rayN format)
 * - vless:// (URI format)
 *
 * Extend with trojan/ss parsing as needed.
 */
object ConfigParser {

    fun parse(input: String, nameHint: String? = null): ProxyProfile {
        val trimmed = input.trim()
        return when {
            trimmed.startsWith("{") -> ProxyProfile(
                id = UUID.randomUUID().toString(),
                name = nameHint?.ifBlank { null } ?: "Imported JSON",
                config = normalizeJson(trimmed)
            )
            trimmed.startsWith("vmess://", ignoreCase = true) -> parseVmess(trimmed, nameHint)
            trimmed.startsWith("vless://", ignoreCase = true) -> parseVless(trimmed, nameHint)
            else -> throw IllegalArgumentException("Unsupported config format. Use Xray JSON, vmess://, or vless:// link.")
        }
    }

    private fun parseVmess(link: String, nameHint: String?): ProxyProfile {
        val payload = link.removePrefix("vmess://").trim()
        val decoded = decodeBase64(payload)
        val obj = JSONObject(decoded)

        val address = obj.optString("add")
        val port = obj.optInt("port", 443)
        val id = obj.optString("id")
        val alterId = obj.optInt("aid", 0)
        val security = obj.optString("scy", "auto")
        val net = obj.optString("net", "tcp")
        val host = obj.optString("host", "")
        val path = obj.optString("path", "")
        val tls = obj.optString("tls", "")
        val sni = obj.optString("sni", host)
        val name = nameHint?.ifBlank { null } ?: obj.optString("ps", "VMess")

        require(address.isNotBlank() && id.isNotBlank()) { "Invalid vmess link: missing address or id" }

        val streamSettings = JSONObject().apply {
            put("network", net)
            if (tls.equals("tls", true)) {
                put("security", "tls")
                put("tlsSettings", JSONObject().apply {
                    if (sni.isNotBlank()) put("serverName", sni)
                    put("allowInsecure", false)
                })
            }
            when (net) {
                "ws" -> put("wsSettings", JSONObject().apply {
                    if (path.isNotBlank()) put("path", path)
                    if (host.isNotBlank()) put("headers", JSONObject().put("Host", host))
                })
                "grpc" -> put("grpcSettings", JSONObject().apply {
                    if (path.isNotBlank()) put("serviceName", path)
                })
            }
        }

        val config = JSONObject().apply {
            put("log", JSONObject().put("loglevel", "warning"))
            put("inbounds", JSONArray().put(JSONObject().apply {
                put("listen", "127.0.0.1")
                put("port", 10808)
                put("protocol", "socks")
                put("settings", JSONObject().put("udp", true))
            }))
            put("outbounds", JSONArray().put(JSONObject().apply {
                put("protocol", "vmess")
                put("settings", JSONObject().apply {
                    put("vnext", JSONArray().put(JSONObject().apply {
                        put("address", address)
                        put("port", port)
                        put("users", JSONArray().put(JSONObject().apply {
                            put("id", id)
                            put("alterId", alterId)
                            put("security", security)
                        }))
                    }))
                })
                put("streamSettings", streamSettings)
                put("tag", "proxy")
            }).put(JSONObject().apply {
                put("protocol", "freedom")
                put("tag", "direct")
            }))
            put("routing", JSONObject().apply {
                put("domainStrategy", "AsIs")
                put("rules", JSONArray())
            })
        }

        return ProxyProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            config = config.toString(2)
        )
    }

    private fun normalizeJson(raw: String): String = try {
        JSONObject(raw).toString(2)
    } catch (_: Exception) {
        // Could be JSON with comments/formatting issues; keep as-is for core to validate.
        raw
    }

    private fun parseVless(link: String, nameHint: String?): ProxyProfile {
        val uri = Uri.parse(link)
        val uuid = uri.userInfo ?: throw IllegalArgumentException("Invalid vless link: missing UUID")
        val address = uri.host ?: throw IllegalArgumentException("Invalid vless link: missing host")
        val port = if (uri.port > 0) uri.port else 443
        val name = nameHint?.ifBlank { null } ?: uri.fragment?.let { Uri.decode(it) }?.ifBlank { null } ?: "VLESS"

        val query = uri.queryParameterNames.associateWith { uri.getQueryParameter(it).orEmpty() }
        val security = query["security"] ?: "none"
        val type = query["type"] ?: "tcp"
        val sni = query["sni"] ?: query["host"] ?: ""
        val fp = query["fp"] ?: ""
        val alpn = query["alpn"]?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val path = query["path"] ?: ""
        val host = query["host"] ?: ""
        val serviceName = query["serviceName"] ?: query["path"] ?: ""
        val pbk = query["pbk"] ?: ""
        val sid = query["sid"] ?: ""
        val flow = query["flow"] ?: ""
        val encryption = query["encryption"] ?: "none"
        val headerType = query["headerType"] ?: ""

        val streamSettings = JSONObject().apply {
            put("network", type)
            when (security.lowercase()) {
                "tls" -> {
                    put("security", "tls")
                    put("tlsSettings", JSONObject().apply {
                        if (sni.isNotBlank()) put("serverName", sni)
                        if (fp.isNotBlank()) put("fingerprint", fp)
                        if (alpn.isNotEmpty()) put("alpn", JSONArray(alpn))
                        put("allowInsecure", false)
                    })
                }
                "reality" -> {
                    put("security", "reality")
                    put("realitySettings", JSONObject().apply {
                        if (sni.isNotBlank()) put("serverName", sni)
                        if (fp.isNotBlank()) put("fingerprint", fp)
                        if (pbk.isNotBlank()) put("publicKey", pbk)
                        if (sid.isNotBlank()) put("shortId", sid)
                        // SpiderX optional; leave default
                    })
                }
                else -> put("security", "none")
            }

            when (type) {
                "ws" -> put("wsSettings", JSONObject().apply {
                    if (path.isNotBlank()) put("path", path)
                    if (host.isNotBlank()) put("headers", JSONObject().put("Host", host))
                })
                "grpc" -> put("grpcSettings", JSONObject().apply {
                    if (serviceName.isNotBlank()) put("serviceName", serviceName)
                    put("multiMode", false)
                })
                "tcp" -> if (headerType == "http") {
                    put("tcpSettings", JSONObject().apply {
                        put("header", JSONObject().apply {
                            put("type", "http")
                            if (host.isNotBlank()) put("request", JSONObject().put("headers", JSONObject().put("Host", JSONArray().put(host))))
                        })
                    })
                }
            }
        }

        val config = JSONObject().apply {
            put("log", JSONObject().put("loglevel", "warning"))
            put("inbounds", JSONArray().put(JSONObject().apply {
                put("listen", "127.0.0.1")
                put("port", 10808)
                put("protocol", "socks")
                put("settings", JSONObject().put("udp", true))
                put("sniffing", JSONObject().apply {
                    put("enabled", true)
                    put("destOverride", JSONArray().put("http").put("tls").put("quic"))
                })
            }))
            put("outbounds", JSONArray().put(JSONObject().apply {
                put("protocol", "vless")
                put("settings", JSONObject().apply {
                    put("vnext", JSONArray().put(JSONObject().apply {
                        put("address", address)
                        put("port", port)
                        put("users", JSONArray().put(JSONObject().apply {
                            put("id", uuid)
                            put("encryption", encryption)
                            if (flow.isNotBlank()) put("flow", flow)
                        }))
                    }))
                })
                put("streamSettings", streamSettings)
                put("tag", "proxy")
            }).put(JSONObject().apply {
                put("protocol", "freedom")
                put("tag", "direct")
            }).put(JSONObject().apply {
                put("protocol", "blackhole")
                put("tag", "block")
            }))
            put("routing", JSONObject().apply {
                put("domainStrategy", "AsIs")
                put("rules", JSONArray())
            })
        }

        return ProxyProfile(
            id = UUID.randomUUID().toString(),
            name = name,
            config = config.toString(2)
        )
    }

    private fun normalizeJson(raw: String): String = try {
        JSONObject(raw).toString(2)
    } catch (_: Exception) {
        raw
    }

    private fun decodeBase64(s: String): String {
        val clean = s.replace('-', '+').replace('_', '/').trim()
        val padded = clean + "=".repeat((4 - clean.length % 4) % 4)
        val bytes = Base64.decode(padded, Base64.DEFAULT)
        return String(bytes, Charsets.UTF_8)
    }
}

