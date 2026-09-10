package tables;

import java.util.HashMap;
import java.util.Map;

public class SymbolTableEntry {
    private final String lexeme;
    private String tokenType;
    private final Map<String, Object> attributes;

    public SymbolTableEntry(String lexeme, String tokenType) {
        this.lexeme = lexeme;
        this.tokenType = tokenType;
        this.attributes = new HashMap<>();
    }

    public String getLexeme() {
        return lexeme;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public void setAttribute(String key, Object value) {
        this.attributes.put(key, value);
    }

    public Object getAttribute(String key) {
        return this.attributes.get(key);
    }

    @Override
    public String toString() {
        return String.format("Lexema: '%-22s' | Tipo: %-12s | Atributos: %s", 
                lexeme, tokenType, attributes.isEmpty() ? "{}" : attributes.toString());
    }
}