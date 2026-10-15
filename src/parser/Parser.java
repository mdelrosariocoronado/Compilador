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
    7,   14,   14,   14,   14,   14,   14,   14,   12,   18,
   18,   18,   18,   18,   18,   19,   19,   19,   19,   19,
   19,   19,   20,   20,   20,   20,   20,   20,   20,   20,
   20,   21,   21,   22,   22,   15,   15,   15,   15,   15,
   15,   15,   15,   15,   15,   15,   15,   15,   15,   15,
   15,   23,   25,   25,   25,   25,   25,   25,   24,   24,
   24,
};
final static short yylen[] = {                            2,
    6,    5,    4,    4,    5,    6,    2,    0,    3,    4,
    2,    2,    3,    4,    4,    1,    1,    1,    1,    1,
    3,    1,    2,   10,    9,    9,    9,   10,    9,   10,
    3,    1,    2,    1,    2,    2,    1,    0,    3,    1,
    3,    2,    1,    1,    2,    5,    1,    1,    4,    4,
    1,    1,    5,    4,    9,    8,    8,   10,    7,    9,
    8,    4,    7,    3,    3,    6,    4,    2,    1,    3,
    3,    1,    2,    3,    3,    3,    3,    1,    2,    2,
    3,    3,    1,    1,    2,    3,    5,    7,    3,    4,
    4,    3,    0,    1,    3,    6,    8,    6,    5,    5,
    4,    7,    7,    7,    6,    9,    5,    5,    4,    6,
    6,    3,    1,    1,    1,    1,    1,    1,    1,    4,
    3,
};
final static short yydefred[] = {                         0,
    8,    8,    0,    0,    0,    0,   18,   19,    0,    0,
    0,   20,    7,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   43,   44,    0,   47,    0,    0,    0,
    8,    0,    0,    0,    0,   22,    0,   11,   12,    0,
    0,   84,    0,    0,    0,    0,    0,    0,    0,    0,
   78,    0,    0,    0,    0,    0,  119,    0,    0,    0,
    0,   68,    0,    3,   42,   45,    2,    0,    0,    0,
    0,    0,    0,    0,    0,   13,   23,    9,    0,    0,
    0,    0,    0,    0,   85,   79,   80,    0,  113,  114,
  115,  116,  117,  118,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   51,    0,   52,
    0,   65,    0,    0,    0,   34,    0,    0,   32,    0,
    8,    0,    0,   15,   14,   10,    0,    0,    0,   21,
    0,   89,    0,    0,   40,    0,    0,    0,  112,   74,
    0,   75,    0,   81,   76,   82,   77,    0,    0,  101,
    6,    1,    0,    0,    0,    0,    0,    0,   50,    0,
   62,   67,    0,   36,   35,    0,    8,   33,    0,    0,
    0,    0,    0,    8,    8,   91,   90,    0,    0,    0,
    0,    0,    0,  100,    0,   99,    0,   53,    0,  120,
    0,    0,  107,   46,    0,    0,   31,    0,    0,    0,
    0,    0,    0,    8,    8,    0,    0,    0,   87,   41,
   39,    0,    0,    0,   96,    0,    0,  105,  111,  110,
   98,   66,    0,    0,    0,    0,   59,    0,    0,    0,
    0,    0,    0,   94,    0,    0,  102,    0,  103,  104,
   63,    0,   56,    0,   61,   57,    0,    0,    0,    0,
    0,    0,    0,   92,   88,    0,   97,   25,    0,   60,
   55,    0,    0,   29,   27,   26,   95,  106,   58,   28,
   30,   24,
};
final static short yydgoto[] = {                          3,
    4,   23,   13,   14,   37,   15,   16,  118,  119,  133,
  134,   48,   24,   25,   26,  111,   27,   49,   50,   51,
  209,  235,   52,   58,   95,
};
final static short yysindex[] = {                      -218,
    0,    0,    0,  372,  493,  333,    0,    0, -250, -247,
 -136,    0,    0, -174,   27,   50,  -14,  333,   91,  436,
   95,  -42,  316,    0,    0,   79,    0,  -42,  349,  100,
    0, -146, -112, -112,  -40,    0,  -41,    0,    0,  135,
   29,    0,  410,  -29,  -29,  -29,   85,  371,   11,   64,
    0,  300,  404,   85,  -91,  333,    0, -231,  -32,  470,
   85,    0,   85,    0,    0,    0,    0,  219,  525,  122,
  -72,  -23,   28,  -38,  219,    0,    0,    0,  -88,   85,
   85,   85,  -82,   64,    0,    0,    0,  315,    0,    0,
    0,    0,    0,    0,   85,  131,  460,  271,  319,  569,
 -109,  -53,  145,  157,  582,  164,   31,    0,  146,    0,
  179,    0,  162,  163,  139,    0, -215,   63,    0,  333,
    0,  -18,  674,    0,    0,    0,  219,  109,  155,    0,
  -37,    0,  203,  -39,    0,  213,  569,  -86,    0,    0,
   64,    0,   64,    0,    0,    0,    0,  -79,  569,    0,
    0,    0,  196,   85,  212,   85,   85,  232,    0,  226,
    0,    0,  -47,    0,    0, -106,    0,    0,  591,  683,
  233,  600,  351,    0,    0,    0,    0,  195,   85,   85,
   85, -104,  569,    0,  569,    0,   36,    0,  252,    0,
  254,  262,    0,    0,   85,   85,    0,  694,  245,  333,
   46,  248,  609,    0,    0,  703,  714,   32,    0,    0,
    0,  276,  259,  569,    0,   53,   61,    0,    0,    0,
    0,    0,  279,  333,   86,  618,    0,   87,  -52,  723,
  536,  333,  333,    0,   -9,  195,    0, -209,    0,    0,
    0,  627,    0,  280,    0,    0, -148,  333,  333,  636,
  645,  654,   71,    0,    0,  306,    0,    0,  113,    0,
    0,  663,  462,    0,    0,    0,    0,    0,    0,    0,
    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  547,  558,    0,    0,    0,    0,
    0, -134,    0,    0,    0,  227,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    1,    0,    0,    0,    0,    0,    0,    0,   77,  101,
    0,    0,  384,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  734,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  344,    0,  123,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  393,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  243,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  361,    0,   23,    0,    0,    0,    0,
  147,    0,  169,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  265,    0, -234,    0,    0,  193,    0,  287,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   55,    0,    0,
  344,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  211,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   55,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,
};
final static short yygindex[] = {                         0,
  537,    2,    0,  555,  125,    0,    0,  -22,  -78,  230,
    0,  596,  517,    0,    0,    0,    0,    0,   -4,   35,
  183,    0,   44,  511,    0,
};
final static int YYTABLESIZE=1011;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         75,
   83,  127,   79,  177,  180,  152,  247,   29,  109,   45,
   43,   31,   44,  196,   46,   44,   62,   78,   61,   53,
   79,  121,   86,  121,  106,   47,   30,   45,   43,   32,
   44,  121,   46,  121,  253,  124,  107,    1,   84,  168,
  164,   83,   83,   83,   83,   83,  256,   83,   63,  168,
  168,  128,  129,   96,   93,   97,  257,  105,    2,   83,
   83,  165,   83,   86,   86,   86,   86,   86,   82,   86,
  157,   79,   45,   43,   83,   44,   69,   46,   85,   86,
   87,   86,   86,  254,   86,   38,  126,  197,   35,   81,
   88,  141,  143,   83,  168,   93,   93,   93,   93,   93,
   72,   93,   36,  167,  173,   98,  166,  260,   39,   70,
   99,  261,   71,   93,   93,   86,   93,   69,   69,   33,
   69,  169,   73,   69,    7,    8,   45,   43,   20,   44,
   54,   46,  145,  147,   59,   69,   69,   66,   69,   68,
   12,   72,   20,   72,   72,   72,   70,   93,  149,  174,
  158,  213,  166,  214,    7,    8,  150,   72,   73,   72,
   72,  215,   72,   73,   36,   73,   73,   73,   71,   69,
   12,  183,   45,  203,   80,   44,  104,   46,  185,  184,
  121,   73,   73,  122,   73,  153,  186,   70,  130,   70,
   70,   70,  109,   72,  136,  175,  154,  189,  166,  191,
  192,  226,  151,  156,  159,   70,   70,  246,   70,   71,
  108,   71,   71,   71,   76,   73,  179,  116,  176,  160,
  161,  162,    7,    8,  195,  242,   48,   71,   71,   60,
   71,  163,  250,  251,  252,   77,   74,   40,   12,   70,
   40,  171,   64,  178,   41,   42,  108,   41,   42,  262,
  263,  109,  181,   77,  188,   40,   83,   83,   83,   83,
   83,   71,   41,   42,   54,   83,   83,   83,   83,  108,
  190,   83,  193,   83,   83,   83,   83,   83,   86,   86,
   86,   86,   86,  125,  194,  208,   49,   86,   86,   86,
   86,  201,  219,   86,  220,   86,   86,   86,   86,   86,
   40,  218,  221,  225,   77,  227,  228,   41,   42,  234,
   93,   93,   93,   93,   93,   44,  236,  237,  239,   93,
   93,   93,   93,    7,    8,   93,  240,   93,   93,   93,
   93,   93,   69,   69,   69,   69,   69,  241,  259,   12,
  100,   69,   69,   69,   69,  243,  245,   69,  267,   69,
   69,   69,   69,   69,   40,  137,   72,   72,   72,   72,
   72,   41,   42,   44,  268,   72,   72,   72,   72,    7,
    8,   72,  269,   72,   72,   72,   72,   72,   73,   73,
   73,   73,   73,    4,   38,   12,  140,   73,   73,   73,
   73,  205,    5,   73,  166,   73,   73,   73,   73,   73,
   40,   37,   70,   70,   70,   70,   70,   41,   42,  204,
  212,   70,   70,   70,   70,    7,    8,   70,  255,   70,
   70,   70,   70,   70,   71,   71,   71,   71,   71,    0,
   93,   12,   94,   71,   71,   71,   71,    0,    0,   71,
    0,   71,   71,   71,   71,   71,    0,    0,  109,  109,
  109,   45,  109,    0,   44,    0,   46,  109,  109,  109,
  109,    0,    0,  109,    0,    0,  108,  108,  108,  109,
  108,    0,    0,    0,  116,  108,  108,  108,  108,    7,
    8,  108,   48,   48,   48,    0,   48,  108,    0,    0,
    0,   48,   48,   48,   48,   12,    0,   48,   64,   64,
   64,   45,   64,   48,   44,    0,   46,   64,   64,   64,
   64,   45,   43,   64,   44,    0,   46,    0,    0,   64,
   54,   54,   54,    0,   54,    0,  144,    0,  112,   54,
   54,   54,   54,    0,    0,   54,   57,    0,    5,   65,
   40,   54,   49,   49,   49,   65,   49,   41,   42,    0,
    0,   49,   49,   49,   49,    0,   17,   49,   56,    0,
    0,    0,  101,   49,   19,   34,   20,   69,   57,   65,
   21,   17,   17,   56,  146,   64,   28,    0,    0,   19,
   19,   20,   20,    0,    0,   21,   21,    0,   40,   17,
    0,   28,   28,    0,    0,   41,   42,   19,  138,   20,
    0,    0,    0,   21,   57,   17,    0,  123,   67,   28,
  148,    7,    8,   19,    0,   20,   57,    0,    0,   21,
    0,   65,  117,    0,    0,   28,    0,   12,  117,  117,
    6,    0,    7,    8,    9,   10,    0,    0,    0,    0,
   11,    0,    0,   89,   90,   91,   92,  182,   12,  103,
    0,    0,    0,   57,  110,  113,  114,  170,  115,  187,
   17,    0,    0,  102,    0,   57,    0,    0,   19,    0,
   20,    0,  117,    0,   21,  131,  132,  135,    0,   40,
   28,  117,  117,  117,    0,   65,   41,   42,    0,    0,
  139,   55,   17,  216,   56,  217,    0,    0,    0,   57,
   19,   57,   20,  198,    0,    0,   21,    0,    0,    0,
  206,  207,   28,    0,    0,  142,    0,  271,   17,   65,
  117,  272,    0,    0,  238,    0,   19,  117,   20,   40,
   57,    0,   21,    0,    0,    0,   41,   42,   28,   40,
  230,  231,   65,    0,    0,    0,   41,   42,    0,   17,
    0,   18,    0,    7,    8,    9,   10,   19,   65,   20,
    0,   11,    0,   21,    0,    0,   65,   65,   65,   22,
    0,    0,    0,    0,  210,  211,  135,    0,   65,   65,
    0,    0,    0,  120,    0,    7,    8,    9,   10,    0,
  222,  223,   17,   11,  249,    0,    7,    8,    9,   10,
   19,   12,   20,   16,   11,   16,   21,   16,   16,   16,
   16,   16,   22,   16,   17,   16,   17,   16,   17,   17,
   17,   17,   17,   16,   17,   17,   17,   56,   17,    0,
    0,    0,    0,   19,   17,   20,    0,    0,   17,   21,
    0,  155,    0,    0,    0,   28,   19,   17,   20,    0,
  199,    0,   21,    0,    0,   19,   17,   20,   28,  202,
    0,   21,    0,    0,   19,   17,   20,   28,  229,    0,
   21,    0,    0,   19,   17,   20,   28,  244,    0,   21,
    0,    0,   19,   17,   20,   28,  258,    0,   21,    0,
    0,   19,   17,   20,   28,  264,    0,   21,    0,    0,
   19,   17,   20,   28,  265,    0,   21,    0,    0,   19,
   17,   20,   28,  266,    0,   21,    0,    0,   19,   17,
   20,   28,  270,    0,   21,    0,    0,   19,    0,   20,
   28,    0,  172,   21,    7,    8,    9,   10,    0,   28,
    0,  200,   11,    7,    8,    9,   10,    0,    0,    0,
   12,   11,  224,    0,    7,    8,    9,   10,    0,   12,
    0,  232,   11,    7,    8,    9,   10,    0,    0,    0,
   12,   11,  233,    0,    7,    8,    9,   10,    0,   12,
    0,  248,   11,    7,    8,    9,   10,    0,    0,    0,
   12,   11,    8,    0,    8,    8,    8,    8,    0,   12,
    0,    0,    8,    0,    0,    0,    0,    0,    0,    0,
    8,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         40,
    0,   40,   44,   41,   44,   59,   59,    6,   41,   42,
   43,  259,   45,   61,   47,   45,   59,   59,   61,   18,
   44,  256,    0,  258,  256,   40,  277,   42,   43,  277,
   45,  266,   47,  268,   44,   59,  268,  256,   43,  118,
  256,   41,   42,   43,   44,   45,  256,   47,   91,  128,
  129,   74,   75,   43,    0,   45,  266,   56,  277,   59,
   60,  277,   62,   41,   42,   43,   44,   45,   40,   47,
   40,   44,   42,   43,   46,   45,    0,   47,   44,   45,
   46,   59,   60,   93,   62,   59,   59,  166,  263,   61,
   47,   96,   97,   93,  173,   41,   42,   43,   44,   45,
    0,   47,  277,   41,  127,   42,   44,  256,   59,  256,
   47,  260,  259,   59,   60,   93,   62,   41,   42,  256,
   44,  120,    0,   47,  261,  262,   42,   43,  263,   45,
   40,   47,   98,   99,   40,   59,   60,   59,   62,   40,
  277,   41,  277,   43,   44,   45,    0,   93,  258,   41,
  107,  256,   44,  258,  261,  262,  266,   33,   34,   59,
   60,  266,   62,   41,  277,   43,   44,   45,    0,   93,
  277,  258,   42,  172,   40,   45,  268,   47,  258,  266,
   59,   59,   60,  256,   62,   41,  266,   41,  277,   43,
   44,   45,    0,   93,  277,   41,   40,  154,   44,  156,
  157,  200,  256,   40,   59,   59,   60,  260,   62,   41,
    0,   43,   44,   45,  256,   93,  256,  256,  256,   41,
   59,   59,  261,  262,  272,  224,    0,   59,   60,  272,
   62,   93,  231,  232,  233,  277,  277,  270,  277,   93,
  270,  260,    0,   41,  277,  278,  279,  277,  278,  248,
  249,   59,   40,  277,   59,  270,  256,  257,  258,  259,
  260,   93,  277,  278,    0,  265,  266,  267,  268,   59,
   59,  271,   41,  273,  274,  275,  276,  277,  256,  257,
  258,  259,  260,  256,   59,   91,    0,  265,  266,  267,
  268,   59,   41,  271,   41,  273,  274,  275,  276,  277,
  270,  266,   41,   59,  277,  260,   59,  277,  278,  278,
  256,  257,  258,  259,  260,   45,   41,   59,  266,  265,
  266,  267,  268,  261,  262,  271,  266,  273,  274,  275,
  276,  277,  256,  257,  258,  259,  260,   59,   59,  277,
   41,  265,  266,  267,  268,  260,  260,  271,  278,  273,
  274,  275,  276,  277,  270,   41,  256,  257,  258,  259,
  260,  277,  278,   45,   59,  265,  266,  267,  268,  261,
  262,  271,  260,  273,  274,  275,  276,  277,  256,  257,
  258,  259,  260,    0,   41,  277,  256,  265,  266,  267,
  268,   41,    0,  271,   44,  273,  274,  275,  276,  277,
  270,   41,  256,  257,  258,  259,  260,  277,  278,   59,
  181,  265,  266,  267,  268,  261,  262,  271,  236,  273,
  274,  275,  276,  277,  256,  257,  258,  259,  260,   -1,
   60,  277,   62,  265,  266,  267,  268,   -1,   -1,  271,
   -1,  273,  274,  275,  276,  277,   -1,   -1,  256,  257,
  258,   42,  260,   -1,   45,   -1,   47,  265,  266,  267,
  268,   -1,   -1,  271,   -1,   -1,  256,  257,  258,  277,
  260,   -1,   -1,   -1,  256,  265,  266,  267,  268,  261,
  262,  271,  256,  257,  258,   -1,  260,  277,   -1,   -1,
   -1,  265,  266,  267,  268,  277,   -1,  271,  256,  257,
  258,   42,  260,  277,   45,   -1,   47,  265,  266,  267,
  268,   42,   43,  271,   45,   -1,   47,   -1,   -1,  277,
  256,  257,  258,   -1,  260,   -1,  256,   -1,   59,  265,
  266,  267,  268,   -1,   -1,  271,   20,   -1,    2,   23,
  270,  277,  256,  257,  258,   29,  260,  277,  278,   -1,
   -1,  265,  266,  267,  268,   -1,  257,  271,  259,   -1,
   -1,   -1,   52,  277,  265,   11,  267,   31,   52,   53,
  271,  257,  257,  259,  256,  260,  277,   -1,   -1,  265,
  265,  267,  267,   -1,   -1,  271,  271,   -1,  270,  257,
   -1,  277,  277,   -1,   -1,  277,  278,  265,   88,  267,
   -1,   -1,   -1,  271,   88,  257,   -1,   71,  260,  277,
  100,  261,  262,  265,   -1,  267,  100,   -1,   -1,  271,
   -1,  105,   68,   -1,   -1,  277,   -1,  277,   74,   75,
  259,   -1,  261,  262,  263,  264,   -1,   -1,   -1,   -1,
  269,   -1,   -1,  273,  274,  275,  276,  137,  277,   54,
   -1,   -1,   -1,  137,   59,   60,   61,  121,   63,  149,
  257,   -1,   -1,  260,   -1,  149,   -1,   -1,  265,   -1,
  267,   -1,  118,   -1,  271,   80,   81,   82,   -1,  270,
  277,  127,  128,  129,   -1,  169,  277,  278,   -1,   -1,
   95,  256,  257,  183,  259,  185,   -1,   -1,   -1,  183,
  265,  185,  267,  167,   -1,   -1,  271,   -1,   -1,   -1,
  174,  175,  277,   -1,   -1,  256,   -1,  256,  257,  203,
  166,  260,   -1,   -1,  214,   -1,  265,  173,  267,  270,
  214,   -1,  271,   -1,   -1,   -1,  277,  278,  277,  270,
  204,  205,  226,   -1,   -1,   -1,  277,  278,   -1,  257,
   -1,  259,   -1,  261,  262,  263,  264,  265,  242,  267,
   -1,  269,   -1,  271,   -1,   -1,  250,  251,  252,  277,
   -1,   -1,   -1,   -1,  179,  180,  181,   -1,  262,  263,
   -1,   -1,   -1,  259,   -1,  261,  262,  263,  264,   -1,
  195,  196,  257,  269,  259,   -1,  261,  262,  263,  264,
  265,  277,  267,  257,  269,  259,  271,  261,  262,  263,
  264,  265,  277,  267,  257,  269,  259,  271,  261,  262,
  263,  264,  265,  277,  267,  257,  269,  259,  271,   -1,
   -1,   -1,   -1,  265,  277,  267,   -1,   -1,  257,  271,
   -1,  260,   -1,   -1,   -1,  277,  265,  257,  267,   -1,
  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,
   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,
  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,
   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,
   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,
  265,  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,
  257,  267,  277,  260,   -1,  271,   -1,   -1,  265,  257,
  267,  277,  260,   -1,  271,   -1,   -1,  265,   -1,  267,
  277,   -1,  259,  271,  261,  262,  263,  264,   -1,  277,
   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,
  277,  269,  259,   -1,  261,  262,  263,  264,   -1,  277,
   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,
  277,  269,  259,   -1,  261,  262,  263,  264,   -1,  277,
   -1,  259,  269,  261,  262,  263,  264,   -1,   -1,   -1,
  277,  269,  259,   -1,  261,  262,  263,  264,   -1,  277,
   -1,   -1,  269,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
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
"expression : arith_expr",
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
"factor : ID '=' expression",
"factor : TOUS '(' expression ')'",
"factor : TOUS '(' expression error",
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

