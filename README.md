# 📺 Mando tele · Wi-Fi TV remote for Vestel TVs

English | [Español](README.es.md)

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Android](https://img.shields.io/badge/Android-8%2B-3DDC84.svg?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-GPL--3.0-blue.svg)

> **Status: beta / personal project.** Tested on a Pixel 8 Pro with a Telefunken TV (MB130 board). Not every button is verified, and other models may not work.

Android app that controls a Vestel-based television (Telefunken, among other brands) over Wi-Fi, designed for older people: big buttons and plain labels. It started because the remote of the TV at home barely worked.

The app's interface is in Spanish.

---

## ✨ Features

- Power, volume, channels, arrows, menu, teletext and number keys.
- Opens YouTube and Netflix.
- The phone's volume buttons control the TV.
- Finds the TV on the local network, and searches again if its IP changes.

## 🚀 How it works

The TV exposes two HTTP services on the local network:

| Purpose | Request |
|---|---|
| Identify the TV | `GET :56790/dd.xml` |
| Press a button | `POST :56789/apps/SmartCenter` with `<remote><key code=1016 /></remote>` |
| Open an app (DIAL) | `POST :56789/apps/YouTube` |

```
┌──────────────┐     HTTP over Wi-Fi     ┌──────────────┐
│  Android app │ ──────────────────────► │  Vestel TV   │
└──────────────┘                         └──────────────┘
```

No server and no computer in between. The code is a single Java `Activity` with no external libraries and no Gradle.

## ⚙️ Configuration

Settings live in a `.env` file that `build.sh` reads and turns into a `Config.java` class. Values are fixed at build time.

```bash
cp .env.example .env
```

| Variable | Description | Default |
|---|---|---|
| `TV_IP` | Initial TV address. Empty means search for it | empty |
| `TV_SIGNATURE` | Text that identifies the TV in `dd.xml` | `_VESTEL` |
| `REMOTE_PORT` | Port for buttons and apps | `56789` |
| `INFO_PORT` | Port for identification | `56790` |
| `KEYSTORE` | Signing keystore | `~/.android/debug.keystore` |
| `KEY_ALIAS` / `KEYSTORE_PASSWORD` | Signing credentials | Android debug values |

## 🔧 Build and install

Requirements: JDK 17 or later, `zip`, and the Android SDK (platform 35 and build-tools 36).

```bash
./build.sh
```

```bash
adb install build/mando-tele.apk
```

You can also download the ready-made APK from [Releases](https://github.com/Supertocho80/mando-tele/releases/latest).

The phone must be on the same Wi-Fi network as the TV.

## 🙏 Credits

Key codes come from [ha-vestel-toshiba-tv](https://github.com/mutlutekir/ha-vestel-toshiba-tv) and [pyvesteltv](https://github.com/T3m3z/pyvesteltv). Developed with help from Claude Code.

Not affiliated with Vestel, Telefunken, YouTube or Netflix.

## 📄 License

Copyright © 2026 Aleix Daroca. Released under the [GNU General Public License v3.0](LICENSE).
