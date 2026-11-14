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
import model.ArrayNode;
import model.ArrayStrings;
import model.ArraySymbolTableEntry;
import model.ArrayToken;
import model.HashMapStringSymbolTableEntry;
import java.util.*;
import ast.*;
import semantic.*;
//#line 31 "Parser.java"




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
public final static short UMINUS=281;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    0,    0,    0,    0,    1,    1,
    3,    3,    3,    3,    3,    3,    3,    3,    3,    3,
    3,    3,    3,    6,    6,    4,    4,    5,    5,    5,
    7,    7,    7,    7,    7,    7,    7,    7,    9,   11,
   10,   10,   10,   10,   12,   12,   12,   12,   13,   13,
   14,   14,   14,    2,    2,   16,   16,   16,   16,   16,
   16,   16,   19,   19,   20,   20,   20,    8,    8,    8,
    8,   21,   22,   22,   17,   17,   17,   17,   17,   17,
   17,   17,   17,   17,   17,   17,   15,   23,   23,   23,
   23,   23,   23,   23,   23,   24,   24,   24,   24,   24,
   24,   24,   24,   25,   25,   25,   25,   25,   25,   25,
   25,   25,   25,   25,   25,   25,   25,   25,   25,   25,
   27,   27,   27,   27,   26,   26,   26,   28,   28,   28,
   18,   18,   18,   18,   18,   18,   18,   18,   18,   18,
   18,   18,   18,   18,   18,   18,   29,   31,   31,   31,
   31,   31,   31,   30,   30,   30,
};
final static short yylen[] = {                            2,
    6,    6,    5,    5,    4,    4,    5,    6,    2,    0,
    3,    4,    3,    2,    2,    3,    4,    3,    2,    2,
    3,    1,    1,    1,    1,    1,    1,    3,    1,    2,
    5,    9,    9,    7,    7,    8,    4,    5,    4,    3,
    3,    1,    3,    1,    2,    2,    1,    1,    1,    0,
    3,    1,    3,    2,    1,    1,    2,    5,    1,    1,
    4,    4,    1,    1,    5,    4,    4,    3,    4,    6,
    3,    3,    1,    1,    4,    7,    3,    3,    4,    6,
    6,    7,    6,    7,    4,    2,    1,    3,    3,    1,
    2,    4,    4,    3,    3,    3,    3,    1,    2,    2,
    3,    3,    2,    1,    1,    2,    3,    7,    5,    1,
    4,    4,    3,    3,    3,    4,    3,    4,    3,    4,
    3,    3,    4,    3,    3,    2,    0,    1,    3,    2,
    6,    8,    6,    5,    5,    4,    7,    7,    7,    6,
    9,    5,    5,    4,    6,    6,    3,    1,    1,    1,
    1,    1,    1,    1,    4,    3,
};
final static short yydefred[] = {                         0,
   10,   10,    0,    0,    0,    0,   24,   25,    0,    0,
    0,   27,    0,    9,    0,   26,    0,    0,   10,    0,
   10,    0,    0,    0,    0,    0,    0,    0,   55,   56,
    0,   59,    0,    0,    0,   10,    0,   29,   19,    0,
    0,   20,    0,    0,    0,   14,   15,    0,   44,    0,
    0,    0,    0,   42,    0,    0,    0,  105,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  110,    0,    0,
    0,    0,    0,  154,    0,    0,    0,    0,   86,    0,
    0,   54,   57,    0,    0,    0,    0,   72,   30,   18,
    0,    0,   21,   13,   40,    0,   16,   11,    0,    0,
   46,   10,    0,   45,    0,   10,    0,   71,   68,    0,
    0,    0,    0,    0,    0,    0,    0,  106,   99,  100,
    0,    0,  148,  149,  150,  151,  152,  153,    0,    0,
    0,    0,    0,  103,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   63,    0,   64,    0,    0,   78,    0,
    0,    0,   73,   74,    0,    0,    4,    2,    0,   69,
   10,   28,   17,   12,    0,    0,   37,    0,   10,   39,
   41,    0,   43,  119,    0,  114,  115,    0,    0,  122,
    0,  124,    0,    0,   52,    0,  117,    0,    0,    0,
  113,    0,    0,  147,   94,    0,    0,   95,    0,    0,
  101,   96,  102,   97,    0,    0,  136,    8,    1,   67,
    0,    0,    0,    0,    0,    0,   62,    0,   79,   75,
   85,    0,    0,    0,   10,    0,   10,   38,   31,    0,
    0,    0,  120,  112,  116,  123,    0,    0,    0,  118,
  111,    0,    0,    0,  135,    0,    0,    0,  134,    0,
   65,    0,  155,    0,    0,  142,   58,    0,    0,    0,
    0,    0,   70,    0,    0,    0,    0,    0,  109,   53,
   51,    0,    0,    0,  131,    0,    0,  140,  146,  145,
  133,    0,   83,    0,   81,    0,    0,    0,   34,    0,
   35,  128,  126,    0,    0,  137,    0,  139,  138,   84,
   82,   76,    0,    0,   36,  130,    0,  125,  108,    0,
  132,   32,   33,  129,  141,
};
final static short yydgoto[] = {                          3,
    4,   28,   14,   15,   40,   16,   17,   18,   19,   53,
   20,   54,  183,  184,   64,   29,   30,   31,  147,   32,
   21,  156,   65,   66,   67,  269,   68,  294,   69,   75,
  129,
};
final static short yysindex[] = {                      -228,
    0,    0,    0,  794,  733,  539,    0,    0, -273, -230,
  150,    0,  -41,    0, -215,    0,  -46,  -15,    0,   38,
    0,  656,  539,   40,  614,   46,   90,  688,    0,    0,
   23,    0,   90,  902,   67,    0,  -99,    0,    0,  -13,
 -237,    0,  397,  -28,  429,    0,    0,  767,    0, -169,
  -34, -168,   61,    0,  600,   87,   91,    0,  -37, -146,
  140,  140,  739,  551,   20,   14, -145,    0,  319,  915,
  -20, -134,  539,    0, -223,   -4,  635,  739,    0,  186,
   80,    0,    0,   86, -192,  884,  105,    0,    0,    0,
 -127,  506,    0,    0,    0, -192,    0,    0,  539,  924,
    0,    0,  557,    0, -151,    0, -102,    0,    0,  156,
  -10,   39,  739,  255, -101,  739,   14,    0,    0,    0,
  547,  532,    0,    0,    0,    0,    0,    0,  739,  463,
  641,  -26,  524,    0,  639, -104,  -35,  115,  136,  139,
  933,  155,  745,    0,  129,    0,  149,  -58,    0,  141,
  143,  111,    0,    0,  144,  113,    0,    0,   84,    0,
    0,    0,    0,    0,  446,  665,    0,  803,    0,    0,
    0,  834,    0,    0,   -9,    0,    0,  -66,  158,    0,
  -55,    0,  201,  -42,    0,  177,    0,  179,  236,  242,
    0,  639, -103,    0,    0,  -37,   14,    0,  -37,   14,
    0,    0,    0,    0,  -88,  639,    0,    0,    0,    0,
  233,  739,  234,  739,  739,  261,    0,  266,    0,    0,
    0,  277,  739,   -7,    0,  894,    0,    0,    0,  539,
  843,  539,    0,    0,    0,    0,  248,  739,  739,    0,
    0,  739, -152,  639,    0,   14,   14,  639,    0,   74,
    0,  327,    0,  328,  330,    0,    0,  739,  326,  739,
  650,  863,    0,  872,  942,  539,  951,  -67,    0,    0,
    0,  345,  329,  639,    0,  112,  121,    0,    0,    0,
    0,  334,    0,  335,    0,  344,  539,  539,    0,  960,
    0,    0,    0,  -33,  248,    0, -165,    0,    0,    0,
    0,    0,  969,  978,    0,    0,  131,    0,    0,  376,
    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  588,  711,    0,    0,
    0,    0,    0,    0,    0,    0, -211,    0,    0,    0,
  269,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  571,
    0,  581,    0,    0,    0,    0,   30,    0,    0,    0,
    0,    0,    0,    0,  501,  148,  124,    0,    0,  436,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  444,    0,    0,  457,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  417,    0,    0,    0,  172,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  466,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  291,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   53,    0,
    0,    0,    0,  431,    0,    0,    0,    0,   76,    0,
    0,    0,    0,    0,    0,    0,  194,    0,    0,  218,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  314,    0,  375,    0,    0,  337,    0,  379,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   99,    0,    0,    0,
    0,  417,    0,    0,    0,  455,  479,    0,    0,    0,
    0,    0,    0,    0,  361,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  402,    0,    0,    0,    0,
    0,    0,    0,    0,   99,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  793,   -6,    0,    0,   42,  787,    0,    0,    0,  -17,
    0,  377,  238,    0,  831,  -19,    0,    0,    0,    0,
    0,  367,    0,  -43,   -3,  202,  390,    0,  449,  695,
    0,
};
final static int YYTABLESIZE=1255;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         34,
  219,  239,  116,   35,   61,   74,  102,   60,   82,   62,
  307,   96,   46,  116,   82,  117,   70,   42,   60,  116,
  138,   61,   59,  209,   60,  293,   62,    1,   36,  104,
   91,  234,  142,  103,  178,  116,  145,   61,   59,   38,
   60,  100,   62,   47,  143,   90,   37,   44,    2,   74,
   82,   27,  121,  261,   43,  132,   45,  119,  120,  308,
  133,   38,  130,   49,  131,   27,  141,  159,    7,    8,
  104,  104,  104,  104,  104,  107,  104,   51,  165,   71,
   82,   83,   92,  181,   50,   76,  197,  200,  104,  104,
  310,  104,  166,  121,  121,  121,  121,  121,  127,  121,
  311,  106,   74,  273,  105,  274,   85,  101,  104,    7,
    8,  121,  121,  275,  121,   74,  107,  107,  107,  107,
  107,   82,  107,   98,  225,   50,  110,  105,  202,  204,
  113,  118,  134,  140,  107,  107,  115,  107,  157,  127,
  127,  127,  127,  127,  158,  127,   82,   90,   79,  162,
   78,  112,  246,  206,  244,  247,   87,  127,  127,   88,
  127,  207,  245,  161,   98,   98,   98,   98,   98,  248,
   98,   91,   74,  210,  173,  189,  211,  249,  212,  116,
   80,  114,   98,   98,   60,   98,   74,  217,   90,  218,
   90,   90,   90,   88,  214,  116,  174,   61,   59,  220,
   60,  221,   62,  222,  223,  224,   90,   90,   39,   90,
  292,  235,   91,  238,   91,   91,   91,   89,  112,  118,
  208,   49,  236,  265,   74,  267,    7,    8,   74,  201,
   91,   91,   56,   91,   88,   38,   88,   88,   88,   57,
   58,  237,   50,   56,  306,   82,  233,   82,   95,   56,
   57,   58,   88,   88,   74,   88,   57,   58,   89,  290,
   89,   89,   89,   89,  260,   56,  176,  177,   60,  240,
   82,  241,   57,   58,  144,  242,   89,   89,  155,   89,
  303,  304,  191,   82,   82,  104,  104,  104,  104,  104,
   77,  251,  253,   49,  104,  104,  104,  104,    7,    8,
  104,  256,  104,  104,  104,  104,  104,  104,  121,  121,
  121,  121,  121,   66,   50,  179,  180,  121,  121,  121,
  121,    7,    8,  121,  257,  121,  121,  121,  121,  121,
  121,  107,  107,  107,  107,  107,  144,  258,  268,  278,
  107,  107,  107,  107,    7,    8,  107,  187,  107,  107,
  107,  107,  107,  107,  127,  127,  127,  127,  127,  135,
  143,   77,  111,  127,  127,  127,  127,  279,  280,  127,
  281,  127,  127,  127,  127,  127,  127,  298,   61,   98,
   98,   98,   98,   98,  283,  295,  299,  296,   98,   98,
   98,   98,  300,  301,   98,  144,   98,   98,   98,   98,
   98,   80,  302,   90,   90,   90,   90,   90,  314,   56,
    7,    8,   90,   90,   90,   90,   57,   58,   90,  143,
   90,   90,   90,   90,   90,   56,   38,   91,   91,   91,
   91,   91,   57,   58,  315,    6,   91,   91,   91,   91,
   91,  152,   91,    5,   91,   91,   91,   91,   91,   88,
   88,   88,   88,   88,   92,   94,    3,   50,   88,   88,
   88,   88,  153,  154,   88,    7,   88,   88,   88,   88,
   88,   49,   91,   89,   89,   89,   89,   89,   93,  272,
  188,  171,   89,   89,   89,   89,  227,   98,   89,  105,
   89,   89,   89,   89,   89,   92,  309,   92,   92,   92,
   87,  182,  116,    0,   61,  196,    0,   60,    0,   62,
  186,  122,    0,   92,   92,    0,   92,    0,    0,   93,
    0,   93,   93,   93,   60,   60,   60,    0,   60,    0,
    0,  153,  154,   60,   60,   60,   60,   93,   93,   60,
   93,   87,    0,    0,   87,   60,   77,   77,   77,   91,
   77,    0,    0,    0,    0,   77,   77,   77,   77,   87,
   87,   77,   87,  116,  164,    0,    0,   77,   60,   66,
   66,   66,  192,   66,    0,   22,    0,   73,   66,   66,
   66,   66,    0,   24,   66,   25,    0,  191,    0,   26,
   66,  216,  144,  144,  144,   33,  144,  170,    0,    0,
  105,  144,  144,  144,  144,    0,  127,  144,  128,    0,
  127,   48,  128,  144,   48,  169,  143,  143,  143,    0,
  143,   47,    0,    0,   47,  143,  143,  143,  143,   48,
  156,  143,  156,    0,   61,   61,   61,  143,   61,   47,
  156,    0,  156,   61,   61,   61,   61,    0,    0,   61,
    0,    0,   93,    0,    0,   61,    0,   80,   80,   80,
  252,   80,  254,  255,    0,    0,   80,   80,   80,   80,
    0,    0,   80,   89,  116,    0,   61,   59,   80,  148,
  116,   62,   61,  199,   97,   60,    0,   62,    0,  116,
    0,   61,   59,  149,   60,   63,   62,   61,   59,    0,
   60,    0,   62,    0,    0,   89,    7,    8,  285,    0,
   92,   92,   92,   92,   92,    0,    0,    0,  195,   92,
   92,   92,   92,    0,    0,   92,    0,   92,   92,   92,
   92,   92,   56,    0,   93,   93,   93,   93,   93,   57,
   58,    0,    0,   93,   93,   93,   93,    0,    0,   93,
    0,   93,   93,   93,   93,   93,   87,   87,   87,   87,
   87,  163,    0,  136,    0,   87,   87,   87,   87,    0,
    0,   87,    0,   87,   87,   87,   87,   87,  116,  203,
   61,   59,   89,   60,  215,   62,   61,   59,   22,   60,
   73,   62,    0,   56,    5,   22,   24,   41,   25,    0,
   57,   58,   26,   24,    0,   25,   52,    0,   33,   26,
    0,   48,    0,   55,    0,   33,  193,    7,    8,  123,
  124,  125,  126,  123,  124,  125,  126,    0,   86,  205,
    0,   48,   48,    0,    0,    0,    0,   52,    0,  107,
    0,   47,   47,   22,   22,    0,   22,   22,   22,   22,
   22,   22,   22,    0,   22,  108,   22,    0,   22,  109,
    7,    8,    9,   10,   22,    0,    0,   22,   11,   72,
   22,   52,   73,    0,    0,    0,   12,    0,   24,   13,
   25,    0,   52,    0,   26,    0,  243,    0,    0,  107,
   33,   52,    0,  121,  168,   22,  198,   73,  172,    0,
  250,  139,    0,   24,   56,   25,  146,  150,  151,   26,
   56,   57,   58,    0,    0,   33,    0,   57,   58,   56,
  228,   22,    0,    0,  229,   56,   57,   58,    0,   24,
    0,   25,   57,   58,    0,   26,    0,    0,  276,    0,
  175,   33,  277,  185,   22,  107,  190,   81,    0,    0,
    0,  107,   24,  226,   25,    0,    0,    0,   26,  194,
    0,  231,    0,    0,   33,    0,   23,   23,  297,   23,
   23,   23,   23,   23,   23,   23,    0,   23,    0,   23,
    0,   23,    0,    0,    0,    0,    0,   23,    0,   22,
   23,   23,    0,    7,    8,    9,   10,   24,    0,   25,
    0,   11,    0,   26,    0,    0,    0,    0,   56,   27,
    0,    0,   13,    0,   56,   57,   58,  262,    0,  264,
    0,   57,   58,   22,    0,   99,    0,    7,    8,    9,
   10,   24,    0,   25,    0,   11,    0,   26,    0,    0,
    0,    0,    0,   27,    0,  121,   13,    0,    0,    0,
    0,    0,    6,  259,    7,    8,    9,   10,    0,    0,
    0,  230,   11,    7,    8,    9,   10,    0,  270,  271,
   12,   11,  185,   13,    0,    0,    0,    0,    0,   12,
    0,    0,   13,    0,    0,    0,    0,    0,  282,    0,
  284,  286,  232,    0,    7,    8,    9,   10,    0,    0,
    0,  266,   11,    7,    8,    9,   10,    0,    0,    0,
   12,   11,    0,   13,    0,    0,    0,    0,    0,   12,
    0,  287,   13,    7,    8,    9,   10,    0,    0,    0,
  288,   11,    7,    8,    9,   10,    0,    0,    0,   12,
   11,    0,   13,  160,    7,    8,    9,   10,   12,    0,
    0,   13,   11,  263,    7,    8,    9,   10,   22,    0,
   12,   84,   11,   13,    0,    0,   24,    0,   25,    0,
   12,   22,   26,   13,  137,    0,    0,    0,   33,   24,
   22,   25,    0,  167,    0,   26,    0,    0,   24,   22,
   25,   33,  213,    0,   26,    0,    0,   24,   22,   25,
   33,  289,    0,   26,    0,    0,   24,   22,   25,   33,
  291,    0,   26,    0,    0,   24,   22,   25,   33,  305,
    0,   26,    0,    0,   24,   22,   25,   33,  312,    0,
   26,    0,    0,   24,   22,   25,   33,  313,    0,   26,
    0,    0,   24,    0,   25,   33,    0,    0,   26,    0,
    0,    0,    0,    0,   33,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          6,
   59,   44,   40,  277,   42,   25,   41,   45,   28,   47,
   44,   40,   59,   40,   34,   59,   23,   59,   45,   40,
   41,   42,   43,   59,   45,   93,   47,  256,  259,    0,
   44,   41,  256,   51,   45,   40,   41,   42,   43,  277,
   45,   48,   47,   59,  268,   59,  277,  263,  277,   69,
   70,  263,    0,   61,   13,   42,   15,   61,   62,   93,
   47,  277,   43,  256,   45,  277,   73,   85,  261,  262,
   41,   42,   43,   44,   45,    0,   47,   40,   96,   40,
  100,   59,   41,   45,  277,   40,  130,  131,   59,   60,
  256,   62,   99,   41,   42,   43,   44,   45,    0,   47,
  266,   41,  122,  256,   44,  258,   40,  277,  277,  261,
  262,   59,   60,  266,   62,  135,   41,   42,   43,   44,
   45,  141,   47,    0,   41,  277,   40,   44,  132,  133,
   40,  278,  278,  268,   59,   60,   46,   62,   59,   41,
   42,   43,   44,   45,   59,   47,  166,    0,   59,  277,
   61,   61,  196,  258,  258,  199,  256,   59,   60,  259,
   62,  266,  266,   59,   41,   42,   43,   44,   45,  258,
   47,    0,  192,   59,  277,  277,   41,  266,   40,   40,
   91,   91,   59,   60,   45,   62,  206,   59,   41,   41,
   43,   44,   45,    0,   40,   40,   41,   42,   43,   59,
   45,   59,   47,   93,   61,   93,   59,   60,   59,   62,
  278,  278,   41,  256,   43,   44,   45,    0,   61,  278,
  256,  256,  278,  230,  244,  232,  261,  262,  248,  256,
   59,   60,  270,   62,   41,  277,   43,   44,   45,  277,
  278,   41,  277,  270,  278,  265,  256,  267,  277,  270,
  277,  278,   59,   60,  274,   62,  277,  278,   41,  266,
   43,   44,   45,  277,  272,  270,  277,  278,    0,   93,
  290,   93,  277,  278,  279,   40,   59,   60,   93,   62,
  287,  288,   41,  303,  304,  256,  257,  258,  259,  260,
    0,   59,   59,  256,  265,  266,  267,  268,  261,  262,
  271,   41,  273,  274,  275,  276,  277,  278,  256,  257,
  258,  259,  260,    0,  277,  277,  278,  265,  266,  267,
  268,  261,  262,  271,   59,  273,  274,  275,  276,  277,
  278,  256,  257,  258,  259,  260,    0,   61,   91,  266,
  265,  266,  267,  268,  261,  262,  271,   93,  273,  274,
  275,  276,  277,  278,  256,  257,  258,  259,  260,   41,
    0,  272,  272,  265,  266,  267,  268,   41,   41,  271,
   41,  273,  274,  275,  276,  277,  278,  266,    0,  256,
  257,  258,  259,  260,   59,   41,  266,   59,  265,  266,
  267,  268,   59,   59,  271,   59,  273,  274,  275,  276,
  277,    0,   59,  256,  257,  258,  259,  260,  278,  270,
  261,  262,  265,  266,  267,  268,  277,  278,  271,   59,
  273,  274,  275,  276,  277,  270,  277,  256,  257,  258,
  259,  260,  277,  278,   59,    0,  265,  266,  267,  268,
   44,  256,  271,    0,  273,  274,  275,  276,  277,  256,
  257,  258,  259,  260,    0,   59,    0,   41,  265,  266,
  267,  268,  277,  278,  271,    0,  273,  274,  275,  276,
  277,   41,   44,  256,  257,  258,  259,  260,    0,  242,
  114,  105,  265,  266,  267,  268,   41,   59,  271,   44,
  273,  274,  275,  276,  277,   41,  295,   43,   44,   45,
    0,  112,   40,   -1,   42,   43,   -1,   45,   -1,   47,
  256,   63,   -1,   59,   60,   -1,   62,   -1,   -1,   41,
   -1,   43,   44,   45,  256,  257,  258,   -1,  260,   -1,
   -1,  277,  278,  265,  266,  267,  268,   59,   60,  271,
   62,   41,   -1,   -1,   44,  277,  256,  257,  258,   44,
  260,   -1,   -1,   -1,   -1,  265,  266,  267,  268,   59,
   60,  271,   62,   40,   59,   -1,   -1,  277,   45,  256,
  257,  258,   41,  260,   -1,  257,   -1,  259,  265,  266,
  267,  268,   -1,  265,  271,  267,   -1,   41,   -1,  271,
  277,  143,  256,  257,  258,  277,  260,   41,   -1,   -1,
   44,  265,  266,  267,  268,   -1,   60,  271,   62,   -1,
   60,   41,   62,  277,   44,   59,  256,  257,  258,   -1,
  260,   41,   -1,   -1,   44,  265,  266,  267,  268,   59,
  256,  271,  258,   -1,  256,  257,  258,  277,  260,   59,
  266,   -1,  268,  265,  266,  267,  268,   -1,   -1,  271,
   -1,   -1,  256,   -1,   -1,  277,   -1,  256,  257,  258,
  212,  260,  214,  215,   -1,   -1,  265,  266,  267,  268,
   -1,   -1,  271,  277,   40,   -1,   42,   43,  277,   45,
   40,   47,   42,   43,  256,   45,   -1,   47,   -1,   40,
   -1,   42,   43,   59,   45,   40,   47,   42,   43,   -1,
   45,   -1,   47,   -1,   -1,  277,  261,  262,   59,   -1,
  256,  257,  258,  259,  260,   -1,   -1,   -1,  256,  265,
  266,  267,  268,   -1,   -1,  271,   -1,  273,  274,  275,
  276,  277,  270,   -1,  256,  257,  258,  259,  260,  277,
  278,   -1,   -1,  265,  266,  267,  268,   -1,   -1,  271,
   -1,  273,  274,  275,  276,  277,  256,  257,  258,  259,
  260,  256,   -1,   69,   -1,  265,  266,  267,  268,   -1,
   -1,  271,   -1,  273,  274,  275,  276,  277,   40,  256,
   42,   43,  277,   45,   40,   47,   42,   43,  257,   45,
  259,   47,   -1,  270,    2,  257,  265,   11,  267,   -1,
  277,  278,  271,  265,   -1,  267,   20,   -1,  277,  271,
   -1,   19,   -1,   21,   -1,  277,  122,  261,  262,  273,
  274,  275,  276,  273,  274,  275,  276,   -1,   36,  135,
   -1,  261,  262,   -1,   -1,   -1,   -1,   51,   -1,   53,
   -1,  261,  262,  256,  257,   -1,  259,  260,  261,  262,
  263,  264,  265,   -1,  267,  256,  269,   -1,  271,  260,
  261,  262,  263,  264,  277,   -1,   -1,  280,  269,  256,
  257,   85,  259,   -1,   -1,   -1,  277,   -1,  265,  280,
  267,   -1,   96,   -1,  271,   -1,  192,   -1,   -1,  103,
  277,  105,   -1,   63,  102,  257,  256,  259,  106,   -1,
  206,   71,   -1,  265,  270,  267,   76,   77,   78,  271,
  270,  277,  278,   -1,   -1,  277,   -1,  277,  278,  270,
  256,  257,   -1,   -1,  260,  270,  277,  278,   -1,  265,
   -1,  267,  277,  278,   -1,  271,   -1,   -1,  244,   -1,
  110,  277,  248,  113,  257,  159,  116,  260,   -1,   -1,
   -1,  165,  265,  161,  267,   -1,   -1,   -1,  271,  129,
   -1,  169,   -1,   -1,  277,   -1,  256,  257,  274,  259,
  260,  261,  262,  263,  264,  265,   -1,  267,   -1,  269,
   -1,  271,   -1,   -1,   -1,   -1,   -1,  277,   -1,  257,
  280,  259,   -1,  261,  262,  263,  264,  265,   -1,  267,
   -1,  269,   -1,  271,   -1,   -1,   -1,   -1,  270,  277,
   -1,   -1,  280,   -1,  270,  277,  278,  225,   -1,  227,
   -1,  277,  278,  257,   -1,  259,   -1,  261,  262,  263,
  264,  265,   -1,  267,   -1,  269,   -1,  271,   -1,   -1,
   -1,   -1,   -1,  277,   -1,  215,  280,   -1,   -1,   -1,
   -1,   -1,  259,  223,  261,  262,  263,  264,   -1,   -1,
   -1,  259,  269,  261,  262,  263,  264,   -1,  238,  239,
  277,  269,  242,  280,   -1,   -1,   -1,   -1,   -1,  277,
   -1,   -1,  280,   -1,   -1,   -1,   -1,   -1,  258,   -1,
  260,  261,  259,   -1,  261,  262,  263,  264,   -1,   -1,
   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,
  277,  269,   -1,  280,   -1,   -1,   -1,   -1,   -1,  277,
   -1,  259,  280,  261,  262,  263,  264,   -1,   -1,   -1,
  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,  277,
  269,   -1,  280,  260,  261,  262,  263,  264,  277,   -1,
   -1,  280,  269,  260,  261,  262,  263,  264,  257,   -1,
  277,  260,  269,  280,   -1,   -1,  265,   -1,  267,   -1,
  277,  257,  271,  280,  260,   -1,   -1,   -1,  277,  265,
  257,  267,   -1,  260,   -1,  271,   -1,   -1,  265,  257,
  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,
  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,
  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,
   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,
  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,
   -1,   -1,  265,   -1,  267,  277,   -1,   -1,  271,   -1,
   -1,   -1,   -1,   -1,  277,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=281;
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
"POUT","ASSIG","DIST","EQUAL","LTE","GTE","ID","CTE","CHAIN","EXTENDS","UMINUS",
};
final static String yyrule[] = {
"$accept : program",
"program : ID declarative_sentences BEGIN exe_sentences END ';'",
"program : error declarative_sentences BEGIN exe_sentences END ';'",
"program : error declarative_sentences BEGIN exe_sentences END",
"program : ID declarative_sentences exe_sentences END ';'",
"program : ID declarative_sentences exe_sentences END",
"program : ID declarative_sentences BEGIN exe_sentences",
"program : ID declarative_sentences BEGIN exe_sentences END",
"program : ID declarative_sentences BEGIN exe_sentences END error",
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
"func_declaration : func_header declarative_sentences BEGIN exe_sentences END",
"func_declaration : FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : func_name '(' ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : func_name formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : func_name '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END",
"func_declaration : func_header declarative_sentences exe_sentences END",
"func_declaration : func_header declarative_sentences BEGIN exe_sentences error",
"func_header : func_name '(' formal_parameters ')'",
"func_name : type FUNCTION ID",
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
"class_declaration : class_header declarative_sentences END",
"class_declaration : CLASS BEGIN declarative_sentences END",
"class_declaration : CLASS ID error ';' declarative_sentences END",
"class_declaration : class_header declarative_sentences error",
"class_header : CLASS ID BEGIN",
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
"factor : '-' CTE",
"factor : ID '.' ID",
"factor : ID '.' ID '(' real_parameters ')' parameters_order",
"factor : ID '(' real_parameters ')' parameters_order",
"factor : inline_assig",
"factor : ID '[' index ']'",
"factor : TOUS '(' expression ')'",
"factor : '(' expression ')'",
"factor : ID ASSIG ID",
"factor : ID ASSIG CTE",
"factor : ID ASSIG '-' CTE",
"factor : ID '[' ']'",
"factor : ID '[' error ']'",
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

//#line 766 "src/gramatica.y"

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

public Parser(Lexer lexer) {
    this.lexer = lexer;
}

private int yylex() {
    int token = lexer.yylex();
    this.yylval = lexer.getYYLVal();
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
        int line = getLineToken(symbolObj);
        System.out.println(structureName + ", en linea " + line + ". \n");
    }
    currentSentenceHasError = false;
}


