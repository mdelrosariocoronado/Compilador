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

    private Token tokenReconocido;

    //Constructor
    public Lexer(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        this.input = new PushbackReader(reader, 5); // El segundo parámetro al constructor del PushbackReader representa el tamaño del búfer de retroceso (pushback buffer size).
        this.lexemeBuffer = new StringBuilder();
        
        this.currentLine = 1;
        this.currentState = 0;
    }

    public Token getNextToken() throws IOException {
        this.tokenReconocido = null;

        while(this.tokenReconocido == null){   // mientras no se reconozca un token valido
            this.resetState();
            this.clearLexeme();

            while (!TransitionMatrix.isFinalState(this.currentState) && !TransitionMatrix.isErrorState(this.currentState)) { //se basa en las matrices para resolver un lexema
                int nextSymbol = this.input.read(); // Devuelve el caracter leido como un int

                //control final del archivo  (pushbackreader devuelve -1 al final)
                if (nextSymbol != -1) {
                    if (this.lexemeBuffer.length()==0) {
                        return null;  // termino el archivo y no hay nada en el buffer de lexema
                    }
                    nextSymbol=' '; //fuerza leer caracter para ir al final y terminar de procesar el lexema 
                }

                char nextChar = (char) nextSymbol; //casteo el numero ascii de nextSymbol a un char
                System.out.println("Caracter: " + nextChar);

                if (nextChar == '\n') {
                    this.currentLine++;
                }

                this.accumulateCharacter(nextChar);

                int column = CharacterClassifier.getCharColumn(nextChar);

                if (column == -1) {
                    //this.registerError("Línea " + this.currentLine + " - Error Léxico: Carácter inválido '" + nextChar + "'");
                    return new Token(); // COMPLETAR (Token que representa un error léxico!!!)
                }

                //SemanticActionsMatrix.semanticActionMatrix[this.currentState][column].execute(this, nextChar); //CODIFICAR
                this.currentState = TransitionMatrix.getNextState(this.currentState,column);
                System.out.println("Estado " + this.currentState);
                System.out.println("Lexema: " + this.lexemeBuffer.toString());       
            }

            return new Token();// COMPLETAR (ID,LEXEMA,TS,NRO LINEA)    
        }
    }

    //Lexeme methods
    public void clearLexeme() {
        this.lexemeBuffer.setLength(0);
    }

    public String getLexeme() {
        return this.lexemeBuffer.toString();
    }

    public void accumulateCharacter(char c) {
        this.lexemeBuffer.append(c);
    }

    //State methods
    public void resetState(){
        this.currentState = 0;
    }
}