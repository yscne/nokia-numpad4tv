#!/bin/bash
set -eu
sdk=${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}
export PATH="$sdk/build-tools/36.0.0:$PATH"
jarfile="$sdk/platforms/android-37.0/android.jar"
b=$(mktemp -d)
mkdir "$b/classes"
aapt2 compile --dir res -o "$b/res.zip"
aapt2 link -I "$jarfile" --manifest AndroidManifest.xml -A assets -o "$b/base.apk" "$b/res.zip"
javac --release 8 -classpath "$jarfile" -d "$b/classes" src/tv/numpad/*.java
d8 --lib "$jarfile" --min-api 21 --output "$b" "$b"/classes/tv/numpad/*.class
(cd "$b"; zip -q base.apk classes.dex)
zipalign -f 4 "$b/base.apk" "$b/aligned.apk"
if [ ! -f local.jks ]; then
  umask 077
  keytool -genkeypair -alias numpad -keystore local.jks -storepass android -keypass android -keyalg RSA -validity 10000 -dname CN=NokiaNumpadTV
fi
apksigner sign --ks local.jks --ks-pass pass:android --out NokiaNumpadTV.apk "$b/aligned.apk"
apksigner verify --verbose NokiaNumpadTV.apk
