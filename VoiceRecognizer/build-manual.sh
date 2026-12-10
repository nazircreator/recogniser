#!/bin/bash
set -e

SDK=/home/sasebro/Android/Sdk
BT=$SDK/build-tools/36.0.0
PLATFORM=$SDK/platforms/android-37.0
PROJECT=/home/sasebro/Программирование/javas/VoiceRecognizer
OUT=$PROJECT/build/manual
GEN=$OUT/gen

rm -rf $OUT
mkdir -p $OUT/dex $OUT/obj $GEN

$BT/aapt package -f -m \
  -J $GEN \
  -M $PROJECT/app/src/main/AndroidManifest.xml \
  -S $PROJECT/app/src/main/res \
  -I $PLATFORM/android.jar

javac -source 11 -target 11 \
  -cp $PLATFORM/android.jar \
  -d $OUT/obj \
  -sourcepath $PROJECT/app/src/main/java:$GEN \
  $PROJECT/app/src/main/java/com/voicerecognizer/MainActivity.java

if ls $GEN/com/voicerecognizer/*.java 2>/dev/null; then
  javac -source 11 -target 11 \
    -cp $PLATFORM/android.jar \
    -d $OUT/obj \
    $GEN/com/voicerecognizer/*.java
fi

$BT/d8 \
  --lib $PLATFORM/android.jar \
  --output $OUT/dex \
  $(find $OUT/obj -name "*.class")

$BT/aapt package -f \
  -M $PROJECT/app/src/main/AndroidManifest.xml \
  -S $PROJECT/app/src/main/res \
  -I $PLATFORM/android.jar \
  -F $OUT/resource.apk

cd $OUT/dex
$BT/aapt add $OUT/resource.apk classes.dex
cd $PROJECT

$BT/zipalign -f 4 $OUT/resource.apk $OUT/aligned.apk

KEYSTORE=$OUT/debug.keystore
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkey -v -keystore $KEYSTORE \
    -alias androiddebugkey -keyalg RSA -keysize 2048 \
    -validity 10000 \
    -storepass android -keypass android \
    -dname "CN=Android Debug,O=Android,C=US" 2>/dev/null
fi

$BT/apksigner sign \
  --ks $KEYSTORE \
  --ks-key-alias androiddebugkey \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out $OUT/VoiceRecognizer.apk \
  $OUT/aligned.apk
