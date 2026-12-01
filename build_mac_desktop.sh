#!/usr/bin/env bash
set -euo pipefail

echo "============================================================"
echo "  MC-ARKproject (ARKCraft 1.20.1 Forge) — Сборка для macOS"
echo "============================================================"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Поиск установленной Java 17+ на macOS (без всплывающих окон macOS)
check_jdk_dir() {
    local dir="$1"
    if [ -n "$dir" ] && [ -x "$dir/bin/javac" ] && [ -x "$dir/bin/java" ]; then
        local ver
        ver="$("$dir/bin/javac" -version 2>&1 | awk '{print $2}' | cut -d. -f1)"
        if [ -n "$ver" ] && [ "$ver" -ge 17 ] 2>/dev/null; then
            echo "$dir"
            return 0
        fi
    fi
    return 1
}

FOUND_JAVA_HOME=""

# 1. Текущий JAVA_HOME
if [ -n "${JAVA_HOME:-}" ]; then
    FOUND_JAVA_HOME="$(check_jdk_dir "$JAVA_HOME" || true)"
fi

# 2. Системный локатор macOS (/usr/libexec/java_home)
if [ -z "$FOUND_JAVA_HOME" ] && [ -x /usr/libexec/java_home ]; then
    SYS_JH="$(/usr/libexec/java_home -v 17+ 2>/dev/null || true)"
    if [ -n "$SYS_JH" ]; then
        FOUND_JAVA_HOME="$(check_jdk_dir "$SYS_JH" || true)"
    fi
fi

# 3. Homebrew (Apple Silicon M1/M2/M3/M4 и Intel) + кэш портативной JDK
if [ -z "$FOUND_JAVA_HOME" ]; then
    for candidate in \
        /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
        /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
        /opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home \
        /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
        /usr/local/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
        /usr/local/opt/openjdk/libexec/openjdk.jdk/Contents/Home \
        "$HOME/Library/Application Support/minecraft/runtime/java-runtime-gamma/mac-os-arm64/java-runtime-gamma/jre.bundle/Contents/Home" \
        "$HOME/Library/Application Support/minecraft/runtime/java-runtime-gamma/mac-os/java-runtime-gamma/jre.bundle/Contents/Home" \
        "$HOME/.arkcraft-jdk17/Contents/Home"
    do
        FOUND_JAVA_HOME="$(check_jdk_dir "$candidate" || true)"
        if [ -n "$FOUND_JAVA_HOME" ]; then
            break
        fi
    done
fi

# 4. Если Java 17+ на Маке ещё нет — скачиваем портативный Temurin JDK 17 автоматически (без sudo)
if [ -z "$FOUND_JAVA_HOME" ]; then
    ARCH="$(uname -m)"
    if [ "$ARCH" = "arm64" ]; then
        ADOPTIUM_ARCH="aarch64"
    else
        ADOPTIUM_ARCH="x64"
    fi
    echo "[1/3] На Маке не найдена JDK 17+. Скачиваю портативную OpenJDK 17 ($ADOPTIUM_ARCH)..."
    JDK_CACHE="$HOME/.arkcraft-jdk17"
    rm -rf "$JDK_CACHE"
    mkdir -p "$JDK_CACHE"
    curl -fL "https://api.adoptium.net/v3/binary/latest/17/ga/mac/${ADOPTIUM_ARCH}/jdk/hotspot/normal/eclipse" \
        | tar -xz -C "$JDK_CACHE" --strip-components=1
    FOUND_JAVA_HOME="$JDK_CACHE/Contents/Home"
fi

export JAVA_HOME="$FOUND_JAVA_HOME"
export PATH="$JAVA_HOME/bin:$PATH"
echo "[OK] Используется Java: $("$JAVA_HOME/bin/java" -version 2>&1 | head -n 1)"

echo "[2/3] Запускаю сборку мода через ForgeGradle (первый запуск может занять 2–4 минуты)..."
chmod +x ./gradlew
./gradlew build --no-configuration-cache

echo "[3/3] Копирую готовый мод на Рабочий стол..."
mkdir -p "$HOME/Desktop"
cp -f build/libs/arkcraft-1.0.0.jar "$HOME/Desktop/arkcraft-1.0.0.jar"

echo ""
echo "============================================================"
echo "  ГОТОВО! Мод лежит на Рабочем столе:"
echo "  $HOME/Desktop/arkcraft-1.0.0.jar"
echo ""
echo "  Папка модов Minecraft на macOS:"
echo "  ~/Library/Application Support/minecraft/mods/"
echo "============================================================"
