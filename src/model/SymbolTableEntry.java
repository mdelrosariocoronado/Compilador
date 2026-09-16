package model;

import java.util.HashMap;
import java.util.Map;

public class SymbolTableEntry {
    private final String lexeme;
    private String tokenType;
    private final Map<String, Object> attributes;
    private int refCount;

    public SymbolTableEntry(String lexeme, String tokenType) {
        this.lexeme = lexeme;
        this.tokenType = tokenType;
        this.attributes = new HashMap<>();
        this.refCount = 1;
    }

    public String getLexeme() {
        return lexeme;
    }

    public String getTokenType() {
        return tokenType;
    }

    public int getRefCount() { 
        return refCount; 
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

    public void incrementRef() {
         this.refCount++; 
    }
    public void decrementRef() {
         if (this.refCount > 0) this.refCount--;
    }

    @Override
    public String toString() {
        return String.format("Lexema: '%-22s' | Tipo: %-12s | Atributos: %s", 
                lexeme, tokenType, attributes.isEmpty() ? "{}" : attributes.toString());
    }
}