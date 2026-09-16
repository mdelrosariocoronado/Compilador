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
//#line 23 "Parser.java"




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
   13,   13,   13,   13,   13,   21,   21,   21,   21,   21,
   21,   21,   21,   22,   22,   24,   24,   23,   17,   17,
   17,   25,   27,   27,   27,   27,   27,   27,    2,    2,
    2,   20,   20,   20,   26,   26,
};
final static short yylen[] = {                            2,
    3,    3,    2,    0,    3,    4,    1,    1,    1,    1,
    1,    1,    1,    3,    1,    2,    8,    8,    3,    1,
    3,    2,    1,    0,    3,    1,    3,    2,    1,    2,
    1,    5,    1,    1,    1,    5,    3,    3,    3,    6,
    3,    3,    3,    3,    1,    1,    1,    2,    3,    5,
    7,    1,    4,    3,    0,    1,    3,    3,    7,    9,
    7,    3,    1,    1,    1,    1,    1,    1,    3,    3,
    3,    4,    4,    4,    1,    3,
};
final static short yydefred[] = {                         0,
    4,    4,    0,    0,    0,    0,    0,    9,   10,    0,
    0,   11,    2,    3,    0,    7,    8,    1,    0,    0,
    0,    0,    0,    0,   29,    0,   31,   33,    0,    0,
    0,    0,    0,   15,    0,    0,    0,    0,   75,    0,
    0,    0,    0,   71,   28,   13,   12,   30,   70,   69,
    4,    4,   38,   37,    0,    0,    0,   16,    0,    5,
    0,    0,   47,    0,    0,   45,   52,    0,    0,    0,
    0,   34,    0,    0,    0,    0,    0,    0,    6,    0,
    0,   14,    0,    0,    0,    0,   48,   63,   64,   65,
   66,    0,    0,    0,    0,   67,   68,    0,    0,    0,
   76,    0,    0,    0,    0,    0,    0,    0,   20,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   43,   44,
    0,    0,   36,    0,   32,    0,   74,   73,   72,   22,
    0,    0,    4,    4,   53,    0,    0,    0,    0,    0,
    0,    0,    0,   21,   19,    0,    0,    0,   50,    0,
    0,    0,    0,   59,   61,   18,   17,   56,    0,    0,
    0,    0,   54,   51,   60,   57,
};
final static short yydgoto[] = {                          3,
    4,   13,   14,   15,   35,   48,   16,   17,  108,  109,
  113,  114,   65,   24,   25,   26,   27,   74,   28,   53,
   66,  149,   67,  159,   68,   40,   98,
};
final static short yysindex[] = {                      -198,
    0,    0,    0, -132, -132,   16,   16,    0,    0, -160,
 -151,    0,    0,    0, -141,    0,    0,    0,   11,   22,
  -78,   40,  -64,  -53,    0,  -37,    0,    0,  -54, -112,
 -112, -206, -152,    0,  -10,  -40,  -40,   16,    0, -177,
  -25,  -40,  -40,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  -10,   69,   88,    0, -144,    0,
  100,   44,    0, -124,   27,    0,    0,  114,  121,   47,
  119,    0,  213,  124,  213,   76, -132, -132,    0, -151,
 -151,    0,  -40,  -40,  -40, -117,    0,    0,    0,    0,
    0,  -40,  -40,  -40,  -40,    0,    0,  -40,  -78,  -37,
    0,  -40,  -37,  106,  -90, -121, -106,  -29,    0,  -27,
  268,  213,  135,  -28,  213,  137,   56,   56,    0,    0,
  213, -120,    0,  139,    0,  -40,    0,    0,    0,    0,
 -151, -151,    0,    0,    0,   87,  -40,  -40,  -40,  -78,
  -37,  -37,  213,    0,    0, -132, -132,  -93,    0,  213,
  213,  145,  -75,    0,    0,    0,    0,    0,    9,   87,
  -37,  -84,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -41,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  147,    0,  -36,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  157,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   23,    0,  159,   24,  -34,   -5,    1,    0,    0,
  160,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -12,    0,    0,  157,    0,
    0,    0,  -35,    0,    0,    0,    0,    0,    0,   32,
   34,    0,    0,    0,    0,    0,    0,    0,    0,  -12,
    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   41,   36,    0,   26,  173,   31,    0,    0,  128,   17,
   71,    0,   58,   70,   91,    0,    0,    0,    0,  185,
    0,   65,    0,    0,  134,  -43,    0,
};
final static int YYTABLESIZE=324;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         46,
   46,   46,   46,   46,   64,   46,   49,   49,   49,   49,
   49,  133,   49,  134,  132,  138,  132,   46,   46,   64,
   46,   47,   39,   40,   49,   49,   43,   49,   55,   55,
   55,   55,   55,   59,   55,   41,   32,   41,   41,   41,
   18,   42,    5,   42,   42,   42,   55,   55,   47,   55,
   36,   46,  162,   41,   41,  122,   41,    1,   49,   42,
   42,   37,   42,   58,   26,   60,   58,   26,   94,   92,
   34,   93,   27,   95,   25,   27,   29,   25,    2,   41,
   55,   58,   58,   85,   58,   79,   96,   41,   97,   86,
   71,   77,   78,   42,   69,   30,  153,   94,   73,   75,
   76,  163,   95,   56,   84,  107,  107,   70,   80,    8,
    9,   39,  105,  106,   45,   58,   31,   94,   92,   45,
   93,   33,   95,    6,   57,   12,    7,   81,    8,    9,
  123,   10,   82,  125,  128,   34,   11,  140,  129,   83,
  111,  112,  115,   51,   12,  141,   52,  144,  145,  117,
  118,  119,  120,   87,   99,  121,  107,  107,  102,  116,
   45,  100,   94,   92,  103,   93,  126,   95,  104,  127,
  130,  154,  155,  146,  147,  136,  139,  148,   19,  142,
   38,  156,  157,  143,  158,  160,   20,   35,   21,   39,
  161,  165,   22,  166,  150,  151,  115,   24,   23,   23,
   62,   49,   19,   19,   55,   50,   44,   42,  110,  152,
   20,   20,   21,   21,   46,   54,   22,   22,   46,   39,
   40,   49,   23,   23,  164,    0,  131,  137,  131,   61,
   39,   46,   46,   46,   46,  124,   62,   63,   49,   49,
   49,   49,    0,   55,   61,   46,    0,    0,    0,    0,
   41,   62,   63,   72,   94,   92,   42,   93,    0,   95,
   55,   55,   55,   55,    0,    0,   58,   41,   41,   41,
   41,    0,   19,   42,   42,   42,   42,    0,   58,   26,
   20,    0,   21,    0,    0,    0,   22,   27,    0,   25,
    0,    0,   23,    0,    0,   58,   58,   58,   58,   88,
   89,   90,   91,   19,    0,    0,  101,    0,  135,   94,
   92,   20,   93,   21,   95,    0,    0,   22,    0,    0,
    0,    0,    0,   23,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   42,   43,   44,   45,   45,   47,   41,   42,   43,   44,
   45,   41,   47,   41,   44,   44,   44,   59,   60,   45,
   62,   59,   59,   59,   59,   60,   91,   62,   41,   42,
   43,   44,   45,   44,   47,   41,   11,   43,   44,   45,
    5,   41,    2,   43,   44,   45,   59,   60,   59,   62,
   40,   93,   44,   59,   60,   99,   62,  256,   93,   59,
   60,   40,   62,   41,   41,   35,   44,   44,   42,   43,
  277,   45,   41,   47,   41,   44,    7,   44,  277,   40,
   93,   59,   60,   40,   62,   55,   60,   93,   62,   46,
  268,   51,   52,   93,   37,  256,  140,   42,   41,   42,
   43,   93,   47,  256,   61,   80,   81,   38,   40,  261,
  262,   21,   77,   78,   24,   93,  277,   42,   43,   29,
   45,  263,   47,  256,  277,  277,  259,   40,  261,  262,
  100,  264,  277,  103,  256,  277,  269,  258,  260,   40,
   83,   84,   85,  256,  277,  266,  259,  131,  132,   92,
   93,   94,   95,  278,   41,   98,  131,  132,   40,  277,
   70,   41,   42,   43,   41,   45,   61,   47,   93,  260,
  277,  141,  142,  133,  134,   41,   40,   91,  257,   41,
  259,  146,  147,  126,  278,   41,  265,   41,  267,   99,
  266,  161,  271,  278,  137,  138,  139,   41,  277,   41,
   41,  256,  257,  257,   32,  260,  260,  272,   81,  139,
  265,  265,  267,  267,  256,   31,  271,  271,  256,  256,
  256,  256,  277,  277,  160,   -1,  256,  256,  256,  270,
  140,  273,  274,  275,  276,  102,  277,  278,  273,  274,
  275,  276,   -1,  256,  270,  256,   -1,   -1,   -1,   -1,
  256,  277,  278,  279,   42,   43,  256,   45,   -1,   47,
  273,  274,  275,  276,   -1,   -1,  277,  273,  274,  275,
  276,   -1,  257,  273,  274,  275,  276,   -1,  256,  256,
  265,   -1,  267,   -1,   -1,   -1,  271,  256,   -1,  256,
   -1,   -1,  277,   -1,   -1,  273,  274,  275,  276,  273,
  274,  275,  276,  257,   -1,   -1,  260,   -1,   41,   42,
   43,  265,   45,  267,   47,   -1,   -1,  271,   -1,   -1,
   -1,   -1,   -1,  277,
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

