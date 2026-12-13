#!/bin/bash
set -eu
B="${ANDROID_BUILD_TOOLS:?}"
J="${ANDROID_JAR:?}"
mkdir -p build/classes build/dex
python3 panel.py "$@"
"$B/aapt2" compile --dir res -o build/res.zip
"$B/aapt2" link -A build/assets -I "$J" -o build/app.apk --manifest AndroidManifest.xml build/res.zip
javac --release 11 -cp "$J" -d build/classes Main.java
"$B/d8" --min-api 28 --lib "$J" --output build/dex build/classes/pl/pilote/panel/*.class
(cd build/dex && zip -q ../app.apk classes.dex)
"$B/zipalign" -f 4 build/app.apk build/aligned.apk
"$B/apksigner" sign --ks "$KEYFILE" --ks-pass file:"$PASSFILE" --out Pilote.apk build/aligned.apk
"$B/apksigner" verify Pilote.apk
