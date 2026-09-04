package tables;

import java.util.Map;  // ES DE JAVA 9? PODREMOS USARLO? SINO HASHMAP NORMAL QUE TIENE O(1) EN BUSQUEDA

public class TPR {
    private static final Map<String, Integer> palabrasReservadas= Map.of (
        "IF", 257,
        "ELSE", 258,
        "BEGIN", 259,
        "END", 260,
        "UNSHORTINT", 261,
        "DOUBLEF", 262
        //"", ,



    );

    public static int getTokenID(String lexema){
        if (lexema == null) return -1;
        return palabrasReservadas.getOrDefault(lexema.toUpperCase(), -1);
    }


    
}


