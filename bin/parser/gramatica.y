%{
import lexer.Lexer;
import model.Token;
import java.io.*;
%}

/* Declaración de Tokens */
%token ID
%token CTE
%token OP_ASIG
%token OP_SUMA

%%
/* Reglas Gramaticales (BNF) */

programa 
    : lista_sentencias { System.out.println("[PARSER] ¡Programa sintácticamente correcto!"); }
    ;

lista_sentencias 
    : lista_sentencias sentencia
    | sentencia
    ;

sentencia 
    : ID OP_ASIG expresion ';' { System.out.println("[PARSER] Sentencia de asignación reconocida."); }
    | error ';'                { System.out.println("[PARSER] Error sintáctico en la sentencia. Recuperado en ';'"); }
    ;

expresion 
    : expresion OP_SUMA termino { System.out.println("[PARSER] Operación suma reconocida."); }
    | termino
    ;

termino 
    : ID  { System.out.println("[PARSER] Factor ID: " + $1.sval); }
    | CTE { System.out.println("[PARSER] Factor CTE: " + $1.sval); }
    ;

%%

/* Código Java auxiliar */


private Lexer lexer;

// Agregá este constructor explicitamente:
public Parser(Lexer lexer) {
    this.lexer = lexer;
}


// Simulación de un Lexer MOCK para probar el Parser de forma aislada
private int index = 0;

// Lista de tokens simulados que simulamos leer del archivo: x := 10 + y ;
private int[] mockTokens = { ID, OP_ASIG, CTE, OP_SUMA, ID, (int)';', 0 };
private String[] mockLexemas = { "x", ":=", "10", "+", "y", ";", "EOF" };

private int yylex() {
    return lexer.yylex();
}

// Método obligatorio yyerror() exigido por YACC
public void yyerror(String s) {
    System.err.println("[ERROR SINTÁCTICO] " + s);
}