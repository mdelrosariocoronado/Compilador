//### This file created by BYACC 1.8(/Java extension  1.15)
//### Java capabilities added 7 Jan 97, Bob Jamison
//### Updated : 27 Nov 97  -- Bob Jamison, Joe Nieten
//###           01 Jan 98  -- Bob Jamison -- fixed generic semantic constructor
//###           01 Jun 99  -- Bob Jamison -- added Runnable support
//###           06 Aug 00  -- Bob Jamison -- made state variables class-global
//###           03 Jan 01  -- Bob Jamison -- improved flags, tracing
//###           16 May 01  -- Bob Jamison -- added custom stack sizing
//###           04 Mar 02  -- Yuval Oren  -- improved java performance, added options
//###           14 Mar 02  -- Tomas Hurka -- -d support, static initializer workaround
//### Please send bug reports to tom@hukatronic.cz
//### static char yysccsid[] = "@(#)yaccpar	1.8 (Berkeley) 01/20/90";



package parser;



//#line 2 "src/gramatica.y"
import java.io.*;
import lexer.Lexer;
import model.Token;
import tables.SymbolTable;
import model.SymbolTableEntry;
import java.util.*;
//#line 24 "Parser.java"




public class Parser
{

boolean yydebug;        //do I want debug output?
int yynerrs;            //number of errors so far
int yyerrflag;          //was there an error?
int yychar;             //the current working character

//########## MESSAGES ##########
//###############################################################
// method: debug
//###############################################################
void debug(String msg)
{
  if (yydebug)
    System.out.println(msg);
}

//########## STATE STACK ##########
final static int YYSTACKSIZE = 500;  //maximum stack size
int statestk[] = new int[YYSTACKSIZE]; //state stack
int stateptr;
int stateptrmax;                     //highest index of stackptr
int statemax;                        //state when highest index reached
//###############################################################
// methods: state stack push,pop,drop,peek
//###############################################################
final void state_push(int state)
{
  try {
		stateptr++;
		statestk[stateptr]=state;
	 }
	 catch (ArrayIndexOutOfBoundsException e) {
     int oldsize = statestk.length;
     int newsize = oldsize * 2;
     int[] newstack = new int[newsize];
     System.arraycopy(statestk,0,newstack,0,oldsize);
     statestk = newstack;
     statestk[stateptr]=state;
  }
}
final int state_pop()
{
  return statestk[stateptr--];
}
final void state_drop(int cnt)
{
  stateptr -= cnt; 
}
final int state_peek(int relative)
{
  return statestk[stateptr-relative];
}
//###############################################################
// method: init_stacks : allocate and prepare stacks
//###############################################################
final boolean init_stacks()
{
  stateptr = -1;
  val_init();
  return true;
}
//###############################################################
// method: dump_stacks : show n levels of the stacks
//###############################################################
void dump_stacks(int count)
{
int i;
  System.out.println("=index==state====value=     s:"+stateptr+"  v:"+valptr);
  for (i=0;i<count;i++)
    System.out.println(" "+i+"    "+statestk[i]+"      "+valstk[i]);
  System.out.println("======================");
}


//########## SEMANTIC VALUES ##########
//public class ParserVal is defined in ParserVal.java


String   yytext;//user variable to return contextual strings
ParserVal yyval; //used to return semantic vals from action routines
ParserVal yylval;//the 'lval' (result) I got from yylex()
ParserVal valstk[];
int valptr;
//###############################################################
// methods: value stack push,pop,drop,peek.
//###############################################################
void val_init()
{
  valstk=new ParserVal[YYSTACKSIZE];
  yyval=new ParserVal();
  yylval=new ParserVal();
  valptr=-1;
}
void val_push(ParserVal val)
{
  if (valptr>=YYSTACKSIZE)
    return;
  valstk[++valptr]=val;
}
ParserVal val_pop()
{
  if (valptr<0)
    return new ParserVal();
  return valstk[valptr--];
}
void val_drop(int cnt)
{
int ptr;
  ptr=valptr-cnt;
  if (ptr<0)
    return;
  valptr = ptr;
}
ParserVal val_peek(int relative)
{
int ptr;
  ptr=valptr-relative;
  if (ptr<0)
    return new ParserVal();
  return valstk[ptr];
}
final ParserVal dup_yyval(ParserVal val)
{
  ParserVal dup = new ParserVal();
  dup.ival = val.ival;
  dup.dval = val.dval;
  dup.sval = val.sval;
  dup.obj = val.obj;
  return dup;
}
//#### end semantic value section ####
public final static short IF=257;
public final static short ELSE=258;
public final static short BEGIN=259;
public final static short END=260;
public final static short USHORTINT=261;
public final static short DOUBLEF=262;
public final static short FUNCTION=263;
public final static short CLASS=264;
public final static short RET=265;
public final static short END_IF=266;
public final static short REPEAT=267;
public final static short WHILE=268;
public final static short COMPTIME=269;
public final static short TOUS=270;
public final static short POUT=271;
public final static short ASSIG=272;
public final static short DIST=273;
public final static short EQUAL=274;
public final static short LTE=275;
public final static short GTE=276;
public final static short ID=277;
public final static short CTE=278;
public final static short CHAIN=279;
public final static short UMINUS=280;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    1,    1,    3,    3,    3,    3,    4,    4,
    4,    6,    6,    5,    5,    5,    7,    7,    9,    9,
    9,   10,   11,   11,   12,   12,   12,   14,   14,   15,
   15,   15,   15,   18,   18,   19,    8,    8,   16,   16,
   16,   13,   13,   13,   13,   13,   21,   21,   21,   21,
   21,   21,   21,   21,   22,   22,   24,   24,   23,   17,
   17,   17,   25,   27,   27,   27,   27,   27,   27,    2,
    2,    2,   20,   20,   20,   26,   26,
};
final static short yylen[] = {                            2,
    3,    3,    2,    0,    3,    4,    1,    1,    1,    1,
    1,    1,    1,    3,    1,    2,    8,    8,    3,    1,
    3,    2,    1,    0,    3,    1,    3,    2,    1,    2,
    1,    5,    1,    1,    1,    5,    3,    3,    3,    2,
    6,    3,    3,    3,    3,    1,    1,    1,    2,    3,
    5,    7,    1,    4,    3,    0,    1,    3,    3,    7,
    9,    7,    3,    1,    1,    1,    1,    1,    1,    3,
    3,    3,    4,    4,    4,    1,    3,
};
final static short yydefred[] = {                         0,
    4,    4,    0,    0,    0,    0,    0,    9,   10,    0,
    0,   11,    2,    3,    0,    7,    8,    1,    0,    0,
    0,    0,    0,    0,   29,    0,   31,   33,    0,    0,
    0,    0,    0,   15,    0,    0,    0,    0,   76,    0,
    0,    0,    0,   72,   28,   13,   12,   30,   71,   70,
    4,    4,   38,   37,    0,    0,    0,   16,    0,    5,
    0,    0,   48,    0,    0,   46,   53,    0,    0,    0,
    0,   34,    0,    0,    0,    0,    0,    0,    6,    0,
    0,   14,    0,    0,    0,    0,   49,   64,   65,   66,
   67,    0,    0,    0,    0,   68,   69,    0,    0,    0,
   77,    0,    0,    0,    0,    0,    0,    0,   20,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   44,   45,
    0,    0,   36,    0,   32,    0,   75,   74,   73,   22,
    0,    0,    4,    4,   54,    0,    0,    0,    0,    0,
    0,    0,    0,   21,   19,    0,    0,    0,   51,    0,
    0,    0,    0,   60,   62,   18,   17,   57,    0,    0,
    0,    0,   55,   52,   61,   58,
};
final static short yydgoto[] = {                          3,
    4,   13,   14,   15,   35,   48,   16,   17,  108,  109,
  113,  114,   65,   24,   25,   26,   27,   74,   28,   53,
   66,  149,   67,  159,   68,   40,   98,
};
final static short yysindex[] = {                      -198,
    0,    0,    0, -129, -129, -106, -106,    0,    0, -135,
 -171,    0,    0,    0, -141,    0,    0,    0,   11,   40,
  -64,   64,  -54,   47,    0,  -37,    0,    0, -148, -118,
 -118, -206, -128,    0,  -10,  -40,  -40, -106,    0, -144,
  -25,  -40,  -40,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  -10,   97,  110,    0, -120,    0,
  120,   59,    0, -111,   27,    0,    0,  139,  121,   48,
  138,    0,  169,  140,  169,   53, -129, -129,    0, -171,
 -171,    0,  -40,  -40,  -40,  -89,    0,    0,    0,    0,
    0,  -40,  -40,  -40,  -40,    0,    0,  -40,  -64,  -37,
    0,  -40,  -37,  128,  -70,  -69,  -83,  -29,    0,  -27,
  163,  169,  155,  -28,  169,  160,  137,  137,    0,    0,
  169, -119,    0,  161,    0,  -40,    0,    0,    0,    0,
 -171, -171,    0,    0,    0,  118,  -40,  -40,  -40,  -64,
  -37,  -37,  169,    0,    0, -129, -129,  -61,    0,  169,
  169,  182,  -30,    0,    0,    0,    0,    0,   18,  118,
  -37,  -53,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -36,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -41,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  190,    0,  -35,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  202,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   23,    0,  206,   24,  -34,   -5,    1,    0,    0,
  207,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -12,    0,    0,  202,    0,
    0,    0,  -32,    0,    0,    0,    0,    0,    0,   32,
   34,    0,    0,    0,    0,    0,    0,    0,    0,  -12,
    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   41,   36,    0,   45,  217,   31,    0,    0,  174,   38,
  111,    0,   60,   46,   86,    0,    0,    0,    0,  225,
    0,   98,    0,    0,  157,  -22,    0,
};
final static int YYTABLESIZE=325;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         47,
   47,   47,   47,   47,   64,   47,   50,   50,   50,   50,
   50,  133,   50,  134,  132,  138,  132,   47,   47,   64,
   47,   47,   40,   39,   50,   50,   41,   50,   56,   56,
   56,   56,   56,   59,   56,   42,   43,   42,   42,   42,
   18,   43,    5,   43,   43,   43,   56,   56,   47,   56,
   36,   47,   29,   42,   42,   32,   42,    1,   50,   43,
   43,  162,   43,   59,   26,   60,   59,   26,   94,   92,
   34,   93,   27,   95,   25,   27,  122,   25,    2,   37,
   56,   59,   59,   70,   59,   79,   96,   42,   97,    8,
    9,   77,   78,   43,   94,   92,   69,   93,   85,   95,
   73,   75,   76,   41,   86,   12,   39,   49,   19,   45,
  163,   50,  105,  106,   45,   59,   20,  153,   21,   84,
   30,   33,   22,   71,  107,  107,    6,   56,   23,    7,
  123,    8,    9,  125,   10,   34,   80,   51,  140,   11,
   52,   31,  111,  112,  115,  104,  141,   12,   57,   81,
   19,  117,  118,  119,  120,   45,   82,  121,   20,   83,
   21,  100,   94,   92,   22,   93,   87,   95,  144,  145,
   23,  154,  155,  146,  147,  107,  107,  102,   94,   99,
  103,  156,  157,   95,   39,  143,  128,  116,  126,  127,
  129,  165,   19,  130,   38,  136,  150,  151,  115,  139,
   20,  142,   21,  135,   94,   92,   22,   93,  148,   95,
   94,   92,   23,   93,   47,   95,  158,   42,   46,   40,
   39,   50,  160,   41,  166,   39,  131,  137,  131,   61,
   35,   47,   47,   47,   47,  161,   62,   63,   50,   50,
   50,   50,   24,   56,   61,   46,   23,   63,   55,  152,
   42,   62,   63,   72,  110,   54,   43,  164,  124,    0,
   56,   56,   56,   56,    0,    0,   58,   42,   42,   42,
   42,    0,    0,   43,   43,   43,   43,    0,   59,   26,
    0,    0,    0,    0,    0,    0,    0,   27,    0,   25,
    0,    0,    0,    0,    0,   59,   59,   59,   59,   88,
   89,   90,   91,   19,   19,    0,   44,  101,    0,    0,
    0,   20,   20,   21,   21,    0,    0,   22,   22,    0,
    0,    0,    0,   23,   23,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   42,   43,   44,   45,   45,   47,   41,   42,   43,   44,
   45,   41,   47,   41,   44,   44,   44,   59,   60,   45,
   62,   59,   59,   59,   59,   60,   59,   62,   41,   42,
   43,   44,   45,   44,   47,   41,   91,   43,   44,   45,
    5,   41,    2,   43,   44,   45,   59,   60,   59,   62,
   40,   93,    7,   59,   60,   11,   62,  256,   93,   59,
   60,   44,   62,   41,   41,   35,   44,   44,   42,   43,
  277,   45,   41,   47,   41,   44,   99,   44,  277,   40,
   93,   59,   60,   38,   62,   55,   60,   93,   62,  261,
  262,   51,   52,   93,   42,   43,   37,   45,   40,   47,
   41,   42,   43,   40,   46,  277,   21,  256,  257,   24,
   93,  260,   77,   78,   29,   93,  265,  140,  267,   61,
  256,  263,  271,  268,   80,   81,  256,  256,  277,  259,
  100,  261,  262,  103,  264,  277,   40,  256,  258,  269,
  259,  277,   83,   84,   85,   93,  266,  277,  277,   40,
  257,   92,   93,   94,   95,   70,  277,   98,  265,   40,
  267,   41,   42,   43,  271,   45,  278,   47,  131,  132,
  277,  141,  142,  133,  134,  131,  132,   40,   42,   41,
   41,  146,  147,   47,   99,  126,  256,  277,   61,  260,
  260,  161,  257,  277,  259,   41,  137,  138,  139,   40,
  265,   41,  267,   41,   42,   43,  271,   45,   91,   47,
   42,   43,  277,   45,  256,   47,  278,  272,  256,  256,
  256,  256,   41,  256,  278,  140,  256,  256,  256,  270,
   41,  273,  274,  275,  276,  266,  277,  278,  273,  274,
  275,  276,   41,  256,  270,  256,   41,   41,   32,  139,
  256,  277,  278,  279,   81,   31,  256,  160,  102,   -1,
  273,  274,  275,  276,   -1,   -1,  277,  273,  274,  275,
  276,   -1,   -1,  273,  274,  275,  276,   -1,  256,  256,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,  256,   -1,  256,
   -1,   -1,   -1,   -1,   -1,  273,  274,  275,  276,  273,
  274,  275,  276,  257,  257,   -1,  260,  260,   -1,   -1,
   -1,  265,  265,  267,  267,   -1,   -1,  271,  271,   -1,
   -1,   -1,   -1,  277,  277,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=280;
