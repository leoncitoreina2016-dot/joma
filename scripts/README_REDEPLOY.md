# Redeploy scripts

Files added:

- `redeploy_backend.bat` - Windows batch script. Builds the backend (`mvn clean package`), stops Tomcat, copies the WAR to the Tomcat `webapps` folder and starts Tomcat. Shows the latest catalina log tail.
- `redeploy_backend.ps1` - PowerShell equivalent (recommended to run in an elevated PowerShell session).

Usage notes:

1. Update paths at the top of `redeploy_backend.bat` or call `redeploy_backend.ps1` with parameters if your project or Tomcat is in a different location.
2. Open an elevated command prompt (Administrator) or PowerShell.
3. To run batch:

```bat
cd "C:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\scripts"
redeploy_backend.bat
```

4. To run PowerShell (recommended):

```powershell
Set-Location 'C:\Users\jonak\Desktop\ioc\Projecte intermodular\ponpaperconnect\scripts'
.\redeploy_backend.ps1
```

5. If Tomcat is running in another account or different machine you must run these scripts on the machine that hosts Tomcat.

6. If deployment still fails, run Tomcat in foreground to capture live logs:

```bat
cd "C:\apache-tomcat-10\bin"
catalina.bat run
```

Then try loading the app in a browser and copy any stacktrace you see in the console into the issue for analysis.
