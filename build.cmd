@echo off
setlocal
cd /d "%~dp0"
set "J=tools\jdk8u514-b01\bin"
set "C=tools\cldcapi11-2.0.4.jar"
set "M=tools\midpapi20-2.0.4.jar"
if not exist build mkdir build
if not exist dist mkdir dist
"%J%\javac" -encoding UTF-8 -source 1.3 -target 1.1 -bootclasspath "%C%;%M%" -classpath "%C%;%M%" -d build src\*.java || exit /b 1
"%J%\jar" cfM build\raw.jar -C build Tarot.class -C build Boot.class -C build Home.class -C build Picker.class -C build Themes.class -C build Ornament.class -C build Tarot$1.class -C build Tarot$2.class -C build Deck.class -C build Cards.class -C build Reading.class -C build Moon.class -C build Moon$Pulse.class -C build Sparkle.class -C build Glitter.class -C build Music.class -C build Track.class -C build Levels.class -C build Book.class -C build Book$Entry.class -C build Almanac.class -C build Deal.class -C build Deal$1.class -C build Desk.class -C build ProfileField.class -C build Sheet.class -C build Layout.class -C build Spread.class || exit /b 1
"%J%\java" -jar tools\proguard-base-6.2.2.jar -injars build/raw.jar -outjars build/checked.jar -libraryjars %C% -libraryjars %M% -microedition -dontshrink -dontoptimize -dontobfuscate || exit /b 1
"%J%\javac" -encoding UTF-8 -cp build -d build pack\Pack.java || exit /b 1
"%J%\java" -cp build Pack || exit /b 1
copy /y build\package.jar dist\Tarot.jar >nul || exit /b 1
type manifest.txt >dist\Tarot.jad
echo MIDlet-Jar-URL: Tarot.jar>>dist\Tarot.jad
for %%F in (dist\Tarot.jar) do echo MIDlet-Jar-Size: %%~zF>>dist\Tarot.jad


copy /y build\lite.jar dist\Tarot-Lite.jar >nul || exit /b 1
type manifest.txt >dist\Tarot-Lite.jad
echo MIDlet-Jar-URL: Tarot-Lite.jar>>dist\Tarot-Lite.jad
for %%F in (dist\Tarot-Lite.jar) do echo MIDlet-Jar-Size: %%~zF>>dist\Tarot-Lite.jad