final static String yyname[] = {
"end-of-file",null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,"'('","')'","'*'","'+'","','",
"'-'","'.'","'/'",null,null,null,null,null,null,null,null,null,null,null,"';'",
"'<'","'='","'>'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
"'['",null,"']'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,"IF","ELSE","BEGIN","END","USHORTINT",
"DOUBLEF","FUNCTION","CLASS","RET","END_IF","REPEAT","WHILE","COMPTIME","TOUS",
"POUT","ASSIG","DIST","EQUAL","LTE","GTE","ID","CTE","CHAIN","UMINUS",
};
final static String yyrule[] = {
"$accept : programa",
"programa : ID declarative_sentences begin_end_structure",
"programa : error declarative_sentences begin_end_structure",
"declarative_sentences : declarative_sentences declarative_sentence",
"declarative_sentences :",
"declarative_sentence : type variables_list semicolon_control",
"declarative_sentence : COMPTIME type variables_list semicolon_control",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"type : USHORTINT",
"type : DOUBLEF",
"type : ID",
"semicolon_control : ';'",
"semicolon_control : error",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"variables_list : variables_list ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences begin_end_structure",
"func_declaration : type FUNCTION error '(' formal_parameters ')' declarative_sentences begin_end_structure",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameters : formal_parameters error formal_parameter",
"formal_parameter : type ID",
"real_parameters : expression_list",
"real_parameters :",
"expression_list : expression_list ',' expression",
"expression_list : expression",
"expression_list : expression_list error expression",
"exe_sentences : exe_sentences exe_sentence",
"exe_sentences : exe_sentence",
"exe_sentence : assignation semicolon_control",
"exe_sentence : control_structure",
"exe_sentence : POUT '(' message_sentence ')' semicolon_control",
"exe_sentence : return",
"message_sentence : CHAIN",
"message_sentence : expression",
"return : RET '(' expression ')' semicolon_control",
"class_declaration : CLASS ID class_begin_end_structure",
"class_declaration : CLASS error class_begin_end_structure",
"assignation : ID ASSIG expression",
"assignation : ID ASSIG",
"assignation : ID '[' expression ']' '=' expression",
"expression : expression '+' expression",
"expression : expression '-' expression",
"expression : expression '*' expression",
"expression : expression '/' expression",
"expression : operations",
"operations : ID",
"operations : CTE",
"operations : '-' CTE",
"operations : ID '.' ID",
"operations : ID '(' real_parameters ')' parameters_order",
"operations : ID '.' ID '(' real_parameters ')' parameters_order",
"operations : inline_assig",
"operations : TOUS '(' expression ')'",
"parameters_order : '[' constants_list ']'",
"parameters_order :",
"constants_list : CTE",
"constants_list : constants_list ',' CTE",
"inline_assig : ID '=' expression",
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF semicolon_control",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF semicolon_control",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')' semicolon_control",
"conditions : expression comparator expression",
"comparator : DIST",
"comparator : EQUAL",
"comparator : LTE",
"comparator : GTE",
"comparator : '<'",
"comparator : '>'",
"begin_end_structure : BEGIN exe_sentences END",
"begin_end_structure : BEGIN exe_sentences error",
"begin_end_structure : error exe_sentences END",
"class_begin_end_structure : BEGIN declarative_sentences begin_end_structure END",
"class_begin_end_structure : BEGIN declarative_sentences begin_end_structure error",
"class_begin_end_structure : error declarative_sentences begin_end_structure END",
"exe_sentences_block : exe_sentence",
"exe_sentences_block : BEGIN exe_sentences END",
};

