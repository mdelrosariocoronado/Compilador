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
import ast.*;
import semantic.*;
//#line 26 "Parser.java"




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
    7,    7,    7,    7,    7,    7,    7,    7,    9,    9,
    9,    9,   10,   10,   10,   10,   11,   11,   12,   12,
   12,    2,    2,   14,   14,   14,   14,   14,   14,   14,
   17,   17,   18,   18,   18,    8,    8,    8,    8,   19,
   20,   20,   15,   15,   15,   15,   15,   15,   15,   15,
   15,   15,   15,   15,   13,   21,   21,   21,   21,   21,
   21,   21,   21,   22,   22,   22,   22,   22,   22,   22,
   22,   23,   23,   23,   23,   23,   23,   23,   23,   23,
   23,   23,   23,   23,   23,   23,   23,   23,   25,   25,
   25,   25,   24,   24,   24,   26,   26,   26,   16,   16,
   16,   16,   16,   16,   16,   16,   16,   16,   16,   16,
   16,   16,   16,   16,   27,   29,   29,   29,   29,   29,
   29,   28,   28,   28,
};
final static short yylen[] = {                            2,
    6,    6,    5,    5,    4,    4,    5,    6,    2,    0,
    3,    4,    3,    2,    2,    3,    4,    3,    2,    2,
    3,    1,    1,    1,    1,    1,    1,    3,    1,    2,
   10,    9,    9,    9,    9,   10,    9,   10,    3,    1,
    3,    1,    2,    2,    1,    1,    1,    0,    3,    1,
    3,    2,    1,    1,    2,    5,    1,    1,    4,    4,
    1,    1,    5,    4,    4,    3,    4,    6,    3,    3,
    1,    1,    4,    7,    3,    3,    4,    6,    6,    7,
    6,    7,    4,    2,    1,    3,    3,    1,    2,    4,
    4,    3,    3,    3,    3,    1,    2,    2,    3,    3,
    2,    1,    1,    2,    3,    4,    3,    4,    5,    7,
    3,    1,    3,    3,    4,    4,    3,    4,    3,    3,
    4,    3,    3,    2,    0,    1,    3,    2,    6,    8,
    6,    5,    5,    4,    7,    7,    7,    6,    9,    5,
    5,    4,    6,    6,    3,    1,    1,    1,    1,    1,
    1,    1,    4,    3,
};
final static short yydefred[] = {                         0,
   10,   10,    0,    0,    0,    0,   24,   25,    0,    0,
    0,   27,    0,    9,    0,   26,    0,    0,   10,    0,
    0,    0,    0,    0,    0,    0,   53,   54,    0,   57,
    0,    0,    0,   10,    0,   29,   19,    0,    0,   20,
    0,    0,    0,   14,   15,    0,    0,    0,  103,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  112,    0,
    0,    0,    0,    0,  152,    0,    0,    0,    0,   84,
    0,    0,   52,   55,    0,    0,    0,    0,   70,   30,
   18,    0,    0,   21,   13,    0,    0,   16,   11,   69,
   66,    0,    0,    0,    0,    0,    0,    0,    0,  104,
   97,   98,    0,    0,  146,  147,  148,  149,  150,  151,
    0,    0,    0,    0,    0,  101,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   61,    0,   62,    0,    0,
   76,    0,    0,    0,   71,   72,    0,    0,    4,    2,
   42,    0,    0,    0,   40,   67,   10,   28,   17,   12,
    0,    0,    0,  117,    0,  113,  114,    0,    0,  120,
    0,  122,    0,    0,   50,    0,  107,    0,    0,    0,
  111,    0,    0,  145,   92,    0,    0,   93,    0,    0,
   99,   94,  100,   95,    0,    0,  134,    8,    1,   65,
    0,    0,    0,    0,    0,    0,   60,    0,   77,   73,
   83,    0,    0,    0,   44,   43,    0,   10,    0,    0,
   10,    0,   10,   10,  118,  116,  115,  121,    0,    0,
    0,  108,  106,    0,    0,    0,  133,    0,    0,    0,
  132,    0,   63,    0,  153,    0,    0,  140,   56,    0,
    0,    0,    0,   39,    0,   41,   68,    0,   10,   10,
    0,    0,    0,  109,   51,   49,    0,    0,    0,  129,
    0,    0,  138,  144,  143,  131,    0,   81,    0,   79,
    0,    0,    0,    0,    0,    0,    0,  126,  124,    0,
    0,  135,    0,  137,  136,   82,   80,   74,    0,    0,
    0,    0,    0,    0,    0,  128,    0,  123,  110,    0,
  130,   32,   34,    0,    0,   37,   35,   33,  127,  139,
   36,   38,   31,
};
final static short yydgoto[] = {                          3,
    4,   26,   14,   15,   38,   16,   17,   18,  144,  145,
  163,  164,   55,   27,   28,   29,  129,   30,   19,  138,
   56,   57,   58,  254,   59,  280,   60,   66,  111,
};
final static short yysindex[] = {                      -215,
    0,    0,    0,  631,  743,  995,    0,    0, -264, -217,
  216,    0,  -54,    0, -204,    0,  -23,  -19,    0,  621,
  995,   29,  765,   55,    9,  896,    0,    0,   38,    0,
    9,  909,   73,    0, -124,    0,    0,   -9, -162,    0,
   -5,  -38,   39,    0,    0,  718,   79,  128,    0,   45,
 -141,  559,  559,  627,  611,   20,   25, -140,    0,  576,
  918,    6, -127,  995,    0, -182,  -21,  193,  627,    0,
  -85,   89,    0,    0,   93, -144,  870,   94,    0,    0,
    0, -123,   90,    0,    0,    3, -144,    0,    0,    0,
    0,  454,   19,   91,  627,  278, -113,  627,   25,    0,
    0,    0,  598,  583,    0,    0,    0,    0,    0,    0,
  627,  -15,  477,  100,  549,    0,  925, -136,   50,  107,
  146,  148,  934,  150,  748,    0,  132,    0,  154,  -58,
    0,  137,  138,  109,    0,    0,  143,  115,    0,    0,
    0,  -77,  -68,  431,    0,    0,    0,    0,    0,    0,
  124,  594,  596,    0,  -29,    0,    0,  -67,  152,    0,
  -53,    0,  201,  -40,    0,  141,    0,  153,  210,  219,
    0,  925, -116,    0,    0,   45,   25,    0,   45,   25,
    0,    0,    0,    0, -111,  925,    0,    0,    0,    0,
  202,  627,  228,  627,  627,  257,    0,  244,    0,    0,
    0,  252,  627,  -24,    0,    0, -206,    0,   37,  882,
    0,  -30,    0,    0,    0,    0,    0,    0,  233,  627,
  627,    0,    0,  627, -167,  925,    0,   25,   25,  925,
    0,   59,    0,  290,    0,  292,  306,    0,    0,  627,
  294,  627,  568,    0,  802,    0,    0,  811,    0,    0,
  831,  840,  -84,    0,    0,    0,  313,  320,  925,    0,
  136,  151,    0,    0,    0,    0,  344,    0,  350,    0,
  366,  995,  995,  860,  782,  995,  995,    0,    0,  -41,
  233,    0, -142,    0,    0,    0,    0,    0,  943,  952,
  995,  995,  961,  970,  979,    0,  170,    0,    0,  373,
    0,    0,    0,  988,  349,    0,    0,    0,    0,    0,
    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  674,  696,    0,    0,
    0,    0,    0,    0, -197,    0,    0,    0,  282,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   34,    0,    0,
    0,    0,    0,    0,    0,  304,  162,  139,    0,    0,
  440,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  455,    0,    0,  457,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  413,    0,    0,    0,  185,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  465,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  330,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  367,  390,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   61,    0,
    0,    0,    0,  432,    0,    0,    0,    0,   84,    0,
    0,    0,    0,    0,    0,    0,  423,    0,    0,  446,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  515,    0,  -89,    0,    0,  365,    0,  541,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  116,    0,
    0,    0,    0,  413,    0,    0,    0,  469,  492,    0,
    0,    0,    0,    0,    0,    0,  388,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  557,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  116,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,
};
final static short yygindex[] = {                         0,
    4,   -6,    0,    0,   18,  776,    0,    0,  -69,  267,
  255,    0,  814,  -16,    0,    0,    0,    0,    0,  380,
    0,  471,   58,  199,  387,    0,  724,  760,    0,
};
final static int YYTABLESIZE=1272;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         32,
  199,   87,  297,  221,   40,    5,   65,  137,  279,   73,
  250,  216,   33,  207,   61,   73,  152,  153,   98,  127,
   52,   50,   46,   51,   98,   53,   52,  176,  249,   51,
   41,   53,   43,  102,   82,   44,  243,   77,   82,   45,
    1,   34,  151,   65,   73,   98,  120,   52,   50,   81,
   51,  298,   53,   85,    7,    8,   83,  123,   42,   35,
  119,    2,  112,  158,  113,   27,  114,   70,   62,   69,
  142,  115,   36,  124,  102,  102,  102,  102,  102,   27,
  102,  212,   82,  105,   98,  125,   52,   65,  258,   51,
  259,   53,  102,  102,   67,  102,   74,   89,  260,   71,
   65,  119,  119,  119,  119,  119,   73,  119,  189,  101,
  102,  141,   76,  300,   36,  125,    7,    8,   92,  119,
  119,  186,  119,  301,  105,  105,  105,  105,  105,  187,
  105,   78,  142,   82,   79,  161,  100,  116,   96,   98,
  122,  226,  105,  105,   51,  105,  230,  139,  150,  227,
  210,  140,  147,  148,  231,   65,  125,  125,  125,  125,
  125,   88,  125,  169,  211,  190,  154,   95,  154,   65,
  134,  182,  184,   97,  125,  125,  154,  125,  154,   96,
   96,   96,   96,   96,   89,   96,  191,  192,   94,  194,
  197,  135,  136,  278,  198,  200,  201,   96,   96,  205,
   96,  202,   88,  203,   88,   88,   88,  204,  206,   65,
  217,  245,   94,   65,  248,  220,  251,  252,   96,  100,
   88,   88,   36,   88,  218,   89,  215,   89,   89,   89,
    7,    8,   98,  222,   52,   50,  296,  130,   86,   53,
  175,  219,   65,   89,   89,  223,   89,  242,   47,  224,
   84,  131,  274,  275,   47,   48,   49,  126,  141,  171,
  233,   48,   49,    7,    8,  289,  290,   80,  293,  294,
  295,   80,   73,   73,   37,   47,   73,   73,   73,  142,
   68,   58,   48,   49,  304,  305,  235,   73,   73,  102,
  102,  102,  102,  102,   88,  156,  157,  238,  102,  102,
  102,  102,  239,   85,  102,  188,  102,  102,  102,  102,
  102,  102,  240,  246,   47,   80,  119,  119,  119,  119,
  119,   48,   49,  253,  263,  119,  119,  119,  119,   75,
  264,  119,  265,  119,  119,  119,  119,  119,  119,  105,
  105,  105,  105,  105,   85,  149,  266,   85,  105,  105,
  105,  105,  268,  281,  105,  181,  105,  105,  105,  105,
  105,  105,   85,   85,  142,   85,   80,  159,  160,   47,
  167,  125,  125,  125,  125,  125,   48,   49,  282,  141,
  125,  125,  125,  125,    7,    8,  125,  141,  125,  125,
  125,  125,  125,  125,   96,   96,   96,   96,   96,   93,
  142,  284,  286,   96,   96,   96,   96,   46,  287,   96,
   46,   96,   96,   96,   96,   96,  285,   88,   88,   88,
   88,   88,   86,  142,  288,   46,   88,   88,   88,   88,
   45,  310,   88,   45,   88,   88,   88,   88,   88,    6,
   89,   89,   89,   89,   89,   87,  141,  309,   45,   89,
   89,   89,   89,   48,    5,   89,    3,   89,   89,   89,
   89,   89,   47,   86,    7,   86,   86,   86,   90,   48,
   49,  208,   47,  244,  207,  168,    7,    8,  257,  299,
  162,   86,   86,    0,   86,    0,   87,    0,   87,   87,
   87,   91,   36,   98,  154,   52,   50,    0,   51,    0,
   53,    0,    0,    0,   87,   87,    0,   87,    0,   90,
    0,   90,   90,   90,   64,    0,   98,    0,   52,  179,
   99,   51,    0,   53,    0,    0,    0,   90,   90,    0,
   90,    0,   91,  166,   91,   91,   91,   58,   58,   58,
   59,   58,    0,    0,    0,    0,   58,   58,   58,   58,
   91,   91,   58,   91,  135,  136,   78,    0,   58,   85,
   85,   85,   85,   85,    0,    0,    0,    0,   85,   85,
   85,   85,    0,    0,   85,    0,   85,   85,   85,   85,
   85,    0,  177,  180,    0,   75,   75,   75,   98,   75,
    0,    0,    0,   51,   75,   75,   75,   75,   98,    0,
   75,    0,    0,   51,  312,   20,   75,   98,  313,   52,
   50,    0,   51,   22,   53,   23,  117,    0,    0,   24,
  142,  142,  142,  172,  142,   31,  270,   46,   46,  142,
  142,  142,  142,    0,  213,  142,  214,  207,  171,  207,
    0,  142,    0,  141,  141,  141,  228,  141,    0,  229,
   45,   45,  141,  141,  141,  141,    0,  109,  141,  110,
   54,    0,   52,   50,  141,   51,   98,   53,   52,   50,
  109,   51,  110,   53,    0,    0,    0,    0,   86,   86,
   86,   86,   86,    0,    0,    0,    0,   86,   86,   86,
   86,    7,    8,   86,    0,   86,   86,   86,   86,   86,
    0,   87,   87,   87,   87,   87,    0,    0,    0,    0,
   87,   87,   87,   87,    0,    0,   87,    0,   87,   87,
   87,   87,   87,   47,   90,   90,   90,   90,   90,    0,
   48,   49,  178,   90,   90,   90,   90,    0,    0,   90,
    0,   90,   90,   90,   90,   90,   47,   91,   91,   91,
   91,   91,    0,   48,   49,    0,   91,   91,   91,   91,
    0,    0,   91,    0,   91,   91,   91,   91,   91,    0,
   64,   64,   64,    0,   64,    0,    0,  104,    0,   64,
   64,   64,   64,    0,    0,   64,   39,  195,    0,   52,
   50,   64,   51,    0,   53,    0,   59,   59,   59,    0,
   59,    0,    0,    0,  183,   59,   59,   59,   59,    0,
    0,   59,   78,   78,   78,    0,   78,   59,   47,  118,
    0,   78,   78,   78,   78,   48,   49,   78,   47,    0,
    0,    0,   20,   78,   64,   48,   49,   47,    0,   20,
   22,   64,   23,    0,   48,   49,   24,   22,  196,   23,
    0,  143,   31,   24,    7,    8,    7,    8,    0,   31,
    0,  143,  143,  173,    0,    0,    0,  103,    0,    0,
  105,  106,  107,  108,    0,  121,  185,    0,    0,    0,
  128,  132,  133,  105,  106,  107,  108,    0,    0,    6,
   47,    7,    8,    9,   10,    0,   47,   48,   49,   11,
    0,    0,    0,   48,   49,  155,    0,   12,  165,    0,
   13,  170,    0,    0,    0,  234,    0,  236,  237,  209,
    0,    0,    0,    0,  174,    0,  143,  209,  209,   22,
   22,  225,   22,   22,   22,   22,   22,   22,   22,    0,
   22,    0,   22,    0,   22,  232,    0,    0,    0,    0,
   22,   23,   23,   22,   23,   23,   23,   23,   23,   23,
   23,    0,   23,    0,   23,    0,   23,    0,    0,    0,
    0,    0,   23,   90,    0,   23,    0,   91,    7,    8,
    9,   10,  143,    0,    0,  261,   11,  209,    0,  262,
    0,    0,    0,    0,   12,    0,    0,   13,    0,   20,
    0,   21,    0,    7,    8,    9,   10,   22,  103,   23,
    0,   11,    0,   24,    0,    0,  241,   47,  283,   25,
   63,   20,   13,   64,   48,   49,    0,    0,    0,   22,
    0,   23,    0,  255,  256,   24,    0,  165,   20,    0,
  292,   31,    7,    8,    9,   10,   22,    0,   23,    0,
   11,    0,   24,  267,    0,  269,  271,    0,   25,    0,
  272,   13,    7,    8,    9,   10,    0,    0,    0,  273,
   11,    7,    8,    9,   10,    0,    0,    0,   12,   11,
    0,   13,    0,    0,    0,    0,    0,   12,    0,  276,
   13,    7,    8,    9,   10,    0,    0,    0,  277,   11,
    7,    8,    9,   10,    0,    0,    0,   12,   11,    0,
   13,    0,    0,    0,    0,    0,   12,    0,  291,   13,
    7,    8,    9,   10,    0,    0,    0,    0,   11,  146,
    7,    8,    9,   10,    0,    0,   12,    0,   11,   13,
    0,  247,    7,    8,    9,   10,   12,    0,    0,   13,
   11,    0,   20,    0,    0,   72,    0,    0,   12,    0,
   22,   13,   23,    0,    0,   20,   24,    0,   75,    0,
    0,    0,   31,   22,   20,   23,    0,  119,    0,   24,
    0,   20,   22,   64,   23,   31,    0,    0,   24,   22,
   20,   23,    0,  193,   31,   24,    0,    0,   22,   20,
   23,   31,  302,    0,   24,    0,    0,   22,   20,   23,
   31,  303,    0,   24,    0,    0,   22,   20,   23,   31,
  306,    0,   24,    0,    0,   22,   20,   23,   31,  307,
    0,   24,    0,    0,   22,   20,   23,   31,  308,    0,
   24,    0,    0,   22,   20,   23,   31,  311,    0,   24,
    0,   20,   22,    0,   23,   31,    0,    0,   24,   22,
    0,   23,    0,    0,   31,   24,    0,    0,    0,    0,
    0,   31,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          6,
   59,   40,   44,   44,   59,    2,   23,   93,   93,   26,
   41,   41,  277,   44,   21,   32,   86,   87,   40,   41,
   42,   43,   19,   45,   40,   47,   42,   43,   59,   45,
   13,   47,   15,    0,   44,   59,   61,   34,   44,   59,
  256,  259,   40,   60,   61,   40,   41,   42,   43,   59,
   45,   93,   47,   59,  261,  262,   39,   64,  263,  277,
    0,  277,   43,   45,   45,  263,   42,   59,   40,   61,
  277,   47,  277,  256,   41,   42,   43,   44,   45,  277,
   47,  151,   44,    0,   40,  268,   42,  104,  256,   45,
  258,   47,   59,   60,   40,   62,   59,   59,  266,   91,
  117,   41,   42,   43,   44,   45,  123,   47,   59,   52,
   53,  256,   40,  256,  277,    0,  261,  262,   40,   59,
   60,  258,   62,  266,   41,   42,   43,   44,   45,  266,
   47,  256,  277,   44,  259,   45,  278,  278,    0,   40,
  268,  258,   59,   60,   45,   62,  258,   59,   59,  266,
  147,   59,   59,  277,  266,  172,   41,   42,   43,   44,
   45,    0,   47,  277,   41,   59,  256,   40,  258,  186,
  256,  114,  115,   46,   59,   60,  266,   62,  268,   41,
   42,   43,   44,   45,    0,   47,   41,   40,   61,   40,
   59,  277,  278,  278,   41,   59,   59,   59,   60,  277,
   62,   93,   41,   61,   43,   44,   45,   93,  277,  226,
  278,  208,   61,  230,  211,  256,  213,  214,   91,  278,
   59,   60,  277,   62,  278,   41,  256,   43,   44,   45,
  261,  262,   40,   93,   42,   43,  278,   45,  277,   47,
  256,   41,  259,   59,   60,   93,   62,  272,  270,   40,
  256,   59,  249,  250,  270,  277,  278,  279,  256,   41,
   59,  277,  278,  261,  262,  272,  273,  277,  275,  276,
  277,  277,  289,  290,   59,  270,  293,  294,  295,  277,
  272,    0,  277,  278,  291,  292,   59,  304,  305,  256,
  257,  258,  259,  260,  256,  277,  278,   41,  265,  266,
  267,  268,   59,    0,  271,  256,  273,  274,  275,  276,
  277,  278,   61,  277,  270,  277,  256,  257,  258,  259,
  260,  277,  278,   91,  266,  265,  266,  267,  268,    0,
   41,  271,   41,  273,  274,  275,  276,  277,  278,  256,
  257,  258,  259,  260,   41,  256,   41,   44,  265,  266,
  267,  268,   59,   41,  271,  256,  273,  274,  275,  276,
  277,  278,   59,   60,    0,   62,  277,  277,  278,  270,
   93,  256,  257,  258,  259,  260,  277,  278,   59,  256,
  265,  266,  267,  268,  261,  262,  271,    0,  273,  274,
  275,  276,  277,  278,  256,  257,  258,  259,  260,  272,
  277,  266,   59,  265,  266,  267,  268,   41,   59,  271,
   44,  273,  274,  275,  276,  277,  266,  256,  257,  258,
  259,  260,    0,   59,   59,   59,  265,  266,  267,  268,
   41,   59,  271,   44,  273,  274,  275,  276,  277,    0,
  256,  257,  258,  259,  260,    0,   59,  278,   59,  265,
  266,  267,  268,   41,    0,  271,    0,  273,  274,  275,
  276,  277,  270,   41,    0,   43,   44,   45,    0,  277,
  278,   41,   41,  207,   44,   96,  261,  262,  224,  281,
   94,   59,   60,   -1,   62,   -1,   41,   -1,   43,   44,
   45,    0,  277,   40,   41,   42,   43,   -1,   45,   -1,
   47,   -1,   -1,   -1,   59,   60,   -1,   62,   -1,   41,
   -1,   43,   44,   45,    0,   -1,   40,   -1,   42,   43,
   50,   45,   -1,   47,   -1,   -1,   -1,   59,   60,   -1,
   62,   -1,   41,  256,   43,   44,   45,  256,  257,  258,
    0,  260,   -1,   -1,   -1,   -1,  265,  266,  267,  268,
   59,   60,  271,   62,  277,  278,    0,   -1,  277,  256,
  257,  258,  259,  260,   -1,   -1,   -1,   -1,  265,  266,
  267,  268,   -1,   -1,  271,   -1,  273,  274,  275,  276,
  277,   -1,  112,  113,   -1,  256,  257,  258,   40,  260,
   -1,   -1,   -1,   45,  265,  266,  267,  268,   40,   -1,
  271,   -1,   -1,   45,  256,  257,  277,   40,  260,   42,
   43,   -1,   45,  265,   47,  267,   41,   -1,   -1,  271,
  256,  257,  258,   41,  260,  277,   59,  261,  262,  265,
  266,  267,  268,   -1,   41,  271,   41,   44,   41,   44,
   -1,  277,   -1,  256,  257,  258,  176,  260,   -1,  179,
  261,  262,  265,  266,  267,  268,   -1,   60,  271,   62,
   40,   -1,   42,   43,  277,   45,   40,   47,   42,   43,
   60,   45,   62,   47,   -1,   -1,   -1,   -1,  256,  257,
  258,  259,  260,   -1,   -1,   -1,   -1,  265,  266,  267,
  268,  261,  262,  271,   -1,  273,  274,  275,  276,  277,
   -1,  256,  257,  258,  259,  260,   -1,   -1,   -1,   -1,
  265,  266,  267,  268,   -1,   -1,  271,   -1,  273,  274,
  275,  276,  277,  270,  256,  257,  258,  259,  260,   -1,
  277,  278,  256,  265,  266,  267,  268,   -1,   -1,  271,
   -1,  273,  274,  275,  276,  277,  270,  256,  257,  258,
  259,  260,   -1,  277,  278,   -1,  265,  266,  267,  268,
   -1,   -1,  271,   -1,  273,  274,  275,  276,  277,   -1,
  256,  257,  258,   -1,  260,   -1,   -1,   54,   -1,  265,
  266,  267,  268,   -1,   -1,  271,   11,   40,   -1,   42,
   43,  277,   45,   -1,   47,   -1,  256,  257,  258,   -1,
  260,   -1,   -1,   -1,  256,  265,  266,  267,  268,   -1,
   -1,  271,  256,  257,  258,   -1,  260,  277,  270,   60,
   -1,  265,  266,  267,  268,  277,  278,  271,  270,   -1,
   -1,   -1,  257,  277,  259,  277,  278,  270,   -1,  257,
  265,  259,  267,   -1,  277,  278,  271,  265,  125,  267,
   -1,   76,  277,  271,  261,  262,  261,  262,   -1,  277,
   -1,   86,   87,  104,   -1,   -1,   -1,   54,   -1,   -1,
  273,  274,  275,  276,   -1,   62,  117,   -1,   -1,   -1,
   67,   68,   69,  273,  274,  275,  276,   -1,   -1,  259,
  270,  261,  262,  263,  264,   -1,  270,  277,  278,  269,
   -1,   -1,   -1,  277,  278,   92,   -1,  277,   95,   -1,
  280,   98,   -1,   -1,   -1,  192,   -1,  194,  195,  144,
   -1,   -1,   -1,   -1,  111,   -1,  151,  152,  153,  256,
  257,  172,  259,  260,  261,  262,  263,  264,  265,   -1,
  267,   -1,  269,   -1,  271,  186,   -1,   -1,   -1,   -1,
  277,  256,  257,  280,  259,  260,  261,  262,  263,  264,
  265,   -1,  267,   -1,  269,   -1,  271,   -1,   -1,   -1,
   -1,   -1,  277,  256,   -1,  280,   -1,  260,  261,  262,
  263,  264,  207,   -1,   -1,  226,  269,  212,   -1,  230,
   -1,   -1,   -1,   -1,  277,   -1,   -1,  280,   -1,  257,
   -1,  259,   -1,  261,  262,  263,  264,  265,  195,  267,
   -1,  269,   -1,  271,   -1,   -1,  203,  270,  259,  277,
  256,  257,  280,  259,  277,  278,   -1,   -1,   -1,  265,
   -1,  267,   -1,  220,  221,  271,   -1,  224,  257,   -1,
  259,  277,  261,  262,  263,  264,  265,   -1,  267,   -1,
  269,   -1,  271,  240,   -1,  242,  243,   -1,  277,   -1,
  259,  280,  261,  262,  263,  264,   -1,   -1,   -1,  259,
  269,  261,  262,  263,  264,   -1,   -1,   -1,  277,  269,
   -1,  280,   -1,   -1,   -1,   -1,   -1,  277,   -1,  259,
  280,  261,  262,  263,  264,   -1,   -1,   -1,  259,  269,
  261,  262,  263,  264,   -1,   -1,   -1,  277,  269,   -1,
  280,   -1,   -1,   -1,   -1,   -1,  277,   -1,  259,  280,
  261,  262,  263,  264,   -1,   -1,   -1,   -1,  269,  260,
  261,  262,  263,  264,   -1,   -1,  277,   -1,  269,  280,
   -1,  260,  261,  262,  263,  264,  277,   -1,   -1,  280,
  269,   -1,  257,   -1,   -1,  260,   -1,   -1,  277,   -1,
  265,  280,  267,   -1,   -1,  257,  271,   -1,  260,   -1,
   -1,   -1,  277,  265,  257,  267,   -1,  260,   -1,  271,
   -1,  257,  265,  259,  267,  277,   -1,   -1,  271,  265,
  257,  267,   -1,  260,  277,  271,   -1,   -1,  265,  257,
  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,
  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,
  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,
   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,
  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,
   -1,  257,  265,   -1,  267,  277,   -1,   -1,  271,  265,
   -1,  267,   -1,   -1,  277,  271,   -1,   -1,   -1,   -1,
   -1,  277,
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

