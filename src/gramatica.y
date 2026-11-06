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
                                                                    reportSemanticError($1.obj, "El tipo '" + typeName + "' no es un tipo válido o no está declarado.");
                                                                    break;
                                                                }
                                                            }

                                                            @SuppressWarnings("unchecked")
                                                            List<SymbolTableEntry> varList = (List<SymbolTableEntry>) $2.obj;
                                                            for (SymbolTableEntry entry : varList) {
                                                                if (entry.getType() != null) { 
                                                                    registerSemanticError("La variable '" + entry.getLexeme() + "' ya ha sido declarada anteriormente."); 
                                                                } else { 
                                                                    entry.setType(typeName);
                                                                    entry.setUse("variable");
                                                                    // Si la declaracion esta directamente dentro de una clase (no dentro de un metodo), es un atributo de esa clase
                                                                    if (currentClass != null && functionStack.isEmpty()) {
                                                                        ((List<SymbolTableEntry>) currentClass.getClassAttributes()).add(entry);
                                                                    }

                                                                }
                                                            }
                                                            printValidStructure($1.obj, "Declaracion de variable/s"); 
                                                        }
    | COMPTIME primitive_type variables_list ';'        {   printValidStructure($1.obj, "Declaracion de variable en tiempo de compilacion"); }
    | EXTENDS variables_list ';'                        {
                                                            // Verificamos que la sentencia EXTENDS esté dentro de una declaración de clase
                                                            if (currentClass != null) {
                                                                List<String> inherits = (List<String>) currentClass.getInheritsFrom();
                                                                // variables_list devuelve la lista de entradas de la TS de las clases padres, en orden de declaracion
                                                                for (SymbolTableEntry parentEntry : (List<SymbolTableEntry>) $2.obj) {
                                                                    String parentName = parentEntry.getLexeme();
                                                                    // Chequeamos que la clase padre exista en la TS y tenga uso "nombre de clase"
                                                                    if (!"nombre de clase".equals(parentEntry.getUse())) {
                                                                        reportSemanticError($1.obj, "La clase '" + parentName + "' no fue declarada.");
                                                                    } else if (parentEntry == currentClass) {
                                                                        reportSemanticError($1.obj, "Una clase no puede heredar de si misma.");
                                                                    // Evitamos agregar clases repetidas a la lista de herencia
                                                                    } else if (!inherits.contains(parentName)) {
                                                                        inherits.add(parentName);
                                                                    }
                                                                }
                                                            } else {
                                                                reportSemanticError($1.obj, "La sentencia 'EXTENDS' solo puede usarse dentro de una clase.");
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
    : func_header declarative_sentences BEGIN exe_sentences END
                                                        {
                                                            SymbolTableEntry funcEntry = functionStack.peek();

                                                            // El cuerpo ejecutable de la funcion es un subarbol independiente del arbol del programa principal:
                                                            // queda referenciado desde su entrada en la TS y NO se agrega al AST de main.
                                                            Node functionBody = NodeCast($4.obj);
                                                            funcEntry.setAstRootReference(functionBody);
                                                            // Una funcion redeclarada (error) no esta en la TS: no se registra su subarbol para no pisar el de la primera declaracion
                                                            if (SymbolTable.getEntry(funcEntry.getLexeme()) == funcEntry) {
                                                                functionASTs.put(funcEntry.getLexeme(), functionBody);
                                                            }

                                                            closeFunction(); // sale del ambito de la funcion
                                                            $$ = $1;
                                                        }
    /*Errores*/
    | FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END               { reportErrorInLine( $1.obj," Falta el tipo de la funcion.");}
    | type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la funcion.");}
    | func_name '(' ')' declarative_sentences BEGIN exe_sentences END                                   { reportErrorInLine( $1.obj," Falta de parametros formales en la declaracion de la funcion."); closeFunction(); }
    | func_name formal_parameters ')' declarative_sentences BEGIN exe_sentences END                     { reportErrorInLine( $1.obj," Falta el '(' en los parametros de la funcion."); closeFunction(); }
    | func_name '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END                 { reportErrorInLine( $1.obj," Falta el ')' en los parametros de la funcion."); closeFunction(); }
    | func_header declarative_sentences exe_sentences END                                               { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la funcion."); closeFunction(); }
    | func_header declarative_sentences BEGIN exe_sentences error                                       { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; closeFunction(); }
    ;

/* Encabezado completo de la funcion: nombre + parametros formales */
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
    ;

/* Nombre de la funcion: se registra con name mangling en el ambito actual y recien despues se abre el ambito propio de la funcion */
func_name
    : type FUNCTION ID                                  {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $3.obj;
                                                            String typeName = typeToken.getLexeme();
                                                            String funcName = idToken.getLexeme();

                                                            // El tipo de retorno debe ser primitivo o una clase declarada
                                                            boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
                                                            if (!isPrimitive) {
                                                                SymbolTableEntry classEntry = SymbolTable.getEntry(typeName);
                                                                if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
                                                                    reportSemanticError(typeToken, "El tipo de retorno '" + typeName + "' no es un tipo valido o no esta declarado.");
                                                                }
                                                            }

                                                            // Name mangling: la funcion pertenece al ambito donde se declara (ej: aa:main). Los parametros y
                                                            // las variables locales llevaran el ambito de la propia funcion (ej: x:main:aa).
                                                            String mangledName = scope.mangling(funcName);
                                                            SymbolTableEntry funcEntry = new SymbolTableEntry(mangledName, null);
                                                            boolean isMethod = (currentClass != null && functionStack.isEmpty());

                                                            funcEntry.setReturnType(typeName);
                                                            funcEntry.setParameters(new ArrayList<SymbolTableEntry>());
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
                                                                    ((Map<String, SymbolTableEntry>) currentClass.getClassMethods()).put(funcName, funcEntry);
                                                                }
                                                            }
                                                            SymbolTable.releaseRawEntry(funcName); // el lexema sin ambito que cargo el lexico ya no se usa

                                                            functionStack.push(funcEntry);
                                                            scope.newScope(scopeName); // abre el ambito de la funcion: desde aca hasta su END
                                                            $$ = new ParserVal(idToken);
                                                        }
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
                                                            $$ = new ParserVal(registerParameter(typeToken.getLexeme(), idToken));
                                                        }
    | ID ID                                             {
                                                            Token typeToken = (Token) $1.obj;
                                                            Token idToken = (Token) $2.obj;
                                                            $$ = new ParserVal(registerParameter(typeToken.getLexeme(), idToken));
                                                        }
    /*Errores*/
    | primitive_type                                                                                    { reportErrorInLine( $1.obj," Falta de nombre de parametro formal en declaracion de funcion."); }
    | ID                                                                                                { reportErrorInLine( $1.obj," Falta de tipo de parametro formal en declaracion de funcion."); }
    ;

