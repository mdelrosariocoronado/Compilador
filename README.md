
# COMPILADOR GRUPO 5

**Requisito:** Requiere Java 11 o superior instalado.

---

## Ejecución Directa Universal (Windows / Linux / macOS)
Desde la terminal o consola en la carpeta del proyecto, se puede ejecutar el archivo JAR directamente en cualquier sistema operativo:
        java -jar Compilador.jar tests/test_gramatica_casos_validos.txt

(En Windows se pueden utilizar tanto barras normales / como invertidas \).


## Ejecución mediante Scripts Auxiliares

### Linux / macOS:
Abrir la terminal en la carpeta raíz del proyecto y ejecutar:
```bash
./compilador tests/test_gramatica_casos_validos.txt
```
Windows (CMD / PowerShell):

Abrir la consola en la carpeta raíz del proyecto y ejecutar:
```
compilador.bat tests\test_gramatica_casos_validos.txt
```
(Nota en Windows: Si se utiliza PowerShell y no reconoce el comando, ejecutar anteponiendo .\: .\compilador.bat tests\test_gramatica_casos_validos.txt)



