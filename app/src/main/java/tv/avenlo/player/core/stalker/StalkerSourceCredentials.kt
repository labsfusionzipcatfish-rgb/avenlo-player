package tv.avenlo.player.core.stalker

import tv.avenlo.player.core.database.entity.SourceEntity

/** One authoritative mapping so every sync/playback re-auth path carries the same device identity. */
internal fun SourceEntity.stalkerCredentials(canonicalMac: String): StalkerCredentials = StalkerCredentials(
    sourceId = id,
    portalUrl = url,
    mac = canonicalMac,
    userAgent = userAgent,
    deviceIdentity = StalkerDeviceIdentity(
        serialNumber = stalkerSerialNumber,
        deviceId = stalkerDeviceId,
        deviceId2 = stalkerDeviceId2,
        signature = stalkerSignature,
    ),
)
