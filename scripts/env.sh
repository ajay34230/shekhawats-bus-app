# BusFleet Pro build environment (no root required)
export TC="$HOME/toolchain"
export JAVA_HOME="$(find "$TC" -maxdepth 1 -type d -name 'jdk-17*' | head -1)"
export ANDROID_HOME="$TC/android-sdk"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$TC/gradle-8.9/bin:$PATH"