//#line 536 "src/gramatica.y"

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
//#line 989 "Parser.java"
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
//#line 59 "src/gramatica.y"
{   /*tomamos el exe_sentences que es el cuerpo inicial del programa*/
                                                                        this.rootAST = NodeCast(val_peek(2).obj);

                                                                    }
break;
case 2:
//#line 65 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el nombre del programa.");}
break;
case 3:
//#line 66 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el nombre del programa.");}
break;
case 4:
//#line 67 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta del delimitador 'BEGIN'.");}
break;
case 5:
//#line 68 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'BEGIN'.");}
break;
case 6:
//#line 69 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'END'.");}
break;
case 7:
//#line 70 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta de ';' luego de la palabra 'END'.");}
break;
case 8:
//#line 71 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj,"Sentencias definidas fuera del bloque de programa");  yyerrflag = 0; }
break;
case 11:
//#line 80 "src/gramatica.y"
{   printValidStructure(val_peek(2).obj, "Declaracion de variable/s"); }
break;
case 12:
//#line 81 "src/gramatica.y"
{   printValidStructure(val_peek(3).obj, "Declaracion de variable en tiempo de compilacion"); }
break;
case 13:
//#line 82 "src/gramatica.y"
{
                                                            /* Verificamos que la sentencia EXTENDS esté dentro de una declaración de clase*/
                                                            if (currentClass != null) {
                                                                List<String> inherits = (List<String>) currentClass.getInheritsFrom();
                                                                /* Si variables_list devuelve una lista de identificadores (varias clases padres)*/
                                                                if (val_peek(1).obj instanceof List) {
                                                                    for (Token itemToken : (List<Token>) val_peek(1).obj) {
                                                                        String parentName = itemToken.getLexeme();
                                                                        SymbolTableEntry parentEntry = SymbolTable.getEntry(parentName);
                                                                        /* Chequeamos que la clase padre exista en la TS y tenga uso "clase"*/
                                                                        if (parentEntry == null || !"clase".equals(parentEntry.getUse())) {
                                                                            reportErrorInLine(val_peek(2).obj, " La clase '" + parentName + "' no fue declarada.");
                                                                        /* Evitamos agregar clases repetidas a la lista de herencia*/
                                                                        } else if (!inherits.contains(parentName)) {
                                                                            inherits.add(parentName);
                                                                        }
                                                                    }
                                                                /* Si variables_list devuelve un único Token (una sola clase padre)*/
                                                                } else if (val_peek(1).obj instanceof Token) {
                                                                    String parentName = ((Token) val_peek(1).obj).getLexeme();
                                                                    SymbolTableEntry parentEntry = SymbolTable.getEntry(parentName);
                                                                    /* Chequeamos que la clase padre exista en la TS y tenga uso "clase"*/
                                                                    if (parentEntry == null || !"clase".equals(parentEntry.getUse())) {
                                                                        reportErrorInLine(val_peek(2).obj, " La clase '" + parentName + "' no fue declarada.");
                                                                    /* Evitamos agregar clases repetidas a la lista de herencia*/
                                                                    } else if (!inherits.contains(parentName)) {
                                                                        inherits.add(parentName);
                                                                    }
                                                                }
                                                            } else {
                                                                reportErrorInLine(val_peek(2).obj, " La sentencia 'EXTENDS' solo puede usarse dentro de una clase.");
                                                            }
                                                            printValidStructure(val_peek(2).obj, "Declaracion de herencia (EXTENDS)");
                                                        }
