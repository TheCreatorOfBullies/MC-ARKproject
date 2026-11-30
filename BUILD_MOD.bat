@echo off
chcp 65001 >nul
title ARKCraft 1.20.1 Forge — Сборка готового .jar мода
echo ============================================================
echo   ARKCraft: Survival Evolved x Minecraft Java 1.20.1 (Forge)
echo   Автоматическая сборка готового мода (.jar)
echo ============================================================
echo.
echo [1/2] Запускаем Gradle Wrapper (если Java 17 нет, Gradle скачает её сам)...
call gradlew.bat build --no-configuration-cache
if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ОШИБКА] Сборка завершилась с ошибкой. Скопируй текст выше и скинь в чат агенту!
    pause
    exit /b %ERRORLEVEL%
)

if not exist "READY_MOD_JAR" mkdir "READY_MOD_JAR"
copy /Y "build\libs\arkcraft-1.0.0.jar" "READY_MOD_JAR\arkcraft-1.0.0.jar" >nul

echo.
echo ============================================================
echo   [ГОТОВО!] Твой мод собран и лежит здесь:
echo   READY_MOD_JAR\arkcraft-1.0.0.jar
echo.
echo   Скопируй этот файл в папку .minecraft\mods (Forge 1.20.1)
echo ============================================================
pause
