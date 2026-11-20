# Compilador — Grupo 05

## Integrantes del grupo
*  María Del Rosario Coronado
*   Brisa Fernandez Lema
*  Benjamín Knudsen

---

## Requisitos previos
* **Java:** JDK/JRE 11 o superior instalado (`java` disponible en el `PATH`).
* **MASM32:** instalado en la ruta estándar `C:\masm32`.

---

## 1. Ejecución del compilador

Desde una terminal ubicada en la raíz del proyecto (`Compilador/`), ejecutar:

```bash
java -jar Compilador.jar <ruta/al/archivo_fuente.txt>
```

**Ejemplo:**
```bash
java -jar Compilador.jar tests/test_entrega/21.txt
```

> En Windows pueden usarse indistintamente barras `/` o `\`.

El compilador realiza el análisis léxico, sintáctico y semántico, construye el AST y genera el código Assembler para MASM32. Además de imprimir los resultados y la Tabla de Símbolos en consola, guarda los archivos de salida en la carpeta `salidas/`:

| Archivo | Contenido |
| :--- | :--- |
| `salidas/programa.asm` | Código Assembler MASM32 generado *(solo si no hubo errores)* |
| `salidas/arbol_sintactico.txt` | Árbol Sintáctico (AST) del programa y sus funciones |
| `salidas/fuente_numerado.txt` | Código fuente de entrada numerado por línea |
| `salidas/tokens_leidos.txt` | Secuencia de tokens reconocidos por el analizador léxico |
| `salidas/errores_lexicos.txt` | Errores y advertencias léxicas *(si se detectan)* |
| `salidas/errores_sintacticos.txt` | Errores sintácticos |
| `salidas/errores_semanticos.txt` | Errores semánticos |

> **Nota:** Si el archivo fuente contiene errores léxicos, sintácticos o semánticos, no se genera código objeto y `salidas/programa.asm` conservará el archivo correspondiente a la última compilación exitosa.

---

## 2. Ensamblado y ejecución del código Assembler (`salidas/programa.asm`)

El archivo `.asm` generado incluye rutas explícitas a `C:\masm32\include\` y `C:\masm32\lib\`, por lo que puede ensamblarse y enlazarse directamente sin configuración adicional siempre que MASM32 esté instalado en `C:\masm32`.

### Opción A — Desde MASM32 (`qeditor`, interfaz gráfica)
1. Abrir **qeditor** (`C:\masm32\qeditor.exe`).
2. Abrir `salidas\programa.asm` (**File → Open**).
3. En el menú superior, seleccionar **Project → Console Build All** (o **Project → Console Assemble & Link**) para ensamblar y enlazar `programa.exe`.
4. Seleccionar **Project → Run Program** para ejecutarlo.

> **Nota sobre la ventana de consola:** Al tratarse de una aplicación de consola, Windows cierra la ventana automáticamente ni bien finaliza `ExitProcess`. Para leer la salida completa sin que se cierre la ventana, puede ejecutarse `salidas\programa.exe` desde una terminal (`cmd` / PowerShell) o utilizar el script `run_asm.bat` (Opción B).

### Opción B — Script automático en Windows (`run_asm.bat`)
Hacer **doble clic** en `run_asm.bat` (en la raíz del proyecto) o ejecutarlo desde una terminal:

```bat
run_asm.bat
```

Este script ensambla `salidas\programa.asm`, enlaza `programa.obj`, ejecuta `programa.exe` y mantiene la consola pausada al finalizar para visualizar tanto la salida como el código de retorno (funciona incluso si el proyecto se encuentra en una ruta con espacios).

### Opción C — En Linux (con Wine)
Desde la raíz del proyecto, ejecutar:

```bash
bash run_asm.sh
```

---

## 3. Casos de prueba incluidos

La carpeta `tests/test_entrega/` contiene la batería de 52 casos de prueba de entrega (`1.txt` hasta `52.txt`), listos para ejecutarse con:

```bash
java -jar Compilador.jar tests/test_entrega/<numero>.txt
```

---

## 4. Scripts de automatización disponibles

### Windows
* **`run_asm.bat`**: Ensambla `salidas\programa.asm`, enlaza con MASM32 (`C:\masm32`), ejecuta `programa.exe` y pausa la consola al final.

### Linux (`.sh`)
* **`build.sh`**: Regenera el parser con BYACC/J, compila los archivos Java en `bin/` y ejecuta el compilador sobre el archivo fuente indicado:
  ```bash
  bash build.sh tests/test_entrega/21.txt
  ```
* **`run_asm.sh`**: Ensambla `salidas/programa.asm`, enlaza y ejecuta `programa.exe` mediante Wine y MASM32:
  ```bash
  bash run_asm.sh
  ```
* **`run_tests.sh`**: Ejecuta en lote la batería completa `tests/test_entrega/1.txt` a `52.txt`. Por cada test que compila sin errores, ensambla y corre el ejecutable automáticamente, pausando con `Enter` entre pruebas y mostrando un resumen final:
  ```bash
  bash run_tests.sh
  ```

---

## 5. Configuración de MASM32 en Linux (opcional, con Wine)

1. **Instalar Wine y utilitarios:**
   ```bash
   sudo apt update
   sudo apt install wine unzip
   ```
2. **Inicializar Wine** (si es la primera vez):
   ```bash
   wineboot -u
   ```
3. **Instalar el SDK de MASM32** (descargado de [masm32.com](https://www.masm32.com/download.htm) o provisto por la cátedra) en la unidad virtual `C:\`:
   ```text
   ~/.wine/drive_c/masm32
   ```
4. **Verificar que existan los binarios:**
   ```bash
   ls ~/.wine/drive_c/masm32/bin/ml.exe
   ls ~/.wine/drive_c/masm32/bin/link.exe
   ```
