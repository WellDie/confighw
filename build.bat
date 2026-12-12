@echo off
setlocal
pushd "%~dp0"
call :build %*
set "HW22_EXIT=%errorlevel%"
popd
exit /b %HW22_EXIT%

:build
if not exist build\generated mkdir build\generated
if not exist build\classes mkdir build\classes
set "HW22_JAR=build\antlr-4.13.2-complete.jar"
set "HW22_SHA=EAE2DFA119A64327444672AFF63E9EC35A20180DC5B8090B7A6AB85125DF4D76"
if not exist "%HW22_JAR%" (
    call :download
    if errorlevel 1 exit /b 1
) else (
    call :verify
    if errorlevel 1 exit /b 1
)

java -jar "%HW22_JAR%" -Werror -visitor -no-listener -package ru.mirea.homework22 ^
    -Xexact-output-dir -o build\generated src\main\antlr\Config.g4
if errorlevel 1 exit /b 1
(
    for %%F in (src\main\java\ru\mirea\homework22\*.java) do echo %%F
    for %%F in (build\generated\*.java) do echo %%F
    if /i "%~1"=="test" for %%F in (tests\*.java) do echo %%F
) > build\sources.txt
javac --release 17 -encoding UTF-8 -cp "%HW22_JAR%" -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
if /i not "%~1"=="test" exit /b 0
set "HW22_ENCODING=-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8"
java %HW22_ENCODING% -cp "build\classes;%HW22_JAR%" ru.mirea.homework22.TestSuite
exit /b %errorlevel%

:download
setlocal
set "HW22_ORIGINAL=%HW22_JAR%"
set "HW22_JAR=%HW22_ORIGINAL%.%RANDOM%.tmp"
curl.exe -fsSL "https://www.antlr.org/download/antlr-4.13.2-complete.jar" -o "%HW22_JAR%"
if errorlevel 1 goto failed
call :verify
if errorlevel 1 goto failed
move /y "%HW22_JAR%" "%HW22_ORIGINAL%" >nul
if errorlevel 1 goto failed
exit /b 0

:failed
if exist "%HW22_JAR%" del /q "%HW22_JAR%"
exit /b 1

:verify
certutil.exe -hashfile "%HW22_JAR%" SHA256 | findstr.exe /i /x /c:"%HW22_SHA%" >nul
if not errorlevel 1 exit /b 0
echo ANTLR checksum verification failed: %HW22_JAR% 1>&2
exit /b 1