break;
case 14:
//#line 116 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de funcion"); }
break;
case 15:
//#line 117 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Declaracion de clase"); }
break;
case 16:
//#line 119 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
break;
case 17:
//#line 120 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
break;
case 18:
//#line 121 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de tipo en la declaracion de variables en tiempo de compilacion (COMPTIME).");}
break;
case 19:
//#line 122 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de tipo y variables en sentencia COMPTIME.");}
break;
case 20:
//#line 123 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Ausencia de nombre o lista de clases despues de 'EXTENDS'.");}
break;
case 21:
//#line 124 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia EXTENDS."); yyerrflag = 0; }
break;
case 22:
//#line 125 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
break;
case 23:
//#line 126 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la clase.");}
break;
case 30:
//#line 143 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en la declaracion de variables.");}
break;
case 31:
//#line 148 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(9).obj;
                                                            Token idToken = (Token) val_peek(7).obj;
                                                            SymbolTableEntry methodEntry = SymbolTable.getEntry(idToken.getLexeme());

                                                            methodEntry.setReturnType(typeToken.getLexeme());
                                                            methodEntry.setParameters(val_peek(5).obj);
                                                            methodEntry.setAstRootReference(NodeCast(val_peek(1).obj));
                                                        
                                                            if (currentClass != null) {
                                                                methodEntry.setUse("metodo");
                                                                ((Map<String, SymbolTableEntry>) currentClass.getClassMethods())
                                                                    .put(idToken.getLexeme(), methodEntry); /* registra el método declarado dentro de la lista de métodos de la clase actual*/
                                                            } else {
                                                                methodEntry.setUse("funcion");
                                                            }
                                                            yyval = new ParserVal(idToken);
                                                        }
