package lexer.actions;

import lexer.Lexer;
import model.Token;

public class ASErr4 implements SemanticAction {

    private final SemanticAction as6; // Inyecta la AS6(check_df)que procesa constantes DOUBLEF
    
    public ASErr4(SemanticAction as6) {
        this.as6 = as6;
    }

    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        String actualLexeme = lexer.getLexeme();
        StringBuilder fixedLexeme = new StringBuilder(actualLexeme);
        String description;
        
        //comente porque no se usa
        //boolean consumedChar = false; // Indica si 'c' fue absorbido como parte del exponente

        boolean hasPoint = actualLexeme.contains(".");
        boolean hasD = actualLexeme.toLowerCase().contains("d") || c == 'd' || c == 'D';

        // Caso 1: Se olvidaron el '.' antes de la 'd' (ej: 123d5)
        if (!hasPoint && hasD) {
            if (actualLexeme.toLowerCase().endsWith("d")) {
                // Si la 'd' ya estaba en el buffer ("123d"), inserta ".0" antes de la 'd'
                int posD = fixedLexeme.toString().toLowerCase().indexOf('d');
                fixedLexeme.insert(posD, ".0"); 
            } else {
                // Si la 'd' es el carácter 'c' que acaba de ingresar, agrega ".0" y la 'd'
                fixedLexeme.append(".0").append("d");
            }

            description = "Se esperaba '.' antes de 'd' en la constante flotante '" + actualLexeme + "'. Se auto-corrige a '" + fixedLexeme + "'.";
        }

        // Caso 2: Quedó incompleto tras el punto '.' (ej: "123.")
        else if (actualLexeme.endsWith(".")) {
            fixedLexeme.append("0");
            description = "Constante flotante incompleta tras '.'. Se auto-corrige a '" + fixedLexeme + "'.";
        }

        // Caso genérico (por las dudas)
        else {
            fixedLexeme.append(".0");
            description = "Constante flotante mal formada '" + actualLexeme + "'. Se auto-corrige a '" + fixedLexeme + "'.";
        }

        lexer.registerWarning(description, actualLexeme);

        lexer.clearLexeme();
        
        for (char ch : fixedLexeme.toString().toCharArray()) {
            lexer.addCharToLexeme(ch);
        }

        // Delega a AS6 para validar el valor numérico
        return as6.doSemanticActions(c, lexer);
    }
}