real_parameters
    : expression_list                                   { $$ = $1; }
    |                                                   { $$ = new ParserVal(new ArrayList<Node>()); }
    ;

expression_list
    : expression_list ',' expression                    {
                                                            List<Node> list = (List<Node>) $1.obj;
                                                            if (list != null) {
                                                                list.add(NodeCast($3.obj));
                                                            }
                                                            $$ = new ParserVal(list);
                                                        }
    | expression                                        {
                                                            List<Node> list = new ArrayList<Node>();
                                                            list.add(NodeCast($1.obj));
                                                            $$ = new ParserVal(list);
                                                        }
    /*Errores*/
    | expression_list error expression                  { reportErrorInLine( $1.obj," Falta de ',' en los parametros reales."); $$ = $1; }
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
    | POUT '(' message_sentence ')' ';'                 {
                                                            Token poutToken = (Token) $1.obj;
                                                            Node msgNode = NodeCast($3.obj);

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
                                                            $$ = new ParserVal(poutNode);
                                                            printValidStructure($1.obj, "Print Out");
                                                        }
    | return                                            {   printValidStructure($1.obj, "Sentencia de retorno"); }
    /*Errores*/
    | control_structure                                 { reportErrorInLine( $1.obj," Falta de ';' al final de la estructura de control.");}
    | POUT '(' message_sentence ')'                     { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    | POUT '(' ')' ';'                                  { reportErrorInLine( $1.obj," Falta argumento en sentencia pout.");}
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
                                                            Token retToken = (Token) $1.obj;
                                                            Node exprNode = NodeCast($3.obj);

                                                            if (functionStack.isEmpty()) {
                                                                reportSemanticError(retToken, "La sentencia 'RET' solo puede utilizarse dentro del cuerpo de una funcion o metodo.");
                                                                $$ = new ParserVal(null);
                                                            } else {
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
                                                                $$ = new ParserVal(retNode);
                                                            }
                                                        }
    /*Errores*/
    | RET '(' expression ')'                            { reportErrorInLine( $1.obj," Falta de ';' al final de la sentencia.");}
    | RET '(' ')' ';'                                   { reportErrorInLine( $1.obj," Falta de expresion de retorno en sentencia RET.");}
    ;

