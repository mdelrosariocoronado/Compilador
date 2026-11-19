#!/bin/bash
# Pipeline interactivo: compila cada test, ensambla y ejecuta el .asm si se generó.
# Presioná Enter para pasar al siguiente test.

cd "$(dirname "$0")"

ASM_FILE="salidas/programa.asm"
TOTAL=52
PASSED=0
FAILED=0
ASM_OK=0
ASM_FAIL=0

for i in $(seq 1 $TOTAL); do
    FILE="tests/test_entrega/${i}.txt"

    if [ ! -f "$FILE" ]; then
        echo "[SKIP] $FILE no existe"
        continue
    fi

    echo ""
    echo "========================================"
    echo "  TEST $i / $TOTAL  —  $FILE"
    echo "========================================"

    # Borrar .asm anterior para detectar si se genera uno nuevo
    rm -f "$ASM_FILE"

    java -cp bin parser.Main "$FILE" 2>&1

    EXIT_CODE=$?
    if [ $EXIT_CODE -eq 0 ]; then
        ((PASSED++))
    else
        ((FAILED++))
        echo "[FAIL] Test $i terminó con código $EXIT_CODE"
    fi

    # Si se generó .asm, ensamblar, linkear y ejecutar
    if [ -f "$ASM_FILE" ]; then
        echo ""
        echo "---- ENSAMBLADO y EJECUCIÓN (test $i) ----"

        wine ~/.wine/drive_c/masm32/bin/ml.exe /c /coff /I "C:\\masm32\\include" "$ASM_FILE" 2>&1

        if [ $? -eq 0 ]; then
            wine ~/.wine/drive_c/masm32/bin/link.exe /SUBSYSTEM:CONSOLE /LIBPATH:"C:\\masm32\\lib" programa.obj 2>&1

            if [ $? -eq 0 ]; then
                echo "--------------------------------------"
                echo "[OK] Ejecutando programa.exe:"
                echo "--------------------------------------"
                wine programa.exe 2>&1
                ((ASM_OK++))
            else
                echo "[ERROR] Falló el linkeo (test $i)"
                ((ASM_FAIL++))
            fi
        else
            echo "[ERROR] Falló el ensamblado (test $i)"
            ((ASM_FAIL++))
        fi
    else
        echo "[INFO] No se generó .asm para test $i (errores en compilación)"
    fi

    if [ $i -lt $TOTAL ]; then
        echo ""
        echo "--- Presioná Enter para continuar al test $((i+1)) (o Ctrl+C para salir) ---"
        read
    fi
done

echo ""
echo "========================================"
echo "  RESUMEN"
echo "  Compilación:  $PASSED/$TOTAL pasaron, $FAILED fallaron"
echo "  Ensamblado:   $ASM_OK ok, $ASM_FAIL fallaron"
echo "========================================"
