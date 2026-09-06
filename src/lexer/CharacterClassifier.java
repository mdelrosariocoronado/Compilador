
        
package lexer;

import java.util.Arrays;

public class CharacterClassifier {
/* crear valores estaticos para las categorias */ 
/* cada columna -> L   D   _   $   u   s   .   d   +   -  *   /   :   =   <   >   !   (   )   [    ]   ,   ;   '   {   }  tab  BL  SL   total 29*/
    public static final int COL_L = 0;
    public static final int COL_D = 1;
    public static final int COL_GUIONB = 2 ;
    public static final int COL_PESOS = 3 ;
    public static final int COL_U = 4 ;
    public static final int COL_S = 5;
    public static final int COL_PUNTO = 6 ;
    public static final int COL_D_EXP = 7 ;
    public static final int COL_MAS = 8;
    public static final int COL_MENOS = 9;
    public static final int COL_POR = 10 ;
    public static final int COL_DIV = 11;
    public static final int COL_DOS_PUNTOS = 12;
    public static final int COL_IGUAL = 13;
    public static final int COL_MENOR = 14;
    public static final int COL_MAYOR = 15;
    public static final int COL_DISTINTO = 16;
    public static final int COL_PARENTESIS_A = 17;
    public static final int COL_PARENTESIS_C = 18;
    public static final int COL_CORCHETE_A = 19;
    public static final int COL_CORCHETE_C = 20;
    public static final int COL_COMA = 21;
    public static final int COL_PUNTO_COMA = 22;
    public static final int COL_COMILLA = 23;
    public static final int COL_LLAVE_A = 24;
    public static final int COL_LLAVE_C = 25;
    public static final int COL_TAB = 26;
    public static final int COL_BL= 27;
    public static final int COL_SL= 28;

    //extra para control
    public static final int INVALID= -1;


    private static final int[] ASCII_MAP = new int[256];

    static {
        Arrays.fill(ASCII_MAP, INVALID);


        for (char c='a'; c <= 'z'; c++) ASCII_MAP[c] = COL_L;
        for (char c='A'; c <= 'Z'; c++) ASCII_MAP[c] = COL_L;

        ASCII_MAP['u']  = COL_U;
        ASCII_MAP['s']  = COL_S;
        ASCII_MAP['d']  = COL_D_EXP;

        for(char c = '0'; c<= '9'; c++) ASCII_MAP[c] = COL_D;

        ASCII_MAP['_']  = COL_GUIONB;
        ASCII_MAP['$']  = COL_PESOS;
        ASCII_MAP['.']  = COL_PUNTO;
        ASCII_MAP['+']  = COL_MAS;
        ASCII_MAP['-']  = COL_MENOS;
        ASCII_MAP['*']  = COL_POR;
        ASCII_MAP['/']  = COL_DIV;
        ASCII_MAP[':']  = COL_DOS_PUNTOS;
        ASCII_MAP['=']  = COL_IGUAL;
        ASCII_MAP['<']  = COL_MENOR;
        ASCII_MAP['>']  = COL_MAYOR;
        ASCII_MAP['!']  = COL_DISTINTO;
        ASCII_MAP['(']  = COL_PARENTESIS_A;
        ASCII_MAP[')']  = COL_PARENTESIS_C;
        ASCII_MAP['[']  = COL_CORCHETE_A;
        ASCII_MAP[']']  = COL_CORCHETE_C;
        ASCII_MAP['\''] = COL_COMILLA;
        ASCII_MAP[',']  = COL_COMA;
        ASCII_MAP[';']  = COL_PUNTO_COMA;
        ASCII_MAP['{']  = COL_LLAVE_A;
        ASCII_MAP['}']  = COL_LLAVE_C;
        ASCII_MAP[' ']  = COL_BL;
        ASCII_MAP['\t'] = COL_TAB;
        ASCII_MAP['\n'] = COL_SL;
        ASCII_MAP['\r'] = COL_SL;

    }

    
public CharacterClassifier(){
}

    public static int getCharColumn(char charRead){
        // todos los char se pasan como un numero (que sea menor a 256 es que sea un caracter valido)
        if(charRead<256){
            return ASCII_MAP[charRead];
        }
        return INVALID;
    }

}