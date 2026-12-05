@echo off
rem One-command start for Windows: double-click start.bat
rem Finds a JDK 21+ (JAVA_HOME or IntelliJs %%USERPROFILE%%\.jdks), then builds and runs the app.
rem The database (PostgreSQL) is started by the app itself - nothing else to install.
setlocal EnableDelayedExpansion
cd /d "%~dp0"
set "FOUND="
if defined JAVA_HOME call :check "%JAVA_HOME%"
if not defined FOUND for /f "delims=" %%D in ('dir /b /ad /o-n "%USERPROFILE%\.jdks" 2^>nul') do if not defined FOUND call :check "%USERPROFILE%\.jdks\%%D"
if not defined FOUND (
  echo JDK 21 or newer not found. Install one in IntelliJ: File ^> Project Structure ^> SDKs ^> + ^> Download JDK.
  pause
  exit /b 1
)
set "JAVA_HOME=%FOUND%"
set "PATH=%JAVA_HOME%\bin;%PATH%"
echo Using JDK: %JAVA_HOME%
call mvnw.cmd -q spring-boot:run
pause
exit /b

:check
set "C=%~1"
if not exist "%C%\release" exit /b
for /f "tokens=2 delims==" %%V in ('findstr /b "JAVA_VERSION=" "%C%\release"') do set "V=%%~V"
for /f "tokens=1 delims=." %%M in ("!V!") do set "M=%%M"
if !M! GEQ 21 set "FOUND=%C%"
exit /b
