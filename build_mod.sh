#!/usr/bin/env bash
set -e
echo "============================================================"
echo "  ARKCraft: Survival Evolved x Minecraft Java 1.20.1 (Forge)"
echo "  Автоматическая сборка готового мода (.jar)"
echo "============================================================"
./gradlew build --no-configuration-cache
mkdir -p READY_MOD_JAR
cp -f build/libs/arkcraft-1.0.0.jar READY_MOD_JAR/arkcraft-1.0.0.jar
echo ""
echo "[ГОТОВО!] Файл мода: READY_MOD_JAR/arkcraft-1.0.0.jar"
