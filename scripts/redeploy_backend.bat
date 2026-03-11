@echo off
REM Redeploy script: build backend WAR with Maven and redeploy to Tomcat
REM Usage: run this from an elevated cmd.exe (Administrator) on the machine where Tomcat is installed.

SETLOCAL
:: Adjust these paths if your workspace is in a different location
set "PROJECT_DIR=C:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\backend"
set "TOMCAT_DIR=C:\apache-tomcat-10"
set "MVN_CMD=mvn"

echo Building WAR in %PROJECT_DIR% ...
pushd "%PROJECT_DIR%"
%MVN_CMD% clean package
if errorlevel 1 (
  echo Maven build failed. Check Maven output above.
  popd
  pause
  exit /b 1
)
popd

echo Stopping Tomcat (if running)...
"%TOMCAT_DIR%\bin\shutdown.bat"
timeout /t 3 /nobreak >nul

echo Deploying WAR to Tomcat webapps ...
set "SRC_WAR=%PROJECT_DIR%\target\ponpaper-backend-1.0-SNAPSHOT.war"
set "DST_WAR=%TOMCAT_DIR%\webapps\ponpaper-backend-1.0-SNAPSHOT.war"

if not exist "%SRC_WAR%" (
  echo Cannot find built WAR: %SRC_WAR%
  pause
  exit /b 1
)

copy /Y "%SRC_WAR%" "%DST_WAR%"

echo Starting Tomcat...
"%TOMCAT_DIR%\bin\startup.bat"

echo Waiting a few seconds for Tomcat to initialize...
timeout /t 6 /nobreak >nul

echo Showing last 200 lines of newest catalina log (PowerShell must be available)...
powershell -NoProfile -Command "Get-ChildItem -Path '%TOMCAT_DIR%\\logs' | Sort-Object LastWriteTime -Descending | Select-Object -First 1 | ForEach-Object { Write-Host 'LOG:' $_.FullName; Get-Content -Path $_.FullName -Tail 200 }"

echo Redeploy finished. If the app still fails, run catalina.bat run to see live logs:
echo   cd "%TOMCAT_DIR%\bin" && catalina.bat run

pause
ENDLOCAL
