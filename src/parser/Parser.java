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
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    0,    0,    1,    1,    3,    3,
    3,    3,    3,    3,    3,    3,    3,    4,    4,    4,
    5,    5,    5,    6,    6,    6,    6,    6,    6,    6,
    8,    8,    8,    8,    9,    9,   10,   10,   11,   11,
   11,    2,    2,   13,   13,   13,   13,   13,   13,   13,
   16,   16,   17,   17,    7,    7,    7,    7,    7,    7,
    7,   14,   14,   14,   14,   14,   14,   14,   12,   12,
   18,   18,   19,   19,   19,   19,   19,   19,   20,   20,
   20,   20,   20,   20,   20,   21,   21,   21,   21,   21,
   21,   21,   21,   22,   22,   23,   23,   15,   15,   15,
   15,   15,   15,   15,   15,   15,   15,   15,   15,   15,
   15,   15,   15,   24,   26,   26,   26,   26,   26,   26,
   25,   25,   25,
};
final static short yylen[] = {                            2,
    6,    5,    4,    4,    5,    6,    2,    0,    3,    4,
    2,    2,    3,    4,    4,    1,    1,    1,    1,    1,
    3,    1,    2,   10,    9,    9,    9,   10,    9,   10,
    3,    1,    2,    1,    2,    2,    1,    0,    3,    1,
    3,    2,    1,    1,    2,    5,    1,    1,    4,    4,
    1,    1,    5,    4,    9,    8,    8,   10,    7,    9,
    8,    4,    7,    3,    3,    6,    4,    2,    1,    1,
    3,    3,    3,    3,    1,    2,    3,    3,    3,    3,
    1,    2,    2,    3,    3,    1,    1,    2,    3,    5,
    7,    4,    2,    3,    0,    1,    3,    6,    8,    6,
    5,    5,    4,    7,    7,    7,    6,    9,    5,    5,
    4,    6,    6,    3,    1,    1,    1,    1,    1,    1,
    1,    4,    3,
};
final static short yydefred[] = {                         0,
    8,    8,    0,    0,    0,    0,   18,   19,    0,    0,
    0,   20,    7,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   43,   44,    0,   47,    0,    0,    0,
    8,    0,    0,    0,    0,   22,    0,   11,   12,    0,
    0,   87,    0,    0,    0,    0,    0,    0,   69,    0,
    0,   81,    0,    0,    0,    0,    0,  121,    0,    0,
    0,    0,   68,    0,    3,   42,   45,    2,    0,    0,
    0,    0,    0,    0,    0,    0,   13,   23,    9,    0,
    0,    0,    0,    0,    0,    0,    0,   88,   82,   83,
   93,    0,  115,  116,  117,  118,  119,  120,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   51,    0,   52,    0,   65,    0,    0,    0,   34,
    0,    0,   32,    0,    8,    0,    0,   15,   14,   10,
    0,    0,    0,   21,    0,   72,    0,    0,    0,   40,
    0,    0,    0,  114,   77,    0,   78,    0,   84,   79,
   85,   80,    0,    0,  103,    6,    1,    0,    0,    0,
    0,    0,    0,   50,    0,   62,   67,    0,   36,   35,
    0,    8,   33,    0,    0,    0,    0,    0,    8,    8,
   92,    0,    0,    0,    0,    0,    0,  102,    0,  101,
    0,   53,    0,  122,    0,    0,  109,   46,    0,    0,
   31,    0,    0,    0,    0,    0,    0,    8,    8,    0,
    0,    0,   90,   41,   39,    0,    0,    0,   98,    0,
    0,  107,  113,  112,  100,   66,    0,    0,    0,    0,
   59,    0,    0,    0,    0,    0,    0,   96,    0,    0,
  104,    0,  105,  106,   63,    0,   56,    0,   61,   57,
    0,    0,    0,    0,    0,    0,    0,   94,   91,    0,
   99,   25,    0,   60,   55,    0,    0,   29,   27,   26,
   97,  108,   58,   28,   30,   24,
};
final static short yydgoto[] = {                          3,
    4,   23,   13,   14,   37,   15,   16,  122,  123,  138,
  139,   48,   24,   25,   26,  115,   27,   49,   50,   51,
   52,  213,  239,   53,   59,   99,
};
final static short yysindex[] = {                      -238,
    0,    0,    0,  605,  554,  728,    0,    0, -261, -247,
 -237,    0,    0, -205,  -25,   16,   85,  728,  -13,  421,
   73,   44,  390,    0,    0,   25,    0,   44,  520,   89,
    0,  -75, -139, -139,  -38,    0,  -23,    0,    0,  100,
   -5,    0,  558,   47,   47,   47,  -14,  370,    0,   48,
  111,    0,  345,  533,  131, -116,  728,    0, -144,  -32,
   31,  131,    0,  131,    0,    0,    0,    0, -105,  745,
  106,  -97,  -27,   -7,  -26, -105,    0,    0,    0, -102,
  131,  131,  131, -100,  109,  -76,  111,    0,    0,    0,
    0,  352,    0,    0,    0,    0,    0,    0,  131,  177,
  552,  371,  444,  582, -132,  -54,  145,  149,  640,  155,
  431,    0,  137,    0,  156,    0,  140,  144,  115,    0,
 -218,  397,    0,  728,    0,  -56,  754,    0,    0,    0,
 -105,  463,  483,    0,  170,    0,   48,  174,  -44,    0,
  178,  582, -104,    0,    0,  111,    0,  111,    0,    0,
    0,    0,  -79,  582,    0,    0,    0,  161,  131,  162,
  131,  -14,  182,    0,  167,    0,    0,  -58,    0,    0,
 -173,    0,    0,  649,  765,  168,  658,  251,    0,    0,
    0,  141,  131,  131,  131, -147,  582,    0,  582,    0,
  -22,    0,  200,    0,  207,  230,    0,    0,  131,  131,
    0,  774,  214,  728,   33,  226,  667,    0,    0,  785,
  794,   26,    0,    0,    0,  264,  247,  582,    0,   41,
   52,    0,    0,    0,    0,    0,  268,  728,   78,  676,
    0,   79,  -55,  805,  581,  728,  728,    0,  -24,  141,
    0, -209,    0,    0,    0,  685,    0,  281,    0,    0,
 -150,  728,  728,  694,  703,  712,   63,    0,    0,  288,
    0,    0,   86,    0,    0,  721,  492,    0,    0,    0,
    0,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  616,  627,    0,    0,    0,    0,
    0, -182,    0,    0,    0,  265,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    1,    0,    0,    0,    0,    0,    0,    0,    0,  169,
   77,    0,    0,  349,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  814,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  315,    0,    1,    0,  101,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  364,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  287,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  193,    0,  324,    0,
   23,    0,    0,    0,    0,  123,    0,  147,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  303,    0, -125,
    0,    0,  225,    0,  319,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   55,    0,    0,  315,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  243,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   55,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  593,  459,    0,  597,   20,    0,    0,  -69,  493,  185,
    0,  672,  528,    0,    0,    0,    0,  289,  291,  -21,
    5,  152,    0,   39,  589,    0,
};
final static int YYTABLESIZE=1091;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                        184,
   86,   76,  200,  251,  157,  132,  133,   86,  113,   45,
   43,   31,   44,  131,   46,   30,   80,    1,   33,  257,
   80,   87,   89,    7,    8,   86,   55,   45,   43,   32,
   44,  128,   46,   38,   83,   79,   80,  169,    2,   12,
   84,   86,   86,   86,   86,   86,  260,   86,   88,   89,
   90,  130,   73,   74,   95,   82,  261,   35,  170,   86,
   86,  178,   86,   89,   89,   89,   89,   89,  258,   89,
   86,   36,   45,   43,   39,   44,   75,   46,  146,  148,
   20,   89,   89,   67,   89,   92,   86,    7,    8,  116,
  100,   44,  101,   86,   20,   95,   95,   95,   95,   95,
   76,   95,   63,   12,   62,  264,  150,  152,  217,  265,
  218,  110,   60,   95,   95,   89,   95,   75,  219,   75,
   75,   75,   73,  111,   47,  154,   45,   43,   69,   44,
  123,   46,  123,  155,   64,   75,   75,   36,   75,   81,
  123,   76,  123,   76,   76,   76,   74,   95,   83,  163,
  120,  108,  102,  187,   84,    7,    8,  103,  126,   76,
   76,  188,   76,   73,  125,   73,   73,   73,   70,   75,
   86,   12,   45,   43,  134,   44,  141,   46,  189,   91,
   71,   73,   73,   72,   73,  158,  190,   74,  159,   74,
   74,   74,   71,   76,  161,  164,  165,  193,  166,  195,
  196,  156,  167,  176,  250,   74,   74,  168,   74,   70,
  181,  183,   70,  199,  182,   73,   86,  185,   45,  192,
  194,   44,  197,   46,  111,  198,  205,   70,   70,  120,
   70,  212,   77,   71,    7,    8,   71,   40,   75,   74,
  223,   91,  110,  222,   41,   42,  112,  224,  129,   78,
   12,   71,   71,   78,   71,   40,   86,   86,   86,   86,
   86,   70,   41,   42,   48,   86,   86,   86,   86,   78,
  225,   86,  229,   86,   86,   86,   86,   86,   89,   89,
   89,   89,   89,  111,  232,   71,   64,   89,   89,   89,
   89,  209,  231,   89,  171,   89,   89,   89,   89,   89,
   40,  110,   54,  238,  240,  241,  243,   41,   42,  208,
   95,   95,   95,   95,   95,   61,   40,  244,   49,   95,
   95,   95,   95,   85,   42,   95,  245,   95,   95,   95,
   95,   95,   75,   75,   75,   75,   75,  247,  249,  263,
  271,   75,   75,   75,   75,  273,  272,   75,    4,   75,
   75,   75,   75,   75,   40,   38,   76,   76,   76,   76,
   76,   41,   42,    5,   37,   76,   76,   76,   76,  216,
  136,   76,  137,   76,   76,   76,   76,   76,   73,   73,
   73,   73,   73,    0,    0,  104,    0,   73,   73,   73,
   73,  259,  142,   73,    0,   73,   73,   73,   73,   73,
   40,    0,   74,   74,   74,   74,   74,   41,   42,    0,
   86,   74,   74,   74,   74,   44,    0,   74,    0,   74,
   74,   74,   74,   74,   70,   70,   70,   70,   70,   97,
    0,   98,  145,   70,   70,   70,   70,  172,    0,   70,
  171,   70,   70,   70,   70,   70,   40,    0,   71,   71,
   71,   71,   71,   85,   42,    0,    0,   71,   71,   71,
   71,    0,    0,   71,   29,   71,   71,   71,   71,   71,
  162,    0,   45,   43,    0,   44,   54,   46,    0,    0,
  111,  111,  111,   86,  111,    0,    0,    0,   44,  111,
  111,  111,  111,    0,    0,  111,    0,    0,  110,  110,
  110,  111,  110,  179,    0,    0,  171,  110,  110,  110,
  110,    7,    8,  110,    0,  109,    0,    0,    0,  110,
   48,   48,   48,  180,   48,    0,  171,   12,    0,   48,
   48,   48,   48,    0,    0,   48,    0,    0,    0,    0,
    0,   48,   64,   64,   64,    0,   64,   58,    0,    0,
   66,   64,   64,   64,   64,    0,   66,   64,   54,   54,
   54,    0,   54,   64,    0,    0,    0,   54,   54,   54,
   54,    0,    0,   54,   49,   49,   49,    0,   49,   54,
   58,   66,  174,   49,   49,   49,   49,    0,    0,   49,
    0,   86,    0,   45,    5,   49,   44,   86,   46,   45,
    0,   17,   44,   57,   46,    0,    0,   34,   17,   19,
   57,   20,    0,    0,  173,   21,   19,    0,   20,   58,
    0,   28,   21,   70,  173,  173,  149,    0,   28,    0,
    0,   58,    0,    0,    0,  207,   66,    0,    0,    0,
   40,  105,   93,   94,   95,   96,   17,   85,   42,   65,
    0,    0,    0,    0,   19,    0,   20,    7,    8,    0,
   21,    0,  230,  201,  127,  121,   28,    0,    0,   58,
  173,  121,  121,   12,    0,    0,   56,   17,    0,   57,
  143,   58,    0,    0,    0,   19,  246,   20,    0,    0,
    0,   21,  153,  254,  255,  256,    0,   28,    0,  151,
   40,   66,    0,    0,    0,    0,    0,   41,   42,    0,
  266,  267,    0,   40,   58,    0,   58,  175,  121,    0,
   85,   42,    0,    7,    8,    0,  107,  121,  121,  121,
  186,  114,  117,  118,   66,  119,    0,    0,    0,   12,
    0,    0,  191,    7,    8,   58,    0,  275,   17,    0,
    0,  276,  135,    0,  140,    0,   19,   66,   20,   12,
    0,    0,   21,    0,  202,    0,    0,  121,   28,    0,
  144,  210,  211,   66,  121,  220,   17,  221,    0,   68,
    0,   66,   66,   66,   19,    0,   20,    0,    0,   17,
   21,    0,  106,   66,   66,    0,   28,   19,    0,   20,
  234,  235,    0,   21,    0,    0,  242,  147,    0,   28,
   17,    0,   18,    0,    7,    8,    9,   10,   19,    0,
   20,   40,   11,    0,   21,    0,    0,   40,   85,   42,
   22,    0,    0,    0,   85,   42,    0,   17,   17,  253,
   57,    7,    8,    9,   10,   19,   19,   20,   20,   11,
    0,   21,   21,    0,  214,  215,  140,   22,   28,    0,
    0,    0,    0,    6,    0,    7,    8,    9,   10,    0,
  226,  227,   16,   11,   16,    0,   16,   16,   16,   16,
   16,   12,   16,   17,   16,   17,   16,   17,   17,   17,
   17,   17,   16,   17,    0,   17,   17,   17,    0,  160,
    0,    0,    0,   17,   19,   17,   20,    0,  203,    0,
   21,    0,    0,   19,   17,   20,   28,  206,    0,   21,
    0,    0,   19,   17,   20,   28,  233,    0,   21,    0,
    0,   19,   17,   20,   28,  248,    0,   21,    0,    0,
   19,   17,   20,   28,  262,    0,   21,    0,    0,   19,
   17,   20,   28,  268,    0,   21,    0,    0,   19,   17,
   20,   28,  269,    0,   21,    0,    0,   19,   17,   20,
   28,  270,    0,   21,    0,    0,   19,   17,   20,   28,
  274,    0,   21,    0,   17,   19,    0,   20,   28,    0,
    0,   21,   19,    0,   20,    0,    0,   28,   21,    0,
    0,    0,    0,  124,   28,    7,    8,    9,   10,    0,
    0,    0,  177,   11,    7,    8,    9,   10,    0,    0,
    0,   12,   11,  204,    0,    7,    8,    9,   10,    0,
   12,    0,  228,   11,    7,    8,    9,   10,    0,    0,
    0,   12,   11,  236,    0,    7,    8,    9,   10,    0,
   12,    0,  237,   11,    7,    8,    9,   10,    0,    0,
    0,   12,   11,  252,    0,    7,    8,    9,   10,    0,
   12,    0,    8,   11,    8,    8,    8,    8,    0,    0,
    0,   12,    8,    0,    0,    0,    0,    0,    0,    0,
    8,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         44,
    0,   40,   61,   59,   59,   75,   76,   40,   41,   42,
   43,  259,   45,   40,   47,  277,   44,  256,  256,   44,
   44,   43,    0,  261,  262,   40,   40,   42,   43,  277,
   45,   59,   47,   59,   40,   59,   44,  256,  277,  277,
   46,   41,   42,   43,   44,   45,  256,   47,   44,   45,
   46,   59,   33,   34,    0,   61,  266,  263,  277,   59,
   60,  131,   62,   41,   42,   43,   44,   45,   93,   47,
   40,  277,   42,   43,   59,   45,    0,   47,  100,  101,
  263,   59,   60,   59,   62,   47,   40,  261,  262,   59,
   43,   45,   45,   93,  277,   41,   42,   43,   44,   45,
    0,   47,   59,  277,   61,  256,  102,  103,  256,  260,
  258,  256,   40,   59,   60,   93,   62,   41,  266,   43,
   44,   45,    0,  268,   40,  258,   42,   43,   40,   45,
  256,   47,  258,  266,   91,   59,   60,  277,   62,   40,
  266,   41,  268,   43,   44,   45,    0,   93,   40,  111,
  256,  268,   42,  258,   46,  261,  262,   47,  256,   59,
   60,  266,   62,   41,   59,   43,   44,   45,    0,   93,
   40,  277,   42,   43,  277,   45,  277,   47,  258,  256,
  256,   59,   60,  259,   62,   41,  266,   41,   40,   43,
   44,   45,    0,   93,   40,   59,   41,  159,   59,  161,
  162,  256,   59,  260,  260,   59,   60,   93,   62,   41,
   41,  256,   44,  272,   41,   93,   40,   40,   42,   59,
   59,   45,   41,   47,    0,   59,   59,   59,   60,  256,
   62,   91,  256,   41,  261,  262,   44,  270,  277,   93,
   41,  256,    0,  266,  277,  278,  279,   41,  256,  277,
  277,   59,   60,  277,   62,  270,  256,  257,  258,  259,
  260,   93,  277,  278,    0,  265,  266,  267,  268,  277,
   41,  271,   59,  273,  274,  275,  276,  277,  256,  257,
  258,  259,  260,   59,   59,   93,    0,  265,  266,  267,
  268,   41,  260,  271,   44,  273,  274,  275,  276,  277,
  270,   59,    0,  278,   41,   59,  266,  277,  278,   59,
  256,  257,  258,  259,  260,  272,  270,  266,    0,  265,
  266,  267,  268,  277,  278,  271,   59,  273,  274,  275,
  276,  277,  256,  257,  258,  259,  260,  260,  260,   59,
  278,  265,  266,  267,  268,  260,   59,  271,    0,  273,
  274,  275,  276,  277,  270,   41,  256,  257,  258,  259,
  260,  277,  278,    0,   41,  265,  266,  267,  268,  185,
   82,  271,   82,  273,  274,  275,  276,  277,  256,  257,
  258,  259,  260,   -1,   -1,   41,   -1,  265,  266,  267,
  268,  240,   41,  271,   -1,  273,  274,  275,  276,  277,
  270,   -1,  256,  257,  258,  259,  260,  277,  278,   -1,
   40,  265,  266,  267,  268,   45,   -1,  271,   -1,  273,
  274,  275,  276,  277,  256,  257,  258,  259,  260,   60,
   -1,   62,  256,  265,  266,  267,  268,   41,   -1,  271,
   44,  273,  274,  275,  276,  277,  270,   -1,  256,  257,
  258,  259,  260,  277,  278,   -1,   -1,  265,  266,  267,
  268,   -1,   -1,  271,    6,  273,  274,  275,  276,  277,
   40,   -1,   42,   43,   -1,   45,   18,   47,   -1,   -1,
  256,  257,  258,   40,  260,   -1,   -1,   -1,   45,  265,
  266,  267,  268,   -1,   -1,  271,   -1,   -1,  256,  257,
  258,  277,  260,   41,   -1,   -1,   44,  265,  266,  267,
  268,  261,  262,  271,   -1,   57,   -1,   -1,   -1,  277,
  256,  257,  258,   41,  260,   -1,   44,  277,   -1,  265,
  266,  267,  268,   -1,   -1,  271,   -1,   -1,   -1,   -1,
   -1,  277,  256,  257,  258,   -1,  260,   20,   -1,   -1,
   23,  265,  266,  267,  268,   -1,   29,  271,  256,  257,
  258,   -1,  260,  277,   -1,   -1,   -1,  265,  266,  267,
  268,   -1,   -1,  271,  256,  257,  258,   -1,  260,  277,
   53,   54,  124,  265,  266,  267,  268,   -1,   -1,  271,
   -1,   40,   -1,   42,    2,  277,   45,   40,   47,   42,
   -1,  257,   45,  259,   47,   -1,   -1,   11,  257,  265,
  259,  267,   -1,   -1,  122,  271,  265,   -1,  267,   92,
   -1,  277,  271,   31,  132,  133,  256,   -1,  277,   -1,
   -1,  104,   -1,   -1,   -1,  177,  109,   -1,   -1,   -1,
  270,   53,  273,  274,  275,  276,  257,  277,  278,  260,
   -1,   -1,   -1,   -1,  265,   -1,  267,  261,  262,   -1,
  271,   -1,  204,  171,   72,   69,  277,   -1,   -1,  142,
  178,   75,   76,  277,   -1,   -1,  256,  257,   -1,  259,
   92,  154,   -1,   -1,   -1,  265,  228,  267,   -1,   -1,
   -1,  271,  104,  235,  236,  237,   -1,  277,   -1,  256,
  270,  174,   -1,   -1,   -1,   -1,   -1,  277,  278,   -1,
  252,  253,   -1,  270,  187,   -1,  189,  125,  122,   -1,
  277,  278,   -1,  261,  262,   -1,   55,  131,  132,  133,
  142,   60,   61,   62,  207,   64,   -1,   -1,   -1,  277,
   -1,   -1,  154,  261,  262,  218,   -1,  256,  257,   -1,
   -1,  260,   81,   -1,   83,   -1,  265,  230,  267,  277,
   -1,   -1,  271,   -1,  172,   -1,   -1,  171,  277,   -1,
   99,  179,  180,  246,  178,  187,  257,  189,   -1,  260,
   -1,  254,  255,  256,  265,   -1,  267,   -1,   -1,  257,
  271,   -1,  260,  266,  267,   -1,  277,  265,   -1,  267,
  208,  209,   -1,  271,   -1,   -1,  218,  256,   -1,  277,
  257,   -1,  259,   -1,  261,  262,  263,  264,  265,   -1,
  267,  270,  269,   -1,  271,   -1,   -1,  270,  277,  278,
  277,   -1,   -1,   -1,  277,  278,   -1,  257,  257,  259,
  259,  261,  262,  263,  264,  265,  265,  267,  267,  269,
   -1,  271,  271,   -1,  183,  184,  185,  277,  277,   -1,
   -1,   -1,   -1,  259,   -1,  261,  262,  263,  264,   -1,
  199,  200,  257,  269,  259,   -1,  261,  262,  263,  264,
  265,  277,  267,  257,  269,  259,  271,  261,  262,  263,
  264,  265,  277,  267,   -1,  269,  257,  271,   -1,  260,
   -1,   -1,   -1,  277,  265,  257,  267,   -1,  260,   -1,
  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,
   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,
   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,
  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,
  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,
  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,
  277,  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,
  260,   -1,  271,   -1,  257,  265,   -1,  267,  277,   -1,
   -1,  271,  265,   -1,  267,   -1,   -1,  277,  271,   -1,
   -1,   -1,   -1,  259,  277,  261,  262,  263,  264,   -1,
   -1,   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,
   -1,  277,  269,  259,   -1,  261,  262,  263,  264,   -1,
  277,   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,
   -1,  277,  269,  259,   -1,  261,  262,  263,  264,   -1,
  277,   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,
   -1,  277,  269,  259,   -1,  261,  262,  263,  264,   -1,
  277,   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,
   -1,  277,  269,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  277,
};
}
final static short YYFINAL=3;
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
"programa : ID declarative_sentences BEGIN exe_sentences END ';'",
"programa : error declarative_sentences BEGIN exe_sentences END",
"programa : ID declarative_sentences exe_sentences END",
"programa : ID declarative_sentences BEGIN exe_sentences",
"programa : ID declarative_sentences BEGIN exe_sentences END",
"programa : ID declarative_sentences BEGIN exe_sentences END error",
"declarative_sentences : declarative_sentences declarative_sentence",
"declarative_sentences :",
"declarative_sentence : type variables_list ';'",
"declarative_sentence : COMPTIME type variables_list ';'",
"declarative_sentence : func_declaration ';'",
"declarative_sentence : class_declaration ';'",
"declarative_sentence : type variables_list error",
"declarative_sentence : COMPTIME type variables_list error",
"declarative_sentence : COMPTIME error variables_list ';'",
"declarative_sentence : func_declaration",
"declarative_sentence : class_declaration",
"type : USHORTINT",
"type : DOUBLEF",
"type : ID",
"variables_list : variables_list ',' ID",
"variables_list : ID",
"variables_list : variables_list ID",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID formal_parameters ')' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ';' declarative_sentences BEGIN exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences exe_sentences END",
"func_declaration : type FUNCTION ID '(' formal_parameters ')' declarative_sentences BEGIN exe_sentences error",
"formal_parameters : formal_parameters ',' formal_parameter",
"formal_parameters : formal_parameter",
"formal_parameters : formal_parameters formal_parameter",
"formal_parameters : error",
"formal_parameter : type ID",
"formal_parameter : type error",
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
"class_declaration : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' END",
"class_declaration : CLASS BEGIN declarative_sentences BEGIN exe_sentences END ';' END",
"class_declaration : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END END",
"class_declaration : CLASS ID error ';' declarative_sentences BEGIN exe_sentences END ';' END",
"class_declaration : CLASS ID BEGIN error END ';' END",
"class_declaration : CLASS ID BEGIN declarative_sentences BEGIN exe_sentences END ';' error",
"class_declaration : CLASS ID BEGIN declarative_sentences BEGIN END ';' END",
"assignation : ID ASSIG expression ';'",
"assignation : ID '[' expression ']' '=' expression ';'",
"assignation : ID ASSIG expression",
"assignation : ID ASSIG ';'",
"assignation : ID '[' expression ']' ASSIG expression",
"assignation : ID '=' expression ';'",
"assignation : ID ';'",
"expression : inline_assig",
"expression : arith_expr",
"inline_assig : ID '=' arith_expr",
"inline_assig : ID '=' inline_assig",
"arith_expr : arith_expr '+' term",
"arith_expr : arith_expr '-' term",
"arith_expr : term",
"arith_expr : '+' term",
"arith_expr : arith_expr '+' error",
"arith_expr : arith_expr '-' error",
"term : term '*' factor",
"term : term '/' factor",
"term : factor",
"term : '*' factor",
"term : '/' factor",
"term : term '*' error",
"term : term '/' error",
"factor : ID",
"factor : CTE",
"factor : '-' factor",
"factor : ID '.' ID",
"factor : ID '(' real_parameters ')' parameters_order",
"factor : ID '.' ID '(' real_parameters ')' parameters_order",
"factor : TOUS '(' expression ')'",
"factor : '(' error",
"parameters_order : '[' constants_list ']'",
"parameters_order :",
"constants_list : CTE",
"constants_list : constants_list ',' CTE",
"control_structure : IF '(' conditions ')' exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : REPEAT exe_sentences_block WHILE '(' conditions ')'",
"control_structure : IF conditions ')' exe_sentences_block END_IF",
"control_structure : IF '(' conditions exe_sentences_block END_IF",
"control_structure : IF conditions exe_sentences_block END_IF",
"control_structure : IF '(' conditions ')' exe_sentences_block error ';'",
"control_structure : IF '(' conditions exe_sentences_block ELSE exe_sentences_block END_IF",
"control_structure : IF conditions ')' exe_sentences_block ELSE exe_sentences_block END_IF",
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

