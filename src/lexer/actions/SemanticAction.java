package lexer.actions;

import lexer.Lexer;
import model.Token;

@FunctionalInterface
public interface SemanticAction{
    Token doSemanticActions(char c, Lexer lexer);
}