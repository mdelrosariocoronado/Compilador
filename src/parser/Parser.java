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
    3,    3,    3,    3,    3,    4,    4,    4,    5,    5,
    5,    6,    6,    6,    6,    6,    6,    6,    8,    8,
    8,    9,    9,   10,   10,   11,   11,   11,    2,    2,
   13,   13,   13,   13,   13,   13,   13,   16,   16,   17,
   17,    7,    7,   14,   14,   12,   12,   19,   19,   20,
   20,   20,   20,   20,   20,   21,   21,   21,   21,   21,
   21,   21,   22,   22,   22,   22,   22,   22,   22,   23,
   23,   24,   24,   15,   15,   15,   15,   15,   15,   25,
   27,   27,   27,   27,   27,   27,   18,   18,   18,   26,
   26,
};
final static short yylen[] = {                            2,
    6,    5,    4,    4,    5,    6,    2,    0,    3,    4,
    2,    1,    3,    4,    1,    1,    1,    1,    3,    1,
    2,   10,    9,    9,    9,   10,    9,   10,    3,    1,
    2,    2,    2,    1,    0,    3,    1,    3,    2,    1,
    2,    1,    5,    1,    1,    4,    4,    1,    1,    5,
    4,    3,    2,    3,    6,    1,    1,    3,    3,    3,
    3,    1,    2,    3,    3,    3,    3,    1,    2,    2,
    3,    3,    1,    1,    2,    3,    5,    7,    4,    3,
    0,    1,    3,    7,    9,    7,    6,    8,    6,    3,
    1,    1,    1,    1,    1,    1,    6,    6,    6,    1,
    3,
};
final static short yydefred[] = {                         0,
    8,    8,    0,    0,    0,    0,   16,   17,    0,    0,
    0,   18,    7,    0,    0,   12,    0,    0,    0,    0,
    0,    0,    0,   40,    0,   42,   44,    0,    0,    0,
    8,    8,    0,   53,    0,    0,   20,    0,   11,    0,
    0,    0,    0,  100,    0,    0,    0,    0,    3,   39,
   41,    2,    0,    0,    0,   52,    0,    0,    0,   13,
   21,    9,    0,    0,    0,   74,    0,    0,    0,    0,
    0,   56,    0,    0,   68,    0,    0,    0,    0,    0,
   48,    0,   49,    0,   54,    0,    0,    0,   30,    0,
    0,   14,   10,    0,    0,    0,   19,    0,    0,    0,
    0,    0,    0,   75,   69,   70,   91,   92,   93,   94,
   95,   96,    0,    0,    0,    0,    0,    0,    6,    1,
    0,  101,    0,   47,    0,    0,   33,   32,    0,    8,
   31,    0,    0,    0,    8,    8,    0,   59,    0,    0,
    0,   37,    0,   90,   64,    0,   65,    0,   71,   66,
   72,   67,    0,   50,    0,   43,    0,   29,    0,    0,
    0,    8,    8,    0,    0,   79,    0,    0,    0,    0,
    0,    0,    0,   55,    0,   99,   98,   97,    0,    0,
    0,    0,    0,   77,   38,   36,    0,    0,   84,   86,
    0,    0,    0,    0,    0,    0,   82,    0,    0,    0,
   23,    0,    0,   27,   25,   24,    0,   80,   78,   85,
   26,   28,   22,   83,
};
final static short yydgoto[] = {                          3,
    4,   23,   13,   14,   38,   15,   16,   88,   89,  140,
  141,   71,   24,   25,   26,   84,   27,   34,   72,   73,
   74,   75,  184,  198,   76,   45,  113,
};
final static short yysindex[] = {                      -220,
    0,    0,    0,  588,  463,  464,    0,    0, -256, -224,
 -223,    0,    0, -187,  -25,    0,   19,  464,   29,  343,
   40,  -77,  361,    0,   20,    0,    0,  -77,  386,   65,
    0,    0, -153,    0, -169,  -36,    0,  -39,    0,  -14,
  415,  -14,  464,    0, -159,  -35,  -14,  -14,    0,    0,
    0,    0, -223,  597,  608,    0,  -29,  -38, -223,    0,
    0,    0, -166,   72,   49,    0,  131,  225,  225,  225,
  322,    0,   48,  -23,    0,   78,  -48,   83,  416,   73,
    0,   66,    0,   87,    0,   33, -219,   31,    0,  464,
  464,    0,    0, -223,   63,  109,    0,  -14,  -14,  -14,
 -148,   10,  -23,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  -14,   39,   85,  177,  257,  343,    0,    0,
   75,    0,  -14,    0,   76,   70,    0,    0, -223,    0,
    0,  523,  532,  -41,    0,    0,   97,    0,   48,  102,
  -31,    0,  111,    0,    0,  -23,    0,  -23,    0,    0,
    0,    0, -217,    0,  108,    0,  -14,    0,  617, -108,
 -209,    0,    0,  628,  637,    0,   64,  -14,  -14,  -14,
  343,   95,   98,    0,  464,    0,    0,    0,  648,  499,
  464,  464, -122,    0,    0,    0,  117, -107,    0,    0,
  541,  464,  464,  550,  559,  568,    0,  -22,   64,  103,
    0,  577,  334,    0,    0,    0, -113,    0,    0,    0,
    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  510,    0,    0,    0,    0,    0,
    0, -185,    0,    0,  215,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  171,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    1,    0,    0,    0,    0,    0,
    0,    0,  169,   77,    0,    0,  172,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  134,
    0,    1,  101,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  233,    0,    0,    0,  249,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  193,    0,
  136,    0,   23,    0,    0,  123,    0,  147,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   55,    0,    0,  134,
    0,  265,  287,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   55,  303,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  506,  522,    0,  566,  145,    0,    0,  -42,   45,   11,
    0,  537,  552,    0,    0,    0,    0,  151,   88,   90,
  -27,  -43,  -13,    0,   74, -109,    0,
};
final static int YYTABLESIZE=925;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                        163,
   73,   94,  129,   59,   63,   82,   69,   67,  153,   68,
  120,   70,  169,   48,   63,   95,   96,  162,  116,   62,
   30,  207,   76,  117,  104,  105,  106,   69,   67,   93,
   68,   31,   70,   39,   32,    1,  127,    7,    8,  103,
  171,   73,   73,   73,   73,   73,  177,   73,  172,  100,
  178,  134,   33,   12,   81,  101,    2,  128,   40,   73,
   73,  188,   73,   76,   76,   76,   76,   76,   42,   76,
  208,  130,  150,  152,  129,   36,   62,   18,   51,   46,
   69,   76,   76,   68,   76,   70,  146,  148,  100,   37,
  114,   18,  115,   73,  101,   81,   81,   81,   81,   81,
   63,   81,   31,  135,   53,   32,  129,   37,   80,   99,
   97,   98,  123,   81,   81,   76,   81,   62,  118,   62,
   62,   62,   60,  121,  124,  126,   69,  125,  143,   68,
  157,   70,  131,  154,  156,   62,   62,  166,   62,  131,
  131,   63,  167,   63,   63,   63,   61,   81,  173,  136,
  170,  176,  129,  189,  183,  197,  190,  199,  200,   63,
   63,  210,   63,   60,  214,   60,   60,   60,   57,   62,
    4,    5,   69,  158,   35,   68,   34,   70,  131,   57,
  187,   60,   60,   56,   60,  209,  138,   61,  139,   61,
   61,   61,   58,   63,   47,    0,  155,    0,    0,    0,
    0,    0,    0,    0,    0,   61,   61,  119,   61,   57,
    0,    0,   57,    0,   45,   60,   60,    0,    0,    7,
    8,   68,    7,    8,  168,    0,   92,   57,   57,    0,
   57,    0,   51,   58,   64,   12,   58,   61,   12,   61,
   58,   65,   66,   81,    0,    0,    0,   61,   46,    0,
    0,   58,   58,    0,   58,   64,   73,   73,   73,    0,
   73,   57,   65,   66,   87,   73,   73,   73,   73,   68,
    0,   73,    0,   73,   73,   73,   73,   73,   76,   76,
   76,    0,   76,    0,    0,   58,   89,   76,   76,   76,
   76,    7,    8,   76,  145,   76,   76,   76,   76,   76,
    0,   68,   88,    0,    0,    0,    0,   12,   64,    0,
   81,   81,   81,    0,   81,  102,   66,    0,    0,   81,
   81,   81,   81,    7,    8,   81,    0,   81,   81,   81,
   81,   81,   62,   62,   62,    0,   62,    0,    0,   12,
  147,   62,   62,   62,   62,    0,    0,   62,    0,   62,
   62,   62,   62,   62,   64,    0,   63,   63,   63,    0,
   63,  102,   66,    0,    0,   63,   63,   63,   63,    7,
    8,   63,    0,   63,   63,   63,   63,   63,   60,   60,
   60,  111,   60,  112,    0,   12,    0,   60,   60,   60,
   60,    0,    0,   60,    0,   60,   60,   60,   60,   60,
   64,    0,   61,   61,   61,    0,   61,  102,   66,    0,
    0,   61,   61,   61,   61,    0,    0,   61,    0,   61,
   61,   61,   61,   61,   57,   57,   57,    0,   57,    0,
    0,    0,  149,   57,   57,   57,   57,    0,    0,   57,
    0,   57,   57,   57,   57,   57,   64,    0,   58,   58,
   58,    0,   58,  102,   66,    0,    0,   58,   58,   58,
   58,    0,    0,   58,    0,   58,   58,   58,   58,   58,
   45,   45,   45,    0,   45,    0,    0,    0,    0,   45,
   45,   45,   45,    0,    0,   45,    0,    0,   51,   51,
   51,   45,   51,    0,   64,    0,    0,   51,   51,   51,
   51,  102,   66,   51,   46,   46,   46,    5,   46,   51,
    0,    0,  151,   46,   46,   46,   46,    0,    0,   46,
   87,   87,   87,    0,   87,   46,   64,   29,    0,   87,
   87,   87,   87,  102,   66,   87,   54,   55,    0,   41,
    0,   87,   89,   89,   89,    0,   89,    0,    0,    0,
    0,   89,   89,   89,   89,    0,    0,   89,   88,   88,
   88,    0,   88,   89,   79,    0,    0,   88,   88,   88,
   88,   44,    0,   88,   50,    0,   35,    0,   78,   88,
   50,    0,   83,   85,   86,    0,    0,    0,    0,  212,
   17,    0,   50,  213,  107,  108,  109,  110,   19,   17,
   20,   43,    0,    0,   21,    0,    0,   19,    0,   20,
   28,  132,  133,   21,    0,    0,    0,   17,   87,   28,
   49,    0,    0,   87,   87,   19,    0,   20,    0,    0,
   50,   21,    0,    0,  137,  159,  142,   28,    0,    0,
  164,  165,   17,    0,    0,   52,    0,    0,    0,  144,
   19,    0,   20,   87,    0,    0,   21,    0,    0,   87,
   87,   87,   28,    0,    0,    0,    0,  179,  180,   44,
    0,   17,   17,    0,   77,  122,    0,    0,    0,   19,
   19,   20,   20,   50,   50,   21,   21,    0,    0,    0,
    0,   28,   28,  174,   87,    0,  191,    0,    0,   87,
    0,  194,  195,  196,  185,  186,  142,    0,    0,    0,
    0,    0,    0,  202,  203,    0,    0,    0,    0,   17,
   17,   18,   44,    7,    8,    9,   10,   19,   19,   20,
   20,   11,    0,   21,   21,    0,    0,    0,    0,   22,
   28,    0,   50,    0,    0,   50,   50,   50,    0,    0,
    0,    0,    0,   50,   50,   17,    0,  193,    0,    7,
    8,    9,   10,   19,    0,   20,   15,   11,   15,   21,
   15,   15,   15,   15,   15,   22,   15,    0,   15,   17,
   15,    0,  160,    0,    0,    0,   15,   19,   17,   20,
    0,  161,    0,   21,    0,    0,   19,   17,   20,   28,
  201,    0,   21,    0,    0,   19,   17,   20,   28,  204,
    0,   21,    0,    0,   19,   17,   20,   28,  205,    0,
   21,    0,    0,   19,   17,   20,   28,  206,    0,   21,
    0,    0,   19,   17,   20,   28,  211,    0,   21,    0,
    0,   19,    0,   20,   28,    0,    6,   21,    7,    8,
    9,   10,    0,   28,    0,   90,   11,    7,    8,    9,
   10,    0,    0,    0,   12,   11,   91,    0,    7,    8,
    9,   10,    0,   12,    0,  175,   11,    7,    8,    9,
   10,    0,    0,    0,   12,   11,  181,    0,    7,    8,
    9,   10,    0,   12,    0,  182,   11,    7,    8,    9,
   10,    0,    0,    0,   12,   11,  192,    0,    7,    8,
    9,   10,    0,   12,    0,    0,   11,    0,    0,    0,
    0,    0,    0,    0,   12,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
    0,   40,   44,   40,   44,   41,   42,   43,  118,   45,
   59,   47,   44,   91,   44,   58,   59,   59,   42,   59,
  277,   44,    0,   47,   68,   69,   70,   42,   43,   59,
   45,  256,   47,   59,  259,  256,  256,  261,  262,   67,
  258,   41,   42,   43,   44,   45,  256,   47,  266,   40,
  260,   94,  277,  277,    0,   46,  277,  277,   40,   59,
   60,  171,   62,   41,   42,   43,   44,   45,   40,   47,
   93,   41,  116,  117,   44,  263,    0,  263,   59,   40,
   42,   59,   60,   45,   62,   47,  114,  115,   40,  277,
   43,  277,   45,   93,   46,   41,   42,   43,   44,   45,
    0,   47,  256,   41,   40,  259,   44,  277,  268,   61,
  277,   40,   40,   59,   60,   93,   62,   41,   41,   43,
   44,   45,    0,   41,   59,   93,   42,   41,  277,   45,
   61,   47,   88,   59,   59,   59,   60,   41,   62,   95,
   96,   41,   41,   43,   44,   45,    0,   93,   41,   41,
   40,  260,   44,   59,   91,  278,   59,   41,  266,   59,
   60,   59,   62,   41,  278,   43,   44,   45,    0,   93,
    0,    0,   42,  129,   41,   45,   41,   47,  134,   35,
  170,   59,   60,   33,   62,  199,   99,   41,   99,   43,
   44,   45,    0,   93,  272,   -1,  123,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   59,   60,  256,   62,   41,
   -1,   -1,   44,   -1,    0,   93,  256,   -1,   -1,  261,
  262,   45,  261,  262,  256,   -1,  256,   59,   60,   -1,
   62,   -1,    0,   41,  270,  277,   44,  277,  277,   93,
  277,  277,  278,  279,   -1,   -1,   -1,  277,    0,   -1,
   -1,   59,   60,   -1,   62,  270,  256,  257,  258,   -1,
  260,   93,  277,  278,    0,  265,  266,  267,  268,   45,
   -1,  271,   -1,  273,  274,  275,  276,  277,  256,  257,
  258,   -1,  260,   -1,   -1,   93,    0,  265,  266,  267,
  268,  261,  262,  271,  256,  273,  274,  275,  276,  277,
   -1,   45,    0,   -1,   -1,   -1,   -1,  277,  270,   -1,
  256,  257,  258,   -1,  260,  277,  278,   -1,   -1,  265,
  266,  267,  268,  261,  262,  271,   -1,  273,  274,  275,
  276,  277,  256,  257,  258,   -1,  260,   -1,   -1,  277,
  256,  265,  266,  267,  268,   -1,   -1,  271,   -1,  273,
  274,  275,  276,  277,  270,   -1,  256,  257,  258,   -1,
  260,  277,  278,   -1,   -1,  265,  266,  267,  268,  261,
  262,  271,   -1,  273,  274,  275,  276,  277,  256,  257,
  258,   60,  260,   62,   -1,  277,   -1,  265,  266,  267,
  268,   -1,   -1,  271,   -1,  273,  274,  275,  276,  277,
  270,   -1,  256,  257,  258,   -1,  260,  277,  278,   -1,
   -1,  265,  266,  267,  268,   -1,   -1,  271,   -1,  273,
  274,  275,  276,  277,  256,  257,  258,   -1,  260,   -1,
   -1,   -1,  256,  265,  266,  267,  268,   -1,   -1,  271,
   -1,  273,  274,  275,  276,  277,  270,   -1,  256,  257,
  258,   -1,  260,  277,  278,   -1,   -1,  265,  266,  267,
  268,   -1,   -1,  271,   -1,  273,  274,  275,  276,  277,
  256,  257,  258,   -1,  260,   -1,   -1,   -1,   -1,  265,
  266,  267,  268,   -1,   -1,  271,   -1,   -1,  256,  257,
  258,  277,  260,   -1,  270,   -1,   -1,  265,  266,  267,
  268,  277,  278,  271,  256,  257,  258,    2,  260,  277,
   -1,   -1,  256,  265,  266,  267,  268,   -1,   -1,  271,
  256,  257,  258,   -1,  260,  277,  270,    6,   -1,  265,
  266,  267,  268,  277,  278,  271,   31,   32,   -1,   18,
   -1,  277,  256,  257,  258,   -1,  260,   -1,   -1,   -1,
   -1,  265,  266,  267,  268,   -1,   -1,  271,  256,  257,
  258,   -1,  260,  277,   43,   -1,   -1,  265,  266,  267,
  268,   20,   -1,  271,   23,   -1,   11,   -1,   42,  277,
   29,   -1,   46,   47,   48,   -1,   -1,   -1,   -1,  256,
  257,   -1,   41,  260,  273,  274,  275,  276,  265,  257,
  267,  259,   -1,   -1,  271,   -1,   -1,  265,   -1,  267,
  277,   90,   91,  271,   -1,   -1,   -1,  257,   53,  277,
  260,   -1,   -1,   58,   59,  265,   -1,  267,   -1,   -1,
   79,  271,   -1,   -1,   98,  130,  100,  277,   -1,   -1,
  135,  136,  257,   -1,   -1,  260,   -1,   -1,   -1,  113,
  265,   -1,  267,   88,   -1,   -1,  271,   -1,   -1,   94,
   95,   96,  277,   -1,   -1,   -1,   -1,  162,  163,  118,
   -1,  257,  257,   -1,  260,  260,   -1,   -1,   -1,  265,
  265,  267,  267,  132,  133,  271,  271,   -1,   -1,   -1,
   -1,  277,  277,  157,  129,   -1,  175,   -1,   -1,  134,
   -1,  180,  181,  182,  168,  169,  170,   -1,   -1,   -1,
   -1,   -1,   -1,  192,  193,   -1,   -1,   -1,   -1,  257,
  257,  259,  171,  261,  262,  263,  264,  265,  265,  267,
  267,  269,   -1,  271,  271,   -1,   -1,   -1,   -1,  277,
  277,   -1,  191,   -1,   -1,  194,  195,  196,   -1,   -1,
   -1,   -1,   -1,  202,  203,  257,   -1,  259,   -1,  261,
  262,  263,  264,  265,   -1,  267,  257,  269,  259,  271,
  261,  262,  263,  264,  265,  277,  267,   -1,  269,  257,
  271,   -1,  260,   -1,   -1,   -1,  277,  265,  257,  267,
   -1,  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,
  260,   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,
   -1,  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,
  271,   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,
   -1,   -1,  265,  257,  267,  277,  260,   -1,  271,   -1,
   -1,  265,   -1,  267,  277,   -1,  259,  271,  261,  262,
  263,  264,   -1,  277,   -1,  259,  269,  261,  262,  263,
  264,   -1,   -1,   -1,  277,  269,  259,   -1,  261,  262,
  263,  264,   -1,  277,   -1,  259,  269,  261,  262,  263,
  264,   -1,   -1,   -1,  277,  269,  259,   -1,  261,  262,
  263,  264,   -1,  277,   -1,  259,  269,  261,  262,  263,
  264,   -1,   -1,   -1,  277,  269,  259,   -1,  261,  262,
  263,  264,   -1,  277,   -1,   -1,  269,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  277,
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
"declarative_sentence : class_declaration",
"declarative_sentence : type variables_list error",
"declarative_sentence : COMPTIME type variables_list error",
"declarative_sentence : func_declaration",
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
"formal_parameter : type ID",
"formal_parameter : type error",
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
"assignation : ID '[' expression ']' '=' expression",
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
"parameters_order : '[' constants_list ']'",
"parameters_order :",
"constants_list : CTE",
"constants_list : constants_list ',' CTE",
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
"class_begin_end_structure : BEGIN declarative_sentences BEGIN exe_sentences END END",
"class_begin_end_structure : BEGIN declarative_sentences BEGIN exe_sentences END error",
"class_begin_end_structure : error declarative_sentences BEGIN exe_sentences END END",
"exe_sentences_block : exe_sentence",
"exe_sentences_block : BEGIN exe_sentences END",
};

