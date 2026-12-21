@echo off
setlocal
cd /d "%~dp0.."
set "T=tools"
set "J=%T%\jdk8u514-b01\bin"
set "C=%T%\cldcapi11-2.0.4.jar"
set "M=%T%\midpapi20-2.0.4.jar"
if not exist build mkdir build
if not exist dist mkdir dist
"%J%\javac" -source 1.3 -target 1.1 -bootclasspath "%C%;%M%" -d build probe\Repere.java || exit /b 1
"%J%\jar" cfm build\probe.jar probe\manifest.txt -C build Repere.class || exit /b 1
"%J%\java" -jar "%T%\proguard-base-6.2.2.jar" -injars build/probe.jar -outjars dist/Repere.jar -libraryjars %C% -libraryjars %M% -microedition -dontshrink -dontoptimize -dontobfuscate || exit /b 1
findstr /r "." probe\manifest.txt >dist\Repere.jad
echo MIDlet-Jar-URL: Repere.jar>>dist\Repere.jad
for %%F in (dist\Repere.jar) do echo MIDlet-Jar-Size: %%~zF>>dist\Repere.jad