break;
case 32:
//#line 167 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el tipo de la funcion.");}
break;
case 33:
//#line 168 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el nombre de la funcion.");}
break;
case 34:
//#line 169 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de parametros formales en la declaracion de la funcion.");}
break;
case 35:
//#line 170 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el '(' en los parametros de la funcion.");}
break;
case 36:
//#line 171 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta el ')' en los parametros de la funcion.");}
break;
case 37:
//#line 172 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'BEGIN' de la funcion.");}
break;
case 38:
//#line 173 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; }
break;
case 39:
//#line 177 "src/gramatica.y"
{
                                                            List<SymbolTableEntry> list = (List<SymbolTableEntry>) val_peek(2).obj;
                                                            if (list != null && val_peek(0).obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) val_peek(0).obj);
                                                            }
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 40:
//#line 184 "src/gramatica.y"
{
                                                            List<SymbolTableEntry> list = new ArrayList<>();
                                                            if (val_peek(0).obj instanceof SymbolTableEntry) {
                                                                list.add((SymbolTableEntry) val_peek(0).obj);
                                                            }
                                                            yyval = new ParserVal(list);
                                                        }
break;
case 41:
//#line 192 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros formales de la funcion");}
break;
case 42:
//#line 193 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Parametros formales mal declarados.");  yyerrflag = 0; }
break;
case 43:
//#line 197 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(1).obj;
                                                            Token idToken = (Token) val_peek(0).obj;
                                                            SymbolTableEntry paramEntry = SymbolTable.getEntry(idToken.getLexeme());
                                                            paramEntry.setUse("parametro");
                                                            paramEntry.setType(typeToken.getLexeme());
                                                            yyval = new ParserVal(paramEntry);
                                                        }