//#line 285 "src/gramatica.y"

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




private void reportErrorInLine(Object symbolObj, String msg){
    int startLine = (lexer != null)? lexer.getCurrentLine(): -1;

    if (symbolObj instanceof Token){
        startLine = ((Token) symbolObj). getLine();
    }

     if (!syntaxErrors.isEmpty()) {
        int lastIndex = syntaxErrors.size() - 1;
        String lastError = syntaxErrors.get(lastIndex);
        if (lastError.contains("Línea " + startLine) && lastError.contains("Se produjo un error con ")) {
            syntaxErrors.remove(lastIndex);
        }
    }

    registerSyntaxError(startLine, msg);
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
//#line 810 "Parser.java"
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
{ reportErrorInLine( val_peek(4).obj," Falta el nombre del programa.");}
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
{ reportErrorInLine( val_peek(5).obj,"Sentencias definidas fuera del bloque de programa");  yyerrflag = 0; }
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
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la sentencia.");  yyerrflag = 0; }
break;
case 14:
//#line 79 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia."); yyerrflag = 0; }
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
//#line 95 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en la declaracion de sentencias.");}
break;
case 25:
//#line 101 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el tipo de la funcion.");}
break;
case 26:
//#line 102 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el nombre de la funcion.");}
break;
case 27:
//#line 103 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta el '(' en los parametros de la funcion.");}
break;
case 28:
//#line 104 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta el ')' en los parametros de la funcion.");}
break;
case 29:
//#line 105 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'BEGIN' de la funcion.");}
break;
case 30:
//#line 106 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'END' de la funcion.");  yyerrflag = 0; }
break;
case 33:
//#line 113 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de ',' en los parametros formales de la funcion");}
break;
case 34:
//#line 114 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Parametros formales mal declarados.");  yyerrflag = 0; }
break;
case 36:
//#line 119 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta de tipo o nombre de parametro formal en declaracion de funcion."); yyerrflag = 0; }
break;
case 41:
//#line 131 "src/gramatica.y"
{reportErrorInLine( val_peek(2).obj," Falta de ',' en los parametros reales.");}
break;
case 44:
//#line 140 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                            System.out.println("Asignacion, en linea " + line +". \n");}
break;
case 45:
//#line 142 "src/gramatica.y"
{   int line = getLineToken(val_peek(1).obj);
                                                            System.out.println("Estructura de control, en linea " + line +". \n");}
break;
case 46:
//#line 144 "src/gramatica.y"
{   int line = getLineToken(val_peek(4).obj);
                                                            System.out.println("Print Out, en linea " + line +". \n");}
break;
case 47:
//#line 146 "src/gramatica.y"
{   int line = getLineToken(val_peek(0).obj);
                                                            System.out.println("Sentencia de retorno, en linea " + line +". \n");}
break;
case 48:
//#line 149 "src/gramatica.y"
{ reportErrorInLine( val_peek(0).obj," Falta de ';' al final de la estructura de control.");}
break;
case 49:
//#line 150 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 50:
//#line 151 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta argumento en sentencia pout.");}
break;
case 54:
//#line 163 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Falta de ';' al final de la sentencia.");}
break;
case 56:
//#line 169 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta el nombre de la clase.");}
break;
case 57:
//#line 170 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta de ';' luego de la palabra 'END' de la sentencia ejecutable.");}
break;
case 58:
//#line 171 "src/gramatica.y"
{ reportErrorInLine( val_peek(9).obj," Falta del delimitador 'BEGIN' de la clase.");}
break;
case 59:
//#line 172 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta del delimitador 'BEGIN' de la sentencia ejecutable");}
break;
case 60:
//#line 173 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta del delimitador 'END'.");  yyerrflag = 0; }
break;
case 61:
//#line 174 "src/gramatica.y"
{ reportErrorInLine( val_peek(7).obj," Falta de sentencias ejecutables.");}
break;
case 64:
//#line 182 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' al final de la asignacion.");}
break;
case 65:
//#line 183 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de expresion en la sentencia de asignacion.");}
break;
case 66:
//#line 184 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Se encontro un ':=' donde deberia haber un '='.");}
break;
case 67:
//#line 185 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Se encontro un '=' donde deberia haber un ':='.");}
break;
case 68:
//#line 186 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Se encontro un error estructural en la asignacion.");
                                                                                    System.out.println(" -- Lexico no envio la variable si no correspondia o estaba mal escrita.");}
