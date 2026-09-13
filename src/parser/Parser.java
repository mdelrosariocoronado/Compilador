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
    3,    1,   10,    3,    1,    2,    1,    0,    1,    3,
    2,    1,    2,    1,    5,    1,    1,    1,    5,    8,
    3,    6,    3,    3,    3,    3,    1,    1,    1,    3,
    5,    7,    1,    4,    3,    0,    1,    3,    3,    7,
    9,    7,    3,    1,    1,    1,    1,    1,    1,    1,
    3,
};
final static short yydefred[] = {                         0,
    0,    0,    3,    0,    0,    8,    9,    0,    0,   10,
    2,    0,    6,    7,    0,    0,    0,    0,    0,    0,
   22,    0,   24,   26,    0,    0,    0,   12,    0,    0,
    0,    0,   60,    0,    0,    0,    0,    1,   21,   23,
    3,    0,    0,    4,    0,    0,    0,   39,    0,   37,
   43,    0,    0,    0,    0,   27,    0,    0,    0,    0,
    0,    5,    0,   11,    0,    0,    0,    0,   54,   55,
   56,   57,    0,    0,    0,    0,   58,   59,    0,    0,
    0,   61,    0,    0,    0,    0,    0,    0,   15,    0,
    0,    0,    0,    0,    0,    0,    0,   35,   36,    0,
    0,   29,    0,   25,    0,    0,   16,    0,    3,   44,
    0,    0,    0,    0,    0,    0,    0,    0,   14,    0,
    0,   41,    0,    0,    0,   50,   52,   30,    0,   47,
    0,    0,    0,    0,    0,   45,   42,   51,   13,   48,
};
final static short yydgoto[] = {                          2,
    4,   20,   11,   12,   29,   13,   14,   88,   89,   92,
   93,   49,   21,   22,   23,   58,   24,   50,  122,   51,
  131,   52,   34,   79,
};
final static short yysindex[] = {                      -261,
  -32,    0,    0,  -72,  -96,    0,    0, -224, -174,    0,
    0, -184,    0,    0,   17,   30, -159,   50,  -86, -120,
    0,   51,    0,    0, -148, -155, -149,    0,    7, -128,
 -128,  -96,    0, -125, -147, -128, -128,    0,    0,    0,
    0,   61,  104,    0, -124,  114,   46,    0,   22,    0,
    0,  121,   74, -119,  115,    0,  171,  126,  171,   31,
  -66,    0, -174,    0, -128, -128, -128, -109,    0,    0,
    0,    0, -128, -128, -128, -128,    0,    0, -128, -159,
  120,    0, -128,  132,  117,  -96,  -92,   39,    0,  165,
  171,  159,  175,  171,  180,   57,   57,    0,    0,  171,
 -204,    0,  174,    0, -128, -101,    0, -174,    0,    0,
  130, -128, -128, -159,  163,  164,  171,  -36,    0,  -60,
  -53,    0,  171,  185,  -39,    0,    0,    0,  -96,    0,
   -8,  130,  169,  -83,  -49,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  -41,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  189,    0,  172,    0,
    0,    0,    0,    0,    0,    0,  195,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   -4,    0,  196,  119,  -34,  -21,    1,    0,    0,  197,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  -12,    0,  195,    0,    0,    0,  184,    0,    0,    0,
    0,    0,  139,    0,    0,    0,    0,    0,    0,    0,
    0,  -12,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   -7,  -15,    0,    5,  218,    0,    0,    0,  137,  133,
    0,   60,   -5,    0,    0,    0,    0,    0,  116,    0,
    0,  166,  -37,    0,
};
final static int YYTABLESIZE=298;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         38,
   38,   38,   38,   38,   37,   38,   40,   40,   40,   40,
   40,   33,   40,   26,   39,    1,   54,   38,   38,   33,
   38,   33,   33,   33,   40,   40,    3,   40,   46,   46,
   46,   46,   46,   61,   46,  135,   49,   33,   33,   49,
   33,   34,  101,   34,   34,   34,   46,   46,   39,   46,
   45,   38,   25,  114,   49,   49,   30,   49,   40,   34,
   34,  115,   34,   75,   73,   44,   74,   87,   76,   31,
  106,   33,   75,   73,   33,   74,  125,   76,   27,  109,
   46,   77,  108,   78,  136,   67,    6,    7,   49,   35,
   53,   68,   28,   34,   57,   59,   60,   15,   75,   32,
   39,  120,   10,   76,   45,   16,   66,   17,   33,   40,
   41,   18,   87,  134,   81,   75,   73,   19,   74,   62,
   76,   28,   46,   85,   90,   91,   94,   43,   39,   47,
   48,   56,   96,   97,   98,   99,   15,   15,  100,   38,
   82,   46,   55,   63,   16,   16,   17,   17,   47,   48,
   18,   18,   64,   65,   83,   15,   19,   19,  118,   19,
   15,   80,   19,   16,  117,   17,   84,   95,   16,   18,
   17,  123,   94,   15,   18,   19,  139,  105,  102,   20,
   19,   16,   20,   17,  107,   36,    5,   18,    6,    7,
  104,    8,   86,   19,    6,    7,    9,    8,  129,  111,
    6,    7,    9,    8,   10,  110,   75,   73,    9,   74,
   10,   76,   75,   73,  116,   74,   10,   76,  112,  113,
  121,  126,  127,  128,  130,  132,  133,  138,  140,   28,
   31,   38,   38,   38,   38,   18,   17,   53,   40,   40,
   40,   40,   32,   42,  119,  124,    0,  137,  103,    0,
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
   45,   17,   47,    9,   20,  277,   32,   59,   60,   41,
   62,   43,   44,   45,   59,   60,   59,   62,   41,   42,
   43,   44,   45,   41,   47,   44,   41,   59,   60,   44,
   62,   41,   80,   43,   44,   45,   59,   60,   54,   62,
   44,   93,  277,  258,   59,   60,   40,   62,   93,   59,
   60,  266,   62,   42,   43,   59,   45,   63,   47,   40,
   86,   93,   42,   43,   80,   45,  114,   47,  263,   41,
   93,   60,   44,   62,   93,   40,  261,  262,   93,   40,
   31,   46,  277,   93,   35,   36,   37,  257,   42,  259,
  106,  109,  277,   47,   44,  265,   61,  267,  114,   59,
  259,  271,  108,  129,   41,   42,   43,  277,   45,   59,
   47,  277,  270,   93,   65,   66,   67,  277,  134,  277,
  278,  279,   73,   74,   75,   76,  257,  257,   79,  260,
  260,  270,  268,   40,  265,  265,  267,  267,  277,  278,
  271,  271,  277,   40,   40,  257,  277,  277,  260,   41,
  257,   41,   44,  265,  105,  267,   41,  277,  265,  271,
  267,  112,  113,  257,  271,  277,  260,   61,   59,   41,
  277,  265,   44,  267,  277,  272,  259,  271,  261,  262,
   59,  264,  259,  277,  261,  262,  269,  264,  259,   41,
  261,  262,  269,  264,  277,   41,   42,   43,  269,   45,
  277,   47,   42,   43,   41,   45,  277,   47,   44,   40,
   91,   59,   59,  260,  278,   41,  266,   59,  278,   41,
   59,  273,  274,  275,  276,   41,   41,   41,  273,  274,
  275,  276,   59,   26,  108,  113,   -1,  132,   83,   -1,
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
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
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
"class_declaration : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END END",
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
"exe_sentences_block : BEGIN exe_sentences END",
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
//#line 370 "Parser.java"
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