break;
case 44:
//#line 205 "src/gramatica.y"
{
                                                            Token typeToken = (Token) val_peek(1).obj;
                                                            Token idToken = (Token) val_peek(0).obj;
                                                            SymbolTableEntry paramEntry = SymbolTable.getEntry(idToken.getLexeme());
                                                            paramEntry.setUse("parametro");
                                                            paramEntry.setType(typeToken.getLexeme());
                                                            yyval = new ParserVal(paramEntry);
                                                        }
break;
case 45:
//#line 214 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de nombre de parametro formal en declaracion de funcion."); }
break;
case 46:
//#line 215 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de tipo de parametro formal en declaracion de funcion."); }
break;
case 51:
//#line 227 "src/gramatica.y"
{reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros reales.");}
break;
case 52:
//#line 231 "src/gramatica.y"
{
                                                            Block block_exe = (Block) val_peek(1).obj;
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 53:
//#line 239 "src/gramatica.y"
{
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 54:
//#line 250 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Asignacion"); }
break;
case 55:
//#line 251 "src/gramatica.y"
{   printValidStructure(val_peek(1).obj, "Estructura de control"); }
break;
case 56:
//#line 252 "src/gramatica.y"
{   printValidStructure(val_peek(4).obj, "Print Out"); }
break;
case 57:
//#line 253 "src/gramatica.y"
{   printValidStructure(val_peek(0).obj, "Sentencia de retorno"); }
break;
case 58:
//#line 255 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' al final de la estructura de control.");}
break;
case 59:
//#line 256 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 60:
//#line 257 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta argumento en sentencia pout.");}
break;
case 64:
//#line 268 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 65:
//#line 269 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion de retorno en sentencia RET.");}
break;
case 66:
//#line 273 "src/gramatica.y"
{ currentClass = null; yyval = val_peek(2); }
break;
case 67:
//#line 275 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta el nombre de la clase.");}
break;
case 68:
//#line 276 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta del delimitador 'BEGIN' de la clase.");}
break;
case 69:
//#line 277 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta del delimitador 'END' de la clase.");  yyerrflag = 0; currentClass = null; }
break;
case 70:
//#line 281 "src/gramatica.y"
{
                                                                                        Token idToken = (Token) val_peek(1).obj;
                                                                                        SymbolTableEntry classEntry = SymbolTable.getEntry(idToken.getLexeme());

                                                                                        classEntry.setUse("clase");
                                                                                        classEntry.setType("CLASE");
                                                                                        classEntry.setClassAttributes(new ArrayList<SymbolTableEntry>());
                                                                                        classEntry.setClassMethods(new HashMap<String, SymbolTableEntry>());
                                                                                        classEntry.setInheritsFrom(new ArrayList<String>());

                                                                                        currentClass = classEntry; /* Marca cuál es la clase actual*/
                                                                                        yyval = new ParserVal(idToken);
                                                                                    }
break;
case 73:
//#line 302 "src/gramatica.y"
{
                                                                                        Token idToken = (Token) val_peek(3).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(idToken.getLexeme());

                                                                                        Node left = new Leaf(entry);
                                                                                        Node right = NodeCast(val_peek(1).obj);

                                                                                        yyval = new ParserVal(new Operation(":=", left, right));
                                                                                    }
break;
case 75:
//#line 314 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la asignacion.");}
break;
case 76:
//#line 315 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 77:
//#line 316 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 78:
//#line 317 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de ';' al final de la asignacion.");}
break;
case 79:
//#line 318 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 80:
//#line 319 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Se encontro un ':=' donde deberia haber un '='.");}
break;
case 81:
//#line 320 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta el indice en el acceso posicional a atributo.");}
break;
case 82:
//#line 321 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 83:
//#line 322 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Se encontro un '=' donde deberia haber un ':='.");}
break;
case 84:
//#line 323 "src/gramatica.y"
{ reportMissingOpOrStructError(val_peek(1).obj); }
break;
case 86:
//#line 332 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);
                                                                                        yyval = new ParserVal(new Operation("+", left, right));
                                                                                    }
break;
case 87:
//#line 337 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);
                                                                                        yyval = new ParserVal(new Operation("-", left, right));
                                                                                    }
break;
case 88:
//#line 342 "src/gramatica.y"
{ 
                                                                                    yyval = val_peek(0); /* propagacion del ast, es como pasar el puntero */
                                                                                    }
break;
case 89:
//#line 346 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '+'"); }
break;
case 90:
//#line 347 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Operador '+' duplicado o falta de operando entre operadores."); }
break;
case 91:
//#line 348 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de operando entre los operadores '-' y '+'."); }
break;
case 92:
//#line 349 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
break;
case 93:
//#line 350 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
break;
case 94:
//#line 354 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);
                                                                                        yyval = new ParserVal(new Operation("*", left, right));
                                                                                    }