break;
case 73:
//#line 199 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '+'"); }
break;
case 74:
//#line 200 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '+'");  yyerrflag = 0; }
break;
case 75:
//#line 201 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '-'");  yyerrflag = 0; }
break;
case 79:
//#line 209 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '*'"); }
break;
case 80:
//#line 210 "src/gramatica.y"
{ reportErrorInLine( val_peek(1).obj," Falta operando izquierdo para el operador '/'"); }
break;
case 81:
//#line 211 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '*'");  yyerrflag = 0; }
break;
case 82:
//#line 212 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta operando derecho para el operador '/'");  yyerrflag = 0; }
break;
case 84:
//#line 218 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 85:
//#line 219 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 89:
//#line 223 "src/gramatica.y"
{   int line = getLineToken(val_peek(2).obj);
                                                                                                System.out.println("Asignacion en una linea, en linea " + line +". \n");}
break;
case 91:
//#line 226 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj, " No se cerro el partentesis de TOUS.");  yyerrflag = 0; }
break;
case 96:
//#line 240 "src/gramatica.y"
{   int line = getLineToken(val_peek(5).obj);
                                                                                                        System.out.println("Sentencia IF, en linea " + line +". \n");}
break;
case 97:
//#line 242 "src/gramatica.y"
{   int line = getLineToken(val_peek(7).obj);
                                                                                                        System.out.println("Sentencia IF-ELSE, en linea " + line +". \n");}
