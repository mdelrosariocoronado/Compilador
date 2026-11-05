%{
import java.io.*;
import lexer.Lexer;
import model.Token;
import tables.SymbolTable;
import model.SymbolTableEntry;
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
program
    : ID declarative_sentences BEGIN exe_sentences END ';'          {   
                                                                        Token programToken = (Token) $1.obj;
                                                                        String programName = programToken.getLexeme();
                                                                        SymbolTableEntry entry = SymbolTable.getEntry(programName);
                                                                        entry.setType("ID");
                                                                        entry.setUse("nombre de programa");
                                                                        
                                                                        //tomamos el exe_sentences que es el cuerpo inicial del programa
                                                                        this.rootAST = NodeCast($4.obj);

                                                                    }
                                                                    
    /*Errores*/
    | error declarative_sentences BEGIN exe_sentences END ';'       { reportErrorInLine( $1.obj," Falta el nombre del programa.");}
    | error declarative_sentences BEGIN exe_sentences END           { reportErrorInLine( $1.obj," Falta el nombre del programa.");}
    | ID declarative_sentences exe_sentences END ';'                { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN'.");}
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
    : type variables_list ';'                           {   
                                                            Token typeToken = (Token) $1.obj;
                                                            String typeName = typeToken.getLexeme();
                                                            
                                                            // Validar tipo de usuario (clase): si no es primitivo, debe estar declarado como clase
                                                            boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
                                                            if (!isPrimitive) {
                                                                SymbolTableEntry classEntry = SymbolTable.getEntry(typeName);
                                                                if (!"nombre de clase".equals(classEntry.getUse())) {
                                                                    reportErrorInLine($1.obj, "El tipo '" + typeName + "' no es un tipo válido o no está declarado.");
                                                                    break;
                                                                }
                                                            }

                                                            @SuppressWarnings("unchecked")
                                                            List<SymbolTableEntry> varList = (List<SymbolTableEntry>) $2.obj;
                                                            for (SymbolTableEntry entry : varList) {
                                                                if (entry.getType() != null) { 
                                                                    registerSyntaxError("Error Semántico: La variable '" + entry.getLexeme() + "' ya ha sido declarada anteriormente."); 
                                                                } else { 
                                                                    entry.setType(typeName);
                                                                    entry.setUse("variable");
                                                                }
                                                            }
                                                            printValidStructure($1.obj, "Declaracion de variable/s"); 
                                                        }
    | COMPTIME primitive_type variables_list ';'        {   printValidStructure($1.obj, "Declaracion de variable en tiempo de compilacion"); }
    | EXTENDS variables_list ';'                        {
                                                            // Verificamos que la sentencia EXTENDS esté dentro de una declaración de clase
                                                            if (currentClass != null) {
                                                                List<String> inherits = (List<String>) currentClass.getInheritsFrom();
                                                                // Si variables_list devuelve una lista de identificadores (varias clases padres)
                                                                if ($2.obj instanceof List) {
                                                                    for (Token itemToken : (List<Token>) $2.obj) {
                                                                        String parentName = itemToken.getLexeme();
                                                                        SymbolTableEntry parentEntry = SymbolTable.getEntry(parentName);
                                                                        // Chequeamos que la clase padre exista en la TS y tenga uso "clase"
                                                                        if (parentEntry == null || !"clase".equals(parentEntry.getUse())) {
                                                                            reportErrorInLine($1.obj, " La clase '" + parentName + "' no fue declarada.");
                                                                        // Evitamos agregar clases repetidas a la lista de herencia
                                                                        } else if (!inherits.contains(parentName)) {
                                                                            inherits.add(parentName);
                                                                        }
                                                                    }
                                                                // Si variables_list devuelve un único Token (una sola clase padre)
                                                                } else if ($2.obj instanceof Token) {
                                                                    String parentName = ((Token) $2.obj).getLexeme();
                                                                    SymbolTableEntry parentEntry = SymbolTable.getEntry(parentName);
                                                                    // Chequeamos que la clase padre exista en la TS y tenga uso "clase"
                                                                    if (parentEntry == null || !"clase".equals(parentEntry.getUse())) {
                                                                        reportErrorInLine($1.obj, " La clase '" + parentName + "' no fue declarada.");
                                                                    // Evitamos agregar clases repetidas a la lista de herencia
                                                                    } else if (!inherits.contains(parentName)) {
                                                                        inherits.add(parentName);
                                                                    }
                                                                }
                                                            } else {
                                                                reportErrorInLine($1.obj, " La sentencia 'EXTENDS' solo puede usarse dentro de una clase.");
                                                            }
                                                            printValidStructure($1.obj, "Declaracion de herencia (EXTENDS)");
                                                        }
    | func_declaration ';'                              {   printValidStructure($1.obj, "Declaracion de funcion"); }
    | class_declaration ';'                             {   printValidStructure($1.obj, "Declaracion de clase"); }
    /*Errores*/
    | type variables_list error                         { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
    | COMPTIME primitive_type variables_list error      { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
    | COMPTIME variables_list ';'                       { reportErrorInLine( $1.obj," Falta de tipo en la declaracion de variables en tiempo de compilacion (COMPTIME).");}
    | COMPTIME ';'                                      { reportErrorInLine( $1.obj," Falta de tipo y variables en sentencia COMPTIME.");}
    | EXTENDS ';'                                       { reportErrorInLine( $1.obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
    | EXTENDS variables_list error                      { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia EXTENDS."); yyerrflag = 0; }
    | func_declaration                                  { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
    | class_declaration                                 { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' de la clase.");}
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
                                                            @SuppressWarnings("unchecked")
                                                            List<SymbolTableEntry> list = (List<SymbolTableEntry>) $1.obj;
                                                            
                                                            Token idTok = (Token) $3.obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            $$ = new ParserVal(list);
                                                        }
    | ID                                                {
                                                            List<SymbolTableEntry> list = new ArrayList<>();
                                                            
                                                            Token idTok = (Token) $1.obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            $$ = new ParserVal(list);
                                                        
                                                        }
    /*Errores*/
    | variables_list ID                                 { reportErrorInLine( $1.obj," Falta de ',' en la declaracion de variables.");}
    ;

func_declaration
    : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END
                                                        {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $3.obj;
                                                            SymbolTableEntry methodEntry = SymbolTable.getEntry(idToken.getLexeme());

                                                            methodEntry.setReturnType(typeToken.getLexeme());
                                                            methodEntry.setParameters($5.obj);
                                                            methodEntry.setAstRootReference(NodeCast($9.obj));
                                                        
                                                            if (currentClass != null) {
                                                                methodEntry.setUse("metodo");
                                                                ((Map<String, SymbolTableEntry>) currentClass.getClassMethods())
                                                                    .put(idToken.getLexeme(), methodEntry); // registra el método declarado dentro de la lista de métodos de la clase actual
                                                            } else {
                                                                methodEntry.setUse("funcion");
                                                            }
                                                            $$ = new ParserVal(idToken);
                                                        }
    /*Errores*/
    | FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END               { reportErrorInLine( $1.obj," Falta el tipo de la funcion.");}
    | type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la funcion.");}
    | type FUNCTION ID '(' ')' declarative_sentences BEGIN exe_sentences END                            { reportErrorInLine( $1.obj," Falta de parametros formales en la declaracion de la funcion.");}
    | type FUNCTION ID formal_parameters ')' declarative_sentences BEGIN exe_sentences END              { reportErrorInLine( $1.obj," Falta el '(' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END          { reportErrorInLine( $1.obj," Falta el ')' en los parametros de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences exe_sentences END                { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la funcion.");}
    | type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences error        { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; }
    ;

formal_parameters
    : formal_parameters ',' formal_parameter            {
                                                            List<SymbolTableEntry> list = (List<SymbolTableEntry>) $1.obj;
                                                            if (list != null && $3.obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) $3.obj);
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    | formal_parameter                                  {
                                                            List<SymbolTableEntry> list = new ArrayList<>();
                                                            if ($1.obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) $1.obj);
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    /*Errores*/
    | formal_parameters primitive_type ID                                                               { reportErrorInLine( $1.obj," Falta de ',' en los parametros formales de la funcion");}
    | error                                                                                             { reportErrorInLine( $1.obj," Parametros formales mal declarados.");  yyerrflag = 0; }
    ;

formal_parameter
    : primitive_type ID                                 {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $2.obj;
                                                            SymbolTableEntry paramEntry = SymbolTable.getEntry(idToken.getLexeme());
                                                            paramEntry.setUse("parametro");
                                                            paramEntry.setType(typeToken.getLexeme());
                                                            $$ = new ParserVal(paramEntry);
                                                        }
    | ID ID                                             {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $2.obj;
                                                            SymbolTableEntry paramEntry = SymbolTable.getEntry(idToken.getLexeme());
                                                            paramEntry.setUse("parametro");
                                                            paramEntry.setType(typeToken.getLexeme());
                                                            $$ = new ParserVal(paramEntry);
                                                        }
    /*Errores*/
    | primitive_type                                                                                    { reportErrorInLine( $1.obj," Falta de nombre de parametro formal en declaracion de funcion."); }
    | ID                                                                                                { reportErrorInLine( $1.obj," Falta de tipo de parametro formal en declaracion de funcion."); }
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
    ;

exe_sentence
    : assignation                                       {   printValidStructure($1.obj, "Asignacion"); }
    | control_structure ';'                             {   printValidStructure($1.obj, "Estructura de control"); }
    | POUT '(' message_sentence ')' ';'                 {   printValidStructure($1.obj, "Print Out"); }
    | return                                            {   printValidStructure($1.obj, "Sentencia de retorno"); }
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
    | RET '(' ')' ';'                                   { reportErrorInLine( $1.obj," Falta de expresion de retorno en sentencia RET.");}
    ;

class_declaration
    : class_header declarative_sentences END            { currentClass = null; $$ = $1; }
    /*Errores*/
    | CLASS BEGIN declarative_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la clase.");}
    | CLASS ID error ';' declarative_sentences END      { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la clase.");}
    | class_header declarative_sentences error          { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la clase.");  yyerrflag = 0; currentClass = null; }
    ;

class_header
    : CLASS ID BEGIN                                                                {
                                                                                        Token idToken = (Token) $2.obj;
                                                                                        SymbolTableEntry classEntry = SymbolTable.getEntry(idToken.getLexeme());

                                                                                        if (classEntry.getUse()!= null){
                                                                                            registerSyntaxError("Error Semántico: La variable '" + classEntry.getLexeme() + "' ya ha sido declarada anteriormente."); 
                                                                                            break;
                                                                                        } else {
                                                                                        classEntry.setUse("nombre de clase");
                                                                                        classEntry.setClassAttributes(new ArrayList<SymbolTableEntry>());
                                                                                        classEntry.setClassMethods(new HashMap<String, SymbolTableEntry>());
                                                                                        classEntry.setInheritsFrom(new ArrayList<String>());

                                                                                        currentClass = classEntry; // Marca cuál es la clase actual
                                                                                        $$ = new ParserVal(idToken);
                                                                                        }
                                                                                    }
    ;

index
    : ID
    | CTE
    ;

assignation
    : ID ASSIG expression ';' %prec ASSIG                                           { //Que pasa si ID ya se uso para otra cosa?Nombre de clase? Nombre de variable de otro tipo?
                                                                                        Token idToken = (Token) $1.obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(idToken.getLexeme());

                                                                                        Node left = new Leaf(entry);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = new ParserVal(new Operation(":=", left, right));
                                                                                    }

    | ID '[' index ']' '=' expression ';' %prec '=' /* --TEMA 29: indice constante o variable-- */
    /*Errores*/
    | ID ASSIG expression                                                           { reportErrorInLine( $1.obj," Falta de ';' al final de la asignacion.");}
    | ID ASSIG ';'                                                                  { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID ASSIG '-' ';'                                                              { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID '[' index ']' '=' expression                                               { reportErrorInLine( $1.obj," Falta de ';' al final de la asignacion.");}
    | ID '[' index ']' '=' ';'                                                      { reportErrorInLine( $1.obj," Falta de expresion en la sentencia de asignacion.");}
    | ID '[' index ']' ASSIG expression ';'                                         { reportErrorInLine( $1.obj," Se encontro un ':=' donde deberia haber un '='.");}
    | ID '[' ']' '=' expression ';'                                                 { reportErrorInLine( $1.obj," Falta el indice en el acceso posicional a atributo.");}
    | ID '[' error ']' '=' expression ';'                                           { reportErrorInLine( $1.obj," Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
    | ID '=' expression ';'                                                         { reportErrorInLine( $1.obj," Se encontro un '=' donde deberia haber un ':='.");}
    | ID ';'                                                                        { reportMissingOpOrStructError($1.obj); }
    ; 

expression
    : arith_expr %prec '='
    ;

arith_expr
    : arith_expr '+' term
                                                                                    {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);
                                                                                        
                                                                                        $$ = buildArithOp($2.obj, "+", left, right);
                                                                                    }
    | arith_expr '-' term                                                           {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = buildArithOp($2.obj, "-", left, right);
                                                                                    }
    | term %prec '='                                                                { 
                                                                                    $$ = $1; /* propagacion del ast, es como pasar el puntero */
                                                                                    }
    /*Errores*/
    | '+' term                                                                      { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '+'"); }
    | arith_expr '+' '+' term                                                       { reportErrorInLine( $2.obj," Operador '+' duplicado o falta de operando entre operadores."); }
    | arith_expr '-' '+' term                                                       { reportErrorInLine( $2.obj," Falta de operando entre los operadores '-' y '+'."); }
    | arith_expr '+' error                                                          { reportErrorInLine( $1.obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
    | arith_expr '-' error                                                          { reportErrorInLine( $1.obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
    ;

term
    : term '*' factor                                                               {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = buildArithOp($2.obj, "*", left, right);
                                                                                    }
    | term '/' factor                                                               {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = buildArithOp($2.obj, "/", left, right);
                                                                                    }
    | factor                                                                        { 
                                                                                    $$ = $1; 
                                                                                    }
    /*Errores*/
    | '*' factor                                                                    { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '*'"); }
    | '/' factor                                                                    { reportErrorInLine( $1.obj," Falta operando izquierdo para el operador '/'"); }
    | term '*' error                                                                { reportErrorInLine( $1.obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
    | term '/' error                                                                { reportErrorInLine( $1.obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
    | factor CTE                                                                    { reportErrorInLine( $1.obj," Falta de operador en la expresion."); }
    ;


factor
    : ID                                                                            {
                                                                                        Token t = (Token) $1.obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        $$ = new ParserVal(new Leaf(entry));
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
    | ID '.' ID                                                                     {
                                                                                        Token objToken = (Token) $1.obj;
                                                                                        Token attrToken = (Token) $3.obj;
                                                                                        SymbolTableEntry objEntry = SymbolTable.getEntry(objToken.getLexeme());
                                                                                        // Obtenemos la entrada de la clase a partir del tipo del objeto
                                                                                        SymbolTableEntry classEntry = SymbolTable.getEntry(objEntry.getType());

                                                                                        // Verificamos que el identificador izquierdo sea una instancia de una clase declarada
                                                                                        if (classEntry == null || !"clase".equals(classEntry.getUse())) {
                                                                                            reportErrorInLine(objToken, " '" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
                                                                                            $$ = new ParserVal(new Leaf(objEntry));
                                                                                        } else {
                                                                                            // Buscamos el atributo en la clase propia o en las clases heredadas según el orden de EXTENDS
                                                                                            SymbolTableEntry attrEntry = SymbolTable.findAttribute(classEntry, attrToken.getLexeme());
                                                                                            if (attrEntry == null) {
                                                                                                reportErrorInLine(attrToken, " El atributo '" + attrToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
                                                                                                $$ = new ParserVal(new Leaf(objEntry));
                                                                                            } else {
                                                                                                Node left = new Leaf(objEntry);
                                                                                                Node right = new Leaf(attrEntry);
                                                                                                $$ = new ParserVal(new Operation(".", left, right));
                                                                                            }
                                                                                        }
                                                                                    }
    | ID '[' index ']' /* --TEMA 29: lectura de atributo por acceso posicional-- */
    | ID '[' ']'       { reportErrorInLine( $1.obj, " Falta el indice en el acceso posicional a atributo."); }
    | ID '[' error ']' { reportErrorInLine( $1.obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
    | ID '('real_parameters')' parameters_order
    | ID '.' ID '('real_parameters')' parameters_order
    | '(' expression ')'         { reportErrorInLine( $1.obj, " No se permite el anidamiento de expresiones con parentesis."); }
    | inline_assig /* --TEMA 18: asignacion de ID o CTE en expresion-- */           {   int line = getLineToken($1.obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");}
    | ID ASSIG ID /* --Error TEMA 18-- */                                           { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    | ID ASSIG CTE /* --Error TEMA 18-- */                                          { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    | ID ASSIG '-' CTE /* --Error TEMA 18-- */                                      { reportErrorInLine( $1.obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
    | TOUS '(' expression ')' /* --TEMA 34 -- */
    | TOUS '(' ')'               { reportErrorInLine( $1.obj, " Falta de expresion dentro de TOUS()."); }
    | TOUS '(' expression error  { reportErrorInLine( $1.obj, " No se cerro el parentesis de TOUS.");  yyerrflag = 0; }
    ;

inline_assig
    : ID '=' ID
    | ID '=' CTE
    | ID '=' '-' CTE             { $$ = negativeRangeCheck((Token) $4.obj); }
    | ID '=' inline_assig
    ;

parameters_order /* --TEMA 20-- */
    : '[' constants_list ']'
    | '[' ']'                    { reportErrorInLine( $1.obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); }
    | 
    ;

constants_list
    : CTE
    | constants_list ',' CTE
    | constants_list CTE         { reportErrorInLine( $1.obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); }
    ;

control_structure
    : IF '(' conditions ')' exe_sentences_block END_IF                                              {    
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast ($3.obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast($5.obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, null);
                                                                                                        $$ = new ParserVal(new Operation("IF", condition, body));

                                                                                                        printValidStructure($1.obj, "Sentencia IF");
                                                                                                    }
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                     {   Node condition = new UnaryOp("condicion", NodeCast ($3.obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast($5.obj));
                                                                                                        Node blockElse = new UnaryOp("else", NodeCast($7.obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, blockElse);
                                                                                                        $$ = new ParserVal(new Operation("IF", condition, body));
                                                                                                        
                                                                                                        printValidStructure($1.obj, "Sentencia IF-ELSE"); 
                                                                                                    }
    | REPEAT exe_sentences_block WHILE '(' conditions ')'                                           {   
                                                                                                        Node body = new UnaryOp("cuerpo", NodeCast($2.obj));
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast($5.obj));
                                                                                                        $$ = new ParserVal(new Operation("REPEAT_WHILE", body, condition));

                                                                                                        printValidStructure($1.obj, "Sentencia REPEAT-WHILE"); 
                           
                                                                                                    }
    /*Errores IF*/
    | IF conditions ')' exe_sentences_block END_IF                                                  { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | IF '(' conditions exe_sentences_block END_IF                                                  { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | IF conditions exe_sentences_block END_IF                                                      { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block error ';'                                           { reportErrorInLine( $1.obj," Falta de 'END_IF'.");}    
    /*Errores IF-ELSE*/
    | IF conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF                         { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | IF '(' conditions exe_sentences_block ELSE exe_sentences_block END_IF                         { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | IF conditions exe_sentences_block ELSE exe_sentences_block END_IF                             { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block error ';'                  { reportErrorInLine( $1.obj," Falta de 'END_IF'.");}  
    /*Errores WHILE */
    | REPEAT exe_sentences_block WHILE conditions ')'                                               { reportErrorInLine( $1.obj," Falta el '(' en la condicion.");}
    | REPEAT exe_sentences_block WHILE '(' conditions                                               { reportErrorInLine( $1.obj," Falta el ')' en la condicion.");}
    | REPEAT exe_sentences_block WHILE conditions                                                   { reportErrorInLine( $1.obj," Faltan los delimitadores '(' y ')' de la condicion.");}
    | REPEAT exe_sentences_block error '(' conditions ')'                                           { reportErrorInLine( $1.obj," Falta la palabra 'WHILE' en la estructura de control.");}
    | REPEAT error WHILE '(' conditions ')'                                                         { reportErrorInLine( $1.obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
    ;

conditions
    : expression comparator expression                                                              {   
                                                                                                        Node left = NodeCast($1.obj);
                                                                                                        Node right = NodeCast($3.obj);

                                                                                                        Token comparatorToken = (Token) $2.obj;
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
    | BEGIN exe_sentences END                           { reportErrorInLine( $1.obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
    ;

%%

/* Código Java auxiliar  */


private Lexer lexer;

//guardar errores sintacticos
private java.util.List<String> syntaxErrors = new java.util.ArrayList<>();

//manejo de errores de 'error' y los propios mensajes que creamos
public boolean customErrorMade;

//bandera local a la sentencia actual para no usar hasErrors() global al informar estructuras validas
private boolean currentSentenceHasError = false;

//Usado en chequeo de limites estrictos con BigDecimal
private static final java.math.BigDecimal MIN_DOUBLEF_NEG = new java.math.BigDecimal("-1.7976931348623157E+308");
private static final java.math.BigDecimal MAX_DOUBLEF_NEG = new java.math.BigDecimal("-2.2250738585072014E-308");


private Scope scope = new Scope();
private Node rootAST;
private SymbolTableEntry currentClass = null;



// Funciones para parser

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    int token = lexer.yylex();
    this.yylval = lexer.getYYLVal();
    return token;
}

private void printValidStructure(Object symbolObj, String structureName) {
    if (!currentSentenceHasError) {
        int line = getLineToken(symbolObj);
        System.out.println(structureName + ", en linea " + line + ". \n");
    }
    currentSentenceHasError = false;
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
        details = " Se produjo un error con '" + lexeme + "'";
    } else {
        details = msg; // "syntax error" u otro mensaje de Byacc/J
    }

    registerSyntaxError(line, details);
}




private void reportMissingOpOrStructError(Object symbolObj) {
    int line = getLineToken(symbolObj);
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Línea " + line + ":") && lastError.contains("Falta de ';' al final de la asignacion.")) {
            syntaxErrors.remove(lastIndex);
            registerSyntaxError(line, " Falta de operador en la expresion.");
            return;
        }
    }
    reportErrorInLine(symbolObj, " Se encontro un error estructural en la asignacion.");
}

private void reportErrorInLine(Object symbolObj, String msg){
    int startLine = (lexer != null)? lexer.getCurrentLine(): -1;

    if (symbolObj instanceof Token){
        startLine = ((Token) symbolObj). getLine();
    }

     if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Se produjo un error con ")) {
            syntaxErrors.remove(lastIndex);
        }
    }

    registerSyntaxError(startLine, msg);
}

//para pasar el numero de linea directo
private void reportErrorInLine(int line, String msg) {
    customErrorMade = true;
    if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Se produjo un error con ")) {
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


public Node getAST(){
    return this.rootAST;
}

private Node NodeCast(Object obj){
    if(obj instanceof Node){
        return (Node) obj;
    }
    return null;
}

private ParserVal buildArithOp(Object opToken, String op, Node left, Node right) {
    DataType typeResult = CompatibilityMatrix.getArithmeticType(
        DataType.of(left.getType()),
        DataType.of(right.getType())
    );
    if (typeResult == DataType.ERROR) {
        reportErrorInLine(opToken, "Tipos incompatibles en '" + op + "'.");
        return new ParserVal(null);
    }
    return new ParserVal(new Operation(op, typeResult.name(), left, right));
}

public void saveAST (String path){
    try {
        java.io.File file = new java.io.File(path);

        try (java.io.PrintStream fileAST = new java.io.PrintStream(new java.io.FileOutputStream(file))) {
            fileAST.println("ARBOL SINTACTICO INTERMEDIO (AST)");
            this.rootAST.print(fileAST, ""); // Llama a la impresión recursiva polimórfica en los nodos
        }
        System.out.println("[INFO] Arbol Sintactico guardado en: " + path);

    } catch (java.io.IOException e) {
        System.err.println("Error al escribir el archivo del AST: " + e.getMessage());
    }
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
            System.out.println("\n[INFO] Errores sintácticos guardados en: " + path);
        }
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores sintácticos: " + e.getMessage());
    }
}