/* =========================================================================
 * SECCIÓN B: SEMÁNTICA DE CLASES, HERENCIA Y OBJETOS (Temas 25, 29, 30)
 * ========================================================================= */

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
            SymbolTableEntry parentEntry = SymbolTable.checkScope(parentName, scope);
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

// Valida un acceso por nombre a un atributo de instancia (ID.ID) buscando en la clase y su jerarquia EXTENDS
private Node attributeAccess(Token objToken, Token attrToken) {
    SymbolTableEntry objEntry = SymbolTable.checkScope(objToken.getLexeme(), scope);
    if (objEntry == null) {
        objEntry = SymbolTable.getEntry(objToken.getLexeme());
    } else {
        SymbolTable.releaseRawEntry(objToken.getLexeme());
        objEntry.incrementRef();
    }
    // Obtenemos la entrada de la clase a partir del tipo del objeto
    SymbolTableEntry classEntry = null;
    if (objEntry != null) {
        classEntry = SymbolTable.getEntry(objEntry.getType());
    }

    // Verificamos que el identificador izquierdo sea una instancia de una clase declarada
    if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
        reportSemanticError(objToken, "'" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
        return null;
    }

    // Buscamos el atributo en la clase propia o en las clases heredadas según el orden de EXTENDS
    SymbolTableEntry attrEntry = SymbolTable.findAttribute(classEntry, attrToken.getLexeme());
    if (attrEntry == null) {
        reportSemanticError(attrToken, "El atributo '" + attrToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
        return null;
    }

    Node left = new Leaf(objEntry);
    Node right = new Leaf(attrEntry);
    Node accessNode = new Operation(".", left, right);
    accessNode.setType(attrEntry.getType()); // el tipo del acceso es el del atributo
    return accessNode;
}

// TEMA 29: valida un acceso posicional ID[index] (tanto de lectura como de asignacion) y arma el nodo del AST.
// Chequeos: el objeto es una instancia de clase declarada, el indice es entero y determinable en compilacion,
// y esta dentro del rango [0, N-1] de atributos de la clase (propios + heredados).
// Devuelve Operation("[]", objeto, indice) con el tipo del atributo accedido; ante un error informa y devuelve null.
private Node positionalAccess(Token objToken, Token indexToken) {
    // 1) El objeto debe estar declarado y ser visible
    SymbolTableEntry objEntry = SymbolTable.checkScope(objToken.getLexeme(), scope);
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
    SymbolTableEntry indexEntry = SymbolTable.checkScope(indexToken.getLexeme(), scope);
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
        SymbolTableEntry classEntry = SymbolTable.checkScope(typeName, scope);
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
        SymbolTableEntry classEntry = SymbolTable.checkScope(typeName, scope);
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

// Cierra la funcion que se estaba declarando: la saca de la pila y vuelve al ambito que la contiene
private void closeFunction() {
    if (!functionStack.isEmpty()) {
        functionStack.pop();
    }
    scope.exitScope();
}

// Resuelve y valida una invocacion directa a funcion o metodo propio/heredado: ID(real_parameters) parameters_order
private Node invokeFunction(Token funcToken, ArrayNode realArgs, ArrayToken orderTokens) {
    SymbolTableEntry funcEntry = SymbolTable.checkScope(funcToken.getLexeme(), scope);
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
    SymbolTableEntry objEntry = SymbolTable.checkScope(objToken.getLexeme(), scope);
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
    if (type == DataType.USHORTINT) {
        return expression;
    } else {
        if (type == DataType.DOUBLEF) {
            Node convertedNode = new UnaryOp("TOUS","USHORTINT", expression);
            return convertedNode;
        } else {
            reportSemanticError(opToken, "Tipo incompatible dentro de la conversion TOUS().");
            return expression;
        }
    }
}

// Si la variastaticValueble es COMPTIME, calculamos y guardamos su valor estático
private void calculateStaticValue(Token idToken, SymbolTableEntry entry, DataType resultType, Node right){
    if (resultType != DataType.ERROR) {
        Number staticValue = StaticEvaluator.evaluate(right);
        if (staticValue != null) {
            entry.setValue(staticValue);
        } else {
            reportSemanticError(idToken, "La expresión asignada a la variable COMPTIME '" + idToken.getLexeme() + "' no puede determinarse en tiempo de compilación.");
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
    String errorMsg = String.format("[ERROR SEMÁNTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg);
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
//#line 1686 "Parser.java"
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
case 1:
//#line 68 "src/gramatica.y"
{   
                                                                        Token programToken = (Token) val_peek(5).obj;
                                                                        String programName = programToken.getLexeme();
                                                                        SymbolTableEntry entry = SymbolTable.getEntry(programName);
                                                                        entry.setType("ID");
                                                                        entry.setUse("nombre de programa");
                                                                        
                                                                        /*tomamos el exe_sentences que es el cuerpo inicial del programa*/
                                                                        this.rootAST = NodeCast(val_peek(2).obj);

                                                                    }
break;
case 2:
//#line 81 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el nombre del programa.");}
break;
case 3:
//#line 82 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el nombre del programa.");}
break;
case 4:
//#line 83 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta del delimitador 'BEGIN'.");}
break;
case 5:
//#line 84 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'BEGIN'.");}
break;
case 6:
//#line 85 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'END'.");}
break;
case 7:
//#line 86 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta de ';' luego de la palabra 'END'.");}
break;
case 8:
//#line 87 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj,"Sentencias definidas fuera del bloque de programa");  yyerrflag = 0; }
break;
case 11:
//#line 101 "src/gramatica.y"
{   
                                                            Token typeToken = (Token) val_peek(2).obj;
                                                            String typeName = typeToken.getLexeme();
                                                            
                                                            /* Validacion de tipo del usuario (clases): Si es que no es primitivo, DEBE estar declarado y visible como clase en el ambito actual*/
                                                            boolean isPrimitive = typeName.equals("USHORTINT") || typeName.equals("DOUBLEF");
                                                            if (!isPrimitive) {
                                                                SymbolTableEntry classEntry = SymbolTable.checkScope(typeName, scope);
                                                                SymbolTable.releaseRawEntry(typeName);
                                                                if (classEntry == null || !"nombre de clase".equals(classEntry.getUse())) {
                                                                    reportSemanticError(val_peek(2).obj, "El tipo '" + typeName + "' no es un tipo válido o no está declarado.");
                                                                    break;
                                                                }
                                                                classEntry.incrementRef();
                                                                typeName = classEntry.getLexeme();
                                                            }

                                                            ArraySymbolTableEntry varList = (ArraySymbolTableEntry) val_peek(1).obj;
                                                            for (SymbolTableEntry originalEntry : varList) {
                                                                
                                                                String originalName = originalEntry.getLexeme();
                                                            
                                                                if (originalEntry.getType() != null || scope.isLocal(originalName)) { 
                                                                    registerSemanticError("La variable '" + originalName + "' ya ha sido declarada anteriormente."); 
                                                                } else { 
                                                                    String ScopeName = scope.mangling(originalName);
                                                                    
                                                                    SymbolTableEntry scopedEntry = new SymbolTableEntry(ScopeName, typeName);
                                                                    scopedEntry.setUse("variable");
                                                                    
                                                                    SymbolTable.putEntry(ScopeName, scopedEntry);
                                                                    SymbolTable.releaseRawEntry(originalName);

                                                                    /* Si la declaracion esta directamente dentro de una clase (no dentro de un metodo), es un atributo de esa clase*/
                                                                    if (currentClass != null && functionStack.isEmpty()) {
                                                                        ((ArraySymbolTableEntry) currentClass.getClassAttributes()).add(scopedEntry);
                                                                    }

                                                                }
                                                            }
                                                            printValidStructure(val_peek(2).obj, "Declaracion de variable/s"); 
                                                        }
break;
case 12:
//#line 143 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(2).obj;
                                                            String typeName = typeToken.getLexeme();

                                                            ArraySymbolTableEntry varList = (ArraySymbolTableEntry) val_peek(1).obj;
                                                            for (SymbolTableEntry originalEntry : varList) {
                                                                
                                                                String originalName = originalEntry.getLexeme();
                                                            
                                                                if (originalEntry.getType() != null || scope.isLocal(originalName)) { 
                                                                    registerSemanticError("La variable '" + originalName + "' ya ha sido declarada anteriormente."); 
                                                                } else { 
                                                                    String ScopeName = scope.mangling(originalName);
                                                                    
                                                                    SymbolTableEntry scopedEntry = new SymbolTableEntry(ScopeName, typeName);
                                                                    scopedEntry.setUse("COMPTIME");
                                                                    
                                                                    SymbolTable.putEntry(ScopeName, scopedEntry);
                                                                    SymbolTable.releaseRawEntry(originalName);

                                                                    /* Si la declaracion esta directamente dentro de una clase (no dentro de un metodo), es un atributo de esa clase*/
                                                                    if (currentClass != null && functionStack.isEmpty()) {
                                                                        ((ArraySymbolTableEntry) currentClass.getClassAttributes()).add(scopedEntry);
                                                                    }
                                                                }
                                                            }
                                                            printValidStructure(val_peek(3).obj, "Declaracion de variable en tiempo de compilacion"); 
                                                            }
break;
case 13:
//#line 171 "src/gramatica.y"
{
                                                            registerInheritance((Token) val_peek(2).obj, (ArraySymbolTableEntry) val_peek(1).obj);
                                                            printValidStructure(val_peek(2).obj, "Declaracion de herencia (EXTENDS)");
                                                        }
break;
case 14:
//#line 175 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de funcion"); }
break;
case 15:
//#line 176 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de clase"); }
break;
case 16:
//#line 178 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
break;
case 17:
//#line 179 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
break;
case 18:
//#line 180 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de tipo en la declaracion de variables en tiempo de compilacion (COMPTIME).");}
break;
case 19:
//#line 181 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de tipo y variables en sentencia COMPTIME.");}
break;
case 20:
//#line 182 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
break;
case 21:
//#line 183 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia EXTENDS."); yyerrflag = 0; }
break;
case 22:
//#line 184 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
break;
case 23:
//#line 185 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la clase.");}
break;
case 28:
//#line 199 "src/gramatica.y"
{
                                                            ArraySymbolTableEntry list = (ArraySymbolTableEntry) val_peek(2).obj;
                                                            
                                                            Token idTok = (Token) val_peek(0).obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 29:
//#line 208 "src/gramatica.y"
{
                                                            ArraySymbolTableEntry list = new ArraySymbolTableEntry();
                                                            
                                                            Token idTok = (Token) val_peek(0).obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(idTok.getLexeme());
                                                            list.add(entry);
                                                            
                                                            yyval = new ParserVal(list);
                                                        
                                                        }
break;
case 30:
//#line 219 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en la declaracion de variables.");}
break;
case 31:
//#line 229 "src/gramatica.y"
{
                                                            finishFunction(NodeCast(val_peek(1).obj));
                                                            yyval = val_peek(4);
                                                        }
break;
case 32:
//#line 234 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el tipo de la funcion.");}
break;
case 33:
//#line 235 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el nombre de la funcion.");}
break;
case 34:
//#line 236 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de parametros formales en la declaracion de la funcion."); closeFunction(); }
break;
case 35:
//#line 237 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en los parametros de la funcion."); closeFunction(); }
break;
case 36:
//#line 238 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta el ')' en los parametros de la funcion."); closeFunction(); }
break;
case 37:
//#line 239 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'BEGIN' de la funcion."); closeFunction(); }
break;
case 38:
//#line 240 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; closeFunction(); }
break;
case 39:
//#line 245 "src/gramatica.y"
{
                                                            /* Registra en la TS la lista ORDENADA de parametros formales (cada entrada tiene su nombre y su tipo).*/
                                                            /* Se guarda aca (y no al final del END) para que una llamada recursiva dentro del cuerpo ya conozca los parametros.*/
                                                            SymbolTableEntry funcEntry = functionStack.peek();
                                                            if (val_peek(1).obj instanceof List) {
                                                                funcEntry.setParameters(val_peek(1).obj);
                                                            }
                                                            yyval = val_peek(3);
                                                        }
break;
case 40:
//#line 258 "src/gramatica.y"
{
                                                            yyval = openFunction((Token) val_peek(2).obj, (Token) val_peek(0).obj);
                                                        }
break;
case 41:
//#line 264 "src/gramatica.y"
{
                                                            ArraySymbolTableEntry list = (ArraySymbolTableEntry) val_peek(2).obj;
                                                            if (list != null && val_peek(0).obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) val_peek(0).obj);
                                                            }
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 42:
//#line 271 "src/gramatica.y"
{
                                                            ArraySymbolTableEntry list = new ArraySymbolTableEntry();
                                                            if (val_peek(0).obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) val_peek(0).obj);
                                                            }
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 43:
//#line 279 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros formales de la funcion");}
break;
case 44:
//#line 280 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Parametros formales mal declarados.");  yyerrflag = 0; }
break;
case 45:
//#line 284 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(1).obj;
                                                            Token idToken = (Token) val_peek(0).obj;
                                                            yyval = new ParserVal(registerParameter(typeToken, idToken));
                                                        }
break;
case 46:
//#line 289 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(1).obj;
                                                            Token idToken = (Token) val_peek(0).obj;
                                                            yyval = new ParserVal(registerParameter(typeToken, idToken));
                                                        }
break;
case 47:
//#line 295 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de nombre de parametro formal en declaracion de funcion."); }
break;
case 48:
//#line 296 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de tipo de parametro formal en declaracion de funcion."); }
break;
case 49:
//#line 300 "src/gramatica.y"
{ yyval = val_peek(0); }
break;
case 50:
//#line 301 "src/gramatica.y"
{ yyval = new ParserVal(new ArrayNode()); }
break;
case 51:
//#line 305 "src/gramatica.y"
{
                                                            ArrayNode list = (ArrayNode) val_peek(2).obj;
                                                            if (list != null) {
                                                                list.add(NodeCast(val_peek(0).obj));
                                                            }
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 52:
//#line 312 "src/gramatica.y"
{
                                                            ArrayNode list = new ArrayNode();
                                                            list.add(NodeCast(val_peek(0).obj));
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 53:
//#line 318 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros reales."); yyval = val_peek(2); }
break;
case 54:
//#line 327 "src/gramatica.y"
{
                                                            Block block_exe = (Block) val_peek(1).obj;
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 55:
//#line 335 "src/gramatica.y"
{
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 56:
//#line 346 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Asignacion"); }
break;
case 57:
//#line 347 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Estructura de control"); }
break;
case 58:
//#line 348 "src/gramatica.y"
{
                                                            yyval = new ParserVal(buildPout((Token) val_peek(4).obj, NodeCast(val_peek(2).obj)));
                                                            printValidStructure(val_peek(4).obj, "Print Out");
                                                        }
break;
case 59:
//#line 352 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Sentencia de retorno"); }
break;
case 60:
//#line 354 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' al final de la estructura de control.");}
break;
case 61:
//#line 355 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 62:
//#line 356 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta argumento en sentencia pout.");}
break;
case 63:
//#line 360 "src/gramatica.y"
{
                                                            Token t = (Token) val_peek(0).obj;
                                                            SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                            yyval = new ParserVal(new Leaf(entry));
                                                        }
break;
case 64:
//#line 365 "src/gramatica.y"
{ yyval = val_peek(0); }
break;
case 65:
//#line 369 "src/gramatica.y"
{
                                                            yyval = new ParserVal(buildReturn((Token) val_peek(4).obj, NodeCast(val_peek(2).obj)));
                                                        }
break;
case 66:
//#line 373 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 67:
//#line 374 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion de retorno en sentencia RET.");}
break;
case 68:
//#line 383 "src/gramatica.y"
{ currentClass = null; scope.exitScope(); yyval = val_peek(2); }
break;
case 69:
//#line 385 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta el nombre de la clase.");}
break;
case 70:
//#line 386 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta del delimitador 'BEGIN' de la clase.");}
break;
case 71:
//#line 387 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta del delimitador 'END' de la clase.");  yyerrflag = 0; currentClass = null; scope.exitScope(); }
break;
case 72:
//#line 391 "src/gramatica.y"
{
                                                            yyval = openClass((Token) val_peek(1).obj);
                                                        }
break;
case 75:
//#line 407 "src/gramatica.y"
{
                                                                                        Token idToken = (Token) val_peek(3).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.checkScope(idToken.getLexeme(), scope);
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
                                                                                        Node right = NodeCast(val_peek(1).obj);

                                                                                        DataType resultType = checkTypes(val_peek(2).obj,left,right);

                                                                                        /* TEMA 22: Si la variable es COMPTIME, calculamos y guardamos su valor estático */
                                                                                        if (entry != null && "COMPTIME".equals(entry.getUse())) {
                                                                                            calculateStaticValue(idToken, entry, resultType, right);
                                                                                        }

                                                                                        /* TEMA 25: Chequeo de asignacion cuando interviene una clase o instancia de clase*/
                                                                                        checkClassAssignment(idToken, entry, left, right);

                                                                                        Node assignNode = new Operation(":=", left, right);
                                                                                        assignNode.setType(left.getType());
                                                                                        yyval = new ParserVal(assignNode);
                                                                                    }
break;
case 76:
//#line 441 "src/gramatica.y"
{
                                                                                        Token objToken = (Token) val_peek(6).obj;
                                                                                        Token indexToken = (Token) val_peek(4).obj;

                                                                                        Node left = positionalAccess(objToken, indexToken);
                                                                                        Node right = NodeCast(val_peek(1).obj);

                                                                                        yyval = new ParserVal(new Operation("=", left, right));
                                                                                    }
break;
case 77:
//#line 451 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la asignacion.");}
break;
case 78:
//#line 452 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 79:
//#line 453 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 80:
//#line 454 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de ';' al final de la asignacion.");}
break;
case 81:
//#line 455 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 82:
//#line 456 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Se encontro un ':=' donde deberia haber un '='.");}
break;
case 83:
//#line 457 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el indice en el acceso posicional a atributo.");}
break;
case 84:
//#line 458 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 85:
//#line 459 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Se encontro un '=' donde deberia haber un ':='.");}
break;
case 86:
//#line 460 "src/gramatica.y"
{ reportMissingOpOrStructError(val_peek(1).obj); }
break;
case 88:
//#line 474 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);
                                                                                        
                                                                                        checkTypes(val_peek(1).obj,left,right);

                                                                                        yyval = new ParserVal(new Operation("+", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 89:
//#line 482 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                        checkTypes(val_peek(1).obj,left,right);

                                                                                        yyval = new ParserVal(new Operation("-", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 90:
//#line 490 "src/gramatica.y"
{ 
                                                                                    yyval = val_peek(0); /* propagacion del ast, es como pasar el puntero */
                                                                                    }
break;
case 91:
//#line 494 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '+'"); }
break;
case 92:
//#line 495 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Operador '+' duplicado o falta de operando entre operadores."); }
break;
case 93:
//#line 496 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de operando entre los operadores '-' y '+'."); }
break;
case 94:
//#line 497 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
break;
case 95:
//#line 498 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
break;
case 96:
//#line 502 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                        checkTypes(val_peek(1).obj,left,right);

                                                                                        yyval = new ParserVal(new Operation("*", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 97:
//#line 510 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                        checkTypes(val_peek(1).obj,left,right);

                                                                                        yyval = new ParserVal(new Operation("/", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));                                                                                    }
break;
case 98:
//#line 517 "src/gramatica.y"
{ 
                                                                                    yyval = val_peek(0); 
                                                                                    }
break;
case 99:
//#line 521 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '*'"); }
break;
case 100:
//#line 522 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '/'"); }
break;
case 101:
//#line 523 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
break;
case 102:
//#line 524 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
break;
case 103:
//#line 525 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de operador en la expresion."); }
break;
case 104:
//#line 530 "src/gramatica.y"
{
                                                                                        Token t = (Token) val_peek(0).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.checkScope(t.getLexeme(), scope);
                                                                                        if (entry == null) {
                                                                                            entry = SymbolTable.getEntry(t.getLexeme());
                                                                                            reportSemanticError(t, "La variable '" + t.getLexeme() + "' no fue declarada o no es visible en este ambito.");
                                                                                        } else {
                                                                                            SymbolTable.releaseRawEntry(t.getLexeme());
                                                                                            entry.incrementRef();
                                                                                        }
                                                                                        /* TEMA 22: Sustitución de variable COMPTIME por nodo constante con su valor computado*/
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
                                                                                                yyval = new ParserVal(new Leaf(constEntry));
                                                                                            } else {
                                                                                                reportSemanticError(t, "La variable COMPTIME '" + t.getLexeme() + "' no posee un valor constante computado.");
                                                                                                yyval = new ParserVal(new Leaf(entry));
                                                                                            }
                                                                                        } else {
                                                                                            yyval = new ParserVal(new Leaf(entry));
                                                                                        }
                                                                                    }
break;
case 105:
//#line 562 "src/gramatica.y"
{
                                                                                        Token t = (Token) val_peek(0).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        yyval = new ParserVal(new Leaf(entry));
                                                                                    }
break;
case 106:
//#line 567 "src/gramatica.y"
{ 
                                                                                        ParserVal token = negativeRangeCheck((Token) val_peek(0).obj); /*hacer el chequeo*/
                                                                                        Token negativeToken = (Token) token.obj;

                                                                                        SymbolTableEntry entry = SymbolTable.getEntry(negativeToken.getLexeme());

                                                                                        yyval = new ParserVal(new Leaf(entry));
                                                                                    }
break;
case 107:
//#line 575 "src/gramatica.y"
{
                                                                                        yyval = new ParserVal(attributeAccess((Token) val_peek(2).obj, (Token) val_peek(0).obj));
                                                                                    }
break;
case 108:
//#line 578 "src/gramatica.y"
{
                                                                                        yyval = new ParserVal(invokeMethod((Token) val_peek(6).obj, (Token) val_peek(4).obj, (ArrayNode) val_peek(2).obj, (ArrayToken) val_peek(0).obj));
                                                                                    }
break;
case 109:
//#line 581 "src/gramatica.y"
{
                                                                                        yyval = new ParserVal(invokeFunction((Token) val_peek(4).obj, (ArrayNode) val_peek(2).obj, (ArrayToken) val_peek(0).obj));
                                                                                    }
break;
case 110:
//#line 584 "src/gramatica.y"
{   
                                                                                        int line = getLineToken(val_peek(0).obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");
                                                                                        }
break;
case 111:
//#line 588 "src/gramatica.y"
{
                                                                                        Token objToken = (Token) val_peek(3).obj;
                                                                                        Token indexToken = (Token) val_peek(1).obj;
                                                                                        yyval = new ParserVal(positionalAccess(objToken, indexToken));
                                                                                    }
break;
case 112:
//#line 593 "src/gramatica.y"
{
                                                                                        Node expression = NodeCast(val_peek(1).obj);
                                                                                        yyval = new ParserVal(checkConversion(val_peek(3).obj,expression));
                                                                                    }
break;
case 113:
//#line 599 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " No se permite el anidamiento de expresiones con parentesis."); }
break;
case 114:
//#line 601 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 115:
//#line 602 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 116:
//#line 603 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 117:
//#line 605 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta el indice en el acceso posicional a atributo."); }
break;
case 118:
//#line 606 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 119:
//#line 608 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta de expresion dentro de TOUS()."); }
break;
case 120:
//#line 609 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " No se cerro el parentesis de TOUS.");  yyerrflag = 0; }
break;
case 121:
//#line 613 "src/gramatica.y"
{
                                                                                        Token tokenLeft = (Token) val_peek(2).obj;
                                                                                        Token tokenRight = (Token) val_peek(0).obj;

                                                                                        Leaf left = new Leaf(SymbolTable.resolveScopedEntry(tokenLeft,scope));
                                                                                        Leaf right = new Leaf(SymbolTable.resolveScopedEntry(tokenRight,scope));

                                                                                        checkTypes(val_peek(1).obj,left,right);
                                                                                        yyval = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 122:
//#line 623 "src/gramatica.y"
{

                                                                                        Token tokenLeft = (Token) val_peek(2).obj;
                                                                                        Token tokenRight = (Token) val_peek(0).obj;

                                                                                        Leaf left = new Leaf(SymbolTable.resolveScopedEntry(tokenLeft,scope));
                                                                                        Leaf right = new Leaf(SymbolTable.getEntry(tokenRight.getLexeme()));

                                                                                        checkTypes(val_peek(1).obj,left,right);
                                                                                        yyval = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 123:
//#line 634 "src/gramatica.y"
{
                                                                                        Token tokenLeft = (Token) val_peek(3).obj;

                                                                                        ParserVal tokenRight = negativeRangeCheck((Token) val_peek(0).obj);
                                                                                        Token negativeToken = (Token) tokenRight.obj;

                                                                                        Leaf left = new Leaf(SymbolTable.resolveScopedEntry(tokenLeft,scope));
                                                                                        Leaf right = new Leaf(SymbolTable.getEntry(negativeToken.getLexeme()));

                                                                                        yyval = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 124:
//#line 645 "src/gramatica.y"
{
                                                                                        Token tokenLeft = (Token) val_peek(2).obj;
                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                        Leaf left = new Leaf(SymbolTable.resolveScopedEntry(tokenLeft,scope));

                                                                                        checkTypes(val_peek(1).obj,left,right);
                                                                                        yyval = new ParserVal(new Operation("Asignacion en expresion", CompatibilityMatrix.getArithmeticType(left,right).name(), left, right));
                                                                                    }
break;
case 125:
//#line 657 "src/gramatica.y"
{ yyval = val_peek(1); }
break;
case 126:
//#line 658 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); yyval = new ParserVal(null); }
break;
case 127:
//#line 659 "src/gramatica.y"
{ yyval = new ParserVal(null); }
break;
case 128:
//#line 663 "src/gramatica.y"
{
                                     ArrayToken list = new ArrayToken();
                                     list.add((Token) val_peek(0).obj);
                                     yyval = new ParserVal(list);
                                 }
break;
case 129:
//#line 668 "src/gramatica.y"
{
                                     ArrayToken list = (ArrayToken) val_peek(2).obj;
                                     if (list != null) {
                                         list.add((Token) val_peek(0).obj);
                                     }
                                     yyval = new ParserVal(list);
                                 }
break;
case 130:
//#line 675 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); yyval = new ParserVal(null); }
break;
case 131:
//#line 684 "src/gramatica.y"
{    
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast (val_peek(3).obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast(val_peek(1).obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, null);
                                                                                                        yyval = new ParserVal(new Operation("IF", condition, body));

                                                                                                        printValidStructure(val_peek(5).obj, "Sentencia IF");
                                                                                                    }
break;
case 132:
//#line 692 "src/gramatica.y"
{   Node condition = new UnaryOp("condicion", NodeCast (val_peek(5).obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast(val_peek(3).obj));
                                                                                                        Node blockElse = new UnaryOp("else", NodeCast(val_peek(1).obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, blockElse);
                                                                                                        yyval = new ParserVal(new Operation("IF", condition, body));
                                                                                                        
                                                                                                        printValidStructure(val_peek(7).obj, "Sentencia IF-ELSE"); 
                                                                                                    }
break;
case 133:
//#line 700 "src/gramatica.y"
{   
                                                                                                        Node body = new UnaryOp("cuerpo", NodeCast(val_peek(4).obj));
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast(val_peek(1).obj));
                                                                                                        yyval = new ParserVal(new Operation("REPEAT_WHILE", body, condition));

                                                                                                        printValidStructure(val_peek(5).obj, "Sentencia REPEAT-WHILE"); 
                           
                                                                                                    }
break;
case 134:
//#line 709 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 135:
//#line 710 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 136:
//#line 711 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 137:
//#line 712 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de 'END_IF'.");}
break;
case 138:
//#line 714 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en la condicion.");}
break;
case 139:
//#line 715 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el ')' en la condicion.");}
break;
case 140:
//#line 716 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 141:
//#line 717 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de 'END_IF'.");}
break;
case 142:
//#line 719 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 143:
//#line 720 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 144:
//#line 721 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 145:
//#line 722 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta la palabra 'WHILE' en la estructura de control.");}
break;
case 146:
//#line 723 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
break;
case 147:
//#line 727 "src/gramatica.y"
{   
                                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                                        Token comparatorToken = (Token) val_peek(1).obj;

                                                                                                        checkConditionTypes(val_peek(1).obj,left,right);

                                                                                                        yyval = new ParserVal(new Operation(comparatorToken.getLexeme(), left, right));

                                                                                                        printValidStructure(val_peek(2).obj, "Condicion"); }
break;
case 154:
//#line 750 "src/gramatica.y"
{
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 155:
//#line 758 "src/gramatica.y"
{
                                                            yyval = val_peek(2); /*pasar al de exe_sentences (puntero)*/
                                                        }
break;
case 156:
//#line 762 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
break;
//#line 2780 "Parser.java"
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