//#line 236 "src/gramatica.y"

/* Código Java auxiliar  */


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
    System.err.println("Error sintáctico en la Linea " + lexer.getCurrentLine() + ": " + msg);
}


private static final double MIN_DOUBLEF_NEG = -1.7976931348623157e+308;
private static final double MAX_DOUBLEF_NEG = -2.2250738585072014e-308;


/* checkear dentro del rango constantes negativas */



private ParserVal negativeRangeCheck(Token tokenCte){
    if (tokenCte == null) {
        return new ParserVal();
    }
    String lexeme = tokenCte.getLexeme();
    int currentLine = lexer.getCurrentLine();

    /* si es USHORTINT NO puede tener negativos */

    if (lexeme.endsWith("$us")) {   
        System.out.println("[ERROR SINTACTICO] Linea " + currentLine + ": las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite) */
    
    try {
        // reemplazamos 'd' a 'E' para notación la científica
        String doubleStr = "-" + lexeme.replace('d', 'E');
        double value = Double.parseDouble(doubleStr);

        boolean isOutOfRange = (value != 0.0) && (value < MIN_DOUBLEF_NEG || value > MAX_DOUBLEF_NEG); // func lamda para saber si esta fuera de rango

        if (isOutOfRange) { 
            System.err.println("[ERROR SINTACTICO] Line " + currentLine  + ": DOUBLEF constant out of negative range: -" + lexeme);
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
        System.err.println("[ERROR SEMÁNTICO] Linea " + currentLine + ": Formato numerico invalido para '-" + lexeme + "'.");
    }

    return new ParserVal(tokenCte);
}
//#line 479 "Parser.java"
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
//#line 68 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de programa.");}
break;
case 5:
//#line 77 "src/gramatica.y"
{System.out.println("Declaracion de variable/s");}
break;
case 6:
//#line 78 "src/gramatica.y"
{System.out.println("Declaracion de variable en tiempo de compilacion");}
break;
case 7:
//#line 79 "src/gramatica.y"
{System.out.println("Declaracion de funcion");}
break;
case 8:
//#line 80 "src/gramatica.y"
{System.out.println("Declaracion de clase");}
break;
case 13:
//#line 91 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ';' al final de la sentencia.");}
break;
case 16:
//#line 99 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en la declaracion de sentencias.");}
break;
case 18:
//#line 105 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de la funcion.");}
break;
case 21:
//#line 112 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en los param.formales.");}
break;
case 27:
//#line 128 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de ',' en los param.reales.");}
break;
case 30:
//#line 138 "src/gramatica.y"
{System.out.println("Asignacion");}
break;
case 32:
//#line 140 "src/gramatica.y"
{System.out.println("Print Out");}
break;
case 33:
//#line 141 "src/gramatica.y"
{System.out.println("Sentencia de retorno");}
break;
case 38:
//#line 155 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta de nombre de la clase.");}
break;
case 47:
//#line 174 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 48:
//#line 175 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 59:
//#line 198 "src/gramatica.y"
{System.out.println("Sentencia IF");}
break;
case 60:
//#line 199 "src/gramatica.y"
{System.out.println("Sentencia IF-ELSE");}
break;
case 61:
//#line 200 "src/gramatica.y"
{System.out.println("Sentencia WHILE");}
break;
case 70:
//#line 219 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'END'.");}
break;
case 71:
//#line 220 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'BEGIN'.");}
break;
case 73:
//#line 226 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'END'.");}
break;
case 74:
//#line 227 "src/gramatica.y"
{System.out.println("[ERROR SINTACTICO] Linea " + lexer.getCurrentLine() + ": Error falta delimitador 'BEGIN'.");}
break;
//#line 720 "Parser.java"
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
