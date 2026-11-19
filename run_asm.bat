@echo off
cd /d "%~dp0"

set MASM_PATH=C:\masm32

if not exist "%MASM_PATH%\bin\ml.exe" (
    echo [ERROR] No se encontro MASM32 en %MASM_PATH%.
    pause
    exit /b 1
)

echo [1/3] Ensamblando salidas\programa.asm...
"%MASM_PATH%\bin\ml.exe" /c /coff /I"%MASM_PATH%\include" salidas\programa.asm
if errorlevel 1 (
    echo [ERROR] Fallo el ensamblado.
    pause
    exit /b 1
)

echo [2/3] Enlazando programa.obj...
"%MASM_PATH%\bin\link.exe" /SUBSYSTEM:CONSOLE /OPT:NOREF /LIBPATH:"%MASM_PATH%\lib" programa.obj
if errorlevel 1 (
    echo [ERROR] Fallo el enlazado.
    pause
    exit /b 1
)

echo --------------------------------------
echo [3/3] Ejecutando programa.exe:
echo --------------------------------------
programa.exe
echo.
echo [FIN] Codigo de salida: %ERRORLEVEL%
pause
