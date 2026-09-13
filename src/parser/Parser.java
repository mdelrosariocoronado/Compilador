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
    0,    1,    1,    3,    3,    3,    3,    4,    4,    4,
    5,    5,    6,    8,    8,    9,   10,   10,   11,   11,
    2,    2,   13,   13,   13,   13,   16,   16,   17,    7,
   14,   14,   12,   12,   12,   12,   12,   18,   18,   18,
   18,   18,   18,   18,   19,   19,   21,   21,   20,   15,
   15,   15,   22,   24,   24,   24,   24,   24,   24,   23,
   23,
};
final static short yylen[] = {                            2,
    6,    2,    0,    3,    4,    1,    1,    1,    1,    1,
    3,    1,   11,    3,    1,    2,    1,    0,    1,    3,
    2,    1,    2,    1,    5,    1,    1,    1,    5,    7,
    3,    6,    3,    3,    3,    3,    1,    1,    1,    3,
    5,    7,    1,    4,    3,    0,    1,    3,    3,    7,
    9,    7,    3,    1,    1,    1,    1,    1,    1,    1,
    4,
};
final static short yydefred[] = {                         0,
    0,    0,    3,    0,    0,    8,    9,    0,    0,   10,
    2,    0,    6,    7,    0,    0,    0,    0,    0,    0,
   22,    0,   24,   26,    3,    0,    0,   12,    0,    0,
    0,    0,   60,    0,    0,    0,    0,    1,   21,   23,
    0,    0,    0,    4,    0,    0,    0,   39,    0,   37,
   43,    0,    0,    0,    0,   27,    0,    0,    0,    0,
    0,    5,    0,   11,    0,    0,    0,    0,   54,   55,
   56,   57,    0,    0,    0,    0,   58,   59,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   15,    0,
    0,    0,    0,    0,    0,    0,    0,   35,   36,    0,
    0,   29,   61,    0,   25,    0,    0,   16,    0,    3,
   44,    0,    0,    0,    0,    0,    0,    0,   30,   14,
    0,    0,   41,    0,    0,    0,   50,   52,    0,   47,
    0,    0,    0,    0,    0,   45,   42,   51,    0,   48,
   13,
};
final static short yydgoto[] = {                          2,
    4,   20,   11,   12,   29,   13,   14,   88,   89,   92,
   93,   49,   21,   22,   23,   58,   24,   50,  123,   51,
  131,   52,   34,   79,
};
final static short yysindex[] = {                      -262,
  -25,    0,    0,  -69, -148,    0,    0, -211, -170,    0,
    0, -220,    0,    0,   33,   35, -157,   39,  -86, -139,
    0,   28,    0,    0,    0, -176, -171,    0,    9, -121,
 -121, -148,    0, -155, -108, -121, -121,    0,    0,    0,
  -63,   52,   75,    0, -147,   99,   34,    0,   22,    0,
    0,  109,  168, -112,  111,    0,  182,  113,  182,   43,
 -148,    0, -170,    0, -121, -121, -121, -125,    0,    0,
    0,    0, -121, -121, -121, -121,    0,    0, -121, -157,
  101,  104, -121,  105,  106,  -99, -104,   81,    0,  176,
  182,  134,  132,  182,  139,   51,   51,    0,    0,  182,
 -204,    0,    0,  142,    0, -121,  125,    0, -170,    0,
    0,   97, -121, -121, -157,  130,  135,  182,    0,    0,
  -57,  -75,    0,  182,  175,  -40,    0,    0, -148,    0,
  -17,   97,  163,  -80,  -50,    0,    0,    0,  171,    0,
    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  -41,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  190,    0,  177,    0,
    0,    0,    0,    0,    0,    0,  196,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   -4,    0,  197,   83,  -34,  -21,    1,    0,    0,  202,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -12,    0,  196,    0,    0,    0,  185,    0,    0,
    0,    0,    0,   96,    0,    0,    0,    0,    0,    0,
    0,  -12,    0,    0,    0,    0,    0,    0,    0,    0,
    0,
};
final static short yygindex[] = {                         0,
  -13,   17,    0,    7,  219,    0,    0,    0,  137,  133,
    0,   68,   -3,    0,    0,    0,    0,    0,  116,    0,
    0,  166,  -44,    0,
};
final static int YYTABLESIZE=298;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         38,
   38,   38,   38,   38,   37,   38,   40,   40,   40,   40,
   40,   41,   40,   33,    1,   26,   39,   38,   38,   33,
   38,   33,   33,   33,   40,   40,  135,   40,   46,   46,
   46,   46,   46,    3,   46,  101,   49,   33,   33,   49,
   33,   34,   27,   34,   34,   34,   46,   46,   54,   46,
   39,   38,   45,  115,   49,   49,   28,   49,   40,   34,
   34,  116,   34,   75,   73,   25,   74,   44,   76,   87,
  126,   33,   30,   67,   31,  136,   33,   86,   35,   68,
   46,   77,   39,   78,   75,   73,   40,   74,   49,   76,
    6,    7,   75,   34,   66,   45,  121,   76,   53,   15,
   28,   32,   57,   59,   60,   43,   10,   16,   15,   17,
   62,   33,   55,   18,   63,   87,   16,   15,   17,   19,
   38,  110,   18,   19,  109,   16,   19,   17,   19,   64,
   39,   18,   90,   91,   94,   85,   20,   19,   65,   20,
   96,   97,   98,   99,   15,  134,  100,   82,   46,   80,
   83,   95,   16,   84,   17,   47,   48,   15,   18,  102,
  107,   46,  103,  105,   19,   16,  106,   17,   47,   48,
   56,   18,  108,  118,  112,  113,   15,   19,  114,  139,
  124,   94,  117,  119,   16,   36,   17,  122,  127,    5,
   18,    6,    7,  128,    8,   61,   19,    6,    7,    9,
    8,  129,  130,    6,    7,    9,    8,   10,   81,   75,
   73,    9,   74,   10,   76,  132,  111,   75,   73,   10,
   74,  138,   76,   75,   73,  133,   74,  140,   76,  141,
   28,   38,   38,   38,   38,   31,   18,   17,   40,   40,
   40,   40,   53,   32,   42,  120,  125,  137,  104,    0,
    0,   33,   33,   33,   33,    0,    0,    0,    0,    0,
   46,   46,   46,   46,    0,    0,    0,    0,   49,   49,
   49,   49,    0,   34,   34,   34,   34,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   69,   70,   71,   72,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   42,   43,   44,   45,   91,   47,   41,   42,   43,   44,
   45,   25,   47,   17,  277,    9,   20,   59,   60,   41,
   62,   43,   44,   45,   59,   60,   44,   62,   41,   42,
   43,   44,   45,   59,   47,   80,   41,   59,   60,   44,
   62,   41,  263,   43,   44,   45,   59,   60,   32,   62,
   54,   93,   44,  258,   59,   60,  277,   62,   93,   59,
   60,  266,   62,   42,   43,  277,   45,   59,   47,   63,
  115,   93,   40,   40,   40,   93,   80,   61,   40,   46,
   93,   60,   86,   62,   42,   43,   59,   45,   93,   47,
  261,  262,   42,   93,   61,   44,  110,   47,   31,  257,
  277,  259,   35,   36,   37,  277,  277,  265,  257,  267,
   59,  115,  268,  271,   40,  109,  265,  257,  267,  277,
  260,   41,  271,   41,   44,  265,   44,  267,  277,  277,
  134,  271,   65,   66,   67,   93,   41,  277,   40,   44,
   73,   74,   75,   76,  257,  129,   79,  260,  270,   41,
   40,  277,  265,   41,  267,  277,  278,  257,  271,   59,
  260,  270,   59,   59,  277,  265,   61,  267,  277,  278,
  279,  271,  277,  106,   41,   44,  257,  277,   40,  260,
  113,  114,   41,   59,  265,  272,  267,   91,   59,  259,
  271,  261,  262,   59,  264,  259,  277,  261,  262,  269,
  264,  259,  278,  261,  262,  269,  264,  277,   41,   42,
   43,  269,   45,  277,   47,   41,   41,   42,   43,  277,
   45,   59,   47,   42,   43,  266,   45,  278,   47,   59,
   41,  273,  274,  275,  276,   59,   41,   41,  273,  274,
  275,  276,   41,   59,   26,  109,  114,  132,   83,   -1,
   -1,  273,  274,  275,  276,   -1,   -1,   -1,   -1,   -1,
  273,  274,  275,  276,   -1,   -1,   -1,   -1,  273,  274,
  275,  276,   -1,  273,  274,  275,  276,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  273,  274,  275,  276,
};
}
final static short YYFINAL=2;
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
"programa : ID ';' declarative_sentences BEGIN exe_sentences END",
"declarative_sentences : declarative_sentences declarative_sentence",
"declarative_sentences :",
"declarative_sentence : type variables_list ';'",
"declarative_sentence : COMPTIME type variables_list ';'",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"type : USHORTINT",
"type : DOUBLEF",
"type : ID",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END ';'",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameter : type ID",
"real_parameters : expression_list",
"real_parameters :",
"expression_list : expression",
"expression_list : expression_list ',' expression",
"exe_sentences : exe_sentences exe_sentence",
"exe_sentences : exe_sentence",
"exe_sentence : assignation ';'",
"exe_sentence : control_structure",
"exe_sentence : POUT '(' message_sentence ')' ';'",
"exe_sentence : return",
"message_sentence : CHAIN",
"message_sentence : expression",
"return : RET '(' expression ')' ';'",
"class_declaration : CLASS ID declarative_sentences BEGIN exe_sentences END ';'",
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

//#line 185 "src/gramatica.y"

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
//#line 373 "Parser.java"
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