break;
case 95:
//#line 359 "src/gramatica.y"
{
                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                        Node right = NodeCast(val_peek(0).obj);
                                                                                        yyval = new ParserVal(new Operation("/", left, right));
                                                                                    }
break;
case 96:
//#line 364 "src/gramatica.y"
{ 
                                                                                    yyval = val_peek(0); 
                                                                                    }
break;
case 97:
//#line 368 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '*'"); }
break;
case 98:
//#line 369 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '/'"); }
break;
case 99:
//#line 370 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
break;
case 100:
//#line 371 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
break;
case 101:
//#line 372 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de operador en la expresion."); }
break;
case 102:
//#line 377 "src/gramatica.y"
{
                                                                                        Token t = (Token) val_peek(0).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        yyval = new ParserVal(new Leaf(entry));
                                                                                    }
break;
case 103:
//#line 382 "src/gramatica.y"
{
                                                                                        Token t = (Token) val_peek(0).obj;
                                                                                        model.SymbolTableEntry entry = SymbolTable.getEntry(t.getLexeme());
                                                                                        yyval = new ParserVal(new Leaf(entry));
                                                                                    }
break;
case 104:
//#line 387 "src/gramatica.y"
{ 
                                                                                        ParserVal token = negativeRangeCheck((Token) val_peek(0).obj); /*hacer el chequeo*/
                                                                                        Token negativeToken = (Token) token.obj;

                                                                                        SymbolTableEntry entry = SymbolTable.getEntry(negativeToken.getLexeme());

                                                                                       

                                                                                        yyval = new ParserVal(new Leaf(entry));
                                                                                    }
