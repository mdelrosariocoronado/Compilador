package lexer;

import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;

public class Lexer{
    private final PushbackReader input;
    private final StringBuilder lexemeBuffer;

    private int currentState;
    private int currentLine;

    //Constructor
    public Lexer(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        this.input = new PushbackReader(reader, 5); 
        this.lexemeBuffer = new StringBuilder();
        this.currentLine = 1;
        this.currentState = 0;
    }
    public int getNextToken(){ //COMPLETAR
        return 1;
    }
    //Lexeme methods
    public void clearLexeme() {
        this.lexemeBuffer.setLength(0);
    }

    public void accumulateCharacter(char c) {
        this.lexemeBuffer.append(c);
    }

    public String getLexeme() {
        return this.lexemeBuffer.toString();
    }

    //State methods
    public void setState(int newState){
        this.currentState = newState;
    }

    public int getCurrentState(){
        return this.currentState;
    }

    //Line methods
    public void incrementLine() {
        this.currentLine++;
    }

    public int getCurrentLine() {
            return this.currentLine;
    }
}