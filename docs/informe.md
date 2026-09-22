# Informe Técnico del Compilador: Arquitectura, Decisiones de Implementación y Pipeline

**Proyecto:** Compilador (Etapas: Análisis Léxico y Sintáctico)  
**Lenguaje de Implementación:** Java (JDK 11+)  
**Herramientas Auxiliares:** BYACC/J (Berkeley Yacc para Java), Wine, Bash  

---

## 1. Visión General y Propósito del Proyecto

El objetivo de este proyecto es el diseño e implementación de un compilador completo para un lenguaje de programación de alto nivel específico, estructurado por fases modulares e independientes pero estrictamente acopladas a través de interfaces bien definidas.

El proyecto abarca actualmente:
1. **Analizador Léxico (Lexer):** Motor de reconocimiento de tokens basado en un **Autómata Finito Determinista (AFD)** implementado mediante una arquitectura dirigida por tablas (Matriz de Transiciones y Matriz de Acciones Semánticas).
2. **Analizador Sintáctico (Parser):** Analizador sintáctico ascendente **LALR(1)** generado con **BYACC/J**, que actúa como consumidor y director del flujo de compilación.
3. **Estructuras de Datos Auxiliares Globales:** Tabla de Símbolos (`SymbolTable`) y Tabla de Palabras Reservadas (`TPR`).
4. **Manejo Integral de Errores:** Detección, registro y emisión de errores y advertencias (*warnings*) léxicos y sintácticos, con mecanismos automáticos de recuperación y corrección léxica.

---

## 2. Decisiones de Implementación Críticas

A continuación se fundamentan las principales decisiones técnicas tomadas durante el desarrollo, respondiendo a criterios de eficiencia de CPU, uso racional de memoria, modularidad y robustez:

### 2.1. `PushbackReader`: Gestión de Lookahead sin Carga Completa en Memoria
* **Problema que resuelve:** En un autómata léxico, el reconocimiento de múltiples tokens requiere "mirar hacia adelante" (*lookahead*). Por ejemplo, al leer los dígitos de una constante entera `123+`, el carácter `+` no forma parte del número, pero su lectura es la única forma de determinar que la constante concluyó. Dicho carácter debe ser devuelto al flujo para que sea procesado como el siguiente token (el operador `+`).
* **Justificación técnica:**
  - **Eficiencia de Memoria (Streaming):** A diferencia de enfoques ingenuos que cargan todo el archivo fuente en memoria mediante un `String` gigante o un arreglo de bytes, `PushbackReader` procesa el archivo carácter a carácter mediante un búfer interno de bajo consumo, admitiendo archivos de código fuente de cualquier tamaño sin riesgo de `OutOfMemoryError`.
  - **Simplificación del Lookahead:** Proporciona el método `unread(int c) / unread(char[] cbuf)`. Esto desacopla al autómata de la manipulación manual de índices, punteros o buffers circulares complejos.
  - **Dimensión del búfer:** Se configuró un búfer de retroceso de 5 posiciones (`new PushbackReader(reader, 5)`), garantizando margen suficiente para devoluciones complejas durante recuperaciones de errores léxicos.

### 2.2. `StringBuilder`: Buffer Dinámico de Acumulación de Lexemas
* **Problema que resuelve:** Durante el recorrido de un token por los estados del autómata, se acumulan caracteres continuamente en el lexema actual.
* **Justificación técnica:**
  - **Evitación del Garbage Collector (GC):** En Java, la clase `String` es inmutable; cada concatenación (`str += c`) reserva un nuevo bloque en el Heap y genera objetos descartables. En una compilación real con decenas de miles de caracteres, esto causaría constante presión sobre el Garbage Collector y degradación del rendimiento.
  - **Reutilización y asignación cero:** Con `StringBuilder`, la acumulación de caracteres se realiza en un búfer contiguo mutable. Entre tokens, se ejecuta `lexemeBuffer.setLength(0)`, limpiando el búfer en tiempo constante $O(1)$ sin liberar ni volver a reservar memoria.
  - **Operaciones de corrección in-place:** Facilita la inserción o truncamiento de texto (usado en acciones como `AS_TRUNCATE` y `ASErr4`).

