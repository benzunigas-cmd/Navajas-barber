@echo off
REM Genera el instalador de Windows en instalador\salida
REM Necesita: JDK 17 o superior (jpackage), Maven y WiX Toolset 3 en el PATH.
cd /d "%~dp0\.."
call mvn clean package
if errorlevel 1 goto :error
jpackage --type exe --name "Navajas Barbershop" --icon instalador\navajas.ico --app-version 1.0.0 ^
  --input target\app --main-jar navajas-barbershop-1.0.0.jar ^
  --main-class cl.navajas.barbershop.Launcher ^
  --dest instalador\salida --win-shortcut --win-menu --win-dir-chooser
if errorlevel 1 goto :error
echo Instalador creado en instalador\salida
pause
exit /b 0
:error
echo Hubo un error. Revisa los mensajes de arriba.
pause
exit /b 1
