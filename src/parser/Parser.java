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
    0,    0,    1,    1,    3,    3,    3,    3,    3,    3,
    4,    4,    4,    5,    5,    5,    6,    6,    8,    8,
    8,    9,   10,   10,   11,   11,   11,   13,   13,   14,
   14,   14,   14,   14,   14,   14,   17,   17,   18,   18,
    7,    7,   15,   15,   15,   12,   12,   12,   12,   12,
   12,   12,   12,   12,   20,   20,   20,   20,   20,   20,
   20,   20,   21,   21,   23,   23,   22,   16,   16,   16,
   16,   16,   16,   24,   26,   26,   26,   26,   26,   26,
    2,    2,    2,   19,   19,   19,   25,   25,
};
final static short yylen[] = {                            2,
    3,    3,    2,    0,    3,    4,    1,    1,    3,    4,
    1,    1,    1,    3,    1,    2,    8,    7,    3,    1,
    2,    2,    1,    0,    3,    1,    3,    2,    1,    2,
    1,    5,    1,    1,    4,    4,    1,    1,    5,    4,
    3,    2,    3,    3,    6,    3,    3,    3,    3,    1,
    3,    3,    3,    3,    1,    1,    2,    3,    5,    7,
    1,    4,    3,    0,    1,    3,    3,    7,    9,    7,
    6,    8,    6,    3,    1,    1,    1,    1,    1,    1,
    3,    3,    3,    4,    4,    4,    1,    3,
};
final static short yydefred[] = {                         0,
    4,    4,    0,    0,    0,    0,    0,   11,   12,    0,
    0,   13,    2,    3,    0,    7,    8,    1,    0,    0,
    0,    0,    0,    0,   29,    0,   31,   33,    0,    4,
    4,    0,   42,    0,    0,   15,    0,    0,    0,    0,
   87,    0,    0,    0,    0,   83,   28,   30,   82,   81,
    0,    0,   41,    0,    0,    0,    9,   16,    5,    0,
    0,    0,   56,    0,    0,   50,   61,    0,    0,    0,
    0,   37,    0,    0,    0,   44,    0,    0,    0,    0,
   10,    6,    0,    0,    0,   20,   14,    0,    0,    0,
    0,   57,   75,   76,   77,   78,    0,    0,    0,    0,
   79,   80,    0,    0,    0,   88,    0,   36,    0,    0,
   86,   85,   84,    0,   22,    0,    4,   21,    0,    0,
    0,    0,    0,    0,   51,    0,   52,    0,   53,   48,
   54,   49,    0,    0,   39,    0,   32,    0,    4,   19,
    0,   62,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   18,    0,   59,    0,    0,    0,    0,   68,   70,
   17,   65,    0,    0,    0,    0,   63,   60,   69,   66,
};
final static short yydgoto[] = {                          3,
    4,   13,   14,   15,   37,   16,   17,   85,   86,  121,
  122,   65,   24,   25,   26,   27,   75,   28,   33,   66,
  154,   67,  163,   68,   42,  103,
};
final static short yysindex[] = {                      -183,
    0,    0,    0,  271,  271,  181,  181,    0,    0, -226,
 -249,    0,    0,    0, -210,    0,    0,    0,  -15,   -4,
  -53,    7,  -88,  295,    0,   16,    0,    0,  282,    0,
    0, -211,    0, -194,  -38,    0,  -30,   95,   95,  181,
    0, -172,  -41,   93,   95,    0,    0,    0,    0,    0,
  271,  271,    0,   33,   57, -249,    0,    0,    0, -178,
   69,   91,    0, -167,   29,    0,    0,   78,  146,  304,
   87,    0,   62,  123,   89,    0,  123,   71, -132, -136,
    0,    0, -249, -145,  -17,    0,    0,   95,   95,   95,
 -144,    0,    0,    0,    0,    0,   98,  108,  110,  113,
    0,    0,   95,  -53,   76,    0,   95,    0,   77,   88,
    0,    0,    0,    5,    0, -249,    0,    0,  535,  123,
  101,  -33,  123,   99,    0,   51,    0,   51,    0,    0,
    0,    0,  123, -171,    0,  109,    0,   95,    0,    0,
  271,    0,   66,   95,   95,   95,  -53,  102,  103,  123,
  271,    0, -124,    0,  123,  123,  119,  -99,    0,    0,
    0,    0,  -13,   66,  115, -102,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -85,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -25,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  138,    0,    0,  -58,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  149,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  158,    0,    0,    0,  174,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   85,
    0,  153,  -36,   -3,    0,   41,    0,   63,    0,    0,
    0,    0,  155,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   19,    0,    0,  149,    0,  214,  230,  136,
    0,    0,    0,    0,  -35,  -34,    0,    0,    0,    0,
    0,    0,    0,   19,  257,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   24,   18,    0,   32,  143,    0,    0,  114,  -64,   55,
    0,  366,   25,   81,    0,    0,    0,    0,  171,    0,
   47,    0,    0,  118,  -89,    0,
};
final static int YYTABLESIZE=582;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         73,
   43,   56,   45,   64,   26,   27,   25,   26,   27,   25,
  145,    8,    9,   60,  134,   55,   55,   55,   55,   55,
  118,   55,   18,  117,   38,    5,  116,   12,   59,   30,
  166,   29,   31,   55,   55,   39,   55,   58,   58,   58,
   58,   58,   34,   58,   30,  139,   43,   31,  116,  118,
   32,  140,   35,   51,   52,   58,   58,  158,   58,   64,
   64,   64,   64,   64,   70,   64,   36,   55,   79,   80,
   99,   97,    1,   98,   48,  100,   60,   64,   64,  167,
   64,   46,   36,   46,   46,   46,  147,   84,  101,   58,
  102,   82,   99,    2,  148,   71,   83,  100,   87,   46,
   46,   41,   46,   47,   47,   47,   47,   47,   88,   47,
   92,   64,   99,   97,   84,   98,   84,  100,  104,  112,
  108,   47,   47,  113,   47,   67,  107,  111,   67,  109,
   90,  115,  124,   46,  135,  137,   91,   64,  146,   64,
  141,  143,   64,   67,   67,   84,   67,   84,  138,  149,
   47,   89,   64,  162,   64,   47,  153,   64,  152,  164,
  159,  160,  151,  110,   99,   97,  165,   98,  161,  100,
   34,   34,   34,  169,   34,  170,   54,   67,   38,   34,
   34,   34,   34,   44,   41,   34,  105,   99,   97,   24,
   98,   34,  100,   23,   45,   74,  114,   43,   43,   43,
  157,   43,   53,   19,    0,   40,   43,   43,   43,   43,
  168,   20,   43,   21,    0,    0,    0,   22,   43,   26,
   27,   25,  144,   23,  136,   57,    0,   41,   61,    0,
   55,   55,   55,    0,   55,   62,   63,   72,   55,   55,
   55,   55,   55,    8,    9,   55,   58,   55,   55,   55,
   55,   55,   58,   58,   58,    0,   58,    0,    0,   12,
    0,   58,   58,   58,   58,    8,    9,   58,    0,   58,
   58,   58,   58,   58,   64,   64,   64,    0,   64,    0,
    0,   12,    0,   64,   64,   64,   64,    0,   81,   64,
    0,   64,   64,   64,   64,   64,   46,   46,   46,    0,
   46,   93,   94,   95,   96,   46,   46,   46,   46,   58,
    0,   46,    0,   46,   46,   46,   46,   46,   47,   47,
   47,    0,   47,    0,    0,    0,    0,   47,   47,   47,
   47,    0,    0,   47,    0,   47,   47,   47,   47,   47,
   67,   67,   67,    0,   67,    0,    0,    0,   76,   67,
   67,   67,   67,  125,    0,   67,    0,   67,   67,   67,
   67,   67,   61,  127,   61,  129,    0,   61,  131,   62,
   63,   62,   63,    0,   62,   63,    0,   61,    0,   61,
    0,    0,   61,    0,   62,   63,   62,   63,    0,   62,
   63,   45,   45,   45,    0,   45,    0,    0,    0,    0,
   45,   45,   45,   45,   69,    0,   45,    0,   74,   77,
   78,    0,   45,   40,   40,   40,    0,   40,    0,    0,
    0,    0,   40,   40,   40,   40,    0,    0,   40,   35,
   35,   35,    0,   35,   40,    0,    0,   19,   35,   35,
   35,   35,    0,    0,   35,   20,    0,   21,    0,    0,
   35,   22,    0,  119,  120,  123,    0,   23,    0,    0,
    0,    0,  126,  128,  130,  132,    0,    0,  133,   71,
   71,   71,    0,   71,    0,    0,    0,    0,   71,   71,
   71,   71,    0,    0,   71,   73,   73,   73,    0,   73,
   71,    0,    0,    0,   73,   73,   73,   73,    0,    0,
   73,    0,    0,  150,    0,    0,   73,    0,    0,  155,
  156,  123,   72,   72,   72,    0,   72,    0,    0,    0,
    0,   72,   72,   72,   72,    0,    6,   72,    0,    7,
    0,    8,    9,   72,   10,    0,    0,   49,   19,   11,
    0,   50,    0,    0,    0,    0,   20,   12,   21,    0,
    0,   19,   22,    0,   46,    0,    0,    0,   23,   20,
   19,   21,    0,  106,    0,   22,    0,    0,   20,    0,
   21,   23,    0,    0,   22,  142,   99,   97,    0,   98,
   23,  100,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   59,   40,   91,   45,   41,   41,   41,   44,   44,   44,
   44,  261,  262,   44,  104,   41,   42,   43,   44,   45,
   85,   47,    5,   41,   40,    2,   44,  277,   59,  256,
   44,    7,  259,   59,   60,   40,   62,   41,   42,   43,
   44,   45,   11,   47,  256,   41,   40,  259,   44,  114,
  277,  116,  263,   30,   31,   59,   60,  147,   62,   41,
   42,   43,   44,   45,   40,   47,  277,   93,   51,   52,
   42,   43,  256,   45,   59,   47,   44,   59,   60,   93,
   62,   41,  277,   43,   44,   45,  258,   56,   60,   93,
   62,   59,   42,  277,  266,  268,   40,   47,  277,   59,
   60,   21,   62,   41,   24,   43,   44,   45,   40,   29,
  278,   93,   42,   43,   83,   45,   85,   47,   41,  256,
   59,   59,   60,  260,   62,   41,   40,  260,   44,   41,
   40,  277,  277,   93,   59,   59,   46,   45,   40,   45,
  117,   41,   45,   59,   60,  114,   62,  116,   61,   41,
   70,   61,   45,  278,   45,   93,   91,   45,  141,   41,
   59,   59,  139,   93,   42,   43,  266,   45,  151,   47,
  256,  257,  258,   59,  260,  278,   34,   93,   41,  265,
  266,  267,  268,  272,  104,  271,   41,   42,   43,   41,
   45,  277,   47,   41,   59,   41,   83,  256,  257,  258,
  146,  260,   32,  257,   -1,  259,  265,  266,  267,  268,
  164,  265,  271,  267,   -1,   -1,   -1,  271,  277,  256,
  256,  256,  256,  277,  107,  256,   -1,  147,  270,   -1,
  256,  257,  258,   -1,  260,  277,  278,  279,  277,  265,
  266,  267,  268,  261,  262,  271,  277,  273,  274,  275,
  276,  277,  256,  257,  258,   -1,  260,   -1,   -1,  277,
   -1,  265,  266,  267,  268,  261,  262,  271,   -1,  273,
  274,  275,  276,  277,  256,  257,  258,   -1,  260,   -1,
   -1,  277,   -1,  265,  266,  267,  268,   -1,  256,  271,
   -1,  273,  274,  275,  276,  277,  256,  257,  258,   -1,
  260,  273,  274,  275,  276,  265,  266,  267,  268,  277,
   -1,  271,   -1,  273,  274,  275,  276,  277,  256,  257,
  258,   -1,  260,   -1,   -1,   -1,   -1,  265,  266,  267,
  268,   -1,   -1,  271,   -1,  273,  274,  275,  276,  277,
  256,  257,  258,   -1,  260,   -1,   -1,   -1,  256,  265,
  266,  267,  268,  256,   -1,  271,   -1,  273,  274,  275,
  276,  277,  270,  256,  270,  256,   -1,  270,  256,  277,
  278,  277,  278,   -1,  277,  278,   -1,  270,   -1,  270,
   -1,   -1,  270,   -1,  277,  278,  277,  278,   -1,  277,
  278,  256,  257,  258,   -1,  260,   -1,   -1,   -1,   -1,
  265,  266,  267,  268,   39,   -1,  271,   -1,   43,   44,
   45,   -1,  277,  256,  257,  258,   -1,  260,   -1,   -1,
   -1,   -1,  265,  266,  267,  268,   -1,   -1,  271,  256,
  257,  258,   -1,  260,  277,   -1,   -1,  257,  265,  266,
  267,  268,   -1,   -1,  271,  265,   -1,  267,   -1,   -1,
  277,  271,   -1,   88,   89,   90,   -1,  277,   -1,   -1,
   -1,   -1,   97,   98,   99,  100,   -1,   -1,  103,  256,
  257,  258,   -1,  260,   -1,   -1,   -1,   -1,  265,  266,
  267,  268,   -1,   -1,  271,  256,  257,  258,   -1,  260,
  277,   -1,   -1,   -1,  265,  266,  267,  268,   -1,   -1,
  271,   -1,   -1,  138,   -1,   -1,  277,   -1,   -1,  144,
  145,  146,  256,  257,  258,   -1,  260,   -1,   -1,   -1,
   -1,  265,  266,  267,  268,   -1,  256,  271,   -1,  259,
   -1,  261,  262,  277,  264,   -1,   -1,  256,  257,  269,
   -1,  260,   -1,   -1,   -1,   -1,  265,  277,  267,   -1,
   -1,  257,  271,   -1,  260,   -1,   -1,   -1,  277,  265,
  257,  267,   -1,  260,   -1,  271,   -1,   -1,  265,   -1,
  267,  277,   -1,   -1,  271,   41,   42,   43,   -1,   45,
  277,   47,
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
"declarative_sentence : type variables_list ';'",
"declarative_sentence : COMPTIME type variables_list ';'",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"declarative_sentence : type variables_list error",
"declarative_sentence : COMPTIME type variables_list error",
"type : USHORTINT",
"type : DOUBLEF",
"type : ID",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"variables_list : variables_list ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences begin_end_structure",
"func_declaration : type FUNCTION '(' formal_parameters ')' declarative_sentences begin_end_structure",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameters : formal_parameters formal_parameter",
"formal_parameter : type ID",
"real_parameters : expression_list",
"real_parameters :",
"expression_list : expression_list ',' expression",
"expression_list : expression",
"expression_list : expression_list error expression",
"exe_sentences : exe_sentences exe_sentence",
"exe_sentences : exe_sentence",
"exe_sentence : assignation ';'",
"exe_sentence : control_structure",
"exe_sentence : POUT '(' message_sentence ')' ';'",
"exe_sentence : return",
"exe_sentence : assignation",
"exe_sentence : POUT '(' message_sentence ')'",
"exe_sentence : POUT '(' ')' ';'",
"message_sentence : CHAIN",
"message_sentence : expression",
"return : RET '(' expression ')' ';'",
"return : RET '(' expression ')'",
"class_declaration : CLASS ID class_begin_end_structure",
"class_declaration : CLASS class_begin_end_structure",
"assignation : ID ASSIG expression",
"assignation : ID ASSIG error",
"assignation : ID '[' expression ']' '=' expression",
"expression : expression '+' expression",
"expression : expression '-' expression",
"expression : expression '*' expression",
"expression : expression '/' expression",
"expression : operations",
"expression : expression '+' error",
"expression : expression '-' error",
"expression : expression '*' error",
"expression : expression '/' error",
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
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF ';'",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF ';'",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')' ';'",
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')'",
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