### 2.3. Clasificación de Caracteres en $O(1)$ mediante Arreglo Directo (`CharacterClassifier`)
* **Problema que resuelve:** La matriz de transiciones requiere mapear un carácter físico leíble (de 8 bits ASCII) a una de las 29 columnas conceptuales del autómata.
* **Justificación técnica:**
  - Se descartó el uso de cadenas largas de `if-else` o sentencias `switch` voluminosas.
  - Se implementó un arreglo plano `int[] ASCII_MAP = new int[256]` inicializado estáticamente una única vez en un bloque `static`.
  - La consulta `getCharColumn(char charRead)` se resuelve en una única operación de indexación $O(1)$ en memoria caché:
    ```java
    if (charRead < 256) return ASCII_MAP[charRead];
    return INVALID;
    ```

### 2.4. Desacoplamiento Matriz de Estados y Acciones Semánticas
* **Arquitectura de dos matrices ortogonales:**
  1. `TransitionMatrix`: Controla pura y exclusivamente los cambios de estado (`currentState x charColumn -> nextState`).
  2. `SemanticActionsMatrix`: Contiene las referencias polimórficas a las acciones a ejecutar (`currentState x charColumn -> SemanticAction`).
* **Beneficios:**
  - Claridad conceptual: el autómata no mezcla la lógica de control con los efectos colaterales (acumular caracteres, emitir tokens, insertar en TS).
  - Facilidad de mantenimiento y prueba unitaria.

### 2.5. Patrón Command y Composición de Acciones Semánticas (`@FunctionalInterface`)
* La interfaz `SemanticAction` expone el contrato:
  ```java
  @FunctionalInterface
  public interface SemanticAction {
      Token doSemanticActions(char c, Lexer lexer);
  }
  ```
* **Composición y Reutilización:** Las acciones complejas no duplican código, sino que delegan en acciones atómicas preexistentes. Por ejemplo:
  - `AS_ID_OR_TPR` invoca internamente `AS_UNREAD`, `AS_TPR_TOKEN`, `AS_TRUNCATE` y `AS_SAVE_TS`.
  - `ASErr3` (recuperación de sufijo numérico) inserta los caracteres faltantes y delega en `AS_CHECK_US` (AS5).
  - `ASErr4` (corrección de flotantes mal formados) reescribe el lexema y delega en `AS_CHECK_DF` (AS6).

### 2.6. Inmutabilidad en la Tabla de Palabras Reservadas (`TPR`)
* Se utiliza `Map.ofEntries(...)` (disponible desde Java 9+), generando un mapa inmutable.
* Previene modificaciones accidentales en tiempo de ejecución.
* Las consultas utilizan `palabrasReservadas.getOrDefault(lexeme.toUpperCase(), -1)` y `isPR(lexeme)`, normalizando a mayúsculas para un control uniforme.

### 2.7. Tabla de Símbolos Dinámica con Manejo de Referencias y Atributos
* Implementada con `HashMap<String, SymbolTableEntry>`.
* Permite $O(1)$ en inserción y búsqueda promedio.
* Cuenta con soporte para contador de referencias (`refCount`): permite saber cuántas veces se utiliza un identificador o constante.
* Soporta atributos dinámicos (`Map<String, Object> attributes`), preparados para el análisis de tipos y generación de código intermedio.
* Resuelve el conflicto de constantes negativas en el Parser: si una constante se usó primero como positiva y luego como negativa, el Parser reubica la entrada o ajusta su `refCount` a través de `negativeRangeCheck`.

---

## 3. Estructuras de Datos Utilizadas

