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
public final static short EXTENDS=280;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    0,    0,    0,    0,    1,    1,
    3,    3,    3,    3,    3,    3,    3,    3,    3,    3,
    3,    3,    3,    6,    6,    4,    4,    5,    5,    5,
    7,    7,    7,    7,    7,    7,    7,    7,    9,    9,
    9,    9,   10,   10,   10,   10,   11,   11,   12,   12,
   12,    2,    2,   14,   14,   14,   14,   14,   14,   14,
   17,   17,   18,   18,   18,    8,    8,    8,    8,    8,
    8,   19,   19,   15,   15,   15,   15,   15,   15,   15,
   15,   15,   15,   15,   15,   13,   20,   20,   20,   20,
   20,   20,   20,   20,   21,   21,   21,   21,   21,   21,
   21,   21,   22,   22,   22,   22,   22,   22,   22,   22,
   22,   22,   22,   22,   22,   22,   22,   22,   22,   24,
   24,   24,   24,   23,   23,   23,   25,   25,   25,   16,
   16,   16,   16,   16,   16,   16,   16,   16,   16,   16,
   16,   16,   16,   16,   16,   26,   28,   28,   28,   28,
   28,   28,   27,   27,   27,
};
final static short yylen[] = {                            2,
    6,    6,    5,    5,    4,    4,    5,    6,    2,    0,
    3,    4,    3,    2,    2,    3,    4,    3,    2,    2,
    3,    1,    1,    1,    1,    1,    1,    3,    1,    2,
   10,    9,    9,    9,    9,   10,    9,   10,    3,    1,
    3,    1,    2,    2,    1,    1,    1,    0,    3,    1,
    3,    2,    1,    1,    2,    5,    1,    1,    4,    4,
    1,    1,    5,    4,    4,    5,    7,    4,    6,    6,
    5,    1,    1,    4,    7,    3,    3,    4,    6,    6,
    7,    6,    7,    4,    2,    1,    3,    3,    1,    2,
    4,    4,    3,    3,    3,    3,    1,    2,    2,    3,
    3,    2,    1,    1,    2,    3,    4,    3,    4,    5,
    7,    3,    1,    3,    3,    4,    4,    3,    4,    3,
    3,    4,    3,    3,    2,    0,    1,    3,    2,    6,
    8,    6,    5,    5,    4,    7,    7,    7,    6,    9,
    5,    5,    4,    6,    6,    3,    1,    1,    1,    1,
    1,    1,    1,    4,    3,
};
final static short yydefred[] = {                         0,
   10,   10,    0,    0,    0,    0,   24,   25,    0,    0,
    0,   27,    0,    9,    0,   26,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   53,   54,    0,   57,    0,
    0,    0,   10,    0,   29,   19,    0,    0,   20,    0,
    0,    0,   14,   15,    0,    0,  104,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  113,    0,    0,    0,
    0,    0,  153,    0,    0,    0,    0,   85,    0,    0,
   52,   55,    0,    0,    0,    0,   10,    0,   30,   18,
    0,    0,   21,   13,    0,    0,   16,   11,    0,    0,
    0,    0,    0,    0,    0,    0,  105,   98,   99,    0,
    0,  147,  148,  149,  150,  151,  152,    0,    0,    0,
    0,    0,  102,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   61,    0,   62,    0,    0,   77,    0,    0,
    0,   72,   73,    0,    0,    4,    2,   42,    0,    0,
    0,   40,   68,   10,    0,   10,    0,   28,   17,   12,
    0,    0,    0,  118,    0,  114,  115,    0,    0,  121,
    0,  123,    0,    0,   50,    0,  108,    0,    0,    0,
  112,    0,    0,  146,   93,    0,    0,   94,    0,    0,
  100,   95,  101,   96,    0,    0,  135,    8,    1,   65,
    0,    0,    0,    0,    0,    0,   60,    0,   78,   74,
   84,    0,    0,    0,   44,   43,    0,   10,    0,    0,
   71,   66,    0,   10,   10,    0,   10,   10,  119,  117,
  116,  122,    0,    0,    0,  109,  107,    0,    0,    0,
  134,    0,    0,    0,  133,    0,   63,    0,  154,    0,
    0,  141,   56,    0,    0,    0,    0,   39,    0,   41,
   70,   69,    0,    0,   10,   10,    0,    0,    0,  110,
   51,   49,    0,    0,    0,  130,    0,    0,  139,  145,
  144,  132,    0,   82,    0,   80,    0,    0,   67,    0,
    0,    0,    0,    0,  127,  125,    0,    0,  136,    0,
  138,  137,   83,   81,   75,    0,    0,    0,    0,    0,
    0,    0,  129,    0,  124,  111,    0,  131,   32,   34,
    0,    0,   37,   35,   33,  128,  140,   36,   38,   31,
};
final static short yydgoto[] = {                          3,
    4,   25,   14,   15,   37,   16,   17,   18,  141,  142,
  163,  164,   53,   26,   27,   28,  126,   29,  135,   54,
   55,   56,  260,   57,  287,   58,   64,  108,
};
final static short yysindex[] = {                      -205,
    0,    0,    0, -139,  750,  335,    0,    0, -255, -236,
  249,    0,  -56,    0, -183,    0,  -14,    9,  455,  335,
    8,  864,   35,  106,  605,    0,    0,   19,    0,  106,
  916,   56,    0, -209,    0,    0,  -26, -168,    0,   14,
  -39,   17,    0,    0,   86,  611,    0,  -11,  459,  459,
  459,  642,  613,   76,   53, -146,    0,  530,  929,   12,
 -141,  335,    0, -182,  -15,  -35,  642,    0,  269,   91,
    0,    0,   94, -196,  876,   96,    0, -195,    0,    0,
 -120,  411,    0,    0,  171, -196,    0,    0,  102,   32,
   54,  642,  522, -111,  642,   53,    0,    0,    0,  573,
  563,    0,    0,    0,    0,    0,    0,  642,  148,  194,
  540,  549,    0,  751, -151,    4,  110,  134,  138,  938,
  152,  651,    0,  135,    0,  155,  449,    0,  139,  142,
  119,    0,    0,  154,  131,    0,    0,    0,  -74,  -44,
   26,    0,    0,    0,  662,    0,  -33,    0,    0,    0,
   77,  320,  501,    0,  -24,    0,    0,  -38,  200,    0,
  -13,    0,  234,  -28,    0,  205,    0,  248,  239,  314,
    0,  751,  -86,    0,    0,  -11,   53,    0,  -11,   53,
    0,    0,    0,    0,  143,  751,    0,    0,    0,    0,
  297,  642,  322,  642,  642,  345,    0,  343,    0,    0,
    0,  349,  642,  -59,    0,    0,  -88,    0,  147,  886,
    0,    0,  898,    0,    0,  581,    0,    0,    0,    0,
    0,    0,  344,  642,  642,    0,    0,  642,  262,  751,
    0,   53,   53,  751,    0,  175,    0,  408,    0,  415,
  417,    0,    0,  642,  414,  642,  636,    0,  795,    0,
    0,    0,  908,  804,    0,    0,  824,  833,  -73,    0,
    0,    0,  437,  420,  751,    0,  215,  221,    0,    0,
    0,    0,  442,    0,  444,    0,  446,  335,    0,  335,
  853,  775,  335,  335,    0,    0,  -31,  344,    0, -217,
    0,    0,    0,    0,    0,  947,  956,  335,  335,  965,
  974,  983,    0,  218,    0,    0,  460,    0,    0,    0,
  992,  676,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  704,  726,    0,    0,
    0,    0,    0, -180,    0,    0,    0,  283,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   46,    0,    0,    0,    0,
    0,    0,    0,  517,  163,  140,    0,    0,  535,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  544,
    0,    0,  556,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  516,    0,    0,    0,  186,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  559,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  307,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  687,  697,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   69,    0,
    0,    0,    0,  521,    0,    0,    0,    0,   92,    0,
    0,    0,    0,    0,    0,    0,  209,    0,    0,  256,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  371,    0,  565,    0,    0,  330,    0,  387,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  117,    0,    0,    0,    0,  516,    0,    0,
    0,  447,  493,    0,    0,    0,    0,    0,    0,    0,
  353,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  403,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  117,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
    2,   -6,    0,    0,    6,  728,    0,    0,  -48,  359,
  340,    0,  801,  -16,    0,    0,    0,    0,  476,    0,
   -8,  788,  282,  492,    0,  664,  643,    0,
};
final static int YYTABLESIZE=1269;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         31,
   86,  247,   39,    5,   95,   63,   50,   48,   71,  127,
   81,   51,  304,   59,   71,  225,  220,   81,   40,  286,
   42,   32,   33,  128,   95,  124,   50,   48,   95,   49,
   50,   51,   80,   49,   75,   51,  152,  153,  307,   96,
   34,   63,   71,   82,   43,  103,   76,   60,  308,   77,
    1,   95,  117,   50,   48,  120,   49,   81,   51,  138,
   81,  305,  189,  146,    7,    8,  208,   44,  120,  207,
   78,    2,   84,  121,   65,   88,  158,   72,  145,   41,
  139,   35,   27,  147,   63,  122,  103,  103,  103,  103,
  103,  106,  103,   35,  111,   74,   27,   63,  161,  112,
  177,  180,  216,   71,  103,  103,  186,  103,   35,  120,
  120,  120,  120,  120,  187,  120,  126,  215,  109,    6,
  110,    7,    8,    9,   10,   89,  119,  120,  120,   11,
  120,  113,  106,  106,  106,  106,  106,   12,  106,   97,
   13,   95,  154,   50,   48,  210,   49,  213,   51,  136,
  106,  106,  137,  106,  144,   63,  148,  126,  126,  126,
  126,  126,   89,  126,   68,  169,   67,  232,  190,   63,
  233,  230,    7,    8,  191,  126,  126,  192,  126,  231,
   97,   97,   97,   97,   97,   90,   97,   95,  139,   50,
  176,  194,   49,  197,   51,  198,   69,  200,   97,   97,
  201,   97,  205,   89,  285,   89,   89,   89,   87,  249,
  151,  202,  246,   63,  203,  253,  254,   63,  257,  258,
   35,   89,   89,  204,   89,  214,   90,  224,   90,   90,
   90,  219,  206,   95,   45,   50,  179,   85,   49,  221,
   51,   46,   47,   79,   90,   90,  303,   90,   63,   87,
   79,   87,   87,   87,   45,   88,  281,  282,   45,  188,
   91,   46,   47,  123,  222,   46,   47,   87,   87,   83,
   87,  296,   87,  297,  223,  300,  301,  302,  228,   71,
   71,   45,   58,   71,   71,   71,    7,    8,   46,   47,
   79,  311,  312,   79,   71,   71,   88,  226,   88,   88,
   88,  103,  103,  103,  103,  103,   76,   36,  156,  157,
  103,  103,  103,  103,   88,   88,  103,   88,  103,  103,
  103,  103,  103,  103,  120,  120,  120,  120,  120,  143,
  159,  160,  138,  120,  120,  120,  120,    7,    8,  120,
  227,  120,  120,  120,  120,  120,  120,  106,  106,  106,
  106,  106,  142,  139,  171,  237,  106,  106,  106,  106,
  217,  134,  106,  207,  106,  106,  106,  106,  106,  106,
   64,   45,  126,  126,  126,  126,  126,   66,   46,   47,
  239,  126,  126,  126,  126,  242,   59,  126,  143,  126,
  126,  126,  126,  126,  126,   97,   97,   97,   97,   97,
  234,  243,   79,  175,   97,   97,   97,   97,  235,  244,
   97,  142,   97,   97,   97,   97,   97,   45,   89,   89,
   89,   89,   89,  250,   46,   47,  138,   89,   89,   89,
   89,    7,    8,   89,  259,   89,   89,   89,   89,   89,
  269,   90,   90,   90,   90,   90,   91,  139,  270,  178,
   90,   90,   90,   90,   81,  271,   90,  272,   90,   90,
   90,   90,   90,   45,   87,   87,   87,   87,   87,  150,
   46,   47,  274,   87,   87,   87,   87,  288,  289,   87,
  291,   87,   87,   87,   87,   87,  292,   91,   95,   91,
   91,   91,   92,   49,   52,  316,   50,   48,   95,   49,
  293,   51,  294,   49,  295,   91,   91,  199,   91,    7,
    8,   88,   88,   88,   88,   88,   86,  264,  317,  265,
   88,   88,   88,   88,  131,   35,   88,  266,   88,   88,
   88,   88,   88,   92,    6,   92,   92,   92,   58,   58,
   58,  218,   58,    5,  207,  132,  133,   58,   58,   58,
   58,   92,   92,   58,   92,    3,   48,   86,    7,   58,
   86,   47,   76,   76,   76,  248,   76,  263,  168,  306,
  114,   76,   76,   76,   76,   86,   86,   76,   86,   95,
    7,    8,  162,   76,   49,  143,  143,  143,   95,  143,
    0,   19,    0,   49,  143,  143,  143,  143,    0,   21,
  143,   22,    0,  172,    0,   23,  143,    0,  142,  142,
  142,   30,  142,  171,  167,    0,    0,  142,  142,  142,
  142,  256,    0,  142,  207,    0,   64,   64,   64,  142,
   64,    0,  106,    0,  107,   64,   64,   64,   64,  255,
    0,   64,   59,   59,   59,    0,   59,   64,    0,    0,
   92,   59,   59,   59,   59,    0,   94,   59,   79,   79,
   79,    0,   79,   59,    0,    0,  149,   79,   79,   79,
   79,   91,  106,   79,  107,   95,    0,   50,   48,   79,
   49,   95,   51,   50,   48,    0,   49,   79,   51,    0,
  195,    0,   50,   48,  276,   49,    0,   51,    0,    0,
  115,   93,   91,   91,   91,   91,   91,    0,    0,    0,
    0,   91,   91,   91,   91,  101,    0,   91,   45,   91,
   91,   91,   91,   91,   45,   46,   47,   46,   45,    0,
   46,   46,   47,    0,    0,   46,   47,   45,   38,    0,
   45,    0,    0,  173,    0,   46,    0,    0,   92,   92,
   92,   92,   92,    0,    0,   45,  185,   92,   92,   92,
   92,    7,    8,   92,    0,   92,   92,   92,   92,   92,
    0,    0,   86,   86,   86,   86,   86,  166,    0,    0,
    0,   86,   86,   86,   86,  196,   19,   86,   62,   86,
   86,   86,   86,   86,   21,  181,   22,    0,  132,  133,
   23,  140,    0,    0,  183,    0,   30,    0,    0,   45,
    0,    0,  140,  140,  229,    0,   46,   47,   45,   19,
  155,   62,  155,    0,    0,   46,   47,   21,  236,   22,
  155,    0,  155,   23,    0,    0,   97,   98,   99,   30,
    0,    7,    8,    0,    0,  102,  103,  104,  105,    0,
    0,    0,  100,    0,    0,  238,    0,  240,  241,    0,
  118,   19,    0,    0,   70,  125,  129,  130,  209,   21,
    0,   22,  267,    0,    0,   23,  268,    0,  140,  209,
  209,   30,   90,    0,    0,  102,  103,  104,  105,  155,
    0,    0,  165,    0,    0,  170,    0,    0,  182,  184,
    0,    0,    0,    0,    0,   45,    0,  290,  174,    0,
    0,   45,   46,   47,   97,    0,    0,  211,   46,   47,
   45,  212,    7,    8,    9,   10,    0,   46,   47,    0,
   11,  319,   19,    0,  140,  320,    0,    0,   12,    0,
   21,   13,   22,  209,    0,    0,   23,   46,   46,    0,
    0,    0,   30,    0,    0,    0,    0,   45,   45,   22,
   22,    0,   22,   22,   22,   22,   22,   22,   22,    0,
   22,    0,   22,    0,   22,    0,    0,    0,    0,    0,
   22,   23,   23,   22,   23,   23,   23,   23,   23,   23,
   23,    0,   23,    0,   23,  100,   23,    0,    0,    0,
    0,    0,   23,  245,    0,   23,   19,   19,   20,   62,
    7,    8,    9,   10,   21,   21,   22,   22,   11,    0,
   23,   23,    0,    0,  261,  262,   24,   30,  165,   13,
    0,   19,    0,  299,    0,    7,    8,    9,   10,   21,
    0,   22,    0,   11,  273,   23,  275,  277,    0,    0,
    0,   24,    0,  278,   13,    7,    8,    9,   10,    0,
    0,    0,  280,   11,    7,    8,    9,   10,    0,    0,
    0,   12,   11,    0,   13,    0,    0,    0,    0,    0,
   12,    0,  283,   13,    7,    8,    9,   10,    0,    0,
    0,  284,   11,    7,    8,    9,   10,    0,    0,    0,
   12,   11,    0,   13,    0,    0,    0,    0,    0,   12,
    0,  298,   13,    7,    8,    9,   10,    0,    0,   61,
   19,   11,   62,    0,    0,    0,    0,    0,   21,   12,
   22,    0,   13,    0,   23,  143,    7,    8,    9,   10,
   30,    0,    0,    0,   11,  251,    7,    8,    9,   10,
    0,    0,   12,    0,   11,   13,    0,  252,    7,    8,
    9,   10,   12,    0,    0,   13,   11,  279,    7,    8,
    9,   10,   19,    0,   12,   73,   11,   13,    0,    0,
   21,    0,   22,    0,   12,   19,   23,   13,  116,    0,
    0,    0,   30,   21,   19,   22,    0,  193,    0,   23,
    0,    0,   21,   19,   22,   30,  309,    0,   23,    0,
    0,   21,   19,   22,   30,  310,    0,   23,    0,    0,
   21,   19,   22,   30,  313,    0,   23,    0,    0,   21,
   19,   22,   30,  314,    0,   23,    0,    0,   21,   19,
   22,   30,  315,    0,   23,    0,    0,   21,   19,   22,
   30,  318,    0,   23,    0,    0,   21,    0,   22,   30,
    0,    0,   23,    0,    0,    0,    0,    0,   30,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          6,
   40,   61,   59,    2,   40,   22,   42,   43,   25,   45,
   44,   47,   44,   20,   31,   44,   41,   44,   13,   93,
   15,  277,  259,   59,   40,   41,   42,   43,   40,   45,
   42,   47,   59,   45,   33,   47,   85,   86,  256,   48,
  277,   58,   59,   38,   59,    0,  256,   40,  266,  259,
  256,   40,   41,   42,   43,   62,   45,   44,   47,  256,
   44,   93,   59,  259,  261,  262,   41,   59,    0,   44,
  280,  277,   59,  256,   40,   59,   45,   59,   77,  263,
  277,  277,  263,   78,  101,  268,   41,   42,   43,   44,
   45,    0,   47,  277,   42,   40,  277,  114,   45,   47,
  109,  110,  151,  120,   59,   60,  258,   62,  277,   41,
   42,   43,   44,   45,  266,   47,    0,   41,   43,  259,
   45,  261,  262,  263,  264,   40,  268,   59,   60,  269,
   62,  278,   41,   42,   43,   44,   45,  277,   47,    0,
  280,   40,   41,   42,   43,  144,   45,  146,   47,   59,
   59,   60,   59,   62,   59,  172,  277,   41,   42,   43,
   44,   45,    0,   47,   59,  277,   61,  176,   59,  186,
  179,  258,  261,  262,   41,   59,   60,   40,   62,  266,
   41,   42,   43,   44,   45,    0,   47,   40,  277,   42,
   43,   40,   45,   59,   47,   41,   91,   59,   59,   60,
   59,   62,  277,   41,  278,   43,   44,   45,    0,  208,
   40,   93,  272,  230,   61,  214,  215,  234,  217,  218,
  277,   59,   60,   93,   62,  259,   41,  256,   43,   44,
   45,  256,  277,   40,  270,   42,   43,  277,   45,  278,
   47,  277,  278,  277,   59,   60,  278,   62,  265,   41,
  277,   43,   44,   45,  270,    0,  255,  256,  270,  256,
   61,  277,  278,  279,  278,  277,  278,   59,   60,  256,
   62,  278,  256,  280,   41,  282,  283,  284,   40,  296,
  297,  270,    0,  300,  301,  302,  261,  262,  277,  278,
  277,  298,  299,  277,  311,  312,   41,   93,   43,   44,
   45,  256,  257,  258,  259,  260,    0,   59,  277,  278,
  265,  266,  267,  268,   59,   60,  271,   62,  273,  274,
  275,  276,  277,  278,  256,  257,  258,  259,  260,    0,
  277,  278,  256,  265,  266,  267,  268,  261,  262,  271,
   93,  273,  274,  275,  276,  277,  278,  256,  257,  258,
  259,  260,    0,  277,   41,   59,  265,  266,  267,  268,
   41,   93,  271,   44,  273,  274,  275,  276,  277,  278,
    0,  270,  256,  257,  258,  259,  260,  272,  277,  278,
   59,  265,  266,  267,  268,   41,    0,  271,   59,  273,
  274,  275,  276,  277,  278,  256,  257,  258,  259,  260,
  258,   59,    0,  256,  265,  266,  267,  268,  266,   61,
  271,   59,  273,  274,  275,  276,  277,  270,  256,  257,
  258,  259,  260,  277,  277,  278,  256,  265,  266,  267,
  268,  261,  262,  271,   91,  273,  274,  275,  276,  277,
  266,  256,  257,  258,  259,  260,    0,  277,   41,  256,
  265,  266,  267,  268,   44,   41,  271,   41,  273,  274,
  275,  276,  277,  270,  256,  257,  258,  259,  260,   59,
  277,  278,   59,  265,  266,  267,  268,   41,   59,  271,
  266,  273,  274,  275,  276,  277,  266,   41,   40,   43,
   44,   45,    0,   45,   40,  278,   42,   43,   40,   45,
   59,   47,   59,   45,   59,   59,   60,   59,   62,  261,
  262,  256,  257,  258,  259,  260,    0,  256,   59,  258,
  265,  266,  267,  268,  256,  277,  271,  266,  273,  274,
  275,  276,  277,   41,    0,   43,   44,   45,  256,  257,
  258,   41,  260,    0,   44,  277,  278,  265,  266,  267,
  268,   59,   60,  271,   62,    0,   41,   41,    0,  277,
   44,   41,  256,  257,  258,  207,  260,  228,   93,  288,
   41,  265,  266,  267,  268,   59,   60,  271,   62,   40,
  261,  262,   91,  277,   45,  256,  257,  258,   40,  260,
   -1,  257,   -1,   45,  265,  266,  267,  268,   -1,  265,
  271,  267,   -1,   41,   -1,  271,  277,   -1,  256,  257,
  258,  277,  260,   41,   93,   -1,   -1,  265,  266,  267,
  268,   41,   -1,  271,   44,   -1,  256,  257,  258,  277,
  260,   -1,   60,   -1,   62,  265,  266,  267,  268,   59,
   -1,  271,  256,  257,  258,   -1,  260,  277,   -1,   -1,
   40,  265,  266,  267,  268,   -1,   46,  271,  256,  257,
  258,   -1,  260,  277,   -1,   -1,  256,  265,  266,  267,
  268,   61,   60,  271,   62,   40,   -1,   42,   43,  277,
   45,   40,   47,   42,   43,   -1,   45,  277,   47,   -1,
   40,   -1,   42,   43,   59,   45,   -1,   47,   -1,   -1,
   58,   91,  256,  257,  258,  259,  260,   -1,   -1,   -1,
   -1,  265,  266,  267,  268,   52,   -1,  271,  270,  273,
  274,  275,  276,  277,  270,  277,  278,   41,  270,   -1,
   44,  277,  278,   -1,   -1,  277,  278,   41,   11,   -1,
   44,   -1,   -1,  101,   -1,   59,   -1,   -1,  256,  257,
  258,  259,  260,   -1,   -1,   59,  114,  265,  266,  267,
  268,  261,  262,  271,   -1,  273,  274,  275,  276,  277,
   -1,   -1,  256,  257,  258,  259,  260,  256,   -1,   -1,
   -1,  265,  266,  267,  268,  122,  257,  271,  259,  273,
  274,  275,  276,  277,  265,  256,  267,   -1,  277,  278,
  271,   74,   -1,   -1,  256,   -1,  277,   -1,   -1,  270,
   -1,   -1,   85,   86,  172,   -1,  277,  278,  270,  257,
  256,  259,  258,   -1,   -1,  277,  278,  265,  186,  267,
  266,   -1,  268,  271,   -1,   -1,   49,   50,   51,  277,
   -1,  261,  262,   -1,   -1,  273,  274,  275,  276,   -1,
   -1,   -1,   52,   -1,   -1,  192,   -1,  194,  195,   -1,
   60,  257,   -1,   -1,  260,   65,   66,   67,  141,  265,
   -1,  267,  230,   -1,   -1,  271,  234,   -1,  151,  152,
  153,  277,  272,   -1,   -1,  273,  274,  275,  276,   89,
   -1,   -1,   92,   -1,   -1,   95,   -1,   -1,  111,  112,
   -1,   -1,   -1,   -1,   -1,  270,   -1,  265,  108,   -1,
   -1,  270,  277,  278,  127,   -1,   -1,  256,  277,  278,
  270,  260,  261,  262,  263,  264,   -1,  277,  278,   -1,
  269,  256,  257,   -1,  207,  260,   -1,   -1,  277,   -1,
  265,  280,  267,  216,   -1,   -1,  271,  261,  262,   -1,
   -1,   -1,  277,   -1,   -1,   -1,   -1,  261,  262,  256,
  257,   -1,  259,  260,  261,  262,  263,  264,  265,   -1,
  267,   -1,  269,   -1,  271,   -1,   -1,   -1,   -1,   -1,
  277,  256,  257,  280,  259,  260,  261,  262,  263,  264,
  265,   -1,  267,   -1,  269,  195,  271,   -1,   -1,   -1,
   -1,   -1,  277,  203,   -1,  280,  257,  257,  259,  259,
  261,  262,  263,  264,  265,  265,  267,  267,  269,   -1,
  271,  271,   -1,   -1,  224,  225,  277,  277,  228,  280,
   -1,  257,   -1,  259,   -1,  261,  262,  263,  264,  265,
   -1,  267,   -1,  269,  244,  271,  246,  247,   -1,   -1,
   -1,  277,   -1,  259,  280,  261,  262,  263,  264,   -1,
   -1,   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,
   -1,  277,  269,   -1,  280,   -1,   -1,   -1,   -1,   -1,
  277,   -1,  259,  280,  261,  262,  263,  264,   -1,   -1,
   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,
  277,  269,   -1,  280,   -1,   -1,   -1,   -1,   -1,  277,
   -1,  259,  280,  261,  262,  263,  264,   -1,   -1,  256,
  257,  269,  259,   -1,   -1,   -1,   -1,   -1,  265,  277,
  267,   -1,  280,   -1,  271,  260,  261,  262,  263,  264,
  277,   -1,   -1,   -1,  269,  260,  261,  262,  263,  264,
   -1,   -1,  277,   -1,  269,  280,   -1,  260,  261,  262,
  263,  264,  277,   -1,   -1,  280,  269,  260,  261,  262,
  263,  264,  257,   -1,  277,  260,  269,  280,   -1,   -1,
  265,   -1,  267,   -1,  277,  257,  271,  280,  260,   -1,
   -1,   -1,  277,  265,  257,  267,   -1,  260,   -1,  271,
   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,
   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,
  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,
  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,
  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,
  277,  260,   -1,  271,   -1,   -1,  265,   -1,  267,  277,
   -1,   -1,  271,   -1,   -1,   -1,   -1,   -1,  277,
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
"POUT","ASSIG","DIST","EQUAL","LTE","GTE","ID","CTE","CHAIN","EXTENDS",
};
final static String yyrule[] = {
"$accept : programa",
"programa : ID declarative_sentences BEGIN exe_sentences END ';'",
"programa : error declarative_sentences BEGIN exe_sentences END ';'",
"programa : error declarative_sentences BEGIN exe_sentences END",
"programa : ID declarative_sentences exe_sentences END ';'",
"programa : ID declarative_sentences exe_sentences END",
"programa : ID declarative_sentences BEGIN exe_sentences",
"programa : ID declarative_sentences BEGIN exe_sentences END",
"programa : ID declarative_sentences BEGIN exe_sentences END error",
"declarative_sentences : declarative_sentences declarative_sentence",
"declarative_sentences :",
"declarative_sentence : type variables_list ';'",
"declarative_sentence : COMPTIME primitive_type variables_list ';'",
"declarative_sentence : EXTENDS variables_list ';'",
"declarative_sentence : func_declaration ';'",
"declarative_sentence : class_declaration ';'",
"declarative_sentence : type variables_list error",
"declarative_sentence : COMPTIME primitive_type variables_list error",
"declarative_sentence : COMPTIME variables_list ';'",
"declarative_sentence : COMPTIME ';'",
"declarative_sentence : EXTENDS ';'",
"declarative_sentence : EXTENDS variables_list error",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"primitive_type : USHORTINT",
"primitive_type : DOUBLEF",
"type : primitive_type",
"type : ID",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"variables_list : variables_list ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID '(' ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences error",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameters : formal_parameters primitive_type ID",
"formal_parameters : error",
"formal_parameter : primitive_type ID",
"formal_parameter : ID ID",
"formal_parameter : primitive_type",
"formal_parameter : ID",
"real_parameters : expression_list",
"real_parameters :",
"expression_list : expression_list ',' expression",
"expression_list : expression",
"expression_list : expression_list error expression",
"exe_sentences : exe_sentences exe_sentence",
"exe_sentences : exe_sentence",
"exe_sentence : assignation",
"exe_sentence : control_structure ';'",
"exe_sentence : POUT '(' message_sentence ')' ';'",
"exe_sentence : return",
"exe_sentence : control_structure",
"exe_sentence : POUT '(' message_sentence ')'",
"exe_sentence : POUT '(' ')' ';'",
"message_sentence : CHAIN",
"message_sentence : expression",
"return : RET '(' expression ')' ';'",
"return : RET '(' expression ')'",
"return : RET '(' ')' ';'",
"class_declaration : CLASS ID BEGIN declarative_sentences END",
"class_declaration : CLASS ID EXTENDS variables_list BEGIN declarative_sentences END",
"class_declaration : CLASS BEGIN declarative_sentences END",
"class_declaration : CLASS ID EXTENDS BEGIN declarative_sentences END",
"class_declaration : CLASS ID error ';' declarative_sentences END",
"class_declaration : CLASS ID BEGIN declarative_sentences error",
"index : ID",
"index : CTE",
"assignation : ID ASSIG expression ';'",
"assignation : ID '[' index ']' '=' expression ';'",
"assignation : ID ASSIG expression",
"assignation : ID ASSIG ';'",
"assignation : ID ASSIG '-' ';'",
"assignation : ID '[' index ']' '=' expression",
"assignation : ID '[' index ']' '=' ';'",
"assignation : ID '[' index ']' ASSIG expression ';'",
"assignation : ID '[' ']' '=' expression ';'",
"assignation : ID '[' error ']' '=' expression ';'",
"assignation : ID '=' expression ';'",
"assignation : ID ';'",
"expression : arith_expr",
"arith_expr : arith_expr '+' term",
"arith_expr : arith_expr '-' term",
"arith_expr : term",
"arith_expr : '+' term",
"arith_expr : arith_expr '+' '+' term",
"arith_expr : arith_expr '-' '+' term",
"arith_expr : arith_expr '+' error",
"arith_expr : arith_expr '-' error",
"term : term '*' factor",
"term : term '/' factor",
"term : factor",
"term : '*' factor",
"term : '/' factor",
"term : term '*' error",
"term : term '/' error",
"term : factor CTE",
"factor : ID",
"factor : CTE",
"factor : '-' factor",
"factor : ID '.' ID",
"factor : ID '[' index ']'",
"factor : ID '[' ']'",
"factor : ID '[' error ']'",
"factor : ID '(' real_parameters ')' parameters_order",
"factor : ID '.' ID '(' real_parameters ')' parameters_order",
"factor : '(' expression ')'",
"factor : inline_assig",
"factor : ID ASSIG ID",
"factor : ID ASSIG CTE",
"factor : ID ASSIG '-' CTE",
"factor : TOUS '(' expression ')'",
"factor : TOUS '(' ')'",
"factor : TOUS '(' expression error",
"inline_assig : ID '=' ID",
"inline_assig : ID '=' CTE",
"inline_assig : ID '=' '-' CTE",
"inline_assig : ID '=' inline_assig",
"parameters_order : '[' constants_list ']'",
"parameters_order : '[' ']'",
"parameters_order :",
"constants_list : CTE",
"constants_list : constants_list ',' CTE",
"constants_list : constants_list CTE",
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')'",
"control_structure : IF conditions ')' exe_sentences_block END_IF",
"control_structure : IF '(' conditions exe_sentences_block END_IF",
"control_structure : IF conditions exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block error ';'",
"control_structure : IF conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : IF '(' conditions exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : IF conditions exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block error ';'",
"control_structure : REPEAT exe_sentences_block WHILE conditions ')'",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions",
"control_structure : REPEAT exe_sentences_block WHILE conditions",
"control_structure : REPEAT exe_sentences_block error '(' conditions ')'",
"control_structure : REPEAT error WHILE '(' conditions ')'",
"conditions : expression comparator expression",
"comparator : DIST",
"comparator : EQUAL",
"comparator : LTE",
"comparator : GTE",
"comparator : '<'",
"comparator : '>'",
"exe_sentences_block : exe_sentence",
"exe_sentences_block : BEGIN exe_sentences END ';'",
"exe_sentences_block : BEGIN exe_sentences END",
};

