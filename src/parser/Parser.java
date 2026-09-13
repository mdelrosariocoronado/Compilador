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
    import lexer.Lexer;
    import model.Token;
    import java.io.*;
//#line 21 "Parser.java"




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
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    1,    1,    3,    3,    3,    3,    3,    4,    4,
    4,    5,    5,    6,    9,    9,   11,   12,   12,   13,
   13,   10,   10,   10,   10,    2,    2,   16,   16,   16,
   19,   19,   15,    7,    7,    8,   17,   17,   14,   14,
   14,   14,   14,   20,   20,   20,   20,   20,   20,   20,
   21,   21,   23,   23,   22,   18,   18,   18,   24,   26,
   26,   26,   26,   26,   26,   25,   25,
};
final static short yylen[] = {                            2,
    4,    2,    0,    3,    4,    1,    1,    1,    1,    1,
    1,    3,    1,   11,    3,    1,    2,    1,    0,    1,
    3,    1,    2,    1,    0,    2,    1,    2,    1,    5,
    1,    1,    5,    6,    7,    3,    3,    6,    3,    3,
    3,    3,    1,    1,    1,    3,    5,    7,    1,    4,
    3,    0,    1,    3,    3,    7,    9,    7,    3,    1,
    1,    1,    1,    1,    1,    1,    4,
};
final static short yydefred[] = {                         3,
    0,    0,    0,    9,   10,    0,    0,    0,    2,    0,
    6,    7,    8,    0,    0,    0,    0,    0,   27,    0,
   29,    0,   11,    0,   13,    0,    0,    0,    0,    0,
   66,    0,    0,    0,    0,    1,   26,   28,    0,    0,
    0,   36,    0,    0,    4,    0,    0,   45,    0,   43,
   49,    0,    0,    0,   31,    0,    0,    0,    0,    0,
    0,    5,   12,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   60,   61,   62,   63,   64,   65,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   16,    0,
    0,    0,    0,    0,    0,    0,    0,   41,   42,    0,
    0,   67,    0,   30,    0,   34,    0,   17,    0,    3,
   50,    0,    0,    0,    0,    0,    0,    0,   35,   15,
    0,    0,   47,    0,    0,    0,   56,   58,    0,   53,
    0,    0,    0,    0,    0,    0,   24,    0,   51,   48,
   57,    0,   23,    0,   54,    0,   14,    0,   33,
};
final static short yydgoto[] = {                          1,
    2,   18,    9,   10,   26,   11,   12,   13,   88,  136,
   89,   91,   92,   49,  137,   19,   20,   21,   57,   50,
  123,   51,  131,   52,   32,   79,
};
final static short yysindex[] = {                         0,
    0,  -96, -127,    0,    0, -262,  -66, -250,    0, -190,
    0,    0,    0,   -6, -139,    3,  -86, -134,    0,  -23,
    0, -210,    0, -250,    0,    9, -215,   58, -172, -127,
    0, -164,  -73, -172, -172,    0,    0,    0, -127,  -79,
  102,    0, -199,   75,    0,  108,   34,    0,   22,    0,
    0,   81, -126,  112,    0,  201,  117,  201,   43, -118,
 -127,    0,    0,  -66, -172, -172, -172, -115, -172, -172,
 -172, -172,    0,    0,    0,    0,    0,    0, -172, -139,
  105, -172,  111,  126,  119, -100,  -89,  131,    0,  172,
  152,  158,  201,  201,  170,   82,   82,    0,    0,  201,
 -131,    0,  177,    0, -172,    0,  164,    0,  -66,    0,
    0,  134, -172, -172, -139,  169,  171,  201,    0,    0,
  -70,  -51,    0,  201,  188,  -35,    0,    0, -174,    0,
  -27,  134,  178,  196, -174,  -22,    0,  -33,    0,    0,
    0, -172,    0,  190,    0,  179,    0,  191,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,  -16,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -61,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  -41,    0,    0,    0,
    0,    0,    0,    0,    0,  210,    0,  197,    0,    0,
    0,    0,    0,    0,    0,  216,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  217,  135,   -4,  -34,  -21,    1,    0,    0,  218,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -12,    0,  216,    0,    0,    0,  -23,    0,    0,
    0,    0,    0,  168,    0,    0,    0,    0,    5,    0,
    0,  -12,    0,    0,    6,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  -10,   40,    0,    7,   86,    0,    0,    0,    0,    0,
  151,  153,    0,   42,  133,   39,    0,    0,    0,    0,
  141,    0,    0,  198,  -64,    0,
};
final static int YYTABLESIZE=298;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         44,
   44,   44,   44,   44,   35,   44,   46,   46,   46,   46,
   46,   40,   46,   24,   22,  101,  138,   44,   44,   39,
   44,   39,   39,   39,   46,   46,   25,   46,   52,   52,
   52,   52,   52,   29,   52,   38,   55,   39,   39,   55,
   39,   40,   33,   40,   40,   40,   52,   52,   39,   52,
  126,   44,   43,   31,   55,   55,   37,   55,   46,   40,
   40,   44,   40,   71,   69,  139,   70,   42,   72,   53,
   87,   39,   27,   66,   56,   58,   59,   63,   60,   68,
   52,   77,   14,   78,   71,   69,   25,   70,   55,   72,
  134,   37,   15,   40,   67,   28,   16,   46,   37,  121,
   86,   43,   17,   54,   47,   48,   90,   93,   94,   41,
   96,   97,   98,   99,   64,   87,   45,   14,   31,   30,
  100,   80,   14,   71,   37,   36,  115,   15,   72,   14,
   14,   16,   15,   81,  116,   84,   16,   17,   14,   15,
   15,   85,   17,   16,   16,   43,  118,   65,   15,   17,
   17,   82,   16,   31,  124,   93,   14,   83,   17,  107,
   62,   95,    3,  102,    4,    5,   15,    6,  135,  104,
   16,  110,    7,   37,  109,   20,   17,  106,   20,   61,
    8,    4,    5,  146,    6,   34,  105,  108,  129,    7,
    4,    5,  112,    6,    4,    5,   46,    8,    7,    3,
    3,  113,    3,   47,   48,   55,    8,    3,   21,  114,
   23,   21,  111,   71,   69,    3,   70,  117,   72,  148,
   71,   69,  119,   70,  122,   72,  130,  127,  132,  128,
  133,   44,   44,   44,   44,  142,  141,  144,   46,   46,
   46,   46,   71,   69,  145,   70,   11,   72,  147,  149,
   32,   39,   39,   39,   39,   37,   19,   18,   59,  120,
   52,   52,   52,   52,   25,   22,  125,  143,   55,   55,
   55,   55,  140,   40,   40,   40,   40,    0,    0,  103,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   73,   74,   75,   76,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   42,   43,   44,   45,   91,   47,   41,   42,   43,   44,
   45,   22,   47,    7,  277,   80,   44,   59,   60,   41,
   62,   43,   44,   45,   59,   60,  277,   62,   41,   42,
   43,   44,   45,   40,   47,   59,   41,   59,   60,   44,
   62,   41,   40,   43,   44,   45,   59,   60,  259,   62,
  115,   93,   44,   15,   59,   60,   18,   62,   93,   59,
   60,  277,   62,   42,   43,   93,   45,   59,   47,   30,
   64,   93,  263,   40,   33,   34,   35,  277,   39,   46,
   93,   60,  257,   62,   42,   43,  277,   45,   93,   47,
  265,   53,  267,   93,   61,   10,  271,  270,   60,  110,
   61,   44,  277,  268,  277,  278,   65,   66,   67,   24,
   69,   70,   71,   72,   40,  109,   59,  257,   80,  259,
   79,   41,  257,   42,   86,  260,  258,  267,   47,  257,
  257,  271,  267,  260,  266,   93,  271,  277,  257,  267,
  267,  260,  277,  271,  271,   44,  105,   40,  267,  277,
  277,   40,  271,  115,  113,  114,  257,   41,  277,  260,
   59,  277,  259,   59,  261,  262,  267,  264,  129,   59,
  271,   41,  269,  135,   44,   41,  277,   59,   44,  259,
  277,  261,  262,  142,  264,  272,   61,  277,  259,  269,
  261,  262,   41,  264,  261,  262,  270,  277,  269,  261,
  262,   44,  264,  277,  278,  279,  277,  269,   41,   40,
  277,   44,   41,   42,   43,  277,   45,   41,   47,   41,
   42,   43,   59,   45,   91,   47,  278,   59,   41,   59,
  266,  273,  274,  275,  276,   40,   59,  260,  273,  274,
  275,  276,   42,   43,  278,   45,  263,   47,   59,   59,
   41,  273,  274,  275,  276,   59,   41,   41,   41,  109,
  273,  274,  275,  276,  260,  260,  114,  135,  273,  274,
  275,  276,  132,  273,  274,  275,  276,   -1,   -1,   82,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  273,  274,  275,  276,
};
}
final static short YYFINAL=1;
final static short YYMAXTOKEN=279;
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
"POUT","ASSIG","DIST","EQUAL","LTE","GTE","ID","CTE","CHAIN",
};
final static String yyrule[] = {
"$accept : programa",
"programa : declarative_sentences BEGIN exe_sentences END",
"declarative_sentences : declarative_sentences declarative_sentence",
"declarative_sentences :",
"declarative_sentence : type variables_list ';'",
"declarative_sentence : COMPTIME type variables_list ';'",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"declarative_sentence : object_declaration",
"type : USHORTINT",
"type : DOUBLEF",
"type : ID",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN func_exe_sentences END ';'",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameter : type ID",
"real_parameters : expression_list",
"real_parameters :",
"expression_list : expression",
"expression_list : expression_list ',' expression",
"func_exe_sentences : exe_sentences",
"func_exe_sentences : exe_sentences return",
"func_exe_sentences : return",
"func_exe_sentences :",
"exe_sentences : exe_sentences exe_sentence",
"exe_sentences : exe_sentence",
"exe_sentence : assignation ';'",
"exe_sentence : control_structure",
"exe_sentence : POUT '(' message_sentece ')' ';'",
"message_sentece : CHAIN",
"message_sentece : expression",
"return : RET '(' expression ')' ';'",
"class_declaration : CLASS ID BEGIN exe_sentences END ';'",
"class_declaration : CLASS ID declarative_sentences BEGIN exe_sentences END ';'",
"object_declaration : ID variables_list ';'",
"assignation : ID ASSIG expression",
"assignation : ID '[' expression ']' '=' expression",
"expression : expression '+' expression",
"expression : expression '-' expression",
"expression : expression '*' expression",
"expression : expression '/' expression",
"expression : operations",
"operations : ID",
"operations : CTE",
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
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF ';'",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF ';'",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')' ';'",
"conditions : expression comparator expression",
"comparator : DIST",
"comparator : EQUAL",
"comparator : LTE",
"comparator : GTE",
"comparator : '<'",
"comparator : '>'",
"exe_sentences_block : exe_sentence",
"exe_sentences_block : BEGIN exe_sentences END ';'",
};

//#line 193 "src/gramatica.y"

/* Código Java auxiliar */

private Lexer lexer;

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    /* Delega directamente el trabajo al yylex() que ya tenés en tu Lexer */
    this.yylval = lexer.getYYLVal(); // Asigna el atributo/Token a la variable de YACC
    return lexer.yylex();            // Retorna el ID del token
}

private void yyerror(String msg) {
    System.err.println("Error sintáctico en la línea " + lexer.getCurrentLine() + ": " + msg);
}
//#line 379 "Parser.java"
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