break;
case 105:
//#line 397 "src/gramatica.y"
{
                                                                                        Token objToken = (Token) val_peek(2).obj;
                                                                                        Token attrToken = (Token) val_peek(0).obj;
                                                                                        SymbolTableEntry objEntry = SymbolTable.getEntry(objToken.getLexeme());
                                                                                        /* Obtenemos la entrada de la clase a partir del tipo del objeto*/
                                                                                        SymbolTableEntry classEntry = SymbolTable.getEntry(objEntry.getType());

                                                                                        /* Verificamos que el identificador izquierdo sea una instancia de una clase declarada*/
                                                                                        if (classEntry == null || !"clase".equals(classEntry.getUse())) {
                                                                                            reportErrorInLine(objToken, " '" + objToken.getLexeme() + "' no es una instancia de una clase declarada.");
                                                                                            yyval = new ParserVal(new Leaf(objEntry));
                                                                                        } else {
                                                                                            /* Buscamos el atributo en la clase propia o en las clases heredadas según el orden de EXTENDS*/
                                                                                            SymbolTableEntry attrEntry = SymbolTable.findAttribute(classEntry, attrToken.getLexeme());
                                                                                            if (attrEntry == null) {
                                                                                                reportErrorInLine(attrToken, " El atributo '" + attrToken.getLexeme() + "' no existe en la clase '" + classEntry.getLexeme() + "' ni en su jerarquia.");
                                                                                                yyval = new ParserVal(new Leaf(objEntry));
                                                                                            } else {
                                                                                                Node left = new Leaf(objEntry);
                                                                                                Node right = new Leaf(attrEntry);
                                                                                                yyval = new ParserVal(new Operation(".", left, right));
                                                                                            }
                                                                                        }
                                                                                    }
