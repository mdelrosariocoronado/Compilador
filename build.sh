#!/bin/bash

direccion_archivo=$1

clear

echo "Generacion del Parser con BYACC/J"
wine yacc.exe -J -v -Jclass=Parser -Jpackage=parser src/gramatica.y

echo "Moviendo archivos generados a src/parser/ "
mv Parser.java ParserVal.java src/parser/ 2>/dev/null

echo "Compilando el proyecto "
javac -d bin -cp src src/parser/*.java src/lexer/*.java src/lexer/actions/*.java src/model/*.java src/tables/*.java src/ast/*.java src/semantic/*.java

echo "Ejecutando"
java -cp bin parser.Main $direccion_archivo

#ejecutar con bash build.sh direccion/del/archivo.txt

#------------------------ Aviso ------------------------
#Si tu proyecto esta lleno por todos lados con archivos .class, tenemos la solucion para vos! Solo por hoy.
#Ejecuta:find . -name "*.class" -type f -delete

#Luego de esto cada vez que compiles todos los .class estaran dentro de la carpeta bin en la raiz de tu proyecto.
