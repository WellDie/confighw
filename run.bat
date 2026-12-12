@echo off
setlocal
chcp 65001 >nul
call "%~dp0build.bat"
if errorlevel 1 exit /b 1
set "HW22_CP=%~dp0build\classes;%~dp0build\antlr-4.13.2-complete.jar"
set "HW22_ENCODING=-Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8"
java %HW22_ENCODING% -cp "%HW22_CP%" ru.mirea.homework22.Main %*
exit /b %errorlevel%
