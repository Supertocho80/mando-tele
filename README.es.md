# 📺 Mando tele · Mando wifi para teles Vestel

[English](README.md) | Español

![Java](https://img.shields.io/badge/Java-17-orange.svg)
![Android](https://img.shields.io/badge/Android-8%2B-3DDC84.svg?logo=android&logoColor=white)
![License](https://img.shields.io/badge/License-GPL--3.0-blue.svg)

> **Estado: beta / proyecto personal.** Probada en un Pixel 8 Pro con una Telefunken (placa MB130). No todos los botones están verificados, y en otros modelos puede que no funcione.

App de Android para manejar por wifi un televisor con plataforma Vestel (Telefunken, entre otras marcas), pensada para personas mayores: botones grandes y texto claro. Nació porque el mando de la tele de casa iba mal.

---

## ✨ Funciones

- Encendido, volumen, canales, flechas, menú, teletexto y números.
- Abre YouTube y Netflix.
- Las teclas de volumen del móvil controlan la tele.
- Busca la tele en la red local, y la vuelve a buscar si cambia de IP.

## 🚀 Cómo funciona

El televisor expone dos servicios HTTP en la red local:

| Uso | Petición |
|---|---|
| Identificar la tele | `GET :56790/dd.xml` |
| Pulsar un botón | `POST :56789/apps/SmartCenter` con `<remote><key code=1016 /></remote>` |
| Abrir una aplicación (DIAL) | `POST :56789/apps/YouTube` |

```
┌──────────────┐     HTTP por wifi       ┌──────────────┐
│  App Android │ ──────────────────────► │  Tele Vestel │
└──────────────┘                         └──────────────┘
```

Sin servidor y sin ordenador de por medio. El código es una sola `Activity` en Java, sin librerías externas y sin Gradle.

## ⚙️ Configuración

Los ajustes van en un archivo `.env` que `build.sh` lee y convierte en una clase `Config.java`. Los valores quedan fijados al compilar.

```bash
cp .env.example .env
```

| Variable | Descripción | Por defecto |
|---|---|---|
| `TV_IP` | Dirección inicial de la tele. Vacía: se busca sola | vacía |
| `TV_SIGNATURE` | Texto que identifica la tele en `dd.xml` | `_VESTEL` |
| `REMOTE_PORT` | Puerto de botones y aplicaciones | `56789` |
| `INFO_PORT` | Puerto de identificación | `56790` |
| `KEYSTORE` | Almacén de claves para firmar | `~/.android/debug.keystore` |
| `KEY_ALIAS` / `KEYSTORE_PASSWORD` | Credenciales de firma | Valores de depuración de Android |

## 🔧 Compilar e instalar

Requisitos: JDK 17 o posterior, `zip` y el SDK de Android (plataforma 35 y build-tools 36).

```bash
./build.sh
```

```bash
adb install build/mando-tele.apk
```

También puedes descargar la APK ya compilada desde [Releases](https://github.com/Supertocho80/mando-tele/releases/latest).

El móvil debe estar en la misma wifi que la tele.

## 🙏 Créditos

Los códigos de las teclas proceden de [ha-vestel-toshiba-tv](https://github.com/mutlutekir/ha-vestel-toshiba-tv) y [pyvesteltv](https://github.com/T3m3z/pyvesteltv). Desarrollada con ayuda de Claude Code.

No está afiliada a Vestel, Telefunken, YouTube ni Netflix.

## 📄 Licencia

Copyright © 2026 Aleix Daroca. Publicada bajo la [GNU General Public License v3.0](LICENSE).
