#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

OS_NAME="$(uname -s)"
ARCH_NAME="$(uname -m)"
echo "Detecting environment: ${OS_NAME} (${ARCH_NAME})"

find_java() {
    if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/javac" && -x "${JAVA_HOME}/bin/java" ]]; then
        JAVAC_BIN="${JAVA_HOME}/bin/javac"
        JAVA_BIN="${JAVA_HOME}/bin/java"
        return 0
    fi
    if command -v javac >/dev/null 2>&1 && command -v java >/dev/null 2>&1; then
        JAVAC_BIN="$(command -v javac)"
        JAVA_BIN="$(command -v java)"
        return 0
    fi
    if [[ "${OS_NAME}" == "Darwin" ]] && command -v /usr/libexec/java_home >/dev/null 2>&1; then
        local mac_home
        mac_home="$(/usr/libexec/java_home 2>/dev/null || true)"
        if [[ -n "${mac_home}" && -x "${mac_home}/bin/javac" ]]; then
            JAVAC_BIN="${mac_home}/bin/javac"
            JAVA_BIN="${mac_home}/bin/java"
            return 0
        fi
    fi
    return 1
}

find_javafx_sdk() {
    if [[ -n "${JAVAFX_LIB:-}" && -f "${JAVAFX_LIB}/javafx.controls.jar" ]]; then
        echo "${JAVAFX_LIB}"
        return 0
    fi
    if [[ -n "${PATH_TO_FX:-}" && -f "${PATH_TO_FX}/javafx.controls.jar" ]]; then
        echo "${PATH_TO_FX}"
        return 0
    fi
    local candidates=(
        /usr/share/openjfx/lib
        /usr/lib/jvm/openjfx/lib
        /opt/javafx-sdk*/lib
        "$HOME"/javafx-sdk*/lib
        /Library/Java/JavaFX/*/lib
    )
    for dir in "${candidates[@]}"; do
        if [[ -f "${dir}/javafx.controls.jar" ]]; then
            echo "${dir}"
            return 0
        fi
    done
    return 1
}

if ! find_java; then
    echo "Error: JDK (javac/java) not found. Please install JDK 8 (with JavaFX) or JDK 11+ with JavaFX SDK." >&2
    exit 1
fi

VER_STR="$("${JAVA_BIN}" -version 2>&1 | head -n 1 | sed -E 's/.*version "([^"]+)".*/\1/')"
if [[ "${VER_STR}" == 1.* ]]; then
    JAVA_MAJOR="$(echo "${VER_STR}" | cut -d. -f2)"
else
    JAVA_MAJOR="$(echo "${VER_STR}" | cut -d. -f1)"
fi

USE_MODULES=0
JAVAFX_PATH=""
if [[ "${JAVA_MAJOR}" == "8" ]]; then
    JDK_ROOT="$(cd "$(dirname "${JAVA_BIN}")/.." && pwd)"
    if [[ ! -f "${JDK_ROOT}/jre/lib/ext/jfxrt.jar" && ! -f "${JDK_ROOT}/lib/ext/jfxrt.jar" ]]; then
        if JAVAFX_PATH="$(find_javafx_sdk)"; then
            USE_MODULES=1
        fi
    fi
else
    USE_MODULES=1
    if ! JAVAFX_PATH="$(find_javafx_sdk)"; then
        echo "Error: JavaFX SDK not found for JDK ${JAVA_MAJOR}." >&2
        echo "Set JAVAFX_LIB to your JavaFX SDK lib directory or install JDK 8 with bundled JavaFX." >&2
        exit 1
    fi
fi

echo "Using Java ${JAVA_MAJOR}: ${JAVA_BIN}"
if [[ "${USE_MODULES}" == "1" ]]; then
    echo "Using JavaFX SDK: ${JAVAFX_PATH}"
fi

mkdir -p out/images
JAVA_FILES=()
while IFS= read -r file; do
    JAVA_FILES+=("${file}")
done < <(find src -name "*.java")

echo "Compiling CPEmu..."
if [[ "${USE_MODULES}" == "1" ]]; then
    "${JAVAC_BIN}" -encoding UTF-8 --module-path "${JAVAFX_PATH}" --add-modules javafx.controls,javafx.fxml -d out "${JAVA_FILES[@]}"
else
    "${JAVAC_BIN}" -encoding UTF-8 -d out "${JAVA_FILES[@]}"
fi

cp src/*.fxml out/
cp src/*.css out/
cp src/images/*.png out/images/

echo "Starting CPEmu..."
if [[ "${USE_MODULES}" == "1" ]]; then
    exec "${JAVA_BIN}" --module-path "${JAVAFX_PATH}" --add-modules javafx.controls,javafx.fxml -cp out CPEmuApp
else
    exec "${JAVA_BIN}" -cp out CPEmuApp
fi
