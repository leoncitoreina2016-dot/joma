# Redeploy backend using PowerShell
# Usage: Run as Administrator on the machine where Tomcat is installed.

Param(
  [string]$ProjectDir = 'C:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\backend',
  [string]$TomcatDir = 'C:\apache-tomcat-10',
  [string]$MvnCmd = 'mvn'
)

Write-Host "Building WAR in $ProjectDir ..."
Push-Location $ProjectDir
$rc = & $MvnCmd clean package
if ($LASTEXITCODE -ne 0) {
  Write-Error "Maven build failed. See output above."
  Pop-Location
  exit $LASTEXITCODE
}
Pop-Location

Write-Host "Stopping Tomcat (if running)..."
Start-Process -FilePath (Join-Path $TomcatDir 'bin\shutdown.bat') -Wait
Start-Sleep -Seconds 3

Write-Host "Deploying WAR to Tomcat webapps..."
$srcWar = Join-Path $ProjectDir 'target\ponpaper-backend-1.0-SNAPSHOT.war'
$dstWar = Join-Path $TomcatDir 'webapps\ponpaper-backend-1.0-SNAPSHOT.war'
if (-not (Test-Path $srcWar)) { Write-Error "Cannot find built WAR: $srcWar"; exit 1 }
Copy-Item -Path $srcWar -Destination $dstWar -Force

Write-Host "Starting Tomcat..."
Start-Process -FilePath (Join-Path $TomcatDir 'bin\startup.bat') -Wait
Start-Sleep -Seconds 6

Write-Host "Showing last 200 lines of latest catalina log..."
Get-ChildItem -Path (Join-Path $TomcatDir 'logs') | Sort-Object LastWriteTime -Descending | Select-Object -First 1 | ForEach-Object {
  Write-Host "Log: $($_.FullName)"
  Get-Content -Path $_.FullName -Tail 200
}

Write-Host "Redeploy finished. To see live logs run: cd $TomcatDir\bin; .\catalina.bat run"
