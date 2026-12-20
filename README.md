# RethinkNetMod (scaffold)

GitHub repo: https://github.com/rahmatbechik-ai/RethinkNetMod

Android app scaffold that combines:

- **Rethink-style DNS + firewall**: DNS endpoint selection, domain blocking hook, per-app allow/block/bypass rules.
- **NetMod-style proxy/tunnel**: V2Ray/Xray profile model and a manager hook for starting/stopping a core. **VLESS supported** (`vless://` import) plus `vmess://` and raw Xray JSON.

This is a **project skeleton** (not a finished VPN). The main missing piece is the packet bridge between the Android TUN interface and the V2Ray core / DNS engine.

## What was created

- `app/src/main/java/com/rethinknetmod/vpn/RethinkNetVpnService.kt` – VPN service (TUN owner), foreground notification, lifecycle.
- `app/src/main/java/com/rethinknetmod/core/DnsFirewallEngine.kt` – DNS/firewall decision point (blocklists + per-app rules).
- `app/src/main/java/com/rethinknetmod/core/V2RayManager.kt` – V2Ray/Xray start/stop integration point.
- `app/src/main/java/com/rethinknetmod/core/VpnController.kt` – UI-facing controller.
- `app/src/main/java/com/rethinknetmod/ui/*` – Compose UI (Home / Firewall / Proxy tabs).
- `app/src/main/java/com/rethinknetmod/model/*` – `ProxyProfile`, `AppRule` models.

## How the combination should work (architecture)

1. **VpnService (TUN)** owns the virtual interface.
2. **DNS path (Rethink side)**: intercept DNS queries from TUN, apply blocklist/per-app rules in `DnsFirewallEngine`, resolve via DoH/DoT or forward.
3. **Data path (NetMod side)**: forward allowed TCP/UDP flows to V2Ray/Xray (usually via a local SOCKS inbound like `127.0.0.1:10808`).
4. **Per-app control**: use `VpnService.Builder.addAllowedApplication`/`addDisallowedApplication` for simple cases, and/or UID-based rules in the engine for finer control.

## The key integration (TODO)

You must add a **tun2socks/packet-bridge** layer. Common options:

- **Xray tun inbound**: let Xray handle TUN directly (simplest if you use Xray core fully).
- **hev-socks5-tunnel / tun2socks**: TUN packets -> local SOCKS5 (Xray inbound). Good when you want to keep DNS/firewall logic separate.
- **Rethink-style Go pipeline**: port/adapt Rethink's networking stack and set V2Ray as upstream proxy.

Recommended for this combo (v1): run **Xray-core** with a local SOCKS inbound, and use a **tun2socks** bridge to feed it; apply DNS filtering before forwarding.

## Add V2Ray/Xray core

Pick one:

- Add a `libv2ray.aar` / Xray AAR to `app/libs/` and uncomment the `implementation(files("libs/libv2ray.aar"))` line in `app/build.gradle.kts`.
- Or use a maintained Maven/JitPack artifact that provides Xray JNI bindings.

Then implement the TODOs in `V2RayManager.kt` (`start/stop`).

## Build

This scaffold includes Gradle Kotlin DSL files but not the Gradle wrapper JAR. Easiest way:

1. Open the `RethinkNetMod` folder in **Android Studio** (Giraffe+).
2. Let Android Studio generate/sync the Gradle wrapper and download SDK components.
3. Build & run on a device (VPN requires a real device/emulator with VPN support).

Or if you have Gradle installed:

```bash
gradle wrapper
./gradlew assembleDebug
```

## Next steps (recommended order)

1. Add Xray core AAR and make `V2RayManager.start()` actually start a local SOCKS inbound.
2. Add a tun2socks bridge and connect it to the TUN fd from `VpnService.Builder.establish()`.
3. Implement per-app firewall list (query installed apps, store `AppRule`s, enforce).
4. Implement DNS blocklists (Rethink-style lists) in `DnsFirewallEngine`.
5. Add config import (v2ray:// links, QR, subscription) and persistence.

## Notes / limitations

- VPN apps need user permission (`VpnService.prepare`) and a foreground service notification (included).
- `QUERY_ALL_PACKAGES` is declared for firewall app listing; for Play distribution, follow Google policy or use the `QUERY_ALL_PACKAGES` alternatives.
- RethinkDNS and NetMod are different licenses/codebases; when copying code, respect their licenses.
