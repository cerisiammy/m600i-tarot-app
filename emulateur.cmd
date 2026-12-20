@echo off
setlocal
cd /d "%~dp0tools\KEmulator\kemnnx64" || exit /b 1
start "Tarot" "..\..\jdk8u514-b01\bin\javaw.exe" -Djava.library.path=. -Xmx512M -Dfile.encoding=UTF-8 -jar KEmulator.jar -jar "%~dp0dist\Tarot.jar" -screen 240x320
