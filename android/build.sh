#!/bin/sh
# Ubuntu/Debian: sudo apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-17-jdk-headless
set -e
cd "$(dirname "$0")"
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf obj && mkdir obj
javac -nowarn -source 7 -target 7 -bootclasspath $J -d obj src/MainActivity.java
dalvik-exchange --dex --output=classes.dex obj
aapt package -f -M AndroidManifest.xml -S res -A assets -I $J -F u.apk
aapt add u.apk classes.dex
zipalign -f 4 u.apk a.apk
: "${KEYSTORE:?Set KEYSTORE to the path of your own keystore}"
apksigner sign --ks "$KEYSTORE" --out Bloomwise.apk a.apk   # asks for your password
echo "Built Bloomwise.apk"
