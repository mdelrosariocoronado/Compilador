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
%token ASSIG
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
    | COMPTIME type variables_list ';'
    | func_declaration
    | class_declaration
    | object_declaration
    ;

type
    : USHORTINT
    | DOUBLEF
    | ID
    ;

/*Preguntar si se puede asignar valores en esta lista de variables ej INT x,y,z = numero random */
variables_list
    : variables_list ',' ID
    | ID
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN func_exe_sentences END ';'
    ;

formal_parameters
    : formal_parameters ',' formal_parameter
    | formal_parameter
    ;

formal_parameter
    : type ID
    ;

real_parameters
    : expression_list
    |
    ;

expression_list
    : expression
    : expression_list ',' expression
    ;

func_exe_sentences
    : exe_sentences
    | exe_sentences return
    | return
    |
    ;

exe_sentences
    : exe_sentences exe_sentence
    | exe_sentence
    ;

exe_sentence
    : assign ';'
    | control_structure
    | POUT '(' message_sentece ')' ';'
    ;

message_sentece
    : CHAIN    /*ESTA BIEN ESCRITO ESTO?????????????  (SACAMOS LAS COMILLAS)  */
    | expression
    ;

return
    : RET '(' expression ')' ';' 
    ;

class_declaration
    : CLASS ID BEGIN exe_sentences END ';'
    | CLASS ID declarative_sentences BEGIN exe_sentences END ';'
    ;

object_declaration
    : ID variables_list ';'
    ;

assign
    : ID ASSIG expression
    | ID '[' expression ']' '=' expression /* --TEMA 29 (Consideramos que se pueda hacer x+1, etc)-- */
    ; 

expression
    : expression '+' expression
    | expression '-' expression
    | expression '*' expression
    | expression '/' expression
    | operations
    ;

operations
    : ID
    | CTE
    | ID '.' ID
    | ID '('real_parameters')' parameters_order
    | ID '.' ID '('real_parameters')' parameters_order
    | inline_assig /* --TEMA 18-- */
    | TOUS '(' expression ')' ';' /* --TEMA 34 -- */
    ;

parameters_order /* --TEMA 20-- */
    | '[' constants_list ']'
    |
    ;

constants_list
    : CTE
    : constants_list ',' CTE
    ;

inline_assig
    : ID '=' expression
    ;

control_structure
    : IF '(' conditions ')' exe_sentences_block END_IF ';'
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF ';'
    | REPEAT exe_sentences_block WHILE '(' conditions ')' ';'
    ;

conditions
    : expression comparator expression
    ;

comparator
    : DIST
    | EQUAL
    | LTE
    | GTE
    | '<'
    | '>'
    ;

exe_sentences_block
    : exe_sentence
    | BEGIN exe_sentences END ';'
    ;




/*=========== PENDIENTES DE IMPLEMENTAR ===========*/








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