# Build notes

The v1.1.0 APK uses this Java source and binary manifest generator. Build dependencies are Java 17, Python 3, an Android SDK platform `android.jar`, the legacy Xposed API 82 compile-time stub (`xposed.jar`), Android D8, and Android SDK `apksigner`. Do not package the Xposed API stub into the APK.

From the repo root, with `ANDROID_JAR` and `XPOSED_JAR` pointing to the stub files and `d8` and `apksigner` on PATH:

```sh
mkdir -p build/classes build/dex
python3 manifest.py
javac --release 8 -encoding UTF-8 -cp "$ANDROID_JAR:$XPOSED_JAR" \
  -d build/classes src/cn/dafeiyu/levi120/RefreshHook.java
jar cf build/hook.jar -C build/classes .
d8 --min-api 23 --lib "$ANDROID_JAR" --classpath "$XPOSED_JAR" \
  --output build/dex build/hook.jar
python3 - <<'PY'
import zipfile
with zipfile.ZipFile('build/unsigned.apk', 'w', zipfile.ZIP_DEFLATED) as z:
    z.write('AndroidManifest.xml', 'AndroidManifest.xml')
    z.write('build/dex/classes.dex', 'classes.dex')
    z.write('assets/xposed_init', 'assets/xposed_init')
PY
apksigner sign --ks /path/to/your-keystore --out build/Minecraft120Hz.apk build/unsigned.apk
apksigner verify --verbose build/Minecraft120Hz.apk
```

Self-built APKs signed by a different key cannot update the published APK in place. No private keys or credentials are included in the repository.