| Estructura de Datos | Clase / Componente | Propósito Técnico | Complejidad Temporal |
| :--- | :--- | :--- | :--- |
| `int[17][29]` | `TransitionMatrix` | Matriz de adyacencia del AFD para determinar el siguiente estado del lexer. | $O(1)$ |
| `SemanticAction[17][29]` | `SemanticActionsMatrix` | Matriz de punteros a instancias de acciones semánticas por par `(estado, columna)`. | $O(1)$ |
| `int[256]` | `CharacterClassifier` | Tabla de dispersión directa indexada por código ASCII del carácter leído. | $O(1)$ |
| `PushbackReader` | `Lexer` | Flujo de caracteres con búfer de retroceso para lookahead no destructivo. | $O(1)$ |
| `StringBuilder` | `Lexer` | Búfer dinámico contiguo mutable para almacenar y manipular el lexema en curso. | $O(1)$ amortizado |
| `Map<String, Integer>` | `TPR` | Diccionario inmutable de palabras reservadas asociadas a su ID de token. | $O(1)$ promedio |
| `Map<String, SymbolTableEntry>` | `SymbolTable` | Diccionario dinámico (`HashMap`) para almacenar identificadores, cadenas y constantes. | $O(1)$ promedio |
| `Map<String, Object>` | `SymbolTableEntry` | Diccionario extensible para atributos semánticos (tipo, alcance, dirección, valor). | $O(1)$ promedio |
| `List<LexError>` | `Lexer` | Lista secuencial (`ArrayList`) para acumular y ordenar diagnósticos de error y warning. | $O(1)$ inserción |
| `ParserVal` | `Parser` (BYACC/J) | Pila semántica del analizador sintáctico para propagar valores y nodos en reducciones. | $O(1)$ |

---

## 4. Flujo de Trabajo (Workflow y Pipeline de Compilación)

El compilador sigue el modelo estándar **Syntax-Directed Translation (Traducción Dirigida por la Sintaxis)**, donde el Analizador Sintáctico es el módulo maestro (consumidor) que solicita símbolos al Analizador Léxico (productor) bajo demanda.

```mermaid
flowchart TD
    subgraph BuildTime ["Fase 1: Generación y Compilación (Build Time)"]
        YaccFile["src/gramatica.y"] -->|BYACC/J| GeneratedParser["src/parser/Parser.java & ParserVal.java"]
        GeneratedParser --> JavaC["javac -d bin"]
        JavaSources["src/**/*.java"] --> JavaC
        JavaC --> ClassFiles["bin/**/*.class"]
    end

    subgraph Runtime ["Fase 2: Ejecución y Pipeline de Compilación"]
        SourceFile["Archivo Fuente (.txt)"] --> Pushback["PushbackReader (5 chars buffer)"]
        Pushback --> Lexer["Lexer (yylex / getNextToken)"]
        
        Lexer --> Classifier["CharacterClassifier (ASCII_MAP)"]
        Classifier --> TM["TransitionMatrix"]
        Classifier --> SAM["SemanticActionsMatrix"]
        
        SAM --> Actions["Acciones Semánticas (AS_*)"]
        Actions <--> TPR["Tabla de Palabras Reservadas (TPR)"]
        Actions <--> TS["Tabla de Símbolos (SymbolTable)"]
        
        Lexer -->|Token reconocido + yylval| Parser["Parser LALR(1) (yyparse)"]
        
        Parser --> GrammarRules{"Reglas Gramaticales & Reducciones"}
        GrammarRules -->|Constantes Negativas| NegCheck["negativeRangeCheck() -> Actualiza TS"]
        GrammarRules -->|Recuperación de Error| ErrorRules["Reglas de 'error' en gramatica.y"]
    end

    subgraph Outputs ["Fase 3: Salidas y Diagnósticos"]
        Lexer --> OutTokens["salidas/tokensRead.txt"]
        Lexer --> OutLexErrors["salidas/lexErrors.txt"]
        Parser --> StdOut["Consola (Trazas Sintácticas)"]
        TS --> PrintTS["Reporte de Tabla de Símbolos en Consola"]
    end
```

### 4.1. Detalle paso a paso del ciclo de ejecución:

1. **Invocación:** El usuario ejecuta el script `bash build.sh <archivo_fuente.txt>`.
2. **Generación del Parser:** `wine yacc.exe -J -Jclass=Parser -Jpackage=parser src/gramatica.y` procesa la especificación gramatical y produce los archivos Java correspondientes.
3. **Compilación Bytecode:** `javac` compila todos los paquetes (`parser`, `lexer`, `model`, `tables`) hacia el directorio `bin/`.
4. **Inicio de Ejecución:** `Main` instancia la `SymbolTable`, crea el `Lexer` asociándolo al archivo de entrada y lanza `parser.yyparse()`.
5. **Ciclo de Lectura Bajo Demanda (Demand-driven):**
   - El `Parser` solicita el siguiente token invocando `yylex()`.
   - `yylex()` invoca `getNextToken()`, que resetea el estado del autómata a `0` y vacía el `lexemeBuffer`.
   - El bucle lee caracteres de `PushbackReader`, clasifica cada carácter con `CharacterClassifier` y obtiene la columna correspondiente.
   - Ejecuta la acción semántica asociada a `(currentState, column)`.
   - Transiciona al nuevo estado mediante `TransitionMatrix`.
   - Cuando se alcanza un estado final o una acción semántica construye un `Token`, se sale del bucle interno.
   - El token reconocido se imprime en pantalla, se guarda en `salidas/tokensRead.txt`, se asigna a `yylval` (`this.yylval = new ParserVal(t)`) y se devuelve su `idToken` al `Parser`.
