@echo off
cd /d "%~dp0"
where javaw >nul 2>nul && (start "" javaw -jar EmergencyRoom.jar & exit /b)
if exist "%JAVA_HOME%\bin\javaw.exe" (start "" "%JAVA_HOME%\bin\javaw.exe" -jar EmergencyRoom.jar & exit /b)
echo Java was not found. Please install Java 17 or newer.
pause
