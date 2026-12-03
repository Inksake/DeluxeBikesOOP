@echo off
REM =====================================================================
REM  Deluxe Bikes - genera el instalador para Windows con jpackage
REM  Requisitos: JDK 21 (con jpackage) y WiX Toolset (jpackage lo usa para crear el .exe).
REM  Uso: doble clic o ejecutar desde cmd. El instalador queda en target\instalador
REM =====================================================================
setlocal
cd /d "%~dp0.."

where jpackage >nul 2>nul
if errorlevel 1 goto sinjpackage

echo [1/3] Compilando y copiando dependencias a target\libs ...
where mvn >nul 2>nul
if errorlevel 1 goto sinmaven
call mvn -q clean package -DskipTests
if errorlevel 1 goto error
goto empaquetar

:sinmaven
echo No se encontro "mvn" en el PATH. Se usara lo que ya exista en target\ (ejecuta antes Maven - package desde IntelliJ).
if not exist target\libs goto errormaven

:empaquetar
echo [2/3] Preparando la carpeta de entrada de jpackage ...
copy /Y target\deluxebikes-1.0.jar target\libs\ >nul
if errorlevel 1 goto error

echo [3/3] Generando el instalador (jpackage) ...
REM  --win-per-user-install: se instala en %LOCALAPPDATA%, carpeta donde el usuario SI puede escribir;
REM  ahi quedan deluxebikes.db y la carpeta media, y persisten al cerrar y volver a abrir la aplicacion.
REM  --main-class Launcher: evita el aviso de "modulos" de JavaFX al iniciar.
jpackage --type exe ^
  --name DeluxeBikes ^
  --app-version 1.0 ^
  --vendor "Deluxe Bikes" ^
  --description "Deluxe Bikes - Registro de bicicletas" ^
  --input target\libs ^
  --main-jar deluxebikes-1.0.jar ^
  --main-class cl.duoc.tallerbicicletas.Launcher ^
  --dest target\instalador ^
  --win-per-user-install ^
  --win-menu ^
  --win-menu-group "Deluxe Bikes" ^
  --win-shortcut ^
  --win-dir-chooser ^
  --java-options "-Dfile.encoding=UTF-8"
if errorlevel 1 goto error

echo.
echo Listo. Instalador generado en: %CD%\target\instalador
goto fin

:sinjpackage
echo No se encontro "jpackage". Instala el JDK 21 y agrega su carpeta bin al PATH.
goto error
:errormaven
echo No existe target\libs. Ejecuta primero Maven - package.
goto error
:error
echo.
echo El proceso termino con errores.
exit /b 1
:fin
endlocal