//#line 265 "src/gramatica.y"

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
        registerSyntaxError("Error de sintaxis cerca del elemento actual (" + msg + ")");
    }





// Codigo Adicional  ----------------------------------------------------------------------

public void registerSyntaxError(String desc) {
    int line;
    if(lexer != null){
        line = lexer.getCurrentLine();
    } else { line =-1;}
    String errorMsg = String.format("[ERROR SINTÁCTICO] Línea %d: %s", line, desc);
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
//#line 691 "Parser.java"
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
//#line 67 "src/gramatica.y"
{ registerSyntaxError("Falta el nombre del programa."); }
break;
case 3:
//#line 68 "src/gramatica.y"
{ registerSyntaxError(" Falta del delimitador 'BEGIN'.");}
break;
case 4:
//#line 69 "src/gramatica.y"
{ registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 5:
//#line 70 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' luego de la palabra 'END'.");}
break;
case 6:
//#line 71 "src/gramatica.y"
{ registerSyntaxError("Sentencias definidas fuera del bloque de programa"); }
break;
case 9:
//#line 80 "src/gramatica.y"
{System.out.println("Declaracion de variable/s");}
break;
case 10:
//#line 81 "src/gramatica.y"
{System.out.println("Declaracion de variable en tiempo de compilacion");}
break;
case 11:
//#line 82 "src/gramatica.y"
{System.out.println("Declaracion de funcion");}
break;
case 12:
//#line 83 "src/gramatica.y"
{System.out.println("Declaracion de clase");}
break;
case 13:
//#line 85 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 14:
//#line 86 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 15:
//#line 87 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' luego de la palabra 'END' de la funcion.");}
break;
case 21:
//#line 101 "src/gramatica.y"
{ registerSyntaxError(" Falta de ',' en la declaracion de sentencias.");}
break;
case 23:
//#line 107 "src/gramatica.y"
{ registerSyntaxError(" Falta el tipo de la funcion.");}
break;
case 24:
//#line 108 "src/gramatica.y"
{ registerSyntaxError(" Falta el nombre de la funcion.");}
break;
case 25:
//#line 109 "src/gramatica.y"
{ registerSyntaxError(" Falta el '(' en los parametros de la funcion.");}
break;
case 26:
//#line 110 "src/gramatica.y"
{ registerSyntaxError(" Falta el ')' en los parametros de la funcion.");}
break;
case 27:
//#line 111 "src/gramatica.y"
{ registerSyntaxError(" Falta del delimitador 'BEGIN' de la funcion.");}
break;
case 28:
//#line 112 "src/gramatica.y"
{ registerSyntaxError(" Falta del delimitador 'END' de la funcion.");}
break;
case 31:
//#line 119 "src/gramatica.y"
{ registerSyntaxError(" Falta de ',' en los parametros formales de la funcion");}
break;
case 33:
//#line 124 "src/gramatica.y"
{ registerSyntaxError(" Falta de tipo o nombre de parametro formal en declaracion de funcion.");}
break;
case 38:
//#line 136 "src/gramatica.y"
{registerSyntaxError(" Falta de ',' en los parametros reales.");}
break;
case 41:
//#line 145 "src/gramatica.y"
{System.out.println("Asignacion");}
break;
case 43:
//#line 147 "src/gramatica.y"
{System.out.println("Print Out");}
break;
case 44:
//#line 148 "src/gramatica.y"
{System.out.println("Sentencia de retorno");}
break;
case 45:
//#line 150 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 46:
//#line 151 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 47:
//#line 152 "src/gramatica.y"
{ registerSyntaxError(" Falta argumento en sentencia pout.");}
break;
case 51:
//#line 163 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia.");}
break;
case 53:
//#line 168 "src/gramatica.y"
{registerSyntaxError(" Falta el nombre de la clase.");}
break;
case 63:
//#line 192 "src/gramatica.y"
{ registerSyntaxError("Falta operando izquierdo para el operador '+'"); }
break;
case 64:
//#line 193 "src/gramatica.y"
{ registerSyntaxError("Falta operando derecho para el operador '+'"); }
break;
case 65:
//#line 194 "src/gramatica.y"
{ registerSyntaxError("Falta operando derecho para el operador '-'"); }
break;
case 69:
//#line 202 "src/gramatica.y"
{ registerSyntaxError("Falta operando izquierdo para el operador '*'"); }
break;
case 70:
//#line 203 "src/gramatica.y"
{ registerSyntaxError("Falta operando izquierdo para el operador '/'"); }
break;
case 71:
//#line 204 "src/gramatica.y"
{ registerSyntaxError("Falta operando derecho para el operador '*'"); }
break;
case 72:
//#line 205 "src/gramatica.y"
{ registerSyntaxError("Falta operando derecho para el operador '/'"); }
break;
case 74:
//#line 211 "src/gramatica.y"
{ yyval =val_peek(0); }
break;
case 75:
//#line 212 "src/gramatica.y"
{ yyval = negativeRangeCheck((Token) val_peek(0).obj); }
break;
case 84:
//#line 230 "src/gramatica.y"
{System.out.println("Sentencia IF");}
break;
case 85:
//#line 231 "src/gramatica.y"
{System.out.println("Sentencia IF-ELSE");}
break;
case 86:
//#line 232 "src/gramatica.y"
{System.out.println("Sentencia WHILE");}
break;
case 87:
//#line 234 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia 'IF'.");}
break;
case 88:
//#line 235 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia 'IF-ELSE'.");}
break;
case 89:
//#line 236 "src/gramatica.y"
{ registerSyntaxError(" Falta de ';' al final de la sentencia 'WHILE'.");}
break;
case 98:
//#line 255 "src/gramatica.y"
{registerSyntaxError(" Falta del delimitador 'END'.");}
break;
case 99:
//#line 256 "src/gramatica.y"
{registerSyntaxError( " Falta del delimitador 'BEGIN'.");}
break;
//#line 1028 "Parser.java"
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
