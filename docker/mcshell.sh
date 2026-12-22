#!/bin/bash

GRADLE_VER="${DEFAULT_GRADLE:-8.10}"
JAVA_VER="${DEFAULT_JAVA:-21}"
WORKDIR="/workspace/src"

mkdir -p "$WORKDIR" /workspace/out

if [ -f /workspace/mod.zip ]; then
  unzip -qo /workspace/mod.zip -d "$WORKDIR"
fi

echo "=== MC Mod Compiler Shell ==="
echo "Loader: ${MC_LOADER} | MC: ${MC_VERSION}"
echo "Default Gradle: ${GRADLE_VER} | Default JDK: ${JAVA_VER}"
echo "Commands: wget -install gradle <ver> | jdk <ver> | build | help | exit"
echo ""

while true; do
  read -r -p "$: " CMD ARGS

  case "$CMD" in
    wget)
      if [[ "$ARGS" == -install\ gradle* ]]; then
        VER=$(echo "$ARGS" | awk '{print $3}')
        VER=${VER:-$GRADLE_VER}
        echo "Downloading Gradle ${VER}..."
        if wget -q --show-progress "https://services.gradle.org/distributions/gradle-${VER}-bin.zip" -O /tmp/gradle.zip; then
          rm -rf /opt/gradle/*
          unzip -qo /tmp/gradle.zip -d /opt/gradle
          rm -f /tmp/gradle.zip
          GRADLE_HOME=$(find /opt/gradle -maxdepth 1 -type d -name "gradle-*" | head -n 1)
          export PATH="${GRADLE_HOME}/bin:$PATH"
          GRADLE_VER="$VER"
          sed "s/{VERSION}/${VER}/g" /opt/mc-shell/banners/gradle.tfc
        else
          echo "Failed to download Gradle ${VER}."
        fi
      else
        echo "Usage: wget -install gradle <version>"
      fi
      ;;

    jdk|java)
      VER="$ARGS"
      VER=${VER:-$JAVA_VER}
      JAVA_VER="$VER"
      sed "s/{VERSION}/${VER}/g" /opt/mc-shell/banners/java.tfc
      echo "Active JDK target set to Java ${VER} (Maven Central ready)."
      ;;

    build)
      echo "Using Maven Central (https://repo.maven.apache.org/maven2/)..."
      cd "$WORKDIR" || continue
      if [ -f ./gradlew ]; then
        chmod +x ./gradlew
        ./gradlew build --init-script /opt/mc-shell/init.gradle --no-daemon
      else
        gradle build --init-script /opt/mc-shell/init.gradle --no-daemon
      fi

      find "$WORKDIR/build/libs" -maxdepth 1 -name "*.jar" \
        ! -name "*-sources.jar" ! -name "*-dev.jar" \
        -exec cp {} /workspace/out/ \; 2>/dev/null

      if ls /workspace/out/*.jar >/dev/null 2>&1; then
        echo "__BUILD_DONE__:success"
      else
        echo "Build finished, but no compiled .jar was found in build/libs."
      fi
      ;;

    help)
      echo "Available commands:"
      echo "  wget -install gradle <ver>  - Download & extract Gradle"
      echo "  jdk <ver>                   - Select JDK banner & version"
      echo "  build                       - Compile mod .zip to .jar via Maven Central"
      echo "  exit                        - Close shell session"
      ;;

    exit)
      echo "Closing shell..."
      break
      ;;

    "")
      ;;

    *)
      eval "$CMD $ARGS"
      ;;
  esac
done