break;
case 107:
//#line 422 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta el indice en el acceso posicional a atributo."); }
break;
case 108:
//#line 423 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Indice invalido en acceso posicional: solo se permiten constantes o variables."); yyerrflag = 0; }
break;
case 111:
//#line 426 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " No se permite el anidamiento de expresiones con parentesis."); }
break;
case 112:
//#line 427 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");}
break;
case 113:
//#line 429 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 114:
//#line 430 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 115:
//#line 431 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " Uso del simbolo ':=' donde debe usarse '=' en asignacion en expresion."); }
break;
case 117:
//#line 433 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj, " Falta de expresion dentro de TOUS()."); }
break;
case 118:
//#line 434 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " No se cerro el parentesis de TOUS.");  yyerrflag = 0; }
break;
case 121:
//#line 440 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 124:
//#line 446 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta la lista de constantes en el orden de evaluacion de parametros."); }
break;
case 128:
//#line 453 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Falta de ',' en la lista de orden de evaluacion de parametros."); }
break;
case 129:
//#line 457 "src/gramatica.y"
{    
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast (val_peek(3).obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast(val_peek(1).obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, null);
                                                                                                        yyval = new ParserVal(new Operation("IF", condition, body));

                                                                                                        printValidStructure(val_peek(5).obj, "Sentencia IF");
                                                                                                    }
break;
case 130:
//#line 465 "src/gramatica.y"
{   Node condition = new UnaryOp("condicion", NodeCast (val_peek(5).obj));
                                                                                                        Node blockThen = new UnaryOp("then", NodeCast(val_peek(3).obj));
                                                                                                        Node blockElse = new UnaryOp("else", NodeCast(val_peek(1).obj));
                                                                                                        Node body = new Operation("cuerpo", blockThen, blockElse);
                                                                                                        yyval = new ParserVal(new Operation("IF", condition, body));
                                                                                                        
                                                                                                        printValidStructure(val_peek(7).obj, "Sentencia IF-ELSE"); 
                                                                                                    }
break;
case 131:
//#line 473 "src/gramatica.y"
{   
                                                                                                        Node body = new UnaryOp("cuerpo", NodeCast(val_peek(4).obj));
                                                                                                        Node condition = new UnaryOp("condicion", NodeCast(val_peek(1).obj));
                                                                                                        yyval = new ParserVal(new Operation("REPEAT_WHILE", body, condition));

                                                                                                        printValidStructure(val_peek(5).obj, "Sentencia REPEAT-WHILE"); 
                           
                                                                                                    }
break;
case 132:
//#line 482 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 133:
//#line 483 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 134:
//#line 484 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 135:
//#line 485 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de 'END_IF'.");}
break;
case 136:
//#line 487 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en la condicion.");}
break;
case 137:
//#line 488 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el ')' en la condicion.");}
break;
case 138:
//#line 489 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 139:
//#line 490 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de 'END_IF'.");}
break;
case 140:
//#line 492 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 141:
//#line 493 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 142:
//#line 494 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 143:
//#line 495 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta la palabra 'WHILE' en la estructura de control.");}
break;
case 144:
//#line 496 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
break;
case 145:
//#line 500 "src/gramatica.y"
{   
                                                                                                        Node left = NodeCast(val_peek(2).obj);
                                                                                                        Node right = NodeCast(val_peek(0).obj);

                                                                                                        Token comparatorToken = (Token) val_peek(1).obj;
                                                                                                        yyval = new ParserVal(new Operation(comparatorToken.getLexeme(), left, right));

                                                                                                        printValidStructure(val_peek(2).obj, "Condicion"); }
break;
case 152:
//#line 520 "src/gramatica.y"
{
                                                            Block block_exe = new Block();
                                                            Node sentence = NodeCast(val_peek(0).obj);
                                                            if (sentence != null) {
                                                                block_exe.addSentence(sentence);
                                                            }
                                                            yyval = new ParserVal(block_exe);
                                                        }
break;
case 153:
//#line 528 "src/gramatica.y"
{
                                                            yyval = val_peek(2); /*pasar al de exe_sentences (puntero)*/
                                                        }
break;
case 154:
//#line 532 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
break;
//#line 1821 "Parser.java"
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
