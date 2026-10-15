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
    | error declarative_sentences BEGIN exe_sentences END           { reportErrorInLine( $1.obj," Falta el nombre del programa.");}
    | ID declarative_sentences exe_sentences END                    { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN'.");}
    | ID declarative_sentences BEGIN exe_sentences                  { reportErrorInLine( $1.obj," Falta del delimitador 'END'.");}
    | ID declarative_sentences BEGIN exe_sentences END              { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END'.");}
    | ID declarative_sentences BEGIN exe_sentences END error        { reportErrorInLine( $1.obj,"Sentencias definidas fuera del bloque de programa");  yyerrflag = 0; }
    ;

declarative_sentences  
    : declarative_sentences declarative_sentence
    | 
    ;

declarative_sentence
    : type variables_list ';'                           {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de variable/s, en linea " + line +". \n");}
    | COMPTIME type variables_list ';'                  {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de variable en tiempo de compilacion, en linea " + line +". \n");}
    | func_declaration ';'                              {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de funcion, en linea " + line +". \n");}
    | class_declaration ';'                             {   int line = getLineToken($1.obj);
                                                            System.out.println("Declaracion de clase, en linea " + line +". \n");}
    /*Errores*/
    | type variables_list error                         { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
    | COMPTIME type variables_list error                { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
    | COMPTIME error variables_list ';'                 { reportErrorInLine( $1.obj," Falta de tipo en sentencia COMPTIME.");}
    | func_declaration                                  { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
    | class_declaration                                 { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la clase.");}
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
    | variables_list ID                                 { reportErrorInLine( $1.obj," Falta de ',' en la declaracion de sentencias.");}
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END
    /*Errores*/
    | FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END               { reportErrorInLine( $1.obj," Falta el tipo de la funcion.");}
    | type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la funcion.");}
    | type FUNCTION ID formal_parameters ')' declarative_sentences BEGIN exe_sentences END              { reportErrorInLine( $1.obj," Falta el '(' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END          { reportErrorInLine( $1.obj," Falta el ')' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences exe_sentences END                { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences error        { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; }
    ;

formal_parameters
    : formal_parameters ',' formal_parameter
    | formal_parameter
    /*Errores*/
    | formal_parameters formal_parameter                                                                { reportErrorInLine( $1.obj," Falta de ',' en los parametros formales de la funcion");}
    | error                                                                                             { reportErrorInLine( $1.obj," Parametros formales mal declarados.");  yyerrflag = 0; }
    ;

formal_parameter
    : type ID
    | type error                                                                                        { reportErrorInLine( $1.obj," Falta de tipo o nombre de parametro formal en declaracion de funcion."); yyerrflag = 0; }
    ;

real_parameters
    : expression_list
    | 
    ;

expression_list
    : expression_list ',' expression
    | expression
    /*Errores*/
    | expression_list error expression                  {reportErrorInLine( $1.obj," Falta de ',' en los parametros reales.");}
    ;

exe_sentences
    : exe_sentences exe_sentence
    | exe_sentence
    ;

exe_sentence
    : assignation                                       {   int line = getLineToken($1.obj);
                                                            System.out.println("Asignacion, en linea " + line +". \n");}
    | control_structure ';'                             {   int line = getLineToken($1.obj);
                                                            System.out.println("Estructura de control, en linea " + line +". \n");}
    | POUT '(' message_sentence ')' ';'                 {   int line = getLineToken($1.obj);
                                                            System.out.println("Print Out, en linea " + line +". \n");}
    | return                                            {   int line = getLineToken($1.obj);
                                                            System.out.println("Sentencia de retorno, en linea " + line +". \n");}
    /*Errores*/
    | control_structure                                 { reportErrorInLine( $1.obj," Falta de ';' al final de la estructura de control.");}
    | POUT '(' message_sentence ')'                     { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    | POUT '(' ')' ';'                                  { reportErrorInLine( $1.obj," Falta argumento en sentencia pout.");}
    
    ;

message_sentence
    : CHAIN    
    | expression
    ;

return
    : RET '(' expression ')' ';'
    /*Errores*/
    | RET '(' expression ')'                            { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    ;

class_declaration
    : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' END
    /*Errores*/
    | CLASS BEGIN declarative_sentences BEGIN exe_sentences END ';' END             { reportErrorInLine( $1.obj," Falta el nombre de la clase.");}
    | CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END END              { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la sentencia ejecutable.");}
    | CLASS ID error ';' declarative_sentences BEGIN exe_sentences END ';' END      { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la clase.");}
    | CLASS ID BEGIN error END ';' END                                              { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la sentencia ejecutable");}
    | CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' error        { reportErrorInLine( $1.obj," Falta del delimitador 'END'.");  yyerrflag = 0; }
    | CLASS ID BEGIN declarative_sentences BEGIN END ';' END                        { reportErrorInLine( $1.obj," Falta de sentencias ejecutables.");}
    ;


assignation
    : ID ASSIG expression ';' %prec ASSIG 
    | ID '[' expression ']' '=' expression ';' %prec '=' /* --TEMA 29 (Consideramos que se pueda hacer x+1, etc)-- */
    /*Errores*/
    | ID ASSIG expression                                                           { reportErrorInLine( $1.obj," Falta de ';' al final de la asignacion.");}
    | ID ASSIG ';'                                                                  { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID '[' expression ']' ASSIG expression                                        { reportErrorInLine( $1.obj," Se encontro un ':=' donde deberia haber un '='.");}
    | ID '=' expression ';'                                                         { reportErrorInLine( $1.obj," Se encontro un '=' donde deberia haber un ':='.");}
    | ID ';'                                                                        { reportErrorInLine( $1.obj," Se encontro un error estructural en la asignacion.");
                                                                                    System.out.println(" -- Lexico no envio la variable si no correspondia o estaba mal escrita.");}
    ; 

expression
    : arith_expr %prec '='
    ;

arith_expr
    : arith_expr '+' term
    | arith_expr '-' term
    | term %prec '='
    /*Errores*/
    | '+' term              { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '+'"); }
    | arith_expr '+' error  { reportErrorInLine( $1.obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
    | arith_expr '-' error  { reportErrorInLine( $1.obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
    ;

term
    : term '*' factor
    | term '/' factor
    | factor
    /*Errores*/
    | '*' factor            { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '*'"); }
    | '/' factor            { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '/'"); }
    | term '*' error        { reportErrorInLine( $1.obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
    | term '/' error        { reportErrorInLine( $1.obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
    ;


factor
    : ID 
    | CTE { $$ =$1; }
    | '-' factor { $$ = negativeRangeCheck((Token) $2.obj); }
    | ID '.' ID
    | ID '('real_parameters')' parameters_order
    | ID '.' ID '('real_parameters')' parameters_order
    | ID '=' expression /* --TEMA 18-- */                                                {   int line = getLineToken($1.obj);
                                                                                                System.out.println("Asignacion en una linea, en linea " + line +". \n");}
    | TOUS '(' expression ')' /* --TEMA 34 -- */
    | TOUS '(' expression error  { reportErrorInLine( $1.obj, " No se cerro el partentesis de TOUS.");  yyerrflag = 0; }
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
                                                                                                        System.out.println("Sentencia IF, en linea " + line +". \n");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                     {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Sentencia IF-ELSE, en linea " + line +". \n");}
    | REPEAT exe_sentences_block WHILE '(' conditions ')'                                           {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Sentencia WHILE, en linea " + line +". \n");}
    /*Errores IF*/
    | IF conditions ')' exe_sentences_block END_IF                                                  { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | IF '(' conditions exe_sentences_block END_IF                                                  { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | IF conditions exe_sentences_block END_IF                                                      { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block error ';'                                           { reportErrorInLine( $1.obj," Falta de 'END_IF'.");}    
    /*Errores IF-ELSE*/
    | IF '(' conditions  exe_sentences_block ELSE exe_sentences_block END_IF                        { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | IF  conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                        { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | IF  conditions  exe_sentences_block ELSE exe_sentences_block END_IF                           { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block error ';'                  { reportErrorInLine( $1.obj," Falta de 'END_IF'.");}  
    /*Errores WHILE */
    |  REPEAT exe_sentences_block WHILE  conditions ')'                                             { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    |  REPEAT exe_sentences_block WHILE '(' conditions                                              { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    |  REPEAT exe_sentences_block WHILE  conditions                                                 { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    |  REPEAT exe_sentences_block error '(' conditions ')'                                          { reportErrorInLine( $1.obj," Falta la palabra 'WHILE' en la estructura de control.");}
    |  REPEAT error WHILE '(' conditions ')'                                          { reportErrorInLine( $1.obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
    ;

conditions
    : expression comparator expression                                                              {   int line = getLineToken($1.obj);
                                                                                                        System.out.println("Condicion, en linea " + line +". \n");}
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
    | BEGIN exe_sentences END     { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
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

public void yyerror(String msg) {
    int line = (lexer != null) ? lexer.getCurrentLine() : -1;
    String lexeme = "";

    // Obtenemos el lexema del token que causó el conflicto (yylval)
    if (yylval != null && yylval.obj instanceof Token) {
        Token t = (Token) yylval.obj;
        lexeme = t.getLexeme();
        line = t.getLine();
    }

    String details;
    if (lexeme != null && !lexeme.isEmpty()) {
        details = "Se produjo un error con '" + lexeme + "'";
    } else {
        details = msg; // "syntax error" u otro mensaje de Byacc/J
    }

    registerSyntaxError(line, details);
}




private void reportErrorInLine(Object symbolObj, String msg){
    int startLine = (lexer != null)? lexer.getCurrentLine(): -1;

    if (symbolObj instanceof Token){
        startLine = ((Token) symbolObj). getLine();
    }

     if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Línea " + startLine) && lastError.contains("Se produjo un error con ")) {
            syntaxErrors.remove(lastIndex);
        }
    }

    registerSyntaxError(startLine, msg);
}

//para pasar el numero de linea directo
private void reportErrorInLine(int line, String msg) {
    customErrorMade = true;
    registerSyntaxError(line, msg);
    yyerrflag = 0;
}


public void registerSyntaxError(int line, String desc) {
    if(line<=0 && lexer != null){
        line = lexer.getCurrentLine();
    } 
    customErrorMade = true;
    String errorMsg = String.format("[ERROR SINTÁCTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg); //HABILITAR PARA LA IMPRESION DE LOS ERRORES SINTACTICOS
    syntaxErrors.add(errorMsg); //guarda en lista

}


// Codigo para situaciones especificas  


private int getLineToken(Object symbolObj) {
    if (symbolObj instanceof Token) {
        return ((Token) symbolObj).getLine();
    }
    return (lexer != null) ? lexer.getCurrentLine() : -1;
}


public void registerSyntaxError(String desc) { //linea actual si no se indica una
    registerSyntaxError((lexer != null) ? lexer.getCurrentLine() : -1, desc);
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
        reportErrorInLine(tokenCte.getLine() ,"Las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite) */
    
    try {
        // reemplazamos 'd' a 'E' para notación la científica
        String doubleStr = "-" + lexeme.replace('d', 'E');
        double value = Double.parseDouble(doubleStr);

        boolean isOutOfRange = (value != 0.0) && (value < MIN_DOUBLEF_NEG || value > MAX_DOUBLEF_NEG); // func lamda para saber si esta fuera de rango

        if (isOutOfRange) { 
            reportErrorInLine( tokenCte.getLine(), ": DOUBLEF constante negativa fuera de rango: -" + lexeme);
            return new ParserVal(tokenCte);
        }

        // AJuste en tabla de simbolos para el valor negativo

        String negativeLexeme = "-" + lexeme;
        SymbolTableEntry positiveEntry = SymbolTable.getEntry(lexeme); //antigua direccion sin signo
        SymbolTableEntry targetEntry; //nueva direccion con su signo

        if (positiveEntry != null && positiveEntry.getRefCount() <= 1) { // no tiene referencias
            SymbolTable.removeEntry(lexeme);
            targetEntry = new SymbolTableEntry(negativeLexeme, positiveEntry.getType()); //agrega devuelta porque no puede cambiar al ser 'final'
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
        reportErrorInLine(tokenCte.getLine(), " Formato numerico invalido para '-" + lexeme + "'.");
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