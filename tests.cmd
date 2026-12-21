@echo off
setlocal
cd /d "%~dp0"
set "J=tools\jdk8u514-b01\bin"
"%J%\javac" -encoding UTF-8 -cp dist\Tarot.jar -d build tests\Test.java || exit /b 1
"%J%\java" -cp "dist\Tarot.jar;build" Test || exit /b 1
if not exist build\touch mkdir build\touch
set "CP=tools\midpapi20-2.0.4.jar;dist\Tarot.jar"
"%J%\javac" -encoding UTF-8 -cp "%CP%" -d build\touch tests\Touch.java src\Reading.java src\Moon.java src\Glitter.java src\Deal.java src\Layout.java src\Ornament.java src\Themes.java src\ProfileField.java || exit /b 1
"%J%\java" -cp "build\touch;%CP%" Touch || exit /b 1
if not exist build\audio mkdir build\audio
"%J%\javac" -encoding UTF-8 -cp "%CP%" -d build\audio tests\AudioTest.java src\Music.java || exit /b 1
"%J%\java" -cp "build\audio;%CP%" AudioTest || exit /b 1
"%J%\javac" -encoding UTF-8 -cp "%CP%" -d build\audio tests\LevelsTest.java src\Levels.java || exit /b 1
"%J%\java" -cp "build\audio;%CP%" LevelsTest || exit /b 1
if not exist build\journal mkdir build\journal
"%J%\javac" -encoding UTF-8 -cp "%CP%" -d build\journal tests\JournalTest.java src\Book.java || exit /b 1
for %%N in (Tarot Tarot-Lite) do "%J%\java" -cp "build\journal;dist\%%N.jar;%M%" JournalTest %%N || exit /b 1
