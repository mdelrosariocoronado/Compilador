%{
import java.io.*;
import lexer.Lexer;
import model.Token;
import tables.SymbolTable;
import model.SymbolTableEntry;
import java.util.*;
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
    : ID declarative_sentences BEGIN exe_sentences END ';'
    /*Errores*/
    | error declarative_sentences BEGIN exe_sentences END           {  registerSyntaxError( " Falta el nombre del programa."); }
    | ID declarative_sentences exe_sentences END                    {  registerSyntaxError( " Falta del delimitador 'BEGIN' en el programa.");}
    | ID declarative_sentences BEGIN exe_sentences                  {  registerSyntaxError(  " Falta del delimitador 'END' en el programa.");}
    | ID declarative_sentences BEGIN exe_sentences END              {  registerSyntaxError(  " Falta de ';' luego de la palabra 'END'.");}
    | ID declarative_sentences BEGIN exe_sentences END error        {  registerSyntaxError(  " Sentencias definidas fuera del bloque de programa"); }
    /*| error ';'                                                     {  registerSyntaxError( " Sintaxis invalida en el programa."); }*/
    ;

declarative_sentences  
    : declarative_sentences declarative_sentence
    | 
    ;

declarative_sentence
    : type variables_list ';'                           {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de variable/s, en linea " + line +".   ");}
    | COMPTIME type variables_list ';'                  {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de variable en tiempo de compilacion, en linea " + line +".   ");}
    | func_declaration ';'                              {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de funcion, en linea " + line +".   ");}
    | class_declaration ';'                             {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de clase, en linea " + line +".   ");}
    /*Errores*/
    | type variables_list error                         {  registerSyntaxError(  " Falta de ';' al final de la sentencia.");}
    | COMPTIME type variables_list error                {  registerSyntaxError(  " Falta de ';' al final de la sentencia.");}
    | COMPTIME error variables_list ';'                 {  registerSyntaxError(  " Falta de tipo en sentencia COMPTIME.");}
    | func_declaration                                  {  registerSyntaxError(  " Falta de ';' luego de la palabra 'END' de la funcion.");}
    | class_declaration                                 {  registerSyntaxError(  " Falta de ';' luego de la palabra 'END' de la clase.");}
    /*| error ';'                                       {  registerSyntaxError(  " Error a nivel de sentencia declarativa.");}*/
    ;

type
    : USHORTINT
    | DOUBLEF
    | ID
    ;

variables_list
    : variables_list ',' ID
    | ID
    /*Errores*/
    | variables_list ID                                 {  registerSyntaxError(  " Falta de ',' en la declaracion de sentencias.");}
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END
    /*Errores*/
    | FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END               {  registerSyntaxError(  " Falta el tipo de la funcion.");}
    | type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END             {  registerSyntaxError(  " Falta el nombre de la funcion.");}
    | type FUNCTION ID formal_parameters ')' declarative_sentences BEGIN exe_sentences END              {  registerSyntaxError(  " Falta el '(' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END          {  registerSyntaxError(  " Falta el ')' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences exe_sentences END                {  registerSyntaxError(  " Falta del delimitador 'BEGIN' de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences error        {  registerSyntaxError(  " Falta del delimitador 'END' de la funcion.");}
    ;

formal_parameters
    : formal_parameters ',' formal_parameter
    | formal_parameter
    /*Errores*/
    | formal_parameters formal_parameter                                                                {  registerSyntaxError(  " Falta de ',' en los parametros formales de la funcion");}
    | error                                                                                             {  registerSyntaxError(  " Parametros formales mal declarados.");}
    ;

formal_parameter
    : type ID
    | type error                                                                                        {  registerSyntaxError(  " Falta de tipo o nombre de parametro formal en declaracion de funcion.");}
    ;

real_parameters
    : expression_list
    | 
    ;

expression_list
    : expression_list ',' expression
    | expression
    /*Errores*/
    | expression_list error expression                  { registerSyntaxError(  " Falta de ',' en los parametros reales.");}
    ;

exe_sentences
    : exe_sentences exe_sentence
    | exe_sentence
    ;

exe_sentence
    : assignation                                       {   int line = getLineToken($1.obj);
                                                            System.out.println("Asignacion, en linea " + line +".   ");}
    | control_structure ';'                             {   int line = getLineToken($1.obj);
                                                            System.out.println("Estructura de control, en linea " + line +".   ");}
    | POUT '(' message_sentence ')' ';'                 {   int line = getLineToken($1.obj);
                                                            System.out.println("Print Out, en linea " + line +".   ");}
    | return                                            {   int line = getLineToken($1.obj);
                                                            System.out.println("Sentencia de retorno, en linea " + line +".   ");}
    /*Errores*/
    | control_structure                                 {  registerSyntaxError(  " Falta de ';' al final de la estructura de control.");}
    | POUT '(' message_sentence ')'                     {  registerSyntaxError(  " Falta de ';' al final de la sentencia.");}
    | POUT '(' ')' ';'                                  {  registerSyntaxError(  " Falta argumento en sentencia pout.");}
    ;

message_sentence
    : CHAIN    
    | expression
    ;

return
    : RET '(' expression ')' ';'
    /*Errores*/
    | RET '(' expression ')'                            {  registerSyntaxError(  " Falta de ';' al final de la sentencia.");}
    ;

class_declaration
    : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' END
    /*Errores*/
    | CLASS BEGIN declarative_sentences BEGIN exe_sentences END ';' END             {  registerSyntaxError(  " Falta el nombre de la clase.");}
    | CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END END              {  registerSyntaxError(  " Falta de ';' luego de la palabra 'END' de la sentencia ejecutable.");}
    | CLASS ID error ';' declarative_sentences BEGIN exe_sentences END ';' END      {  registerSyntaxError(  " Falta del delimitador 'BEGIN' de la clase.");}
    | CLASS ID BEGIN error END ';' END                                              {  registerSyntaxError(  " Falta del delimitador 'BEGIN' de la sentencia ejecutable");}
    | CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' error        {  registerSyntaxError(  " Falta del delimitador 'END'.");}
    | CLASS ID BEGIN declarative_sentences BEGIN END ';' END                        {  registerSyntaxError(  " Falta de sentencias ejecutables.");}
    ;


assignation
    : ID ASSIG expression ';'
    | ID '[' expression ']' '=' expression ';' %prec '=' /* --TEMA 29 (Consideramos que se pueda hacer x+1, etc)-- */
    /*Errores*/
    | ID ASSIG expression                                                           {  registerSyntaxError(  " Falta de ';' al final de la asignacion.");}
    | ID ASSIG  ';'                                                                 {  registerSyntaxError(  " Falta de expresion en la sentencia de asignacion.");}
    | ID '[' expression ']' ASSIG expression                                        {  registerSyntaxError(  " Se encontro un ':=' donde deberia haber un '='.");}
    | ID '=' expression ';'                                                         {  registerSyntaxError(  " Se encontro un '=' donde deberia haber un ':='.");}
    | ID ';'                                                                        {  registerSyntaxError(  " Se encontro un error estructural en la asignacion.");
                                                                                        System.out.println(" -- Lexico no envio la variable si no correspondia o estaba mal escrita.");}
    | ID ASSIG '-' ';'                                                                 {  registerSyntaxError(  " Falta de expresion en la sentencia de asignacion.");}
    ; 

expression
    : inline_assig /* --TEMA 18-- */                                                {   int line = getLineToken($1.obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +".   ");}
    | arith_expr
    ;

inline_assig
    : ID '=' arith_expr
    | ID '=' inline_assig
    ;

arith_expr
    : arith_expr '+' term
    | arith_expr '-' term
    | term
    /*Errores*/
    | '+' term              {  registerSyntaxError(  " Falta operando izquierdo para el operador '+'"); }
    | arith_expr '+' error  {  registerSyntaxError(  " Falta operando derecho para el operador '+'"); }
    | arith_expr '-' error  {  registerSyntaxError(  " Falta operando derecho para el operador '-'"); }
    ;

term
    : term '*' factor
    | term '/' factor
    | factor
    /*Errores*/
    | '*' factor            {  registerSyntaxError(  " Falta operando izquierdo para el operador '*'"); }
    | '/' factor            {  registerSyntaxError(  " Falta operando izquierdo para el operador '/'"); }
    | term '*' error        {  registerSyntaxError(  " Falta operando derecho para el operador '*'"); }
    | term '/' error        {  registerSyntaxError(  " Falta operando derecho para el operador '/'"); }
    ;


factor
    : ID 
    | CTE { $$ =$1; }
    | '-' factor { $$ = negativeRangeCheck((Token) $2.obj); }
    | ID '.' ID
    | ID '('real_parameters')' parameters_order
    | ID '.' ID '('real_parameters')' parameters_order
    | TOUS '(' expression ')' /* --TEMA 34 -- */
    | '(' error ';'            {  registerSyntaxError(   " Expresion invalida."); }
    ;

parameters_order /* --TEMA 20-- */
    : '[' constants_list ']'
    | 
    ;

constants_list
    : CTE
    | constants_list ',' CTE
    ;

control_structure
    : IF '(' conditions ')' exe_sentences_block END_IF                                              {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Sentencia IF, en linea " + line +".   ");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                     {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Sentencia IF-ELSE, en linea " + line +".   ");}
    | REPEAT exe_sentences_block WHILE '(' conditions ')'                                           {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Sentencia WHILE, en linea " + line +".   ");}
    /*Errores IF*/
    | IF conditions ')' exe_sentences_block END_IF                                                  {  registerSyntaxError(  " Falta el '(' en la condicion.");}
    | IF '(' conditions exe_sentences_block END_IF                                                  {  registerSyntaxError(  " Falta el ')' en la condicion.");}
    | IF conditions exe_sentences_block END_IF                                                      {  registerSyntaxError(  " Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block error ';'                                           {  registerSyntaxError(  " Falta de 'END_IF'.");}    
    /*Errores IF-ELSE*/
    | IF '(' conditions  exe_sentences_block ELSE exe_sentences_block END_IF                        {  registerSyntaxError(  " Falta el '(' en la condicion.");}
    | IF  conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                        {  registerSyntaxError(  " Falta el ')' en la condicion.");}
    | IF  conditions  exe_sentences_block ELSE exe_sentences_block END_IF                           {  registerSyntaxError(  " Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block error ';'                  {  registerSyntaxError(  " Falta de 'END_IF'.");}  
    /*Errores WHILE */
    |  REPEAT exe_sentences_block WHILE  conditions ')'                                             {  registerSyntaxError(  " Falta el '(' en la condicion.");}
    |  REPEAT exe_sentences_block WHILE '(' conditions                                              {  registerSyntaxError(  " Falta el ')' en la condicion.");}
    |  REPEAT exe_sentences_block WHILE  conditions                                                 {  registerSyntaxError(  " Faltan los delimitadores '(' y ')' de la condicion.");}
    |  REPEAT exe_sentences_block error '(' conditions ')'                                          {  registerSyntaxError(  " Falta la palabra 'WHILE' en la estructura de control.");}
    |  REPEAT error WHILE '(' conditions ')'                                          {  registerSyntaxError(  " Falta de sentencias ejecutables luego del 'REPEAT'.");}
    ;

conditions
    : expression comparator expression                                                              {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Condicion, en linea " + line +".   ");}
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
    | BEGIN exe_sentences END       {  registerSyntaxError(  " Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
    | exe_sentences END ';'         {  registerSyntaxError(  " Falta de la palabra 'BEGIN' en el bloque de sentencias.");}
    | BEGIN exe_sentences           {  registerSyntaxError(  " Falta de la palabra 'END' en el bloque de sentencias.");}
    ;

%%

/* Código Java auxiliar  */


private Lexer lexer;

//guardar errores sintacticos
private java.util.List<String> syntaxErrors = new java.util.ArrayList<>();

//manejo de errores de 'error' y los propios mensajes que creamos
public boolean customErrorMade;

//Usado en chequeo de limites 
private static final double MIN_DOUBLEF_NEG = -1.7976931348623157e+308;
private static final double MAX_DOUBLEF_NEG = -2.2250738585072014e-308;


//funciones para parser

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    int token = lexer.yylex();
    this.yylval = lexer.getYYLVal();
    return token;
}

private void yyerror(String msg) {
    
}

// Codigo para situaciones especificas  


private int getLineToken(Object symbolObj) {
    if (symbolObj instanceof Token) {
        return ((Token) symbolObj).getLine();
    }
    return (lexer != null) ? lexer.getCurrentLine() : -1;
}


public void registerSyntaxError(String desc) {
    int line = (lexer != null) ? lexer.getCurrentLine() : -1;
    customErrorMade = true;
    String errorMsg = String.format("[ERROR SINTÁCTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg); // HABILITAR PARA LA IMPRESIÓN DE ERRORES SINTÁCTICOS
    syntaxErrors.add(errorMsg);   // Guarda en lista
}



public java.util.List<String> getSyntaxErrors() {
    return syntaxErrors;
}

public boolean hasErrors() {
    return !syntaxErrors.isEmpty();
}


// checkear dentro del rango constantes negativas 
private ParserVal negativeRangeCheck(Token tokenCte){
    if (tokenCte == null) {
        return new ParserVal();
    }
    String lexeme = tokenCte.getLexeme();
    int currentLine = lexer.getCurrentLine();

    /* si es USHORTINT NO puede tener negativos */

    if (lexeme.endsWith("$us")) {   
         registerSyntaxError(" Las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite) */
    
    try {
        // reemplazamos 'd' a 'E' para notación la científica
        String doubleStr = "-" + lexeme.replace('d', 'E');
        double value = Double.parseDouble(doubleStr);

        boolean isOutOfRange = (value != 0.0) && (value < MIN_DOUBLEF_NEG || value > MAX_DOUBLEF_NEG); // func lamda para saber si esta fuera de rango

        if (isOutOfRange) { 
             registerSyntaxError(" La constante DOUBLEF negativa estaba fuera de rango: -" + lexeme);
            return new ParserVal(tokenCte);
        }

        // AJuste en tabla de simbolos para el valor negativo

        String negativeLexeme = "-" + lexeme;
        SymbolTableEntry positiveEntry = SymbolTable.getEntry(lexeme); //antigua direccion sin signo
        SymbolTableEntry targetEntry; //nueva direccion con su signo

        if (positiveEntry != null && positiveEntry.getRefCount() <= 1) { // no tiene referencias
            SymbolTable.removeEntry(lexeme);
            targetEntry = new SymbolTableEntry(negativeLexeme, positiveEntry.getTokenType()); //agrega devuelta porque no puede cambiar al ser 'final'
            SymbolTable.putEntry(negativeLexeme, targetEntry);
        } else {
            // esa misma constante tiene otras referencias
            if (positiveEntry != null) {
                positiveEntry.decrementRef();
            }
            targetEntry = SymbolTable.lookupOrInsert(negativeLexeme, "DOUBLEF");
        }

        // devuelve el nuevo token negativo
        Token negativeToken = new Token(
            tokenCte.getIdToken(), 
            negativeLexeme, 
            currentLine, 
            targetEntry.hashCode()
        );
        return new ParserVal(negativeToken);


    } catch (NumberFormatException e) {
         registerSyntaxError(" Formato numerico invalido para '-" + lexeme + "'.");
    }

    return new ParserVal(tokenCte);
}



// guardar en archivo
public void saveSyntaxErrors(String path) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(path)) {
        if (syntaxErrors.isEmpty()) {
            writer.println("No se detectaron errores sintácticos.");
        } else {
            for (String err : syntaxErrors) {
                writer.println(err);
            }
            System.out.println("[INFO] Errores sintácticos guardados en: " + path);
        }
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores sintácticos: " + e.getMessage());
    }
}