%{
import java.io.*;
import lexer.Lexer;
import model.Token;
import tables.SymbolTable;
import model.SymbolTableEntry;
import model.ArrayNode;
import model.ArrayStrings;
import model.ArraySymbolTableEntry;
import model.ArrayToken;
import model.HashMapStringSymbolTableEntry;
import java.util.*;
import ast.*;
import semantic.*;
%}


/*  Tokens  */


/*  Palabras reservadas  */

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

/*  Simbolos compuestos  */

%token ASSIG    /* ':=' */
%token DIST     /* '!=' */
%token EQUAL    /* '==' */
%token LTE      /* '<=' */
%token GTE      /* '>=' */

/*  Tipos  */

%token ID
%token CTE
%token CHAIN 
%token EXTENDS

/*  Precedencia  */

%right '=' ASSIG
%left '+' '-'
%left '*' '/'
%left UMINUS


%%
/* =========================================================================
 * PROGRAMA PRINCIPAL
 * ========================================================================= */

program
    : ID declarative_sentences exe_block                            {   
                                                                        Token programToken = (Token) $1.obj;
                                                                        String programName = programToken.getLexeme();
                                                                        SymbolTableEntry entry = SymbolTable.getEntry(programName);
                                                                        entry.setType("ID");
                                                                        entry.setUse("nombre de programa");
                                                                        
                                                                        //tomamos el exe_sentences que es el cuerpo inicial del programa
                                                                        this.rootAST = NodeCast($3.obj);

                                                                    }
    /*Errores*/
    | error declarative_sentences exe_block                         { reportMissingProgramName($1.obj); }
    | ID declarative_sentences                                      { reportErrorInLine( $1.obj," Falta el bloque de sentencias ejecutables ('BEGIN ... END;') del programa.");}
    | error declarative_sentences                                   {
                                                                        if (!firstTokenWasId) {
                                                                            reportMissingProgramName($1.obj);
                                                                            reportErrorInLine( $1.obj," Falta el bloque de sentencias ejecutables ('BEGIN ... END;') del programa.");
                                                                        } else if (syntaxErrors.size() <= 1) {
                                                                            reportErrorInLine( $1.obj," Falta el bloque de sentencias ejecutables ('BEGIN ... END;') del programa.");
                                                                        } else {
                                                                            removeLastGenericSyntaxError();
                                                                        }
                                                                    }
    ;

exe_block
    : BEGIN exe_sentences END ';'                                   { $$ = $2; }
    /*Errores*/
    | no_begin_exe_sentences END ';'                                { reportErrorInLine( $2.obj," Falta del delimitador 'BEGIN'."); }
    | no_begin_exe_sentences END                                    { reportErrorInLine( $2.obj," Falta del delimitador 'BEGIN'."); reportErrorInLine( $2.obj," Falta de ';' luego de la palabra 'END'."); }
    | BEGIN exe_sentences                                           { reportErrorInLine( $1.obj," Falta del delimitador 'END'."); }
    | BEGIN exe_sentences END                                       { reportErrorInLine( $3.obj," Falta de ';' luego de la palabra 'END'."); }
    | BEGIN END ';'                                                 { reportErrorInLine( $1.obj," Falta de sentencias ejecutables dentro del bloque del programa."); }
    | BEGIN END                                                     { reportErrorInLine( $1.obj," Falta de sentencias ejecutables dentro del bloque del programa."); reportErrorInLine( $2.obj," Falta de ';' luego de la palabra 'END'."); }
    | BEGIN exe_sentences END error                                 { reportErrorInLine( $3.obj,"Sentencias definidas fuera del bloque de programa"); }
    | BEGIN exe_sentences END ';' error                             { reportErrorInLine( $3.obj,"Sentencias definidas fuera del bloque de programa"); }
    ;


/* =========================================================================
 * SENTENCIAS DECLARATIVAS Y VARIABLES
 * ========================================================================= */

declarative_sentences  
    : declarative_sentences declarative_sentence
    | 
    ;