//#line 291 "src/gramatica.y"

/* Código Java auxiliar  */


private Lexer lexer;

//guardar errores sintacticos
private java.util.List<String> syntaxErrors = new java.util.ArrayList<>();

//manejo de errores de 'error' y los propios mensajes que creamos
public boolean customErrorMade;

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
    
}

// Codigo para situaciones especificas  


private int getLineToken(Object symbolObj) {
    if (symbolObj instanceof Token) {
        return ((Token) symbolObj).getLine();
    }
    return (lexer != null) ? lexer.getCurrentLine() : -1;
}



private void reportErrorInLine(Object symbolObj, String msg){
    int startLine = (lexer != null)? lexer.getCurrentLine(): -1;

    if (symbolObj instanceof Token){
        startLine = ((Token) symbolObj). getLine();
    }

    registerSyntaxError(startLine, msg);
    customErrorMade = true;
    //reseteo de estado de error (similar a yyerrok que nos da error)
    yyerrflag = 0;
}

//para pasar el numero de linea directo
private void reportErrorInLine(int line, String msg) {
    customErrorMade = true;
    registerSyntaxError(line, msg);
    yyerrflag = 0;
}


public void registerSyntaxError(int line, String desc) {
    if(line<=0 && lexer != null){
        line = lexer.getCurrentLine();
    } 
    customErrorMade = true;
    String errorMsg = String.format("[ERROR SINTÁCTICO] Línea %d: %s", line, desc);
    System.err.println(errorMsg); //HABILITAR PARA LA IMPRESION DE LOS ERRORES SINTACTICOS
    syntaxErrors.add(errorMsg); //guarda en lista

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
    String lexeme = tokenCte.getLexeme();
    int currentLine = lexer.getCurrentLine();

    /* si es USHORTINT NO puede tener negativos */

    if (lexeme.endsWith("$us")) {   
        reportErrorInLine(tokenCte.getLine() ,"Las constantes USHORTINT no pueden ser negativas. ('-" + lexeme+"')");
        return new ParserVal(tokenCte);
    } 


    /* si es DOUBLEF puede tener negativos (con limite) */
    
    try {
        // reemplazamos 'd' a 'E' para notación la científica
        String doubleStr = "-" + lexeme.replace('d', 'E');
        double value = Double.parseDouble(doubleStr);

        boolean isOutOfRange = (value != 0.0) && (value < MIN_DOUBLEF_NEG || value > MAX_DOUBLEF_NEG); // func lamda para saber si esta fuera de rango

        if (isOutOfRange) { 
            reportErrorInLine( tokenCte.getLine(), ": DOUBLEF constante negativa fuera de rango: -" + lexeme);
            return new ParserVal(tokenCte);
        }

        // AJuste en tabla de simbolos para el valor negativo

        String negativeLexeme = "-" + lexeme;
        SymbolTableEntry positiveEntry = SymbolTable.getEntry(lexeme); //antigua direccion sin signo
        SymbolTableEntry targetEntry; //nueva direccion con su signo

        if (positiveEntry != null && positiveEntry.getRefCount() <= 1) { // no tiene referencias
            SymbolTable.removeEntry(lexeme);
            targetEntry = new SymbolTableEntry(negativeLexeme, positiveEntry.getType().toString()); //agrega devuelta porque no puede cambiar al ser 'final'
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
//#line 803 "Parser.java"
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
//#line 56 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el nombre del programa."); }
break;
case 3:
//#line 57 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'BEGIN'.");}
break;
case 4:
//#line 58 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta del delimitador 'END'.");}
break;
case 5:
//#line 59 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta de ';' luego de la palabra 'END'.");}
break;
case 6:
//#line 60 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj,"Sentencias definidas fuera del bloque de programa"); }
break;
case 9:
//#line 69 "src/gramatica.y"
{   int line = getLineToken(val_peek(2).obj);
                                                            System.out.println("Declaracion de variable/s, en linea " + line +". \n");}
break;
case 10:
//#line 71 "src/gramatica.y"
{   int line = getLineToken(val_peek(3).obj);
                                                            System.out.println("Declaracion de variable en tiempo de compilacion, en linea " + line +". \n");}
break;
case 11:
//#line 73 "src/gramatica.y"
{   int line = getLineToken(val_peek(1).obj);
                                                            System.out.println("Declaracion de funcion, en linea " + line +". \n");}
break;
case 12:
//#line 75 "src/gramatica.y"
{   int line = getLineToken(val_peek(1).obj);
                                                            System.out.println("Declaracion de clase, en linea " + line +". \n");}
break;
case 13:
//#line 78 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia.");}
break;
case 14:
//#line 79 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 15:
//#line 80 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de tipo en sentencia COMPTIME.");}
break;
case 16:
//#line 81 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la funcion.");}
break;
case 17:
//#line 82 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' luego de la palabra 'END' de la clase.");}
break;
case 23:
//#line 96 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en la declaracion de sentencias.");}
break;
case 25:
//#line 102 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el tipo de la funcion.");}
break;
case 26:
//#line 103 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el nombre de la funcion.");}
break;
case 27:
//#line 104 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el '(' en los parametros de la funcion.");}
break;
case 28:
//#line 105 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta el ')' en los parametros de la funcion.");}
break;
case 29:
//#line 106 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'BEGIN' de la funcion.");}
break;
case 30:
//#line 107 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'END' de la funcion.");}
break;
case 33:
//#line 114 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en los parametros formales de la funcion");}
break;
case 34:
//#line 115 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Parametros formales mal declarados.");}
break;
case 36:
//#line 120 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de tipo o nombre de parametro formal en declaracion de funcion.");}
break;
case 41:
//#line 132 "src/gramatica.y"
{reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros reales.");}
break;
case 44:
//#line 141 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                            System.out.println("Asignacion, en linea " + line +". \n");}
break;
case 45:
//#line 143 "src/gramatica.y"
{   int line = getLineToken(val_peek(1).obj);
                                                            System.out.println("Estructura de control, en linea " + line +". \n");}
break;
case 46:
//#line 145 "src/gramatica.y"
{   int line = getLineToken(val_peek(4).obj);
                                                            System.out.println("Print Out, en linea " + line +". \n");}
break;
case 47:
//#line 147 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                            System.out.println("Sentencia de retorno, en linea " + line +". \n");}
break;
case 48:
//#line 150 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' al final de la estructura de control.");}
break;
case 49:
//#line 151 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 50:
//#line 152 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta argumento en sentencia pout.");}
break;
case 54:
//#line 164 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 56:
//#line 170 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta el nombre de la clase.");}
break;
case 57:
//#line 171 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta de ';' luego de la palabra 'END' de la sentencia ejecutable.");}
break;
case 58:
//#line 172 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'BEGIN' de la clase.");}
break;
case 59:
//#line 173 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta del delimitador 'BEGIN' de la sentencia ejecutable");}
break;
case 60:
//#line 174 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'END'.");}
break;
case 61:
//#line 175 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta de sentencias ejecutables.");}
break;
case 64:
//#line 183 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la asignacion.");}
break;
case 65:
//#line 184 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 66:
//#line 185 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Se encontro un ':=' donde deberia haber un '='.");}
break;
case 67:
//#line 186 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Se encontro un '=' donde deberia haber un ':='.");}
break;
case 68:
//#line 187 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Se encontro un error estructural en la asignacion.");
                                                                                    System.out.println(" -- Lexico no envio la variable si no correspondia o estaba mal escrita.");}
break;
case 69:
//#line 192 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                                                        System.out.println("Asignacion en una linea, en linea " + line +". \n");}
break;
case 76:
//#line 207 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '+'"); }
break;
case 77:
//#line 208 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '+'"); }
break;
case 78:
//#line 209 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '-'"); }
break;
case 82:
//#line 217 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '*'"); }
break;
case 83:
//#line 218 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '/'"); }
break;
case 84:
//#line 219 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '*'"); }
break;
case 85:
//#line 220 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '/'"); }
break;
case 87:
//#line 226 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 88:
//#line 227 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 93:
//#line 232 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj, " Expresion invalida."); }
break;
case 98:
//#line 246 "src/gramatica.y"
{   int line = getLineToken(val_peek(5).obj);
                                                                                                        System.out.println("Sentencia IF, en linea " + line +". \n");}
break;
case 99:
//#line 248 "src/gramatica.y"
{   int line = getLineToken(val_peek(7).obj);
                                                                                                        System.out.println("Sentencia IF-ELSE, en linea " + line +". \n");}
break;
case 100:
//#line 250 "src/gramatica.y"
{   int line = getLineToken(val_peek(5).obj);
                                                                                                        System.out.println("Sentencia WHILE, en linea " + line +". \n");}
break;
case 101:
//#line 253 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 102:
//#line 254 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 103:
//#line 255 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 104:
//#line 256 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de 'END_IF'.");}
break;
case 105:
//#line 258 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en la condicion.");}
break;
case 106:
//#line 259 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el ')' en la condicion.");}
break;
case 107:
//#line 260 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 108:
//#line 261 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de 'END_IF'.");}
break;
case 109:
//#line 263 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 110:
//#line 264 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 111:
//#line 265 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 112:
//#line 266 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta la palabra 'WHILE' en la estructura de control.");}
break;
case 113:
//#line 267 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
break;
case 114:
//#line 271 "src/gramatica.y"
{   int line = getLineToken(val_peek(2).obj);
                                                                                                        System.out.println("Condicion, en linea " + line +". \n");}
break;
case 123:
//#line 287 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
break;
//#line 1258 "Parser.java"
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
