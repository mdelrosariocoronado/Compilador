%{
    import lexer.Lexer;
    import model.Token;
    import java.io.*;
%}


/* ===== Declaración de Tokens ===== */


/* ===== Palabras reservadas ===== */

%token IF
%token ELSE
%token BEGIN
%token END
%token USHORTINT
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

/* ===== Simbolos compuestos ===== */

%token ASSIG    /* ':=' */
%token DIST     /* '!=' */
%token EQUAL    /* '==' */
%token LTE      /* '<=' */
%token GTE      /* '>=' */

/* ===== Tipos ===== */

%token ID
%token CTE
%token CHAIN 

/* ===== Precedencia ===== */

%right '=' ASSIG
%left '+' '-'
%left '*' '/'


%%

programa 
    : ID declarative_sentences begin_end_structure
    /*Errores*/
    | error declarative_sentences begin_end_structure     {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de programa.");}
    ;

declarative_sentences  
    : declarative_sentences declarative_sentence
    | 
    ;

declarative_sentence
    : type variables_list semicolon_control             {System.out.println("Declaracion de variable/s");}
    | COMPTIME type variables_list semicolon_control    {System.out.println("Declaracion de variable en tiempo de compilacion");}
    | func_declaration                                  {System.out.println("Declaracion de funcion");}
    | class_declaration                                 {System.out.println("Declaracion de clase");}
    ;

type
    : USHORTINT
    | DOUBLEF
    | ID
    ;

semicolon_control
    : ';'
    | error                                             {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ';' al final de la sentencia.");}
    ;

/*Preguntar si se puede asignar valores en esta lista de variables ej INT x,y,z = numero random */
variables_list
    : variables_list ',' ID
    | ID
    /*Errores*/
    | variables_list ID                                 {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en la declaracion de sentencias.");}
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences begin_end_structure 
    /*Errores*/
    | type FUNCTION error '(' formal_parameters ')' declarative_sentences begin_end_structure   {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de la funcion.");}
    ;

formal_parameters
    : formal_parameters ',' formal_parameter
    | formal_parameter
    /*Errores*/
    | formal_parameters error formal_parameter          {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en los param.formales.");}
    ;

formal_parameter
    : type ID
    ;

real_parameters
    : expression_list
    | 
    ;

expression_list
    : expression_list ',' expression
    | expression
    /*Errores*/
    | expression_list error expression                  {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en los param.reales.");}
    ;


exe_sentences
    : exe_sentences exe_sentence
    | exe_sentence
    ;

exe_sentence
    : assignation semicolon_control                     {System.out.println("Asignacion");}
    | control_structure
    | POUT '(' message_sentence ')' semicolon_control   {System.out.println("Print Out");}
    | return                                            {System.out.println("Sentencia de retorno");}
    ;

message_sentence
    : CHAIN    /*ESTA BIEN ESCRITO ESTO?????????????  (SACAMOS LAS COMILLAS)  */
    | expression
    ;

return
    : RET '(' expression ')' semicolon_control
    ;

class_declaration
    : CLASS ID class_begin_end_structure
    | CLASS error class_begin_end_structure             {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de la clase.");}
    ;


assignation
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
    | TOUS '(' expression ')' /* --TEMA 34 -- */
    ;

parameters_order /* --TEMA 20-- */
    : '[' constants_list ']'
    | 
    ;

constants_list
    : CTE
    | constants_list ',' CTE
    ;

inline_assig
    : ID '=' expression
    ;

control_structure
    : IF '(' conditions ')' exe_sentences_block END_IF semicolon_control                            {System.out.println("Sentencia IF");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF semicolon_control   {System.out.println("Sentencia IF-ELSE");}
    | REPEAT exe_sentences_block WHILE '(' conditions ')' semicolon_control                         {System.out.println("Sentencia WHILE");}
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

begin_end_structure
    : BEGIN exe_sentences END
    /*Errores*/
    | BEGIN exe_sentences error             {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'END'.");}
    | error exe_sentences END               {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'BEGIN'.");}
    ;

class_begin_end_structure
    : BEGIN declarative_sentences begin_end_structure END
    /*Errores*/    
    | BEGIN declarative_sentences begin_end_structure error     {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'END'.");}
    | error declarative_sentences begin_end_structure END       {System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'BEGIN'.");}
    ;

exe_sentences_block
    : exe_sentence
    | BEGIN exe_sentences END 
    ;

%%

/* Código Java auxiliar */

private Lexer lexer;

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    int token = lexer.yylex();
    this.yylval = lexer.getYYLVal();
    return token;
}

private void yyerror(String msg) {
    System.err.println("Error sintáctico en la línea " + lexer.getCurrentLine() + ": " + msg);
}