//#line 315 "src/gramatica.y"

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


//funciones para parser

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
        details = "Se produjo un error con '" + lexeme + "'";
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
//#line 950 "Parser.java"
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
//#line 57 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el nombre del programa.");}
break;
case 3:
//#line 58 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el nombre del programa.");}
break;
case 4:
//#line 59 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta del delimitador 'BEGIN'.");}
break;
case 5:
//#line 60 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'BEGIN'.");}
break;
case 6:
//#line 61 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'END'.");}
break;
case 7:
//#line 62 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta de ';' luego de la palabra 'END'.");}
break;
case 8:
//#line 63 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj,"Sentencias definidas fuera del bloque de programa");  yyerrflag = 0; }
break;
case 11:
//#line 72 "src/gramatica.y"
{   printValidStructure(val_peek(2).obj, "Declaracion de variable/s"); }
break;
case 12:
//#line 73 "src/gramatica.y"
{   printValidStructure(val_peek(3).obj, "Declaracion de variable en tiempo de compilacion"); }
break;
case 13:
//#line 74 "src/gramatica.y"
{   printValidStructure(val_peek(2).obj, "Declaracion de herencia (EXTENDS)"); }
break;
case 14:
//#line 75 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de funcion"); }
break;
case 15:
//#line 76 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de clase"); }
break;
case 16:
//#line 78 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
break;
case 17:
//#line 79 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
break;
case 18:
//#line 80 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de tipo en la declaracion de variables en tiempo de compilacion (COMPTIME).");}
break;
case 19:
//#line 81 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de tipo y variables en sentencia COMPTIME.");}
break;
case 20:
//#line 82 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
break;
case 21:
//#line 83 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia EXTENDS."); yyerrflag = 0; }
break;
case 22:
//#line 84 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
break;
case 23:
//#line 85 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la clase.");}
break;
case 30:
//#line 102 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en la declaracion de variables.");}
break;
case 32:
//#line 108 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el tipo de la funcion.");}
break;
case 33:
//#line 109 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el nombre de la funcion.");}
break;
case 34:
//#line 110 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de parametros formales en la declaracion de la funcion.");}
break;
case 35:
//#line 111 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el '(' en los parametros de la funcion.");}
break;
case 36:
//#line 112 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta el ')' en los parametros de la funcion.");}
break;
case 37:
//#line 113 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'BEGIN' de la funcion.");}
break;
case 38:
//#line 114 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; }
break;
case 41:
//#line 121 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros formales de la funcion");}
break;
case 42:
//#line 122 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Parametros formales mal declarados.");  yyerrflag = 0; }
break;
case 45:
//#line 129 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de nombre de parametro formal en declaracion de funcion."); }
break;
case 46:
//#line 130 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de tipo de parametro formal en declaracion de funcion."); }
break;
case 51:
//#line 142 "src/gramatica.y"
{reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros reales.");}
break;
case 54:
//#line 151 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Asignacion"); }
break;
case 55:
//#line 152 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Estructura de control"); }
break;
case 56:
//#line 153 "src/gramatica.y"
{   printValidStructure(val_peek(4).obj, "Print Out"); }
break;
case 57:
//#line 154 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Sentencia de retorno"); }
break;
case 58:
//#line 156 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' al final de la estructura de control.");}
break;
case 59:
//#line 157 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 60:
//#line 158 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta argumento en sentencia pout.");}
break;
case 64:
//#line 169 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 65:
//#line 170 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion de retorno en sentencia RET.");}
break;
case 68:
//#line 177 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta el nombre de la clase.");}
break;
case 69:
//#line 178 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
break;
case 70:
//#line 179 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta del delimitador 'BEGIN' de la clase.");}
break;
case 71:
//#line 180 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta del delimitador 'END' de la clase.");  yyerrflag = 0; }
break;
case 76:
//#line 192 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la asignacion.");}
break;
case 77:
//#line 193 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 78:
//#line 194 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 79:
//#line 195 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de ';' al final de la asignacion.");}
break;
case 80:
//#line 196 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 81:
//#line 197 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Se encontro un ':=' donde deberia haber un '='.");}
break;
case 82:
//#line 198 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el indice en el acceso posicional a atributo.");}
break;
case 83:
//#line 199 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 84:
//#line 200 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Se encontro un '=' donde deberia haber un ':='.");}
break;
case 85:
//#line 201 "src/gramatica.y"
{ reportMissingOpOrStructError(val_peek(1).obj); }
break;
case 90:
//#line 213 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '+'"); }
break;
case 91:
//#line 214 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Operador '+' duplicado o falta de operando entre operadores."); }
break;
case 92:
//#line 215 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de operando entre los operadores '-' y '+'."); }
break;
case 93:
//#line 216 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
break;
case 94:
//#line 217 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
break;
case 98:
//#line 225 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '*'"); }
break;
case 99:
//#line 226 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '/'"); }
break;
case 100:
//#line 227 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
break;
case 101:
//#line 228 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
break;
case 102:
//#line 229 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de operador en la expresion."); }
break;
case 104:
//#line 235 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 105:
//#line 236 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 108:
//#line 239 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta el indice en el acceso posicional a atributo."); }
break;
case 109:
//#line 240 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 112:
//#line 243 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " No se permite el anidamiento de expresiones con parentesis."); }
break;
case 113:
//#line 244 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");}
break;
case 114:
//#line 246 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 115:
//#line 247 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 116:
//#line 248 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 118:
//#line 250 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta de expresion dentro de TOUS()."); }
break;
case 119:
//#line 251 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " No se cerro el parentesis de TOUS.");  yyerrflag = 0; }
break;
case 122:
//#line 257 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 125:
//#line 263 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); }
break;
case 129:
//#line 270 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); }
break;
case 130:
//#line 274 "src/gramatica.y"
{   printValidStructure(val_peek(5).obj, "Sentencia IF"); }
break;
case 131:
//#line 275 "src/gramatica.y"
{   printValidStructure(val_peek(7).obj, "Sentencia IF-ELSE"); }
break;
case 132:
//#line 276 "src/gramatica.y"
{   printValidStructure(val_peek(5).obj, "Sentencia REPEAT-WHILE"); }
break;
case 133:
//#line 278 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 134:
//#line 279 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 135:
//#line 280 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 136:
//#line 281 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de 'END_IF'.");}
break;
case 137:
//#line 283 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en la condicion.");}
break;
case 138:
//#line 284 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el ')' en la condicion.");}
break;
case 139:
//#line 285 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 140:
//#line 286 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de 'END_IF'.");}
break;
case 141:
//#line 288 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 142:
//#line 289 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 143:
//#line 290 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 144:
//#line 291 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta la palabra 'WHILE' en la estructura de control.");}
break;
case 145:
//#line 292 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
break;
case 146:
//#line 296 "src/gramatica.y"
{   printValidStructure(val_peek(2).obj, "Condicion"); }
break;
case 155:
//#line 311 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
break;
//#line 1492 "Parser.java"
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