6. **Análisis Sintáctico y Semántico Preliminar:**
   - El `Parser` evalúa la tabla LALR(1).
   - Ante operadores unarios negativos sobre constantes numéricas (`- CTE`), ejecuta `negativeRangeCheck` para verificar límites de rango negativo y actualizar coherentemente la `SymbolTable`.
   - Ante sentencias con errores de sintaxis (falta de `;`, comas, nombres de funciones o delimitadores `BEGIN`/`END`), las reglas de `error` sincronizan el estado y emiten mensajes descriptivos con el número de línea.
7. **Cierre y Reportes:**
   - Se cierra el archivo de tokens.
   - Si existieron advertencias o errores léxicos, se emiten en consola y se persisten en `salidas/lexErrors.txt`.
   - Se imprime el volcado completo de la `SymbolTable` formateado con columnas de Lexema, Tipo de Token, Conteo de Referencias y Atributos.

---

## 5. Herramientas, Lenguajes y Librerías Utilizadas

| Componente / Herramienta | Rol en el Proyecto | Justificación / Detalles |
| :--- | :--- | :--- |
| **Java Standard Edition (Java SE)** | Lenguaje base del compilador | Portabilidad multiplataforma, fuerte tipado estático, orientación a objetos y soporte estándar de colecciones y E/S. |
| **`java.io.PushbackReader`** | Flujo de entrada con retroceso | Permite desacoplar el análisis léxico de la lectura de bajo nivel y realizar lookahead de caracteres sin cargar todo el archivo. |
| **`java.lang.StringBuilder`** | Búfer mutable de caracteres | Eficiencia en la concatenación de caracteres para lexemas sin recargar el recolector de basura. |
| **`java.util.Map` / `HashMap`** | Estructuras asociativas | Búsqueda e indexación rápida en $O(1)$ para palabras reservadas, tabla de símbolos y atributos. |
| **BYACC/J (Berkeley Yacc for Java)** | Generador LALR(1) | Herramienta de compilación para generar automáticamente el parser sintáctico en Java a partir de una especificación BNF / Yacc. |
| **Wine** | Capa de compatibilidad | Permite ejecutar el binario `yacc.exe` de BYACC/J nativamente en entornos Linux. |
| **Bash** | Scripting de automatización | Orquestación completa de los pasos de compilación de Yacc, compilación con `javac` y ejecución en `build.sh`. |

---

## 6. Conclusiones Técnicas y Buenas Prácticas Observadas

1. **Alta Cohesión y Bajo Acoplamiento:** El analizador léxico funciona como una unidad completamente independiente que sólo interactúa con el analizador sintáctico a través de la interfaz estándar de Yacc (`yylex()` y `yylval`).
2. **Eficiencia en Recursos:** El uso coordinado de `PushbackReader` y `StringBuilder` evita el desbordamiento de memoria y el sobrecosto computacional durante el análisis de archivos extensos.
3. **Manejo Resiliente de Errores:** Las acciones semánticas de error no abortan la ejecución abruptamente; en su lugar, corrigen sufijos incompletos o formatos flotantes mal especificados emitiendo advertencias y permitiendo al parser continuar la evaluación del resto del programa.
4. **Extensibilidad para Fases Posteriores:** La estructura de `SymbolTableEntry` con su mapa genérico de atributos (`Map<String, Object> attributes`) y el uso de `ParserVal` transportando objetos `Token` completos sientan las bases directas para las fases posteriores de Comprobación de Tipos (Semántica) y Generación de Código Intermedio (Tercetos / Assembler).