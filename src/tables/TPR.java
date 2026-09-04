package tables;

import java.util.Map;  
// mapa inmutable, se aseguran de que ningún otro componente del compilador altere accidentalmente la tabla durante la ejecución. 

public class TPR {
    private static final Map<String, Integer> palabrasReservadas= Map.of (
        "IF", 257,
        "ELSE", 258,
        "BEGIN", 259,
        "END", 260,
        "UNSHORTINT", 261,
        "DOUBLEF", 262,
        "FUNCTION", 263,
        "CLASS", 264, 
        "RET", 265,
        "END_IF", 266,
        "REPEAT",  267,
        "WHILE", 268, 
        "COMPTIME", 269,
        "TOUS", 270
    );

    public static int getTokenID(String lexema){
        if (lexema == null) return -1;
        return palabrasReservadas.getOrDefault(lexema.toUpperCase(), -1);
    }
    
}



