# COMPILADOR GRUPO 5

## Integrantes del grupo
*   María Del Rosario Coronado
*   Brisa Fernandez Lema
*   Benjamín Knudsen

---

## Requisitos previos
* **Java:** Requiere Java 11 o superior instalado.
* **MASM32:**  instalado directamente en la raíz (C:\masm32).

---

### Como utilizar MASM32 en Linux

1. **Instalar Wine y utilitarios:**
   ```bash
   sudo apt update
   sudo apt install wine unzip
   ```
2. **Instalar MASM32 dentro del prefijo de Wine:**
   * Inicializar Wine (si es la primera vez):
     ```bash
     wineboot -u
     ```
   * Instalar el SDK de MASM32 (descargado de [masm32.com](https://www.masm32.com/download.htm) o provisto por la cátedra) en la unidad virtual `C:\`:
     ```text
     ~/.wine/drive_c/masm32
     ```
   * Verificar que existan los binarios:
     ```bash
     ls ~/.wine/drive_c/masm32/bin/ml.exe
     ls ~/.wine/drive_c/masm32/bin/link.exe
     ```

---

## Ejecución Directa Universal (Windows / Linux / macOS)
### Ejecucion del compilador
Para que el compilador realice el Análisis Léxico, Sintáctico, Semántico (AST) y la Generación de Código, generando como salida el archivo en lenguaje ensamblador. Se deben seguir los siguientes pasos:

* Desde la terminal o consola ubicada en la carpeta del proyecto, ejecutar:
  ```text
     java -jar Compilador.jar tests/nombre_test.txt
  ```        
  Resultado: Se imprimira en la terminal o consola los errores encontrados, y la generación del AST.

  _Nota: En Windows se pueden utilizar tanto barras normales / como invertidas \._


### Ejecucion del codigo generado:
Para ejecutar el código generado por el compilador se debera correr el archivo .asm desde la interfaz grafica de MASM32.

* Abrir el entorno **qeditor** de MASM32

* Abrir el archivo `.asm` generado por el compilador.

* Ir al menú superior Project $\rightarrow$ Console Build All .
* Ir al menú Project $\rightarrow$ Run Program para ejecutar la aplicación en consola.

Linux: Una alternativa mas sencilla, si ya tenemos instalado wine y MASM32, es desde la terminal ubicada en la raiz del proyecto es correr el siguiente Script.
```bash
bash run_asm.sh
```

_NOTA: Si la compilacion arrojó errores, no se produce la generacion de codigo, por lo que el archivo .asm conservara la ultima compilacion exitosa._

## Scripts Disponibles para Linux (`.sh`)

El proyecto cuenta con tres scripts de automatización en la raíz:

### 1. `build.sh` — Compilación integral del programa fuente
**Propósito:** Es el pipeline principal del compilador. Toma un archivo fuente, genera el parser, compila el código Java y ejecuta las etapas de análisis léxico, sintáctico, semántico, AST y generación de Assembler.


**Modo de uso:**
```bash
bash build.sh ruta/al/archivo_fuente.txt
```
*Ejemplo:*
```bash
bash build.sh tests/test_entrega/21.txt
```

---

### 2. `run_asm.sh` — Ensamblado, Enlace y Ejecución del Assembler
**Propósito:** Toma el código Assembler generado previamente por el compilador en `salidas/programa.asm`, lo traduce a código máquina, genera el ejecutable `.exe` y lo corre en la consola.

**Modo de uso:**
```bash
bash run_asm.sh
```

---

### 3. `run_tests.sh` — Suite interactiva de pruebas de entrega
**Propósito:** Ejecuta en lote la batería completa de tests de entrega (`tests/test_entrega/1.txt` hasta `52.txt`). 

**Comportamiento:**
* Para cada test, corre la compilación.
* Si el test compila con éxito y genera código en `salidas/programa.asm`, ejecuta automáticamente el ciclo de ensamblado, linkeo y ejecución con MASM32.
* Pausa interactivamente entre tests pidiendo presionar `[Enter]` para avanzar al siguiente o `[Ctrl+C]` para salir.
* Al finalizar muestra un resumen con la cantidad de tests aprobados/fallados tanto en compilación como en ejecución Assembler.

**Modo de uso:**
```bash
bash run_tests.sh
```