//#line 238 "src/gramatica.y"

/* Código Java auxiliar  */


private Lexer lexer;

//guardar errores sintacticos
private java.util.List<String> syntaxErrors = new java.util.ArrayList<>();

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
    //funcion que usa yacc si una regla no coincide o se entra en modo panico por el token error.
    // en cada caso muestra su mensaje con su error definido en la gramatica
    }





// Codigo Adicional  ----------------------------------------------------------------------

public void registerSyntaxError(String desc) {
    int line;
    if(lexer != null){
        line = lexer.getCurrentLine();
    } else { line =-1;}
    String errorMsg = String.format("[ERROR SINTÁCTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg); //muestra en consola
    syntaxErrors.add(errorMsg); //guarda en lista
}

public java.util.List<String> getSyntaxErrors() {
    return syntaxErrors;
}

public boolean hasErrors() {
    return !syntaxErrors.isEmpty();
}

// guardar en archivo txt


// checkear dentro del rango constantes negativas 
private ParserVal negativeRangeCheck(Token tokenCte){
    if (tokenCte == null) {
        return new ParserVal();
    }
    String lexeme = tokenCte.getLexeme();
    int currentLine = lexer.getCurrentLine();

    /* si es USHORTINT NO puede tener negativos */

    if (lexeme.endsWith("$us")) {   
        registerSyntaxError(" las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite) */
    
    try {
        // reemplazamos 'd' a 'E' para notación la científica
        String doubleStr = "-" + lexeme.replace('d', 'E');
        double value = Double.parseDouble(doubleStr);

        boolean isOutOfRange = (value != 0.0) && (value < MIN_DOUBLEF_NEG || value > MAX_DOUBLEF_NEG); // func lamda para saber si esta fuera de rango

        if (isOutOfRange) { 
            registerSyntaxError(": DOUBLEF constante negativa fuera de rango: -" + lexeme);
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
        }
        System.out.println("[INFO] Errores sintácticos guardados en: " + path);
    } catch (java.io.IOException e) {
        System.err.println("Error al escribir errores sintácticos: " + e.getMessage());
    }
}
//#line 529 "Parser.java"
//###############################################################
// method: yylexdebug : check lexer state
//###############################################################
void yylexdebug(int state,int ch)
{
String s=null;
  if (ch < 0) ch=0;
  if (ch <= YYMAXTOKEN) //check index bounds
     s = yyname[ch];    //now get it
  if (s==null)
    s = "illegal-symbol";
  debug("state "+state+", reading "+ch+" ("+s+")");
}





//The following are now global, to aid in error reporting
int yyn;       //next next thing to do
int yym;       //
int yystate;   //current parsing state from state table
String yys;    //current token string


//###############################################################
// method: yyparse : parse input and execute indicated items
//###############################################################
int yyparse()
{
boolean doaction;
  init_stacks();
  yynerrs = 0;
  yyerrflag = 0;
  yychar = -1;          //impossible char forces a read
  yystate=0;            //initial state
  state_push(yystate);  //save it
  val_push(yylval);     //save empty value
  while (true) //until parsing is done, either correctly, or w/error
    {
    doaction=true;
    if (yydebug) debug("loop"); 
    //#### NEXT ACTION (from reduction table)
    for (yyn=yydefred[yystate];yyn==0;yyn=yydefred[yystate])
      {
      if (yydebug) debug("yyn:"+yyn+"  state:"+yystate+"  yychar:"+yychar);
      if (yychar < 0)      //we want a char?
        {
        yychar = yylex();  //get next token
        if (yydebug) debug(" next yychar:"+yychar);
        //#### ERROR CHECK ####
        if (yychar < 0)    //it it didn't work/error
          {
          yychar = 0;      //change it to default string (no -1!)
          if (yydebug)
            yylexdebug(yystate,yychar);
          }
        }//yychar<0
      yyn = yysindex[yystate];  //get amount to shift by (shift index)
      if ((yyn != 0) && (yyn += yychar) >= 0 &&
          yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
        {
        if (yydebug)
          debug("state "+yystate+", shifting to state "+yytable[yyn]);
        //#### NEXT STATE ####
        yystate = yytable[yyn];//we are in a new state
        state_push(yystate);   //save it
        val_push(yylval);      //push our lval as the input for next rule
        yychar = -1;           //since we have 'eaten' a token, say we need another
        if (yyerrflag > 0)     //have we recovered an error?
           --yyerrflag;        //give ourselves credit
        doaction=false;        //but don't process yet
        break;   //quit the yyn=0 loop
        }

    yyn = yyrindex[yystate];  //reduce
    if ((yyn !=0 ) && (yyn += yychar) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
      {   //we reduced!
      if (yydebug) debug("reduce");
      yyn = yytable[yyn];
      doaction=true; //get ready to execute
      break;         //drop down to actions
      }
    else //ERROR RECOVERY
      {
      if (yyerrflag==0)
        {
        yyerror("syntax error");
        yynerrs++;
        }
      if (yyerrflag < 3) //low error count?
        {
        yyerrflag = 3;
        while (true)   //do until break
          {
          if (stateptr<0)   //check for under & overflow here
            {
            yyerror("stack underflow. aborting...");  //note lower case 's'
            return 1;
            }
          yyn = yysindex[state_peek(0)];
          if ((yyn != 0) && (yyn += YYERRCODE) >= 0 &&
                    yyn <= YYTABLESIZE && yycheck[yyn] == YYERRCODE)
            {
            if (yydebug)
              debug("state "+state_peek(0)+", error recovery shifting to state "+yytable[yyn]+" ");
            yystate = yytable[yyn];
            state_push(yystate);
            val_push(yylval);
            doaction=false;
            break;
            }
          else
            {
            if (yydebug)
              debug("error recovery discarding state "+state_peek(0)+" ");
            if (stateptr<0)   //check for under & overflow here
              {
              yyerror("Stack underflow. aborting...");  //capital 'S'
              return 1;
              }
            state_pop();
            val_pop();
            }
          }
        }
      else            //discard this token
        {
        if (yychar == 0)
          return 1; //yyabort
        if (yydebug)
          {
          yys = null;
          if (yychar <= YYMAXTOKEN) yys = yyname[yychar];
          if (yys == null) yys = "illegal-symbol";
          debug("state "+yystate+", error recovery discards token "+yychar+" ("+yys+")");
          }
        yychar = -1;  //read another
        }
      }//end error recovery
    }//yyn=0 loop
    if (!doaction)   //any reason not to proceed?
      continue;      //skip action
    yym = yylen[yyn];          //get count of terminals on rhs
    if (yydebug)
      debug("state "+yystate+", reducing "+yym+" by rule "+yyn+" ("+yyrule[yyn]+")");
    if (yym>0)                 //if count of rhs not 'nil'
      yyval = val_peek(yym-1); //get current semantic value
    yyval = dup_yyval(yyval); //duplicate yyval if ParserVal is used as semantic value
    switch(yyn)
      {
//########## USER-SUPPLIED ACTIONS ##########
case 2:
//#line 69 "src/gramatica.y"
{ registerSyntaxError("Falta el nombre del programa."); }
break;
case 5:
//#line 78 "src/gramatica.y"
{System.out.println("Declaracion de variable/s");}
break;
case 6:
//#line 79 "src/gramatica.y"
{System.out.println("Declaracion de variable en tiempo de compilacion");}
break;
case 7:
//#line 80 "src/gramatica.y"
{System.out.println("Declaracion de funcion");}
break;
case 8:
//#line 81 "src/gramatica.y"
{System.out.println("Declaracion de clase");}
break;
case 13:
//#line 92 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 16:
//#line 100 "src/gramatica.y"
{ registerSyntaxError(" Falta de ',' en la declaracion de sentencias.");}
break;
case 18:
//#line 106 "src/gramatica.y"
{ registerSyntaxError(" Falta el nombre de la funcion.");}
break;
case 21:
//#line 113 "src/gramatica.y"
{registerSyntaxError( " Falta de ',' en los parametros formales.");}
break;
case 27:
//#line 129 "src/gramatica.y"
{registerSyntaxError(" Falta de ',' en los parametros reales.");}
break;
case 30:
//#line 139 "src/gramatica.y"
{System.out.println("Asignacion");}
break;
case 32:
//#line 141 "src/gramatica.y"
{System.out.println("Print Out");}
break;
case 33:
//#line 142 "src/gramatica.y"
{System.out.println("Sentencia de retorno");}
break;
case 38:
//#line 156 "src/gramatica.y"
{registerSyntaxError(" Falta el nombre de la clase.");}
break;
case 40:
//#line 162 "src/gramatica.y"
{ registerSyntaxError( "LEXER rechazo el valor de la constante usada en la asignacion.");}
break;
case 48:
//#line 176 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 49:
//#line 177 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 60:
//#line 200 "src/gramatica.y"
{System.out.println("Sentencia IF");}
break;
case 61:
//#line 201 "src/gramatica.y"
{System.out.println("Sentencia IF-ELSE");}
break;
case 62:
//#line 202 "src/gramatica.y"
{System.out.println("Sentencia WHILE");}
break;
case 71:
//#line 221 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 72:
//#line 222 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'BEGIN'.");}
break;
case 74:
//#line 228 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 75:
//#line 229 "src/gramatica.y"
{registerSyntaxError( " Falta del delimitador 'BEGIN'.");}
break;
//#line 774 "Parser.java"
//########## END OF USER-SUPPLIED ACTIONS ##########
    }//switch
    //#### Now let's reduce... ####
    if (yydebug) debug("reduce");
    state_drop(yym);             //we just reduced yylen states
    yystate = state_peek(0);     //get new state
    val_drop(yym);               //corresponding value drop
    yym = yylhs[yyn];            //select next TERMINAL(on lhs)
    if (yystate == 0 && yym == 0)//done? 'rest' state and at first TERMINAL
      {
      if (yydebug) debug("After reduction, shifting from state 0 to state "+YYFINAL+"");
      yystate = YYFINAL;         //explicitly say we're done
      state_push(YYFINAL);       //and save it
      val_push(yyval);           //also save the semantic value of parsing
      if (yychar < 0)            //we want another character?
        {
        yychar = yylex();        //get next character
        if (yychar<0) yychar=0;  //clean, if necessary
        if (yydebug)
          yylexdebug(yystate,yychar);
        }
      if (yychar == 0)          //Good exit (if lex returns 0 ;-)
         break;                 //quit the loop--all DONE
      }//if yystate
    else                        //else not done yet
      {                         //get next state and push, for next yydefred[]
      yyn = yygindex[yym];      //find out where to go
      if ((yyn != 0) && (yyn += yystate) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yystate)
        yystate = yytable[yyn]; //get new state
      else
        yystate = yydgoto[yym]; //else go to new defred
      if (yydebug) debug("after reduction, shifting from state "+state_peek(0)+" to state "+yystate+"");
      state_push(yystate);     //going again, so push state & val...
      val_push(yyval);         //for next action
      }
    }//main loop
  return 0;//yyaccept!!
}
//## end of method parse() ######################################



//## run() --- for Thread #######################################
/**
 * A default run method, used for operating this parser
 * object in the background.  It is intended for extending Thread
 * or implementing Runnable.  Turn off with -Jnorun .
 */
public void run()
{
  yyparse();
}
//## end of method run() ########################################



//## Constructors ###############################################
/**
 * Default constructor.  Turn off with -Jnoconstruct .

 */
public Parser()
{
  //nothing to do
}


/**
 * Create a parser, setting the debug to true or false.
 * @param debugMe true for debugging, false for no debug.
 */
public Parser(boolean debugMe)
{
  yydebug=debugMe;
}
//###############################################################



}
//################### END OF CLASS ##############################
