package lexer.actions;

import lexer.Lexer;
import model.Token;

public class ASErr2 implements SemanticAction {

    private final String expectedChar;
    private final String fallbackLexeme;
    
    public ASErr2(String expectedChar) {
        this(expectedChar, null);
    }

    public ASErr2(String expectedChar, String fallbackLexeme) {
        this.expectedChar = expectedChar;
        this.fallbackLexeme = fallbackLexeme;
    }

    @Override
    public Token doSemanticActions (char c, Lexer lexer) {
        String lexeme = lexer.getLexeme();
        if (".".equals(lexeme) && Character.isLetter(c) && lexer.getLastTokenId() == 277) {
            lexer.unread(c);
            lexer.clearLexeme();
            return new Token((int) '.', ".", lexer.getCurrentLine(), null);
        }
        if ((lexeme == null || lexeme.isEmpty()) && fallbackLexeme != null) {
            lexeme = fallbackLexeme;
        }
        String foundChar = charToString(c);

        String description = "Se esperaba " + expectedChar + " luego de '" + lexeme + "', pero se encontro '" + foundChar + "'.";
        
        lexer.registerError(description, lexeme);
        
        lexer.unread(c);

        lexer.clearLexeme();
        return null;
    }

    // Representación imprimible de c por si es salto de línea o tabulación 
    private String charToString(char c) {
        switch (c) {
            case '\n': return "\\n";
            case '\r': return "\\r";
            case '\t': return "\\t";
            default: return String.valueOf(c);
        }
    }
}