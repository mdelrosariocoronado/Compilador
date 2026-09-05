package lexer;

public interface SemanticAction{
    //caracter leido y contexto del lexema (donde esta)
    
    void doSemanticActions(char c, Lexer lexer);
    
}