//#line 250 "src/gramatica.y"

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
//#line 594 "Parser.java"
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
case 9:
//#line 83 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 10:
//#line 84 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 16:
//#line 98 "src/gramatica.y"
{ registerSyntaxError(" Falta de ',' en la declaracion de sentencias.");}
break;
case 18:
//#line 104 "src/gramatica.y"
{ registerSyntaxError(" Falta el nombre de la funcion.");}
break;
case 21:
//#line 111 "src/gramatica.y"
{registerSyntaxError( " Falta de ',' en los parametros formales.");}
break;
case 27:
//#line 127 "src/gramatica.y"
{registerSyntaxError(" Falta de ',' en los parametros reales.");}
break;
case 30:
//#line 136 "src/gramatica.y"
{System.out.println("Asignacion");}
break;
case 32:
//#line 138 "src/gramatica.y"
{System.out.println("Print Out");}
break;
case 33:
//#line 139 "src/gramatica.y"
{System.out.println("Sentencia de retorno");}
break;
case 34:
//#line 141 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 35:
//#line 142 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 36:
//#line 143 "src/gramatica.y"
{ registerSyntaxError(" Falta argumento en sentencia pout.");}
break;
case 40:
//#line 154 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 42:
//#line 159 "src/gramatica.y"
{registerSyntaxError(" Falta el nombre de la clase.");}
break;
case 44:
//#line 165 "src/gramatica.y"
{ registerSyntaxError( "LEXER rechazo el valor de la constante usada en la asignacion.");}
break;
case 51:
//#line 176 "src/gramatica.y"
{ registerSyntaxError("Falta operando a la derecha del operador '+'."); }
break;
case 52:
//#line 177 "src/gramatica.y"
{ registerSyntaxError("Falta operando a la derecha del operador '-'."); }
break;
case 53:
//#line 178 "src/gramatica.y"
{ registerSyntaxError("Falta operando a la derecha del operador '*'."); }
break;
case 54:
//#line 179 "src/gramatica.y"
{ registerSyntaxError("Falta operando a la derecha del operador '/'."); }
break;
case 56:
//#line 184 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 57:
//#line 185 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 68:
//#line 208 "src/gramatica.y"
{System.out.println("Sentencia IF");}
break;
case 69:
//#line 209 "src/gramatica.y"
{System.out.println("Sentencia IF-ELSE");}
break;
case 70:
//#line 210 "src/gramatica.y"
{System.out.println("Sentencia WHILE");}
break;
case 71:
//#line 212 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 72:
//#line 213 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 73:
//#line 214 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 82:
//#line 233 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 83:
//#line 234 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'BEGIN'.");}
break;
case 85:
//#line 240 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 86:
//#line 241 "src/gramatica.y"
{registerSyntaxError( " Falta del delimitador 'BEGIN'.");}
break;
//#line 887 "Parser.java"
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
