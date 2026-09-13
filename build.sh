#!/bin/bash

direccion_archivo= $1

echo "Generacion del Parser con BYACC/J"
wine yacc.exe -J -Jclass=Parser -Jpackage=parser src/gramatica.y

echo "Moviendo archivos generados a src/parser/ "
mv Parser.java ParserVal.java src/parser/ 2>/dev/null

# parche de seguridad (por si la versión de BYACC/J omite el paquete en ParserVal.java):
if ! grep -q "package parser;" src/parser/ParserVal.java; then
    sed -i '1s/^/package parser;\n\n/' src/parser/ParserVal.java
fi

echo "Compilando el proyecto "
javac -cp src src/parser/*.java src/lexer/*.java src/model/*.java src/tables/*.java

echo "Ejecutando"
java -cp src parser.Main $direccion_archivo

#ejecutar con bash build.sh /home/rochi/uni2026/compiladores/tp/Compilador/tests/test_gramatica_casos_validos.txt


