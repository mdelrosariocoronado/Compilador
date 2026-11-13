#!/bin/bash

echo "[1/3] Ensamblando salidas/programa.asm..."
wine ~/.wine/drive_c/masm32/bin/ml.exe /c /coff /I "C:\masm32\include" salidas/programa.asm

if [ $? -eq 0 ]; then
    echo "[2/3] Enlazando programa.obj..."
    wine ~/.wine/drive_c/masm32/bin/link.exe /SUBSYSTEM:CONSOLE /LIBPATH:"C:\masm32\lib" programa.obj
    
    echo "--------------------------------------"
    echo "[OK] Ejecutando programa.exe:"
    echo "--------------------------------------"
    wine programa.exe
else
    echo "[ERROR] Falló el ensamblado."
fi