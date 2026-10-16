package tables;

import java.util.Map;  
// mapa inmutable, se aseguran de que ningún otro componente del compilador altere accidentalmente la tabla durante la ejecución. 

public class TPR {
    private static final Map<String, Integer> palabrasReservadas= Map.ofEntries(
        Map.entry("IF", 257),
        Map.entry("ELSE", 258),
        Map.entry("BEGIN", 259),
        Map.entry("END", 260),
        Map.entry("USHORTINT", 261),
        Map.entry("DOUBLEF", 262),
        Map.entry("FUNCTION", 263),
        Map.entry("CLASS", 264), 
        Map.entry("RET", 265),
        Map.entry("END_IF", 266),
        Map.entry("REPEAT",  267),
        Map.entry("WHILE", 268), 
        Map.entry("COMPTIME", 269),
        Map.entry("TOUS", 270),
        Map.entry("POUT", 271),
        Map.entry(":=", 272), //ASSIG
        Map.entry("!=", 273), //DIST
        Map.entry("==", 274), //EQUAL
        Map.entry("<=", 275), //LTE
        Map.entry(">=", 276), //GTE 
        // EN RESTO DEL PROGRAMA SE USA 277 es ID , 278 es CTE  , 279 es CHAIN
        Map.entry("EXTENDS", 280)
    );

    public static int getTokenID(String lexema){
        if (lexema == null) return -1;
        return palabrasReservadas.getOrDefault(lexema.toUpperCase(), -1);
        
    }
    
    public static boolean isPR(String lexeme) {
        if (lexeme == null) return false;
        return palabrasReservadas.containsKey(lexeme.toUpperCase());
    }
}



