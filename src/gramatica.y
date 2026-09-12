%{
    import lexer.Lexer;
    import model.Token;
    import java.io.*;
%}

/* Declaración de Tokens */
/*--Palabras reservadas--*/
%token IF
%token ELSE
%token BEING
%token END
%token UNSHORTINT
%token DOUBLEF
%token FUNCTION
%token CLASS
%token RET
%token END_IF
%token REPEAT
%token WHILE
%token COMPTIME
%token TOUS
%token POUT

/*--Simbolos compuestos--*/
%token ASIG
%token DIST
%token EQUAL
%token LTE
%token GTE

/*--tipos*/

%token ID
%token CTE
%token CHAIN 

%%

programa 
    : declarative_sentences BEGIN exe_sentences END
    ;

declarative_sentences  
    : declarative_sentences declarative_sentence
    |
    ;

declarative_sentence
    : type variables_list ';'
    | func_declaration
    | class_declaration
    | object_declaration
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN executable_sentences END ';'
    ;

formal_parameters
    : formal_parameters ',' formal_parameter
    | formal_parameter
    ;

formal_parameter
    : type ID
    ;

return /*sentencias_ejecutables_de_la_funcion*/
    : RET '(' expression ')' ';' 
    ;





exe_sentences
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