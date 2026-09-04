# COMPILADOR


- Se debe devolver ejecutable .java del compilador
- El codigo fuente a compilar se pasa por parametro en la consola (puede ser cualquier txt)



## Para probar lexico en forma aislada -> en tp1
Usar rama 'parte1', donde el Main.java esta en raiz de src/ 
Luego para tp2 lo pasamos al archivo de inicializacion de Yacc.



### Estructura POSIBLE a implementar 

compilador/

- *docs* : 
    -- informe.md             
    --catalogo_acciones.md

- *src*

    -- *lexer*:    motor

        --- Lexer.java   :   Clase principal que contiene  matrices y bucle de lectura

        --- TransitionMatrix.java   :  Matriz de estados pura

        --- SemanticAction.java  : interface funcional para ejecutar acciones semanticas

        --- CharacterClassifier.java  : Recibe caracter fisico leido y devuelve el numero de columna de la matriz

    -- *tables*

        --- SymbolTable.java  :  estructura dinamica (HashMap) para guardar id, constantes y cadenas detectadas, se puede acceder con Lexer.java y para el soporte de acciones semanticas del sintactico en tp2
        --- TPR.java  : tabla de palabras reservadas, tamaño fijo.

    -- *model*: Modelos de datos
        
        --- Token.java  : para guardar el tipo de token y su lexema o referencia
        --- ErrorLexico.java


-  *tests*
    -- casos_prueba.txt    : verificar constantes entre los rangos y que identificadores se trunquen a 22 caracteres
