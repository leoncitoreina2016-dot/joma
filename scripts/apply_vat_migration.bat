@echo off
REM apply_vat_migration.bat
REM Script para Windows (cmd.exe) que añade columnas vat y total_with_vat a la tabla orders si no existen.
REM Requiere cliente mysql en PATH (cliente MySQL/MariaDB).

echo --------------------------------------------------
echo Aplicar migracion: añadir columnas vat y total_with_vat a orders
echo --------------------------------------------------



















exit /b 0pause
necho --------------------------------------------------
necho Migracion completada. Recomendado: revisar datos y luego rebuild+redeploy backend.
necho Si tu MySQL no admite ADD COLUMN IF NOT EXISTS, el script chequea y evita duplicados usando INFORMATION_SCHEMA.
necho --------------------------------------------------
nif "%TOT_EXISTS%"=="0" (
    echo Añadiendo columna 'total_with_vat'...
    mysql -h %DB_HOST% -P %DB_PORT% -u %DB_USER% -p%DB_PASS% -D %DB_NAME% -e "ALTER TABLE orders ADD COLUMN total_with_vat DOUBLE DEFAULT 0;" || echo Falló añadir 'total_with_vat' (comprueba permisos)
) else (
    echo La columna 'total_with_vat' ya existe; se omitirá.
)if "%VAT_EXISTS%"=="0" (
    echo Añadiendo columna 'vat'...
    mysql -h %DB_HOST% -P %DB_PORT% -u %DB_USER% -p%DB_PASS% -D %DB_NAME% -e "ALTER TABLE orders ADD COLUMN vat DOUBLE DEFAULT 0;" || echo Falló añadir 'vat' (comprueba permisos y versión de MySQL)
) else (
    echo La columna 'vat' ya existe; se omitirá.
)
n:: Añadir columnas si no existen
necho vat_exists=%VAT_EXISTS%  total_with_vat_exists=%TOT_EXISTS%for /f "usebackq tokens=*" %%C in ('mysql -h %DB_HOST% -P %DB_PORT% -u %DB_USER% -p%DB_PASS% -D %DB_NAME% -se "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=\'%DB_NAME%\' AND TABLE_NAME=\'orders\' AND COLUMN_NAME=\'total_with_vat\';"') do set TOT_EXISTS=%%Cfor /f "usebackq tokens=*" %%C in ('mysql -h %DB_HOST% -P %DB_PORT% -u %DB_USER% -p%DB_PASS% -D %DB_NAME% -se "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=\'%DB_NAME%\' AND TABLE_NAME=\'orders\' AND COLUMN_NAME=\'vat\';"') do set VAT_EXISTS=%%C
n:: Comprobar existencia de columna 'vat'
necho Verificando columnas en la base de datos %DB_NAME% en %DB_HOST%:%DB_PORT% ...set /p DB_NAME=Nombre de la base de datos: 
if "%DB_NAME%"=="" (
n	 echo Error: nombre de BD requerido & exit /b 1
)set /p DB_PASS=Contraseña DB (se mostrará al escribir): echo NOTA: por seguridad evita pegar la contraseña en comandos públicos.set /p DB_USER=Usuario DB [root]: 
if "%DB_USER%"=="" set DB_USER=rootset /p DB_PORT=Puerto [3306]: 
if "%DB_PORT%"=="" set DB_PORT=3306set /p DB_HOST=Host de la BD [localhost]: 
if "%DB_HOST%"=="" set DB_HOST=localhost:: Pedir parámetros