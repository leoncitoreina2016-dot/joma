@echo off
REM deploy_with_migration.bat
REM Ejecuta: 1) migración de columnas VAT (interactiva), 2) mvn clean package, 3) redeploy del WAR en Tomcat usando scripts\redeploy_backend.bat
















exit /b 0pause
necho ==================================================
necho Script finalizado. Comprueba el admin en el navegador y los logs de Tomcat.
necho ==================================================if errorlevel 1 (
    echo Redeploy devolvio error. Revisa el script redeploy_backend.bat y los logs de Tomcat.
) else (
    echo Redeploy completado (o iniciado). Revisa logs de Tomcat y la UI.
)call "%~dp0redeploy_backend.bat"
n:: 3) Redeploy usando el script existente
necho Paso 3/3: Redeploy del WAR en Tomcatpopdmvn clean package
nif errorlevel 1 (
    echo Maven build fallo. Revisa la salida y corrige errores antes de redeploy.
    popd
    pause
    exit /b 1
)pushd "%~dp0..\backend" || (echo No se pudo acceder al directorio backend & pause & exit /b 1)
n:: 2) Build con Maven
necho Paso 2/3: Compilando backend con Maven (mvn clean package)if errorlevel 1 (
    echo La migracion devolvio un error o fue cancelada. Revisa la salida arriba. Deseas continuar con build? (S/N)
    set /p CONTINUE_AFTER_MIG= 
    if /i "%CONTINUE_AFTER_MIG%" neq "S" (
        echo Abortando.
        pause
        exit /b 1
    )
)call "%~dp0apply_vat_migration.bat"
n:: 1) Ejecutar script de migración (interactivo)
necho Paso 1/3: Aplicar migración de columnas VAT (script interactivo)
necho Si ya ejecutaste la migración, simplemente confirma los prompts o pulsa Enter para omitir.echo Ejecutando migracion + build + redeploy para PONPAPERConnect
necho ==================================================necho ==================================================