break;
case 98:
//#line 244 "src/gramatica.y"
{   int line = getLineToken(val_peek(5).obj);
                                                                                                        System.out.println("Sentencia WHILE, en linea " + line +". \n");}
break;
case 99:
//#line 247 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 100:
//#line 248 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 101:
//#line 249 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 102:
//#line 250 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta de 'END_IF'.");}
break;
case 103:
//#line 252 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el '(' en la condicion.");}
break;
case 104:
//#line 253 "src/gramatica.y"
{ reportErrorInLine( val_peek(6).obj," Falta el ')' en la condicion.");}
break;
case 105:
//#line 254 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 106:
//#line 255 "src/gramatica.y"
{ reportErrorInLine( val_peek(8).obj," Falta de 'END_IF'.");}
break;
case 107:
//#line 257 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el '(' en la condicion.");}
break;
case 108:
//#line 258 "src/gramatica.y"
{ reportErrorInLine( val_peek(4).obj," Falta el ')' en la condicion.");}
break;
case 109:
//#line 259 "src/gramatica.y"
{ reportErrorInLine( val_peek(3).obj," Faltan los delimitadores '(' y ')' de la condicion.");}
break;
case 110:
//#line 260 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta la palabra 'WHILE' en la estructura de control.");}
break;
case 111:
//#line 261 "src/gramatica.y"
{ reportErrorInLine( val_peek(5).obj," Falta de sentencias ejecutables luego del 'REPEAT'.");}
break;
case 112:
//#line 265 "src/gramatica.y"
{   int line = getLineToken(val_peek(2).obj);
                                                                                                        System.out.println("Condicion, en linea " + line +". \n");}
break;
case 121:
//#line 281 "src/gramatica.y"
{ reportErrorInLine( val_peek(2).obj," Falta de ';' luego de la palabra 'END' en el bloque de sentencias.");}
break;
//#line 1265 "Parser.java"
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