class_declaration
    : class_header declarative_sentences END            { currentClass = null; scope.exitScope(); $$ = $1; }
    /*Errores*/
    | CLASS BEGIN declarative_sentences END             { reportErrorInLine( $1.obj," Falta el nombre de la clase.");}
    | CLASS ID error ';' declarative_sentences END      { reportErrorInLine( $1.obj," Falta del delimitador 'BEGIN' de la clase.");}
    | class_header declarative_sentences error          { reportErrorInLine( $1.obj," Falta del delimitador 'END' de la clase.");  yyerrflag = 0; currentClass = null; scope.exitScope(); }
    ;

class_header
    : CLASS ID BEGIN                                                                {
                                                                                        Token idToken = (Token) $2.obj;
                                                                                        SymbolTableEntry classEntry = SymbolTable.getEntry(idToken.getLexeme());
                                                                                        scope.newScope(idToken.getLexeme()); // ambito de la clase: sus metodos se registran como metodo:main:clase

                                                                                        if (classEntry.getUse()!= null){
                                                                                            registerSemanticError("La variable '" + classEntry.getLexeme() + "' ya ha sido declarada anteriormente."); 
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
                                                                                        model.SymbolTableEntry entry = SymbolTable.checkScope(idToken.getLexeme(), scope);
                                                                                        if (entry == null) {
                                                                                            entry = SymbolTable.getEntry(idToken.getLexeme());
                                                                                        }

                                                                                        Node left = new Leaf(entry);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        // TEMA 25: Chequeo de asignacion cuando interviene una clase o instancia de clase
                                                                                        if (entry != null && "nombre de clase".equals(entry.getUse())) {
                                                                                            reportSemanticError(idToken, "'" + idToken.getLexeme() + "' es un nombre de clase, no una instancia.");
                                                                                        } else {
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
                                                                                        
                                                                                        $$ = buildArithOp($2.obj, left, right);
                                                                                    }
    | arith_expr '-' term                                                           {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = buildArithOp($2.obj, left, right);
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

                                                                                        $$ = buildArithOp($2.obj, left, right);
                                                                                    }
    | term '/' factor                                                               {
                                                                                        Node left = NodeCast($1.obj);
                                                                                        Node right = NodeCast($3.obj);

                                                                                        $$ = buildArithOp($2.obj, left, right);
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
                                                                                        model.SymbolTableEntry entry = SymbolTable.checkScope(t.getLexeme(), scope);
                                                                                        if (entry == null) {
                                                                                            entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        }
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
                                                                                        if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
                                                                                            reportSemanticError(objToken, "'" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
                                                                                            $$ = new ParserVal(null);
                                                                                        } else {
                                                                                            // Buscamos el atributo en la clase propia o en las clases heredadas según el orden de EXTENDS
                                                                                            SymbolTableEntry attrEntry = SymbolTable.findAttribute(classEntry, attrToken.getLexeme());
                                                                                            if (attrEntry == null) {
                                                                                                reportSemanticError(attrToken, "El atributo '" + attrToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
                                                                                                $$ = new ParserVal(null);
                                                                                            } else {
                                                                                                Node left = new Leaf(objEntry);
                                                                                                Node right = new Leaf(attrEntry);
                                                                                                Node accessNode = new Operation(".", left, right);
                                                                                                accessNode.setType(attrEntry.getType()); // el tipo del acceso es el del atributo
                                                                                                $$ = new ParserVal(accessNode);
                                                                                            }
                                                                                        }
                                                                                    }
    | ID '[' index ']' /* --TEMA 29: lectura de atributo por acceso posicional-- */   {
                                                                                        Token objToken = (Token) $1.obj;
                                                                                        Token indexToken = (Token) $3.obj;
                                                                                        $$ = new ParserVal(positionalAccess(objToken, indexToken));
                                                                                    }
    | ID '[' ']'       { reportErrorInLine( $1.obj, " Falta el indice en el acceso posicional a atributo."); }
    | ID '[' error ']' { reportErrorInLine( $1.obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
    | ID '('real_parameters')' parameters_order                                     {
                                                                                        Token funcToken = (Token) $1.obj;
                                                                                        List<Node> realArgs = (List<Node>) $3.obj;
                                                                                        List<Token> orderTokens = (List<Token>) $5.obj;

                                                                                        SymbolTableEntry funcEntry = SymbolTable.checkScope(funcToken.getLexeme(), scope);
                                                                                        if (funcEntry == null && currentClass != null) {
                                                                                            funcEntry = SymbolTable.findMethod(currentClass, funcToken.getLexeme());
                                                                                        }
                                                                                        SymbolTable.releaseRawEntry(funcToken.getLexeme());

                                                                                        if (funcEntry == null || (!"funcion".equals(funcEntry.getUse()) && !"metodo".equals(funcEntry.getUse()))) {
                                                                                            reportSemanticError(funcToken, "La funcion '" + funcToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
                                                                                            $$ = new ParserVal(null);
                                                                                        } else {
                                                                                            funcEntry.incrementRef();
                                                                                            $$ = new ParserVal(buildFunctionCall(funcToken, funcEntry, realArgs, orderTokens));
                                                                                        }
                                                                                    }
    | ID '.' ID '('real_parameters')' parameters_order                              {
                                                                                        Token objToken = (Token) $1.obj;
                                                                                        Token methodToken = (Token) $3.obj;
                                                                                        List<Node> realArgs = (List<Node>) $5.obj;
                                                                                        List<Token> orderTokens = (List<Token>) $7.obj;

                                                                                        SymbolTableEntry objEntry = SymbolTable.checkScope(objToken.getLexeme(), scope);
                                                                                        if (objEntry == null) {
                                                                                            objEntry = SymbolTable.getEntry(objToken.getLexeme());
                                                                                        }
                                                                                        SymbolTable.releaseRawEntry(methodToken.getLexeme());

                                                                                        if (objEntry == null || objEntry.getUse() == null) {
                                                                                            reportSemanticError(objToken, "La variable '" + objToken.getLexeme() + "' no fue declarada o no es visible en este ambito.");
                                                                                            $$ = new ParserVal(null);
                                                                                        } else {
                                                                                            SymbolTableEntry classEntry = SymbolTable.getEntry(objEntry.getType());
                                                                                            if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
                                                                                                reportSemanticError(objToken, "'" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
                                                                                                $$ = new ParserVal(null);
                                                                                            } else {
                                                                                                SymbolTableEntry methodEntry = SymbolTable.findMethod(classEntry, methodToken.getLexeme());
                                                                                                if (methodEntry == null) {
                                                                                                    reportSemanticError(methodToken, "El metodo '" + methodToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
                                                                                                    $$ = new ParserVal(null);
                                                                                                } else {
                                                                                                    methodEntry.incrementRef();
                                                                                                    Node callNode = buildFunctionCall(methodToken, methodEntry, realArgs, orderTokens);
                                                                                                    if (callNode == null) {
                                                                                                        $$ = new ParserVal(null);
                                                                                                    } else {
                                                                                                        Node left = new Leaf(objEntry);
                                                                                                        Node accessNode = new Operation(".", left, callNode);
                                                                                                        accessNode.setType(callNode.getType());
                                                                                                        $$ = new ParserVal(accessNode);
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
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
    : '[' constants_list ']'     { $$ = $2; }
    | '[' ']'                    { reportErrorInLine( $1.obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); $$ = new ParserVal(null); }
    |                            { $$ = new ParserVal(null); }
    ;

constants_list
    : CTE                        {
                                     List<Token> list = new ArrayList<Token>();
                                     list.add((Token) $1.obj);
                                     $$ = new ParserVal(list);
                                 }
    | constants_list ',' CTE     {
                                     List<Token> list = (List<Token>) $1.obj;
                                     if (list != null) {
                                         list.add((Token) $3.obj);
                                     }
                                     $$ = new ParserVal(list);
                                 }
    | constants_list CTE         { reportErrorInLine( $1.obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); $$ = new ParserVal(null); }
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

//guardar errores semanticos
private java.util.List<String> semanticErrors = new java.util.ArrayList<>();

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

// Funciones abiertas (la de arriba es la que se esta declarando). Es una pila porque las funciones pueden anidarse (aa contiene aaa)
private Deque<SymbolTableEntry> functionStack = new ArrayDeque<>();

// Subarbol independiente con el cuerpo ejecutable de cada funcion/metodo (nombre con ambito -> raiz del subarbol), en orden de declaracion
private Map<String, Node> functionASTs = new LinkedHashMap<>();

// Registra un parametro formal en la TS con name mangling del ambito de la funcion actual (ej: x:main:aa).
// Informa error si ya hay un parametro con ese nombre en la misma funcion.
private SymbolTableEntry registerParameter(String typeName, Token idToken) {
    String paramName = idToken.getLexeme();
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

// Cierra la funcion que se estaba declarando: la saca de la pila y vuelve al ambito que la contiene
private void closeFunction() {
    if (!functionStack.isEmpty()) {
        functionStack.pop();
    }
    scope.exitScope();
}

// TEMA 29: valida un acceso posicional ID[index] (tanto de lectura como de asignacion) y arma el nodo del AST.
// Chequeos: el objeto es una instancia de clase declarada, el indice es entero y determinable en compilacion,
// y esta dentro del rango [0, N-1] de atributos de la clase (propios + heredados).
// Devuelve Operation("[]", objeto, indice) con el tipo del atributo accedido; ante un error informa y devuelve la hoja del objeto.
private Node positionalAccess(Token objToken, Token indexToken) {
    // 1) El objeto debe estar declarado y ser visible
    SymbolTableEntry objEntry = SymbolTable.checkScope(objToken.getLexeme(), scope);
    if (objEntry == null) {
        objEntry = SymbolTable.getEntry(objToken.getLexeme()); // transitorio: variables que aun se registran sin name mangling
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
    SymbolTableEntry indexEntry = SymbolTable.checkScope(indexToken.getLexeme(), scope);
    if (indexEntry == null) {
        indexEntry = SymbolTable.getEntry(indexToken.getLexeme()); // constantes y variables sin name mangling
    }
    if (indexEntry == null || (!indexIsConstant && indexEntry.getUse() == null)) {
        reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' no fue declarado o no es visible en este ambito.");
        return null;
    }
    if (!indexIsConstant && !"variable".equals(indexEntry.getUse()) && !"parametro".equals(indexEntry.getUse())) {
        reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' debe ser una constante o una variable.");
        return null;
    }

    // 4) El indice debe ser entero (USHORTINT)
    if (!"USHORTINT".equals(indexEntry.getType())) {
        reportSemanticError(indexToken, "El indice del acceso posicional debe ser de tipo entero (USHORTINT).");
        return null;
    }

    // 5) El indice debe poder determinarse en tiempo de compilacion: el tipo del atributo (atributos heterogeneos) y el rango dependen de el
    String indexText;
    if (indexIsConstant) {
        indexText = indexToken.getLexeme();
    } else if (indexEntry.getValue() != null) {
        indexText = indexEntry.getValue().toString();
    } else {
        reportSemanticError(indexToken, "El indice '" + indexToken.getLexeme() + "' debe poder determinarse en tiempo de compilacion (constante o variable COMPTIME).");
        return null;
    }
    int position;
    try {
        position = Integer.parseInt(indexText.replace("$us", ""));
    } catch (NumberFormatException e) {
        reportSemanticError(indexToken, "No se pudo determinar el valor entero del indice '" + indexToken.getLexeme() + "'.");
        return null;
    }

    // 6) Rango [0, N-1], con N = cantidad de atributos propios + heredados de la clase
    List<SymbolTableEntry> attributes = SymbolTable.getAllAttributes(classEntry);
    if (attributes.isEmpty()) {
        reportSemanticError(indexToken, "La clase '" + classEntry.getLexeme() + "' no tiene atributos.");
        return null;
    }
    if (position < 0 || position >= attributes.size()) {
        reportSemanticError(indexToken, "Indice " + position + " fuera de rango: la clase '" + classEntry.getLexeme() + "' tiene " + attributes.size() + " atributos (rango valido [0, " + (attributes.size() - 1) + "]).");
        return null;
    }

    // 7) Nodo del AST con el tipo del atributo resuelto
    Node left = new Leaf(objEntry);
    Node right = new Leaf(indexEntry);
    Node accessNode = new Operation("[]", left, right);
    accessNode.setType(attributes.get(position).getType());
    return accessNode;
}

// TEMA 20 e invocaciones: valida una llamada a funcion o metodo (cantidad y compatibilidad de parametros reales
// respecto de los formales, y validez de la lista opcional de orden de evaluacion [c1, c2, ...]).
// Genera los nodos de copia por valor (paramFormal := argReal) en el orden de evaluacion y devuelve el nodo FuncCall.
private Node buildFunctionCall(Token callToken, SymbolTableEntry funcEntry, List<Node> realArgs, List<Token> orderTokens) {
    List<SymbolTableEntry> formalParams = (List<SymbolTableEntry>) funcEntry.getParameters();
    if (formalParams == null) {
        formalParams = new ArrayList<SymbolTableEntry>();
    }
    if (realArgs == null) {
        realArgs = new ArrayList<Node>();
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
    List<Node> copyNodes = new ArrayList<Node>();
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

// Imprime los subarboles independientes del cuerpo de cada funcion/metodo
public void printFunctionASTs(java.io.PrintStream out) {
    for (Map.Entry<String, Node> function : functionASTs.entrySet()) {
        out.println("\nFUNCION " + function.getKey());
        function.getValue().print(out, "");
    }
}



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
    String errorMsg = String.format("[ERROR SEMÁNTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg);
    semanticErrors.add(errorMsg);
}

public void registerSemanticError(String desc) {
    registerSemanticError((lexer != null) ? lexer.getCurrentLine() : -1, desc);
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

private ParserVal buildArithOp(Object op, Node left, Node right) {
    // Protección contra errores sintácticos previos en los operandos
    if (left == null || right == null) {
        return new ParserVal(null);
    }

    Token opToken = (Token) op;
    String symbOp = (opToken != null) ? opToken.getLexeme() : "+";    

    DataType typeResult = CompatibilityMatrix.getArithmeticType(
        DataType.of(left.getType()),
        DataType.of(right.getType())
    );
    if (typeResult == DataType.ERROR) {
        reportSemanticError(opToken, "Tipos incompatibles en '" + symbOp + "'.");
        return new ParserVal(null);
    }
    return new ParserVal(new Operation(symbOp, typeResult.name(), left, right));
}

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

public void saveSemanticErrors(String path) {
    try (java.io.PrintWriter writer = new java.io.PrintWriter(path)) {
        if (semanticErrors.isEmpty()) {
            writer.println("No se detectaron errores semánticos.");
        } else {
            for (String err : semanticErrors) {
                writer.println(err);
            }
            System.out.println("\n[INFO] Errores semánticos guardados en: " + path);
        }
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores semánticos: " + e.getMessage());
    }
}