declarative_sentence
    : type variables_list ';'                           {   
                                                            registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable");
                                                            printValidStructure($1.obj, "Declaracion de variable/s"); 
                                                        }
    | COMPTIME primitive_type variables_list ';'        {
                                                            registerDeclaredVariables((Token) $2.obj, (ArraySymbolTableEntry) $3.obj, "COMPTIME");
                                                            printValidStructure($1.obj, "Declaracion de variable en tiempo de compilacion"); 
                                                        }
    | EXTENDS variables_list ';'                        {
                                                            registerInheritance((Token) $1.obj, (ArraySymbolTableEntry) $2.obj);
                                                            printValidStructure($1.obj, "Declaracion de herencia (EXTENDS)");
                                                        }
    | func_declaration ';'                              {   blockEndMissing = false; printValidStructure($1.obj, "Declaracion de funcion"); }
    | class_declaration ';'                             {   blockEndMissing = false; printValidStructure($1.obj, "Declaracion de clase"); }
    /*Errores*/
    | type variables_list error                         { registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable"); reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia."); }
    | type variables_list '=' expression ';'            { registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable"); reportErrorInLine( $1.obj," No se permite inicializar variables en su declaracion."); }
    | type variables_list '=' error ';'                 { registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable"); reportErrorInLine( $1.obj," No se permite inicializar variables en su declaracion."); yyerrflag = 0; }
    | type variables_list ASSIG expression ';'          { registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable"); reportErrorInLine( $1.obj," No se permite inicializar variables en su declaracion."); }
    | type variables_list ASSIG error ';'               { registerDeclaredVariables((Token) $1.obj, (ArraySymbolTableEntry) $2.obj, "variable"); reportErrorInLine( $1.obj," No se permite inicializar variables en su declaracion."); yyerrflag = 0; }
    | primitive_type ';'                                { reportErrorInLine( $1.obj," Falta de variables en la declaracion."); }
    | primitive_type error ';'                          { reportErrorInLine( $1.obj," Identificador invalido en la declaracion de variables."); yyerrflag = 0; }
    | COMPTIME primitive_type variables_list error      { registerDeclaredVariables((Token) $2.obj, (ArraySymbolTableEntry) $3.obj, "COMPTIME"); reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia."); }
    | COMPTIME primitive_type ';'                       { reportErrorInLine( $1.obj," Falta de variables en sentencia COMPTIME."); }
    | COMPTIME variables_list ';'                       { reportErrorInLine( $1.obj," Falta de tipo en la declaracion de variables en tiempo de compilacion (COMPTIME).");}
    | COMPTIME ';'                                      { reportErrorInLine( $1.obj," Falta de tipo y variables en sentencia COMPTIME.");}
    | EXTENDS ';'                                       { reportErrorInLine( $1.obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
    | EXTENDS variables_list error                      { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia EXTENDS."); }
    | func_declaration                                  { if (!blockEndMissing) { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la funcion."); } blockEndMissing = false; }
    | class_declaration                                 { if (!blockEndMissing) { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la clase."); } blockEndMissing = false; }
    ;

primitive_type
    : USHORTINT
    | DOUBLEF
    ;

type
    : primitive_type
    | ID
    ;

variables_list
    : variables_list ',' ID                             {
                                                            ArraySymbolTableEntry list = (ArraySymbolTableEntry) $1.obj;
                                                            
                                                            Token idTok = (Token) $3.obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            $$ = new ParserVal(list);
                                                        }
    | ID                                                {
                                                            ArraySymbolTableEntry list = new ArraySymbolTableEntry();
                                                            
                                                            Token idTok = (Token) $1.obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            $$ = new ParserVal(list);
                                                        
                                                        }
    /*Errores*/
    | variables_list ID                                 { reportErrorInLine( $1.obj," Falta de ',' en la declaracion de variables.");}
    ;


/* =========================================================================
 * DECLARACIÓN DE FUNCIONES Y PARÁMETROS
 * ========================================================================= */

func_declaration
    : func_header declarative_sentences BEGIN exe_sentences END
                                                        {
                                                            finishFunction(NodeCast($4.obj));
                                                            $$ = $1;
                                                        }
    /*Errores*/
    | FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END               { reportErrorInLine( $1.obj," Falta el tipo de la funcion.");}
    | FUNCTION ID '(' ')' declarative_sentences BEGIN exe_sentences END                                 { reportErrorInLine( $1.obj," Falta el tipo y parametros formales en la declaracion de la funcion.");}
    | type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la funcion.");}
    | type FUNCTION '(' ')' declarative_sentences BEGIN exe_sentences END                               { reportErrorInLine( $1.obj," Falta el nombre y parametros formales de la funcion.");}
    | method_prefix ')' declarative_sentences BEGIN exe_sentences END                                   { reportErrorInLine( $1.obj," Falta de parametros formales en la declaracion de la funcion."); closeFunction(); }
    | method_prefix formal_parameters ';' declarative_sentences BEGIN exe_sentences END                 { reportErrorInLine( $1.obj," Falta el ')' en los parametros de la funcion."); closeFunction(); }
    | func_name '(' ')' declarative_sentences BEGIN exe_sentences END                                   { reportErrorInLine( $1.obj," Falta de parametros formales en la declaracion de la funcion."); closeFunction(); }
    | func_name formal_parameters ')' declarative_sentences BEGIN exe_sentences END                     { reportErrorInLine( $1.obj," Falta el '(' en los parametros de la funcion."); closeFunction(); }
    | func_name '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END                 { reportErrorInLine( $1.obj," Falta el ')' en los parametros de la funcion."); closeFunction(); }
    | func_header declarative_sentences no_begin_exe_sentences END                                      { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la funcion."); closeFunction(); }
    | func_header declarative_sentences BEGIN exe_sentences error                                       { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la funcion."); blockEndMissing = true; closeFunction(); }
    ;

/* Encabezado completo de la funcion o metodo: nombre + parametros formales */
func_header
    : func_name '(' formal_parameters ')'               {
                                                            // Registra en la TS la lista ORDENADA de parametros formales (cada entrada tiene su nombre y su tipo).
                                                            // Se guarda aca (y no al final del END) para que una llamada recursiva dentro del cuerpo ya conozca los parametros.
                                                            SymbolTableEntry funcEntry = functionStack.peek();
                                                            if ($3.obj instanceof List) {
                                                                funcEntry.setParameters($3.obj);
                                                            }
                                                            $$ = $1;
                                                        }
    | method_prefix formal_parameters ')'               {
                                                            SymbolTableEntry funcEntry = functionStack.peek();
                                                            if ($2.obj instanceof List) {
                                                                funcEntry.setParameters($2.obj);
                                                            }
                                                            $$ = $1;
                                                        }
    ;

/* Nombre de la funcion: se registra con name mangling en el ambito actual y recien despues se abre el ambito propio de la funcion */
func_name
    : type FUNCTION ID                                  {
                                                            if (currentClass != null && functionStack.isEmpty()) {
                                                                reportErrorInLine($1.obj, " Se utilizo la palabra 'FUNCTION' en la declaracion de un metodo.");
                                                            }
                                                            $$ = openFunction((Token) $1.obj, (Token) $3.obj);
                                                        }
    ;

/* Encabezado de metodo sin FUNCTION */
method_prefix
    : type ID '('                                       {
                                                            if (currentClass == null || !functionStack.isEmpty()) {
                                                                reportErrorInLine($1.obj, " Falta la palabra 'FUNCTION' en la declaracion de la funcion.");
                                                            }
                                                            $$ = openFunction((Token) $1.obj, (Token) $2.obj);
                                                        }
    ;

formal_parameters
    : formal_parameters ',' formal_parameter            {
                                                            ArraySymbolTableEntry list = (ArraySymbolTableEntry) $1.obj;
                                                            if (list != null && $3.obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) $3.obj);
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    | formal_parameter                                  {
                                                            ArraySymbolTableEntry list = new ArraySymbolTableEntry();
                                                            if ($1.obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) $1.obj);
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    /*Errores*/
    | formal_parameters primitive_type ID                                                               { reportErrorInLine( $1.obj," Falta de ',' en los parametros formales de la funcion");}
    | error                                                                                             { reportErrorInLine( $1.obj," Parametros formales mal declarados."); }
    ;

formal_parameter
    : primitive_type ID                                 {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $2.obj;
                                                            $$ = new ParserVal(registerParameter(typeToken, idToken));
                                                        }
    | ID ID                                             {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $2.obj;
                                                            $$ = new ParserVal(registerParameter(typeToken, idToken));
                                                        }
    /*Errores*/
    | primitive_type                                                                                    { reportErrorInLine( $1.obj," Falta de nombre de parametro formal en declaracion de funcion."); }
    | ID                                                                                                { reportErrorInLine( $1.obj," Falta de tipo de parametro formal en declaracion de funcion."); }
    ;

real_parameters
    : expression_list                                   { $$ = $1; }
    ;

expression_list
    : expression_list ',' expression                    {
                                                            ArrayNode list = (ArrayNode) $1.obj;
                                                            if (list != null) {
                                                                list.add(NodeCast($3.obj));
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    | expression                                        {
                                                            ArrayNode list = new ArrayNode();
                                                            list.add(NodeCast($1.obj));
                                                            $$ = new ParserVal(list);
                                                        }
    /*Errores*/
    | expression_list error expression                  { reportErrorInLine( $1.obj," Falta de ',' en los parametros reales."); $$ = $1; }
    ;


/* =========================================================================
 * SENTENCIAS EJECUTABLES, SALIDA (POUT) Y RETORNO (RET)
 * ========================================================================= */

exe_sentences
    : exe_sentences exe_sentence                        {
                                                            Block block_exe = (Block) $1.obj;
                                                            Node sentence = NodeCast($2.obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            $$ = new ParserVal(block_exe);
                                                        }
    | exe_sentence                                      {
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast($1.obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            $$ = new ParserVal(block_exe);
                                                        }
    /*Errores*/
    | exe_sentences declarative_sentence                { reportErrorInLine( $2.obj," No se permiten sentencias declarativas dentro del bloque de sentencias ejecutables."); $$ = $1; }
    | declarative_sentence                              { reportErrorInLine( $1.obj," No se permiten sentencias declarativas dentro del bloque de sentencias ejecutables."); $$ = new ParserVal(new Block()); }
    ;

no_begin_exe_sentences
    : no_begin_exe_sentences exe_sentence               {
                                                            Block block_exe = (Block) $1.obj;
                                                            Node sentence = NodeCast($2.obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            $$ = new ParserVal(block_exe);
                                                        }
    | exe_sentence                                      {
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast($1.obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            $$ = new ParserVal(block_exe);
                                                        }
    ;

exe_sentence
    : assignation                                       {   printValidStructure($1.obj, "Asignacion"); }
    | control_structure ';'                             {   controlHadSemiError = false; printValidStructure($1.obj, "Estructura de control"); }
    | POUT '(' message_sentence ')' ';'                 {
                                                            $$ = new ParserVal(buildPout((Token) $1.obj, NodeCast($3.obj)));
                                                            printValidStructure($1.obj, "Print Out");
                                                        }
    | return                                            {   printValidStructure($1.obj, "Sentencia de retorno"); }
    /*Errores*/
    | control_structure                                 { if (!controlHadSemiError) { reportErrorInLine( $1.obj," Falta de ';' al final de la estructura de control."); } controlHadSemiError = false; }
    | END_IF ';'                                        { reportMissingBeginEndInIf($1.obj); }
    | POUT '(' message_sentence ')'                     { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    | POUT '(' ')' ';'                                  { reportErrorInLine( $1.obj," Falta argumento en sentencia pout.");}
    | POUT '(' ')'                                      { reportErrorInLine( $1.obj," Falta argumento en sentencia pout.");}
    | POUT '(' error                                    { reportErrorInLine( $1.obj," Argumento o delimitador invalido en sentencia pout.");}
    | ID '(' real_parameters ')' parameters_order ';'   { reportErrorInLine( $1.obj," Invocacion a funcion suelta no permitida como sentencia ejecutable (debe estar en una expresion).");}
    | ID '(' ')' parameters_order ';'                   { reportErrorInLine( $1.obj," Invocacion a funcion suelta y sin parametros reales no permitida.");}
    | ID '.' ID '(' real_parameters ')' parameters_order ';' { reportErrorInLine( $1.obj," Invocacion a metodo suelta no permitida como sentencia ejecutable (debe estar en una expresion).");}
    | ID '.' ID '(' ')' parameters_order ';'            { reportErrorInLine( $1.obj," Invocacion a metodo suelta y sin parametros reales no permitida.");}
    | ID '.' ID ';'                                     { reportErrorInLine( $1.obj," Acceso a atributo con '.' no permitido (debe usarse 'objeto[indice]') o invocacion a metodo suelta sin parentesis.");}
    ;

message_sentence
    : CHAIN                                             {
                                                            Token t = (Token) $1.obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                            $$ = new ParserVal(new Leaf(entry));
                                                        }
    | expression                                        { $$ = $1; }
    ;

return
    : RET '(' expression ')' ';'                        {
                                                            $$ = new ParserVal(buildReturn((Token) $1.obj, NodeCast($3.obj)));
                                                        }
    /*Errores*/
    | RET '(' expression ')'                            { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    | RET '(' ')' ';'                                   { reportErrorInLine( $1.obj," Falta de expresion de retorno en sentencia RET.");}
    | RET ';'                                           { reportErrorInLine( $1.obj," Falta de expresion de retorno en sentencia RET.");}
    | RET ID ';'                                        { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' en la sentencia RET.");}
    | RET CTE ';'                                       { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' en la sentencia RET.");}
    ;


/* =========================================================================
 * DECLARACIÓN DE CLASES (Temas 25, 29, 30)
 * ========================================================================= */

class_declaration
    : class_header declarative_sentences END            { currentClass = null; scope.exitScope(); $$ = $1; }
    /*Errores*/
    | CLASS BEGIN declarative_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la clase.");}
    | CLASS BEGIN error END                             { reportErrorInLine( $1.obj," Falta el nombre de la clase."); yyerrflag = 0; }
    | CLASS ID declarative_sentence declarative_sentences END { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la clase.");}
    | CLASS ID error ';' declarative_sentences END      { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la clase."); yyerrflag = 0; }
    | class_header declarative_sentences error          { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la clase."); blockEndMissing = true; currentClass = null; scope.exitScope(); }
    ;

class_header
    : CLASS ID BEGIN                                    {
                                                            $$ = openClass((Token) $2.obj);
                                                        }
    ;

index
    : ID
    | CTE
    ;


/* =========================================================================
 * ASIGNACIONES Y ACCESO POSICIONAL (Temas 25, 29)
 * ========================================================================= */

assignation
    : ID ASSIG expression ';' %prec ASSIG                                           {
                                                                                        Token idToken = (Token) $1.obj;
                                                                                        model.SymbolTableEntry entry = scope.checkScope(idToken.getLexeme());
                                                                                        if (entry == null) {
                                                                                            entry = SymbolTable.getEntry(idToken.getLexeme());
                                                                                        } else {
                                                                                            SymbolTable.releaseRawEntry(idToken.getLexeme());
                                                                                            entry.incrementRef();
                                                                                        }

                                                                                        boolean isDeclared = (entry != null && entry.getUse() != null);
                                                                                        if (!isDeclared) {
                                                                                            reportSemanticError(idToken, "La variable '" + idToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
                                                                                        }

                                                                                        Node left = new Leaf(entry);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        DataType resultType = checkTypes($2.obj,left,right);

                                                                                        // TEMA 22: Si la variable es COMPTIME, calculamos y guardamos su valor estático 
                                                                                        if (entry != null && "COMPTIME".equals(entry.getUse())) {
                                                                                            calculateStaticValue(idToken, entry, resultType, right);
                                                                                        }

                                                                                        // TEMA 25: Chequeo de asignacion cuando interviene una clase o instancia de clase
                                                                                        checkClassAssignment(idToken, entry, left, right);

                                                                                        Node assignNode = new Operation(":=", left, right);
                                                                                        assignNode.setType(left.getType());
                                                                                        $$ = new ParserVal(assignNode);
                                                                                    }

    | ID '[' index ']' '=' expression ';' %prec '=' /* --TEMA 29: indice constante o variable-- */
                                                                                    {
                                                                                        Token objToken = (Token) $1.obj;
                                                                                        Token indexToken = (Token) $3.obj;

                                                                                        Node left = positionalAccess(objToken, indexToken);
                                                                                        Node right = NodeCast($6.obj);

                                                                                        $$ = new ParserVal(new Operation("=", left, right));
                                                                                    }
    /*Errores*/
    | ID ASSIG expression                                                           { reportErrorInLine( $1.obj," Falta de ';' al final de la asignacion.");}
    | ID ASSIG ';'                                                                  { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG '-' ';'                                                              { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG '+' ';'                                                              { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG '*' ';'                                                              { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG '/' ';'                                                              { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG error ';'                                                            { reportErrorInLine( $1.obj," Expresion invalida en la sentencia de asignacion."); yyerrflag = 0; }
    | ID '[' index ']' '=' expression                                               { reportErrorInLine( $1.obj," Falta de ';' al final de la asignacion.");}
    | ID '[' index ']' '=' ';'                                                      { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID '[' index ']' ASSIG expression ';'                                         { reportErrorInLine( $1.obj," Se encontro un ':=' donde deberia haber un '='.");}
    | ID '[' ']' '=' expression ';'                                                 { reportErrorInLine( $1.obj," Falta el indice en el acceso posicional a atributo.");}
    | ID '[' error ']' '=' expression ';'                                           { reportErrorInLine( $1.obj," Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
    | ID '.' ID '=' expression ';'                                                  { reportErrorInLine( $1.obj," Acceso a atributo con '.' no permitido (debe usarse acceso posicional 'objeto[indice]').");}
    | ID '.' ID ASSIG expression ';'                                                { reportErrorInLine( $1.obj," Acceso a atributo con '.' no permitido (debe usarse acceso posicional 'objeto[indice]').");}
    | ID '=' expression ';'                                                         { reportErrorInLine( $1.obj," Se encontro un '=' donde deberia haber un ':='.");}
    | ID ';'                                                                        { reportMissingOpOrStructError($1.obj); }
    | ID '+' expression ';'                                                         { reportMissingOpOrStructError($1.obj); }
    | ID '-' expression ';'                                                         { reportMissingOpOrStructError($1.obj); }
    | ID '*' expression ';'                                                         { reportMissingOpOrStructError($1.obj); }
    | ID '/' expression ';'                                                         { reportMissingOpOrStructError($1.obj); }
    | ID '+' error ';'                                                              { reportMissingOpOrStructError($1.obj); yyerrflag = 0; }
    | ID '-' error ';'                                                              { reportMissingOpOrStructError($1.obj); yyerrflag = 0; }
    | ID '*' error ';'                                                              { reportMissingOpOrStructError($1.obj); yyerrflag = 0; }
    | ID '/' error ';'                                                              { reportMissingOpOrStructError($1.obj); yyerrflag = 0; }
    ; 


/* =========================================================================
 * EXPRESIONES, FACTORES E INVOCACIONES (Temas 8, 18, 20, 29, 34)
 * ========================================================================= */

expression
    : arith_expr %prec '='
    ;

arith_expr
    : arith_expr '+' term
                                                                                    {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);
                                                                                        
                                                                                        checkTypes($2.obj,left,right);

                                                                                        $$ = new ParserVal(buildArithNode("+", left, right));
                                                                                    }
    | arith_expr '-' term                                                           {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        checkTypes($2.obj,left,right);

                                                                                        $$ = new ParserVal(buildArithNode("-", left, right));
                                                                                    }
    | term %prec '='                                                                { 
                                                                                    $$ = $1; /* propagacion del ast, es como pasar el puntero */
                                                                                    }
    /*Errores*/
    | '+' term                                                                      { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '+'"); }
    | arith_expr '+' '+' term                                                       { reportErrorInLine( $2.obj," Operador '+' duplicado o falta de operando entre operadores."); }
    | arith_expr '-' '+' term                                                       { reportErrorInLine( $2.obj," Falta de operando entre los operadores '-' y '+'."); }
    | arith_expr '+' error                                                          { reportErrorInLine( $1.obj," Falta operando derecho para el operador '+'"); }
    | arith_expr '-' error                                                          { reportErrorInLine( $1.obj," Falta operando derecho para el operador '-'"); }
    ;

term
    : term '*' factor                                                               {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        checkTypes($2.obj,left,right);

                                                                                        $$ = new ParserVal(buildArithNode("*", left, right));
                                                                                    }
    | term '/' factor                                                               {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        checkTypes($2.obj,left,right);

                                                                                        $$ = new ParserVal(buildArithNode("/", left, right));
                                                                                    }
    | factor                                                                        { 
                                                                                    $$ = $1; 
                                                                                    }
    /*Errores*/
    | '*' factor                                                                    { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '*'"); }
    | '/' factor                                                                    { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '/'"); }
    | term '*' error                                                                { reportErrorInLine( $1.obj," Falta operando derecho para el operador '*'"); }
    | term '/' error                                                                { reportErrorInLine( $1.obj," Falta operando derecho para el operador '/'"); }
    | factor CTE                                                                    { reportErrorInLine( $1.obj," Falta de operador en la expresion."); }
    ;


factor
    : ID                                                                            {
                                                                                        Token t = (Token) $1.obj;
                                                                                        model.SymbolTableEntry entry = scope.checkScope(t.getLexeme());
                                                                                        if (entry == null) {
                                                                                            entry = SymbolTable.getEntry(t.getLexeme());
                                                                                            reportSemanticError(t, "La variable '" + t.getLexeme() + "' no fue declarada o no es visible en este ambito.");
                                                                                        } else {
                                                                                            SymbolTable.releaseRawEntry(t.getLexeme());
                                                                                            entry.incrementRef();
                                                                                        }
                                                                                        // TEMA 22: Sustitución de variable COMPTIME por nodo constante con su valor computado
                                                                                        if (entry != null && "COMPTIME".equals(entry.getUse())) {
                                                                                            if (entry.getValue() != null) {
                                                                                                String type = entry.getType();
                                                                                                String constLexeme;
                                                                                                if ("USHORTINT".equals(type)) {
                                                                                                    String s = entry.getValue().toString();
                                                                                                    constLexeme = s.endsWith("$us") ? s : (s + "$us");
                                                                                                } else {
                                                                                                    String s = entry.getValue().toString();
                                                                                                    constLexeme =s.replace('E', 'd').replace('e', 'd');
                                                                                                }
                                                                                                SymbolTableEntry constEntry = SymbolTable.lookupOrInsert(constLexeme, type);
                                                                                                $$ = new ParserVal(new Leaf(constEntry));
                                                                                            } else {
                                                                                                reportSemanticError(t, "La variable COMPTIME '" + t.getLexeme() + "' no posee un valor constante computado.");
                                                                                                $$ = new ParserVal(new Leaf(entry));
                                                                                            }
                                                                                        } else {
                                                                                            $$ = new ParserVal(new Leaf(entry));
                                                                                        }
                                                                                    }
    | CTE                                                                           {
                                                                                        Token t = (Token) $1.obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        $$ = new ParserVal(new Leaf(entry));
                                                                                    }
    | '-' CTE %prec UMINUS                                                          { 
                                                                                        ParserVal token = negativeRangeCheck((Token) $2.obj); //hacer el chequeo
                                                                                        Token negativeToken = (Token) token.obj;

                                                                                        SymbolTableEntry entry = SymbolTable.getEntry(negativeToken.getLexeme());

                                                                                        $$ = new ParserVal(new Leaf(entry));
                                                                                    }
    | ID '.' ID '('real_parameters')' parameters_order                              {
                                                                                        $$ = new ParserVal(invokeMethod((Token) $1.obj, (Token) $3.obj, (ArrayNode) $5.obj, (ArrayToken) $7.obj));
                                                                                    }
    | ID '('real_parameters')' parameters_order                                     {
                                                                                        $$ = new ParserVal(invokeFunction((Token) $1.obj, (ArrayNode) $3.obj, (ArrayToken) $5.obj));
                                                                                    }
    | inline_assig /* --TEMA 18: asignacion de ID o CTE en expresion-- */           {   
                                                                                        int line = getLineToken($1.obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");
                                                                                        }
    | ID '[' index ']' /* --TEMA 29: lectura de atributo por acceso posicional-- */ {
                                                                                        Token objToken = (Token) $1.obj;
                                                                                        Token indexToken = (Token) $3.obj;
                                                                                        $$ = new ParserVal(positionalAccess(objToken, indexToken));
                                                                                    }
    | TOUS '(' expression ')' /* --TEMA 34: conversion doublef a ushortint-- */     {
                                                                                        Node expression = NodeCast($3.obj);
                                                                                        $$ = new ParserVal(checkConversion($1.obj,expression));
                                                                                    }
    
    /*Errores*/
    | '(' expression ')'                                                            { reportErrorInLine( $1.obj, " No se permite el anidamiento de expresiones con parentesis."); $$ = $2; }
    | ID '(' ')' parameters_order                                                   { reportErrorInLine( $1.obj, " Falta de parametros reales en la invocacion a funcion."); $$ = new ParserVal(null); }
    | ID '.' ID '(' ')' parameters_order                                            { reportErrorInLine( $1.obj, " Falta de parametros reales en la invocacion a metodo."); $$ = new ParserVal(null); }
    /*--Errores TEMA 18--*/
    | ID ASSIG ID                                                                   { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    | ID ASSIG CTE                                                                  { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    | ID ASSIG '-' CTE                                                              { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    /*--Errores TEMA 29--*/
    | ID '.' ID                                                                     { reportErrorInLine( $1.obj, " Acceso a atributo con '.' no permitido (debe usarse acceso posicional 'objeto[indice]') o faltan los parentesis en la invocacion a metodo."); $$ = new ParserVal(null); }
    | ID '[' ']'                                                                    { reportErrorInLine( $1.obj, " Falta el indice en el acceso posicional a atributo."); }
    | ID '[' error ']'                                                              { reportErrorInLine( $1.obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
    /*Errores Tema_34*/
    | TOUS '(' ')'                                                                  { reportErrorInLine( $1.obj, " Falta de expresion dentro de TOUS()."); }
    | TOUS '(' expression error                                                     { reportErrorInLine( $1.obj, " No se cerro el parentesis de TOUS."); }
    ;

inline_assig
    : ID '=' ID                                                                     {
                                                                                        Token tokenLeft = (Token) $1.obj;
                                                                                        Token tokenRight = (Token) $3.obj;

                                                                                        Leaf left = new Leaf(resolveAndCheckVariable(tokenLeft));
                                                                                        Leaf right = new Leaf(resolveAndCheckVariable(tokenRight));

                                                                                        DataType resultType = checkTypes($2.obj,left,right);
                                                                                        if (left.getEntry() != null && "COMPTIME".equals(left.getEntry().getUse())) {
                                                                                            calculateStaticValue(tokenLeft, left.getEntry(), resultType, right);
                                                                                        }
                                                                                        $$ = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
    | ID '=' CTE                                                                    {

                                                                                        Token tokenLeft = (Token) $1.obj;
                                                                                        Token tokenRight = (Token) $3.obj;

                                                                                        Leaf left = new Leaf(resolveAndCheckVariable(tokenLeft));
                                                                                        Leaf right = new Leaf(SymbolTable.getEntry(tokenRight.getLexeme()));

                                                                                        DataType resultType = checkTypes($2.obj,left,right);
                                                                                        if (left.getEntry() != null && "COMPTIME".equals(left.getEntry().getUse())) {
                                                                                            calculateStaticValue(tokenLeft, left.getEntry(), resultType, right);
                                                                                        }
                                                                                        $$ = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
    | ID '=' '-' CTE                                                                {
                                                                                        Token tokenLeft = (Token) $1.obj;

                                                                                        ParserVal tokenRight = negativeRangeCheck((Token) $4.obj);
                                                                                        Token negativeToken = (Token) tokenRight.obj;

                                                                                        Leaf left = new Leaf(resolveAndCheckVariable(tokenLeft));
                                                                                        Leaf right = new Leaf(SymbolTable.getEntry(negativeToken.getLexeme()));

                                                                                        DataType resultType = checkTypes($2.obj,left,right);
                                                                                        if (left.getEntry() != null && "COMPTIME".equals(left.getEntry().getUse())) {
                                                                                            calculateStaticValue(tokenLeft, left.getEntry(), resultType, right);
                                                                                        }
                                                                                        $$ = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
    | ID '=' inline_assig                                                           {
                                                                                        Token tokenLeft = (Token) $1.obj;
                                                                                        Node right = NodeCast($3.obj);

                                                                                        Leaf left = new Leaf(resolveAndCheckVariable(tokenLeft));

                                                                                        DataType resultType = checkTypes($2.obj,left,right);
                                                                                        if (left.getEntry() != null && "COMPTIME".equals(left.getEntry().getUse())) {
                                                                                            calculateStaticValue(tokenLeft, left.getEntry(), resultType, right);
                                                                                        }
                                                                                        $$ = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
    ;

parameters_order /* --TEMA 20-- */
    : '[' constants_list ']'     { $$ = $2; }
    | '[' ']'                    { reportErrorInLine( $1.obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); $$ = new ParserVal(null); }
    |                            { $$ = new ParserVal(null); }
    ;

constants_list
    : CTE                        {
                                     ArrayToken list = new ArrayToken();
                                     list.add((Token) $1.obj);
                                     $$ = new ParserVal(list);
                                 }
    | constants_list ',' CTE     {
                                     ArrayToken list = (ArrayToken) $1.obj;
                                     if (list != null) {
                                         list.add((Token) $3.obj);
                                     }
                                     $$ = new ParserVal(list);
                                 }
    | constants_list CTE         { reportErrorInLine( $1.obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); $$ = new ParserVal(null); }
    ;


/* =========================================================================
 * ESTRUCTURAS DE CONTROL Y CONDICIONES (IF, REPEAT-WHILE)
 * ========================================================================= */

if_start
    : IF { controlDepth++; $$ = $1; }
    ;

repeat_start
    : REPEAT { controlDepth++; $$ = $1; }
    ;

control_structure
    : if_start '(' conditions ')' exe_sentences_block END_IF                                              {    
                                                                                                        exitControlBlock();
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast ($3.obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast($5.obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, null);
                                                                                                        $$ = new ParserVal(new Operation("IF", condition, body));

                                                                                                        printValidStructure($1.obj, "Sentencia IF");
                                                                                                    }
    | if_start '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                     {   
                                                                                                        exitControlBlock();
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast ($3.obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast($5.obj));
                                                                                                        Node blockElse = new UnaryOp("else", NodeCast($7.obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, blockElse);
                                                                                                        $$ = new ParserVal(new Operation("IF", condition, body));
                                                                                                        
                                                                                                        printValidStructure($1.obj, "Sentencia IF-ELSE"); 
                                                                                                    }
    | repeat_start exe_sentences_block WHILE '(' conditions ')'                                           {   
                                                                                                        exitControlBlock();
                                                                                                        Node body = new UnaryOp("cuerpo", NodeCast($2.obj));
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast($5.obj));
                                                                                                        $$ = new ParserVal(new Operation("REPEAT_WHILE", body, condition));

                                                                                                        printValidStructure($1.obj, "Sentencia REPEAT-WHILE"); 
                           
                                                                                                    }
    /*Errores IF*/
    | if_start conditions ')' exe_sentences_block END_IF                                                  { exitControlBlock(); reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | if_start '(' conditions exe_sentences_block END_IF                                                  { exitControlBlock(); reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | if_start conditions exe_sentences_block END_IF                                                      { exitControlBlock(); reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | if_start '(' conditions ')' exe_sentences_block error ';'                                           { exitControlBlock(); reportErrorInLine( $1.obj," Falta de 'END_IF'."); controlHadSemiError = true; yyerrflag = 0; }    
    /*Errores IF-ELSE*/
    | if_start conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                         { exitControlBlock(); reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | if_start '(' conditions exe_sentences_block ELSE exe_sentences_block END_IF                         { exitControlBlock(); reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | if_start conditions exe_sentences_block ELSE exe_sentences_block END_IF                             { exitControlBlock(); reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | if_start '(' conditions ')' exe_sentences_block ELSE exe_sentences_block error ';'                  { exitControlBlock(); reportErrorInLine( $1.obj," Falta de 'END_IF'."); controlHadSemiError = true; yyerrflag = 0; }  
    /*Errores WHILE */
    | repeat_start exe_sentences_block WHILE conditions ')'                                               { exitControlBlock(); reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | repeat_start exe_sentences_block WHILE '(' conditions                                               { exitControlBlock(); reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | repeat_start exe_sentences_block WHILE conditions                                                   { exitControlBlock(); reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | repeat_start exe_sentences_block error '(' conditions ')'                                           { exitControlBlock(); reportErrorInLine( $1.obj," Falta la palabra 'WHILE' en la estructura de control."); yyerrflag = 0; }
    | repeat_start exe_sentences_block error WHILE '(' conditions ')'                                     { exitControlBlock(); reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' en el bloque de sentencias."); yyerrflag = 0; }
    | repeat_start BEGIN exe_sentences WHILE '(' conditions ')'                                           { exitControlBlock(); reportErrorInLine( $2.obj," Falta del delimitador 'END' en el bloque de sentencias.");}
    | repeat_start WHILE '(' conditions ')'                                                               { exitControlBlock(); reportErrorInLine( $1.obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
    | repeat_start error WHILE '(' conditions ')'                                                         { exitControlBlock(); reportErrorInLine( $1.obj," Falta de sentencias ejecutables luego del 'REPEAT'."); yyerrflag = 0; }
    ;

conditions
    : expression comparator expression                                                              {   
                                                                                                        Node left = NodeCast($1.obj);
                                                                                                        Node right = NodeCast($3.obj);

                                                                                                        Token comparatorToken = (Token) $2.obj;

                                                                                                        checkConditionTypes($2.obj,left,right);

                                                                                                        $$ = new ParserVal(new Operation(comparatorToken.getLexeme(), left, right));

                                                                                                        printValidStructure($1.obj, "Condicion"); }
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
    : exe_sentence                                       {
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast($1.obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            $$ = new ParserVal(block_exe);
                                                        }
    | BEGIN exe_sentences END ';'                       {
                                                            $$ = $2; //pasar al de exe_sentences (puntero)
                                                        }
    /* error */
    | BEGIN exe_sentences END                           { reportErrorInLine( $3.obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
    ;

%%

/* =========================================================================
 * SECCIÓN A: ESTADO DEL PARSER, ÁMBITOS Y AST
 * ========================================================================= */

private Lexer lexer;

//guardar errores sintacticos
private java.util.List<String> syntaxErrors = new java.util.ArrayList<>();

//guardar errores semanticos
private java.util.List<String> semanticErrors = new java.util.ArrayList<>();

//manejo de errores de 'error' y los propios mensajes que creamos
public boolean customErrorMade;

//bandera local a la sentencia actual para no usar hasErrors() global al informar estructuras validas
private boolean currentSentenceHasError = false;

//banderas para evitar reportar falta de ';' en cascada cuando el delimitador de cierre ya falto
private boolean blockEndMissing = false;
private boolean controlHadSemiError = false;
private boolean firstTokenSeen = false;
private boolean firstTokenWasId = false;

//Usado en chequeo de limites estrictos con BigDecimal
private static final java.math.BigDecimal MIN_DOUBLEF_NEG = new java.math.BigDecimal("-1.7976931348623157E+308");
private static final java.math.BigDecimal MAX_DOUBLEF_NEG = new java.math.BigDecimal("-2.2250738585072014E-308");

private Scope scope = new Scope();
private Node rootAST;
private SymbolTableEntry currentClass = null;

// Funciones abiertas (la de arriba es la que se esta declarando). Es una pila porque las funciones pueden anidarse (aa contiene aaa)
private Deque<SymbolTableEntry> functionStack = new ArrayDeque<>();
private int controlDepth = 0;

private void exitControlBlock() {
    if (controlDepth > 0) {
        controlDepth--;
    }
}

// Subarbol independiente con el cuerpo ejecutable de cada funcion/metodo (nombre con ambito -> raiz del subarbol), en orden de declaracion
private Map<String, Node> functionASTs = new LinkedHashMap<>();

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    int token = lexer.yylex();
    this.yylval = lexer.getYYLVal();
    if (!firstTokenSeen) {
        firstTokenSeen = true;
        firstTokenWasId = (token == ID);
    }
    return token;
}

public Node getAST() {
    return this.rootAST;
}

private Node NodeCast(Object obj) {
    if (obj instanceof Node) {
        return (Node) obj;
    }
    return null;
}

private void printValidStructure(Object symbolObj, String structureName) {
    if (!currentSentenceHasError) {
        // Se comenta la impresion de estructuras sintacticas (salida de TP2)
        // int line = getLineToken(symbolObj);
        // System.out.println(structureName + ", en linea " + line + ". \n");
    }
    currentSentenceHasError = false;
}

private SymbolTableEntry resolveAndCheckVariable(Token t) {
    SymbolTableEntry entry = scope.checkScope(t.getLexeme());
    if (entry == null) {
        entry = SymbolTable.getEntry(t.getLexeme());
        reportSemanticError(t, "La variable '" + t.getLexeme() + "' no fue declarada o no es visible en este ambito.");
    } else {
        SymbolTable.releaseRawEntry(t.getLexeme());
        entry.incrementRef();
    }
    return entry;
}


/* =========================================================================
 * SECCIÓN B: SEMÁNTICA DE CLASES, HERENCIA Y OBJETOS (Temas 25, 29, 30)
 * ========================================================================= */

// Registra en la TS las variables o atributos de clase declarados en una sentencia declarativa
private void registerDeclaredVariables(Token typeToken, ArraySymbolTableEntry varList, String use) {
    if (typeToken == null || varList == null) {
        return;
    }
    String typeName = typeToken.getLexeme();

    // Validacion de tipo del usuario (clases): Si no es primitivo, DEBE estar declarado y visible como clase en el ambito actual
    boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
    if (!isPrimitive) {
        SymbolTableEntry classEntry = scope.checkScope(typeName);
        SymbolTable.releaseRawEntry(typeName);
        if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
            reportSemanticError(typeToken, "El tipo '" + typeName + "' no es un tipo valido o no esta declarado.");
            return;
        }
        classEntry.incrementRef();
        typeName = classEntry.getLexeme();
    }

    for (SymbolTableEntry originalEntry : varList) {
        if (originalEntry == null) {
            continue;
        }
        String originalName = originalEntry.getLexeme();

        if (originalEntry.getType() != null || scope.isLocal(originalName)) {
            registerSemanticError("La variable '" + originalName + "' ya ha sido declarada anteriormente.");
        } else {
            String scopeName = scope.mangling(originalName);

            SymbolTableEntry scopedEntry = new SymbolTableEntry(scopeName, typeName);
            scopedEntry.setUse(use);

            SymbolTable.putEntry(scopeName, scopedEntry);
            SymbolTable.releaseRawEntry(originalName);

            // Si la declaracion esta directamente dentro de una clase (no dentro de un metodo), es un atributo de esa clase
            if (currentClass != null && functionStack.isEmpty()) {
                ((ArraySymbolTableEntry) currentClass.getClassAttributes()).add(scopedEntry);
            }
        }
    }
}

// Abre la declaracion de una clase, registra su entrada con name mangling en la TS y abre su propio ambito
private ParserVal openClass(Token idToken) {
    String className = idToken.getLexeme();
    String mangledName = scope.mangling(className);
    SymbolTableEntry rawEntry = SymbolTable.getEntry(className);

    // No se permiten clases, funciones o variables con el mismo nombre dentro de un mismo ambito
    boolean alreadyDeclared = scope.isLocal(className) || (rawEntry != null && rawEntry.getUse() != null);
    if (alreadyDeclared) {
        registerSemanticError("La variable '" + className + "' ya ha sido declarada anteriormente.");
        SymbolTable.releaseRawEntry(className);
        scope.newScope(className + "#redeclarada");
        return new ParserVal();
    }

    SymbolTableEntry classEntry = new SymbolTableEntry(mangledName, null);
    classEntry.setUse("nombre de clase");
    classEntry.setClassAttributes(new ArraySymbolTableEntry());
    classEntry.setClassMethods(new HashMapStringSymbolTableEntry());
    classEntry.setInheritsFrom(new ArrayStrings());

    SymbolTable.putEntry(mangledName, classEntry);
    SymbolTable.releaseRawEntry(className); // el lexema sin ambito que cargo el lexico ya no se usa

    currentClass = classEntry; // Marca cuál es la clase actual
    scope.newScope(className); // ambito de la clase: sus metodos se registran como metodo:main:clase
    return new ParserVal(idToken);
}

// TEMA 30: procesa la sentencia EXTENDS dentro de una clase (herencia multiple en orden de declaracion)
private void registerInheritance(Token extendsToken, ArraySymbolTableEntry parentEntries) {
    if (currentClass != null) {
        ArrayStrings inherits = (ArrayStrings) currentClass.getInheritsFrom();
        // variables_list devuelve la lista de entradas crudas de las clases padres en orden de declaracion
        for (SymbolTableEntry rawParent : parentEntries) {
            String parentName = rawParent.getLexeme();
            SymbolTableEntry parentEntry = scope.checkScope(parentName);
            SymbolTable.releaseRawEntry(parentName);

            // Chequeamos que la clase padre exista y sea visible en el ambito actual con uso "nombre de clase"
            if (parentEntry == null || !"nombre de clase".equals(parentEntry.getUse())) {
                reportSemanticError(extendsToken, "La clase '" + parentName + "' no fue declarada.");
            } else if (parentEntry == currentClass) {
                reportSemanticError(extendsToken, "Una clase no puede heredar de si misma.");
            // Evitamos agregar clases repetidas a la lista de herencia
            } else {
                parentEntry.incrementRef();
                if (!inherits.contains(parentEntry.getLexeme())) {
                    inherits.add(parentEntry.getLexeme());
                }
            }
        }
    } else {
        reportSemanticError(extendsToken, "La sentencia 'EXTENDS' solo puede usarse dentro de una clase.");
    }
}

// TEMA 29: valida un acceso posicional ID[index] (tanto de lectura como de asignacion) y arma el nodo del AST.
// Chequeos: el objeto es una instancia de clase declarada, el indice es entero y determinable en compilacion,
// y esta dentro del rango [0, N-1] de atributos de la clase (propios + heredados).
// Devuelve Operation("[]", objeto, indice) con el tipo del atributo accedido; ante un error informa y devuelve null.
private Node positionalAccess(Token objToken, Token indexToken) {
    
    // 1) El objeto debe estar declarado y ser visible
    SymbolTableEntry objEntry = scope.checkScope(objToken.getLexeme());
    if (objEntry == null) {
        objEntry = SymbolTable.getEntry(objToken.getLexeme()); // transitorio: variables que aun se registran sin name mangling
    } else {
        SymbolTable.releaseRawEntry(objToken.getLexeme());
        objEntry.incrementRef();
    }
    if (objEntry == null || objEntry.getUse() == null) {
        reportSemanticError(objToken, "La variable '" + objToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
        return null;
    }

    // 2) El tipo del objeto debe ser una clase declarada
    SymbolTableEntry classEntry = SymbolTable.getEntry(objEntry.getType());
    if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
        reportSemanticError(objToken, "'" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
        return null;
    }

    // 3) El indice debe existir; si es un identificador debe ser una variable o un parametro
    boolean indexIsConstant = indexToken.getIdToken() == CTE;
    SymbolTableEntry indexEntry = scope.checkScope(indexToken.getLexeme());
    if (indexEntry == null) {
        indexEntry = SymbolTable.getEntry(indexToken.getLexeme()); // constantes y variables sin name mangling
    } else {
        SymbolTable.releaseRawEntry(indexToken.getLexeme());
        indexEntry.incrementRef();
    }
    if (indexEntry == null || (!indexIsConstant && indexEntry.getUse() == null)) {
        reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' no fue declarado o no es visible en este ambito.");
        return null;
    }
    if (!indexIsConstant && !"variable".equals(indexEntry.getUse()) && !"parametro".equals(indexEntry.getUse()) && !"COMPTIME".equals(indexEntry.getUse())) {
        reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' debe ser una constante o una variable.");
        return null;
    }

    // 4) El indice debe ser entero (USHORTINT)
    if (!"USHORTINT".equals(indexEntry.getType())) {
        reportSemanticError(indexToken, "El indice del acceso posicional debe ser de tipo entero (USHORTINT).");
        return null;
    }

    // 5) Obtener atributos de la clase (propios + heredados) y verificar que no sea vacia
    List<SymbolTableEntry> attributes = SymbolTable.getAllAttributes(classEntry);
    if (attributes.isEmpty()) {
        reportSemanticError(indexToken, "La clase '" + classEntry.getLexeme() + "' no tiene atributos.");
        return null;
    }

    // 6) Determinar si el indice e CTE o COMPTIME;  o es variable/parametro comun
    boolean isStaticIndex = indexIsConstant || ("COMPTIME".equals(indexEntry.getUse()) && indexEntry.getValue() != null);

    String resolvedAttributeType;

    if (isStaticIndex) {
        // CTE/COmptime se valida rango [0, N-1] en compilacion y admite clases heterogeneas (diferentes tipos)
        String indexText = indexIsConstant ? indexToken.getLexeme() : indexEntry.getValue().toString();
        int position;
        try {
            position = Integer.parseInt(indexText.replace("$us", ""));
        } catch (NumberFormatException e) {
            reportSemanticError(indexToken, "No se pudo determinar el valor entero del indice '" + indexToken.getLexeme() + "'.");
            return null;
        }

        if (position < 0 || position >= attributes.size()) {
            reportSemanticError(indexToken, "Indice " + position + " fuera de rango: la clase '" + classEntry.getLexeme() + "' tiene " + attributes.size() + " atributos (rango valido [0, " + (attributes.size() - 1) + "]).");
            return null;
        }
        resolvedAttributeType = attributes.get(position).getType();

    } else {
        // cuando es variable/parametro comun ( usa variable comun o parametro USHORTINT): cuando la clase solo tiene de 1 tipo
        resolvedAttributeType = SymbolTable.getAttTypeUnique(classEntry); //verifica por cada atributo y devuelve null si son diferentes, o el tipo si es que son todos iguales
        if (resolvedAttributeType == null) {
            reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' debe poder determinarse en tiempo de compilacion (constante o variable COMPTIME) porque la clase '" + classEntry.getLexeme() + "' tiene atributos de distinto tipo.");
            return null;
        }
    }

    // 7) Nodo del AST con el tipo del atributo resuelto
    Node left = new Leaf(objEntry);
    Node right = new Leaf(indexEntry);
    Node accessNode = new Operation("[]", left, right);
    accessNode.setType(resolvedAttributeType);
    return accessNode;
}

// TEMA 25: valida asignaciones donde el lado izquierdo o el derecho involucran una clase o instancia de clase
private void checkClassAssignment(Token idToken, SymbolTableEntry entry, Node left, Node right) {
    if (entry != null && "nombre de clase".equals(entry.getUse())) {
        reportSemanticError(idToken, "'" + idToken.getLexeme() + "' es un nombre de clase, no una instancia.");
        return;
    }

    SymbolTableEntry leftClass = null;
    if (left.getType() != null) {
        leftClass = SymbolTable.getEntry(left.getType());
    }
    boolean leftIsClass = leftClass != null && "nombre de clase".equals(leftClass.getUse());

    SymbolTableEntry rightClass = null;
    if (right != null && right.getType() != null) {
        rightClass = SymbolTable.getEntry(right.getType());
    }
    boolean rightIsClass = rightClass != null && "nombre de clase".equals(rightClass.getUse());

    if (leftIsClass && rightIsClass) {
        if (!SymbolTable.areStructurallyCompatible(leftClass, rightClass)) {
            reportSemanticError(idToken, "Asignacion estructural invalida: la clase '" + leftClass.getLexeme() + "' y la clase '" + rightClass.getLexeme() + "' no poseen la misma estructura.");
        }
    } else if (leftIsClass && right != null && right.getType() != null) {
        reportSemanticError(idToken, "Incompatibilidad de tipos en asignacion: no se puede asignar una expresion de tipo '" + right.getType() + "' a la instancia '" + idToken.getLexeme() + "' de clase '" + leftClass.getLexeme() + "'.");
    } else if (rightIsClass && left.getType() != null) {
        reportSemanticError(idToken, "Incompatibilidad de tipos en asignacion: no se puede asignar una instancia de la clase '" + rightClass.getLexeme() + "' a la variable '" + idToken.getLexeme() + "' de tipo '" + left.getType() + "'.");
    }
}


/* =========================================================================
 * SECCIÓN C: SEMÁNTICA DE FUNCIONES, MÉTODOS, RETORNO Y SALIDA (Tema 20, RET, POUT)
 * ========================================================================= */

// Registra el encabezado inicial de una funcion o metodo con name mangling y abre su propio ambito
private ParserVal openFunction(Token typeToken, Token idToken) {
    String typeName = typeToken.getLexeme();
    String funcName = idToken.getLexeme();

    // El tipo de retorno debe ser primitivo o una clase declarada y visible en el ambito actual
    boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
    if (!isPrimitive) {
        SymbolTableEntry classEntry = scope.checkScope(typeName);
        SymbolTable.releaseRawEntry(typeName);
        if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
            reportSemanticError(typeToken, "El tipo de retorno '" + typeName + "' no es un tipo valido o no esta declarado.");
        } else {
            classEntry.incrementRef();
            typeName = classEntry.getLexeme();
        }
    }

    // Name mangling: la funcion pertenece al ambito donde se declara (ej: aa:main). Los parametros y
    // las variables locales llevaran el ambito de la propia funcion (ej: x:main:aa).
    String mangledName = scope.mangling(funcName);
    SymbolTableEntry funcEntry = new SymbolTableEntry(mangledName, null);
    boolean isMethod = (currentClass != null && functionStack.isEmpty());

    funcEntry.setReturnType(typeName);
    funcEntry.setParameters(new ArraySymbolTableEntry());
    if (isMethod) {
        funcEntry.setUse("metodo");
    } else {
        funcEntry.setUse("funcion");
    }

    // Se permite el mismo nombre en distintos ambitos, pero no dos veces en el mismo
    String scopeName = funcName;
    if (scope.isLocal(funcName)) {
        reportSemanticError(idToken, "La funcion '" + funcName + "' ya fue declarada en este ambito.");
        // El cuerpo se analiza igual, pero en un ambito aparte para que sus parametros no choquen con los de la primera declaracion
        scopeName = funcName + "#redeclarada";
    } else {
        SymbolTable.putEntry(mangledName, funcEntry);
        if (isMethod) {
            // registra el metodo en la lista de metodos de la clase actual
            ((HashMapStringSymbolTableEntry) currentClass.getClassMethods()).put(funcName, funcEntry);
        }
    }
    SymbolTable.releaseRawEntry(funcName); // el lexema sin ambito que cargo el lexico ya no se usa

    functionStack.push(funcEntry);
    scope.newScope(scopeName); // abre el ambito de la funcion: desde aca hasta su END
    return new ParserVal(idToken);
}

// Registra un parametro formal en la TS con name mangling del ambito de la funcion actual (ej: x:main:aa).
// Informa error si ya hay un parametro con ese nombre en la misma funcion o si el tipo clase no existe.
private SymbolTableEntry registerParameter(Token typeToken, Token idToken) {
    String typeName = typeToken.getLexeme();
    String paramName = idToken.getLexeme();

    boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
    if (!isPrimitive) {
        SymbolTableEntry classEntry = scope.checkScope(typeName);
        SymbolTable.releaseRawEntry(typeName);
        if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
            reportSemanticError(typeToken, "El tipo '" + typeName + "' del parametro '" + paramName + "' no es un tipo valido o no esta declarado.");
        } else {
            classEntry.incrementRef();
            typeName = classEntry.getLexeme();
        }
    }

    String mangledName = scope.mangling(paramName);
    SymbolTableEntry paramEntry = new SymbolTableEntry(mangledName, null);
    paramEntry.setUse("parametro");
    paramEntry.setType(typeName);

    if (scope.isLocal(paramName)) {
        reportSemanticError(idToken, "El parametro '" + paramName + "' ya fue declarado en este ambito.");
    } else {
        SymbolTable.putEntry(mangledName, paramEntry);
    }
    SymbolTable.releaseRawEntry(paramName); // el lexema sin ambito que cargo el lexico ya no se usa
    return paramEntry;
}

// Asocia el subarbol ejecutable de la funcion a su entrada de la TS y cierra su ambito
private void finishFunction(Node functionBody) {
    SymbolTableEntry funcEntry = functionStack.peek();

    // El cuerpo ejecutable de la funcion es un subarbol independiente del arbol del programa principal:
    // queda referenciado desde su entrada en la TS y NO se agrega al AST de main.
    funcEntry.setAstRootReference(functionBody);
    // Una funcion redeclarada (error) no esta en la TS: no se registra su subarbol para no pisar el de la primera declaracion
    if (SymbolTable.getEntry(funcEntry.getLexeme()) == funcEntry) {
        functionASTs.put(funcEntry.getLexeme(), functionBody);
    }

    closeFunction(); // sale del ambito de la funcion
}

public Map<String, Node> getFunctionASTs() {
    return this.functionASTs;
}

// Cierra la funcion que se estaba declarando: la saca de la pila y vuelve al ambito que la contiene
private void closeFunction() {
    if (!functionStack.isEmpty()) {
        functionStack.pop();
    }
    scope.exitScope();
}

// Resuelve y valida una invocacion directa a funcion o metodo propio/heredado: ID(real_parameters) parameters_order
private Node invokeFunction(Token funcToken, ArrayNode realArgs, ArrayToken orderTokens) {
    SymbolTableEntry funcEntry = scope.checkScope(funcToken.getLexeme());
    if (funcEntry == null && currentClass != null) {
        funcEntry = SymbolTable.findMethod(currentClass, funcToken.getLexeme());
    }
    SymbolTable.releaseRawEntry(funcToken.getLexeme());

    if (funcEntry == null || (!"funcion".equals(funcEntry.getUse()) && !"metodo".equals(funcEntry.getUse()))) {
        reportSemanticError(funcToken, "La funcion '" + funcToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
        return null;
    }

    funcEntry.incrementRef();
    return buildFunctionCall(funcToken, funcEntry, realArgs, orderTokens);
}

// Resuelve y valida una invocacion a metodo sobre una instancia: ID.ID(real_parameters) parameters_order
private Node invokeMethod(Token objToken, Token methodToken, ArrayNode realArgs, ArrayToken orderTokens) {
    SymbolTableEntry objEntry = scope.checkScope(objToken.getLexeme());
    if (objEntry == null) {
        objEntry = SymbolTable.getEntry(objToken.getLexeme());
    } else {
        SymbolTable.releaseRawEntry(objToken.getLexeme());
        objEntry.incrementRef();
    }
    SymbolTable.releaseRawEntry(methodToken.getLexeme());

    if (objEntry == null || objEntry.getUse() == null) {
        reportSemanticError(objToken, "La variable '" + objToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
        return null;
    }

    SymbolTableEntry classEntry = SymbolTable.getEntry(objEntry.getType());
    if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
        reportSemanticError(objToken, "'" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
        return null;
    }

    SymbolTableEntry methodEntry = SymbolTable.findMethod(classEntry, methodToken.getLexeme());
    if (methodEntry == null) {
        reportSemanticError(methodToken, "El metodo '" + methodToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
        return null;
    }

    methodEntry.incrementRef();
    Node callNode = buildFunctionCall(methodToken, methodEntry, realArgs, orderTokens);
    if (callNode == null) {
        return null;
    }

    Node left = new Leaf(objEntry);
    Node accessNode = new Operation(".", left, callNode);
    accessNode.setType(callNode.getType());
    return accessNode;
}

// TEMA 20 e invocaciones: valida una llamada a funcion o metodo (cantidad y compatibilidad de parametros reales
// respecto de los formales, y validez de la lista opcional de orden de evaluacion [c1, c2, ...]).
// Genera los nodos de copia por valor (paramFormal := argReal) en el orden de evaluacion y devuelve el nodo FuncCall.
private Node buildFunctionCall(Token callToken, SymbolTableEntry funcEntry, ArrayNode realArgs, ArrayToken orderTokens) {
    ArraySymbolTableEntry formalParams = (ArraySymbolTableEntry) funcEntry.getParameters();
    if (formalParams == null) {
        formalParams = new ArraySymbolTableEntry();
    }
    if (realArgs == null) {
        realArgs = new ArrayNode();
    }

    // Cantidad de parametros reales vs. formales
    if (realArgs.size() != formalParams.size()) {
        reportSemanticError(callToken, "Cantidad incorrecta de parametros en la invocacion a '" + callToken.getLexeme() + "': se esperaban " + formalParams.size() + " y se recibieron " + realArgs.size() + ".");
        return null;
    }

    // Compatibilidad de tipos de cada parametro real con su parametro formal correspondiente
    boolean hasError = false;
    for (int i = 0; i < formalParams.size(); i++) {
        SymbolTableEntry formalParam = formalParams.get(i);
        Node realArg = realArgs.get(i);
        if (realArg != null && realArg.getType() != null && formalParam.getType() != null) {
            String formalType = formalParam.getType();
            String realType = realArg.getType();

            SymbolTableEntry formalClass = SymbolTable.getEntry(formalType);
            SymbolTableEntry realClass = SymbolTable.getEntry(realType);
            boolean formalIsClass = formalClass != null && "nombre de clase".equals(formalClass.getUse());
            boolean realIsClass = realClass != null && "nombre de clase".equals(realClass.getUse());

            if (formalIsClass && realIsClass) {
                if (!SymbolTable.areStructurallyCompatible(formalClass, realClass)) {
                    reportSemanticError(callToken, "Tipo incompatible en el parametro " + (i + 1) + " ('" + formalParam.getLexeme() + "') de '" + callToken.getLexeme() + "': las clases '" + formalType + "' y '" + realType + "' no poseen la misma estructura.");
                    hasError = true;
                }
            } else if (!formalIsClass && !realIsClass) {
                DataType comp = CompatibilityMatrix.getAssignmentType(
                    DataType.of(formalType),
                    DataType.of(realType)
                );
                if (comp == DataType.ERROR) {
                    reportSemanticError(callToken, "Tipo incompatible en el parametro " + (i + 1) + " ('" + formalParam.getLexeme() + "') de '" + callToken.getLexeme() + "': se esperaba '" + formalType + "' y se recibio '" + realType + "'.");
                    hasError = true;
                }
            } else {
                reportSemanticError(callToken, "Tipo incompatible en el parametro " + (i + 1) + " ('" + formalParam.getLexeme() + "') de '" + callToken.getLexeme() + "': se esperaba '" + formalType + "' y se recibio '" + realType + "'.");
                hasError = true;
            }
        }
    }

    // Validacion del orden opcional de evaluacion de parametros [c1, c2, ...]
    List<Integer> evaluationOrder = new ArrayList<Integer>();
    if (orderTokens != null) {
        if (orderTokens.size() != formalParams.size()) {
            reportSemanticError(callToken, "La cantidad de constantes en el orden de evaluacion (" + orderTokens.size() + ") no coincide con el numero de parametros de '" + callToken.getLexeme() + "' (" + formalParams.size() + ").");
            hasError = true;
        }
        for (Token cteToken : orderTokens) {
            SymbolTableEntry cteEntry = SymbolTable.getEntry(cteToken.getLexeme());
            if (cteEntry == null || !"USHORTINT".equals(cteEntry.getType())) {
                reportSemanticError(cteToken, "La constante '" + cteToken.getLexeme() + "' en el orden de evaluacion debe ser de tipo entero (USHORTINT).");
                hasError = true;
            } else {
                try {
                    int pos = Integer.parseInt(cteToken.getLexeme().replace("$us", ""));
                    if (pos < 1 || pos > formalParams.size()) {
                        reportSemanticError(cteToken, "Posicion " + pos + " fuera de rango en el orden de evaluacion de '" + callToken.getLexeme() + "' (rango valido [1, " + formalParams.size() + "]).");
                        hasError = true;
                    } else if (evaluationOrder.contains(pos)) {
                        reportSemanticError(cteToken, "La posicion " + pos + " esta repetida en el orden de evaluacion de parametros de '" + callToken.getLexeme() + "'.");
                        hasError = true;
                    } else {
                        evaluationOrder.add(pos);
                    }
                } catch (NumberFormatException e) {
                    reportSemanticError(cteToken, "Constante entera invalida en el orden de evaluacion: '" + cteToken.getLexeme() + "'.");
                    hasError = true;
                }
            }
        }
    }

    if (hasError) {
        return null;
    }

    // Generacion de nodos de copia (parametro formal := parametro real) en el orden de evaluacion correspondiente
    ArrayNode copyNodes = new ArrayNode();
    if (!evaluationOrder.isEmpty()) {
        for (int pos : evaluationOrder) {
            SymbolTableEntry formalParam = formalParams.get(pos - 1);
            Node realArg = realArgs.get(pos - 1);
            Node left = new Leaf(formalParam);
            Node copyNode = new Operation(":=", left, realArg);
            copyNode.setType(formalParam.getType());
            copyNodes.add(copyNode);
        }
    } else {
        for (int i = 0; i < formalParams.size(); i++) {
            SymbolTableEntry formalParam = formalParams.get(i);
            Node realArg = realArgs.get(i);
            Node left = new Leaf(formalParam);
            Node copyNode = new Operation(":=", left, realArg);
            copyNode.setType(formalParam.getType());
            copyNodes.add(copyNode);
        }
    }

    FuncCall callNode = new FuncCall(funcEntry, copyNodes, evaluationOrder);
    if (funcEntry.getReturnType() != null) {
        callNode.setType(funcEntry.getReturnType().toString());
    }
    return callNode;
}

// Valida la sentencia RET(expression) verificando el contexto de funcion y compatibilidad del tipo retornado
private Node buildReturn(Token retToken, Node exprNode) {
    if (functionStack.isEmpty()) {
        reportSemanticError(retToken, "La sentencia 'RET' solo puede utilizarse dentro del cuerpo de una funcion o metodo.");
        return null;
    }

    SymbolTableEntry currentFunc = functionStack.peek();
    String expectedType = null;
    if (currentFunc.getReturnType() != null) {
        expectedType = currentFunc.getReturnType().toString();
    }

    if (exprNode != null && exprNode.getType() != null && expectedType != null) {
        String actualType = exprNode.getType();
        boolean expectedIsPrimitive = expectedType.equals("USHORTINT") || expectedType.equals("DOUBLEF");
        SymbolTableEntry expectedClass = SymbolTable.getEntry(expectedType);
        boolean expectedIsClass = expectedClass != null && "nombre de clase".equals(expectedClass.getUse());

        // Solo chequeamos si el tipo de retorno declarado de la funcion es valido
        if (expectedIsPrimitive || expectedIsClass) {
            SymbolTableEntry actualClass = SymbolTable.getEntry(actualType);
            boolean actualIsClass = actualClass != null && "nombre de clase".equals(actualClass.getUse());

            if (expectedIsClass && actualIsClass) {
                if (!SymbolTable.areStructurallyCompatible(expectedClass, actualClass)) {
                    reportSemanticError(retToken, "Tipo de retorno incompatible en '" + currentFunc.getLexeme() + "': las clases '" + expectedType + "' y '" + actualType + "' no poseen la misma estructura.");
                }
            } else if (!expectedIsClass && !actualIsClass) {
                DataType comp = CompatibilityMatrix.getAssignmentType(
                    DataType.of(expectedType),
                    DataType.of(actualType)
                );
                if (comp == DataType.ERROR) {
                    reportSemanticError(retToken, "Tipo de retorno incompatible en '" + currentFunc.getLexeme() + "': se esperaba '" + expectedType + "' y se retorno '" + actualType + "'.");
                }
            } else {
                reportSemanticError(retToken, "Tipo de retorno incompatible en '" + currentFunc.getLexeme() + "': se esperaba '" + expectedType + "' y se retorno '" + actualType + "'.");
            }
        }
    }

    Node retNode = new UnaryOp("RET", exprNode);
    retNode.setType(expectedType);
    return retNode;
}

// Valida la sentencia de salida POUT(message_sentence) y construye su nodo en el AST
private Node buildPout(Token poutToken, Node msgNode) {
    if (msgNode != null && msgNode.getType() != null) {
        SymbolTableEntry classEntry = SymbolTable.getEntry(msgNode.getType());
        if (classEntry != null && "nombre de clase".equals(classEntry.getUse())) {
            reportSemanticError(poutToken, "No se puede imprimir directamente una instancia de la clase '" + classEntry.getLexeme() + "' en una sentencia POUT.");
        }
    }

    Node poutNode = new UnaryOp("POUT", msgNode);
    if (msgNode != null) {
        poutNode.setType(msgNode.getType());
    }
    return poutNode;
}

// Imprime los subarboles independientes del cuerpo de cada funcion/metodo
public void printFunctionASTs(java.io.PrintStream out) {
    for (Map.Entry<String, Node> function : functionASTs.entrySet()) {
        out.println("\nFUNCION " + function.getKey());
        function.getValue().print(out, "");
    }
}


/* =========================================================================
 * SECCIÓN D: SEMÁNTICA DE EXPRESIONES Y CONSTANTES (Temas 8, 22, 34)
 * ========================================================================= */

private DataType checkTypes(Object op, Node left, Node right) {
    // Protección por si hubo errores sintácticos previos en los operandos
    if (left == null || right == null) {
        return DataType.ERROR;
    }

    DataType leftType = DataType.of(left.getType());
    DataType rightType = DataType.of(right.getType());
    
    if (leftType == DataType.ERROR || rightType == DataType.ERROR) {
        return DataType.ERROR;
    }

    Token opToken = (Token) op;
    String symbOp = (opToken != null) ? opToken.getLexeme() : "+";

    DataType typeResult;
    if (":=".equals(symbOp) || "=".equals(symbOp)) {
        typeResult = CompatibilityMatrix.getAssignmentType(left, right);
    } else {
        typeResult = CompatibilityMatrix.getArithmeticType(left, right);
    }

    if (typeResult == DataType.ERROR) {
        reportSemanticError(opToken, "Incompatibilidad de tipos en '" + symbOp + "'.");
    }

    return typeResult;
}

private void checkConditionTypes(Object op, Node left, Node right) {
    if (left == null || right == null) return;

    Token opToken = (Token) op;
    String symbOp = opToken.getLexeme();
    if (!CompatibilityMatrix.isRelationalValid(left,right)) {
        reportSemanticError(opToken, "Incompatibilidad de tipos en '" + symbOp + "'.");
    }
}

private Node checkConversion(Object op, Node expression) {
    Token opToken = (Token) op;
    DataType type = DataType.of(expression.getType());
    if (type == DataType.DOUBLEF) {
        Node convertedNode = new UnaryOp("TOUS","USHORTINT", expression);
        return convertedNode;
    } else {
        reportSemanticError(opToken, "Tipo incompatible dentro de la conversion TOUS().");
        return expression;
    }
}

// Construye el nodo aritmetico plegando a constante si ambos operandos son constantes validas
private Node buildArithNode(String op, Node left, Node right) {
    String resultType = CompatibilityMatrix.getArithmeticType(left, right).name();
    Operation opNode = new Operation(op, resultType, left, right);

    if (left instanceof Leaf && right instanceof Leaf) {
        Number folded = StaticEvaluator.evaluate(opNode);
        if (folded != null) {
            String constLexeme;
            if ("USHORTINT".equals(resultType)) {
                String s = folded.toString();
                constLexeme = s.endsWith("$us") ? s : (s + "$us");
            } else {
                constLexeme = folded.toString().replace('E', 'd').replace('e', 'd');
            }
            SymbolTableEntry constEntry = SymbolTable.lookupOrInsert(constLexeme, resultType);
            return new Leaf(constEntry);
        }
    }

    return opNode;
}

// Si la variable es COMPTIME, calculamos y guardamos su valor estático
private void calculateStaticValue(Token idToken, SymbolTableEntry entry, DataType resultType, Node right){
    if (controlDepth > 0) {
        reportSemanticError(idToken, "No se puede modificar la variable COMPTIME '" + idToken.getLexeme() + "' dentro de una estructura de control.");
        return;
    }
    if (resultType != DataType.ERROR) {
        Number staticValue = StaticEvaluator.evaluate(right);
        if (staticValue != null) {
            entry.setValue(staticValue);
        } else if (StaticEvaluator.wasOutOfRange()) {
            reportSemanticError(idToken, "El valor constante asignado a la variable COMPTIME '" + idToken.getLexeme() + "' esta fuera de rango para el tipo '" + entry.getType() + "'.");
        } else {
            reportSemanticError(idToken, "La expresion asignada a la variable COMPTIME '" + idToken.getLexeme() + "' no puede determinarse en tiempo de compilacion.");
        }
    }
}

// checkear dentro del rango constantes negativas 
private ParserVal negativeRangeCheck(Token tokenCte){
    if (tokenCte == null) {
        return new ParserVal();
    }
    if (tokenCte.getIdToken() != CTE) {
        return new ParserVal(tokenCte);
    }
    String lexeme = tokenCte.getLexeme();
    int currentLine = tokenCte.getLine();

    /* si es USHORTINT NO puede tener negativos */

    if (lexeme.endsWith("$us")) {   
        reportErrorInLine(tokenCte.getLine() ,"Las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite estricto usando BigDecimal) */
    
    try {
        // reemplazamos 'd' a 'E' para notación científica
        String doubleStr = "-" + lexeme.replace('d', 'E').replace('D', 'E');
        java.math.BigDecimal value = new java.math.BigDecimal(doubleStr);

        boolean isOutOfRange = (value.compareTo(java.math.BigDecimal.ZERO) != 0) &&
                               (value.compareTo(MIN_DOUBLEF_NEG) <= 0 || value.compareTo(MAX_DOUBLEF_NEG) >= 0);

        if (isOutOfRange) { 
            reportErrorInLine( tokenCte.getLine(), ": DOUBLEF constante negativa fuera de rango: -" + lexeme);
            return new ParserVal(tokenCte);
        }

        // Ajuste en tabla de simbolos para el valor negativo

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


/* =========================================================================
 * SECCIÓN E: GESTIÓN Y REPORTE DE ERRORES (SINTÁCTICOS Y SEMÁNTICOS)
 * ========================================================================= */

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
        details = " Se produjo un error con '" + lexeme + "'";
    } else {
        details = " Se produjo un error sintactico al final del archivo.";
    }

    registerSyntaxError(line, details);
}

private void removeLastGenericSyntaxError() {
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Se produjo un error con ") || lastError.contains("Se produjo un error sintactico al final del archivo.")) {
            syntaxErrors.remove(lastIndex);
        }
    }
}

private void reportMissingBeginEndInIf(Object symbolObj) {
    removeLastGenericSyntaxError();
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Falta de 'END_IF'.")) {
            String fixed = lastError.replace("Falta de 'END_IF'.", "Falta de delimitadores 'BEGIN' y 'END' en el bloque de sentencias del IF.");
            syntaxErrors.set(lastIndex, fixed);
            return;
        }
    }
    reportErrorInLine(symbolObj, " Sentencia 'END_IF' sin estructura 'IF' asociada.");
}

private void reportMissingOpOrStructError(Object symbolObj) {
    removeLastGenericSyntaxError();
    int line = getLineToken(symbolObj);
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Linea " + line + ":") && lastError.contains("Falta de ';' al final de la asignacion.")) {
            syntaxErrors.remove(lastIndex);
            registerSyntaxError(line, " Falta de operador en la expresion.");
            return;
        }
    }
    reportErrorInLine(symbolObj, " Se encontro un error estructural en la asignacion.");
}

private void reportMissingProgramName(Object symbolObj) {
    if (!firstTokenWasId) {
        removeLastGenericSyntaxError();
        int startLine = getLineToken(symbolObj);
        customErrorMade = true;
        currentSentenceHasError = true;
        syntaxErrors.add(0, String.format("[ERROR SINTACTICO] Linea %d: %s", startLine, " Falta el nombre del programa."));
    }
}

private void reportErrorInLine(Object symbolObj, String msg){
    int startLine = (lexer != null)? lexer.getCurrentLine(): -1;

    if (symbolObj instanceof Token){
        startLine = ((Token) symbolObj). getLine();
    }

    removeLastGenericSyntaxError();

    registerSyntaxError(startLine, msg);
}

//para pasar el numero de linea directo
private void reportErrorInLine(int line, String msg) {
    customErrorMade = true;
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Se produjo un error con ") || lastError.contains("Se produjo un error sintactico al final del archivo.")) {
            syntaxErrors.remove(lastIndex);
        }
    }
    registerSyntaxError(line, msg);
    yyerrflag = 0;
}

public void registerSyntaxError(int line, String desc) {
    if(line<=0 && lexer != null){
        line = lexer.getCurrentLine();
    } 
    customErrorMade = true;
    currentSentenceHasError = true;
    String errorMsg = String.format("[ERROR SINTACTICO] Linea %d: %s", line, desc);
    if (!syntaxErrors.isEmpty() && syntaxErrors.get(syntaxErrors.size() - 1).equals(errorMsg)) {
        return;
    }
    syntaxErrors.add(errorMsg); //guarda en lista
}

public void registerSyntaxError(String desc) { //linea actual si no se indica una
    registerSyntaxError((lexer != null) ? lexer.getCurrentLine() : -1, desc);
}

// Reporta un error semantico tomando el numero de linea del token (o la linea actual del lexer)
private void reportSemanticError(Object symbolObj, String msg) {
    int startLine = getLineToken(symbolObj);
    registerSemanticError(startLine, msg);
}

// Registra e imprime un error semantico en su propia lista
public void registerSemanticError(int line, String desc) {
    if (line <= 0 && lexer != null) {
        line = lexer.getCurrentLine();
    }
    currentSentenceHasError = true;
    String errorMsg = String.format("[ERROR SEMANTICO] Linea %d: %s", line, desc);
    semanticErrors.add(errorMsg);
}

public void registerSemanticError(String desc) {
    registerSemanticError((lexer != null) ? lexer.getCurrentLine() : -1, desc);
}

private int getLineToken(Object symbolObj) {
    if (symbolObj instanceof Token) {
        return ((Token) symbolObj).getLine();
    }
    return (lexer != null) ? lexer.getCurrentLine() : -1;
}

public java.util.List<String> getSyntaxErrors() {
    return syntaxErrors;
}

public java.util.List<String> getSemanticErrors() {
    return semanticErrors;
}

public boolean hasSyntaxErrors() {
    return !syntaxErrors.isEmpty();
}

public boolean hasSemanticErrors() {
    return !semanticErrors.isEmpty();
}

public boolean hasErrors() {
    return !syntaxErrors.isEmpty() || !semanticErrors.isEmpty();
}


/* =========================================================================
 * SECCIÓN F: EXPORTACIÓN DE RESULTADOS A ARCHIVOS (salidas/*.txt)
 * ========================================================================= */

public void saveAST (String path){
    try {
        java.io.File file = new java.io.File(path);

        try (java.io.PrintStream fileAST = new java.io.PrintStream(new java.io.FileOutputStream(file))) {
            fileAST.println("ARBOL SINTACTICO INTERMEDIO (AST)");
            this.rootAST.print(fileAST, ""); // Llama a la impresión recursiva polimórfica en los nodos
            printFunctionASTs(fileAST); // subarboles independientes de las funciones
        }
        System.out.println("[INFO] Arbol Sintactico guardado en: " + path);

    } catch (java.io.IOException e) {
        System.err.println("Error al escribir el archivo del AST: " + e.getMessage());
    }
}

public void saveSyntaxErrors(String path) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(path)) {
        if (syntaxErrors.isEmpty()) {
            writer.println("No se detectaron errores sintacticos.");
        } else {
            for (String err : syntaxErrors) {
                writer.println(err);
            }
            System.out.println("\n[INFO] Errores sintacticos guardados en: " + path);
        }
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores sintacticos: " + e.getMessage());
    }
}

public void saveSemanticErrors(String path) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(path)) {
        if (semanticErrors.isEmpty()) {
            writer.println("No se detectaron errores semanticos.");
        } else {
            for (String err : semanticErrors) {
                writer.println(err);
            }
            System.out.println("\n[INFO] Errores semanticos guardados en: " + path);
        }
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores semanticos: " + e.getMessage());
    }
}