# Avenlo Player

The Avenlo IPTV player for Android TV, Google TV, Fire TV and Android phones.
Bring your own Xtream Codes, M3U or Stalker login. The app includes no channels or content.

## Download

Every push to `main` builds an APK under **Actions → Android CI → latest run → Artifacts**.
Pushing a tag like `v1.0.0` publishes a GitHub Release with `Avenlo.apk`, and installed apps
update themselves from these releases.

## Signing

Without signing secrets, CI produces a debug-signed APK for testing. For customer releases add
these repository secrets so every build is signed with the same Avenlo key:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## License and credit

Avenlo Player is a modified version of [OwnTV](https://github.com/ahXN00/OwnTV)
© 2026 Ashiq Hasan, released under the GNU GPL v3. This modified version is also GPLv3;
see [LICENSE](LICENSE). Changes from upstream: Avenlo name, package ID (`tv.avenlo.player`),
logo, icons, colours, About screen and update source.
