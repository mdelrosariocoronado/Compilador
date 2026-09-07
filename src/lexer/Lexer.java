package lexer;

import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;

import lexer.TransitionMatrix;
import lexer.SemanticActionsMatrix;
import model.Token;

public class Lexer{
    private final PushbackReader input;
    private final StringBuilder lexemeBuffer;

    private int currentState;
    private int currentLine;     

    //Constructor
    public Lexer(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        this.input = new PushbackReader(reader, 5); // El segundo parámetro al constructor del PushbackReader representa el tamaño del búfer de retroceso (pushback buffer size).
        this.lexemeBuffer = new StringBuilder();
        
        this.currentLine = 1;
        this.currentState = 0;
    }

    public Token getNextToken(){
        this.resetState();
        this.clearLexeme();
    
        while (!TransitionMatrix.isFinalState(this.currentState) && !TransitionMatrix.isErrorState(this.currentState)) {
            
            int nextChar = this.input.read(); // Devuelve el caracter leido como un int

            if (((nextChar != -1) && this.currentState =! TransitionMatrix.E)) { //PREGUNTAR, si al final del archivo tenemos un POUT o si nos devuelve un -1 al final.
                this.registerError();
                return new Token();
            }
            
            char nextChar = (char) nextChar; //Verificar que funcione bien!

            if (nextChar == '\n') {
                this.currentLine++;
            }

            this.accumulateCharacter(nextChar);

            int column = CharacterClassifier.getCharColumn(nextChar);

            if (column == -1) {
                this.registerError("Línea " + this.currentLine + " - Error Léxico: Carácter inválido '" + nextChar + "'");
                return new Token(); // COMPLETAR (Token que representa un error léxico!!!)
            }

            SemanticActionsMatrix.semanticActionMatrix[this.currentState][column].execute(this, nextChar); //CODIFICAR
            this.currentState = TransitionMatrix.getNextState(this.currentState,column);
        }

        return new Token();// COMPLETAR (ID,LEXEMA,TS,NRO LINEA)
    }

    //Lexeme methods
    public void clearLexeme() {
        this.lexemeBuffer.setLength(0);
    }

    public String getLexeme() {
        return this.lexemeBuffer;
    }

    public void accumulateCharacter(int c) {
        this.lexemeBuffer.append(c);
    }

    //State methods
    public void resetState(){
        this.currentState = TransitionMatrix.E;
    }
}