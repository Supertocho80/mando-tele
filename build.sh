#!/usr/bin/env bash
# Compila y firma mando-tele.apk sin Gradle. Necesita JDK 17+, zip y el SDK de Android.
set -euo pipefail
cd "$(dirname "$0")"

# Configuración: .env (si existe) y, para lo que falte, los valores de .env.example.
set -a
source ./.env.example
if [ -f .env ]; then source ./.env; fi
set +a
SDK="${ANDROID_HOME:-$HOME/Android/Sdk}"
BT="$SDK/build-tools/${BUILD_TOOLS:-36.0.0}"
JAR="$SDK/platforms/android-35/android.jar"
KEYSTORE="${KEYSTORE:-$HOME/.android/debug.keystore}"
export KEYSTORE_PASSWORD

[[ "$TV_IP" =~ ^[0-9.]*$ ]] || { echo "TV_IP no válida" >&2; exit 1; }
[[ "$TV_SIGNATURE" =~ ^[A-Za-z0-9_.-]+$ ]] || { echo "TV_SIGNATURE no válida" >&2; exit 1; }
[[ "$REMOTE_PORT" =~ ^[0-9]+$ && "$INFO_PORT" =~ ^[0-9]+$ ]] || { echo "Puerto no válido" >&2; exit 1; }

rm -rf build && mkdir -p build/classes build/dex build/gen
cat > build/gen/Config.java <<JAVA
package es.mando.tele;

// Generado por build.sh a partir de .env. No editar.
final class Config {
    static final String TV_IP = "$TV_IP";
    static final String TV_SIGNATURE = "$TV_SIGNATURE";
    static final int REMOTE_PORT = $REMOTE_PORT;
    static final int INFO_PORT = $INFO_PORT;
}
JAVA
"$BT/aapt2" compile --dir res -o build/res.zip
"$BT/aapt2" link -o build/base.apk -I "$JAR" --manifest AndroidManifest.xml build/res.zip
javac --release 17 -classpath "$JAR" -d build/classes src/es/mando/tele/Main.java build/gen/Config.java
"$BT/d8" --release --min-api 26 --lib "$JAR" --output build/dex build/classes/es/mando/tele/*.class
(cd build/dex && zip -q ../base.apk classes.dex)
"$BT/zipalign" -f 4 build/base.apk build/aligned.apk

if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkeypair -keystore "$KEYSTORE" -alias "$KEY_ALIAS" \
    -storepass:env KEYSTORE_PASSWORD -keypass:env KEYSTORE_PASSWORD -dname CN=Android -keyalg RSA -validity 10000
fi
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" --ks-pass env:KEYSTORE_PASSWORD --out build/mando-tele.apk build/aligned.apk
echo "Listo: build/mando-tele.apk"
