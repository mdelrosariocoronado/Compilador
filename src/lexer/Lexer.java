package lexer;

import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;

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
                if (nextSymbol == -1) {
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

                
                

                int charRead = CharacterClassifier.getCharColumn(nextChar);

                if (charRead == CharacterClassifier.INVALID) { //no es reconocido por nuestro alfabeto
                    System.out.println("Caracter Invalido ");
                    this.registerError(this.currentLine,"Carácter inválido", nextChar);
                    
                    //descarta buffer y reinicia a cero
                    this.resetState();
                    this.clearLexeme();
                
                    break; //corta y pasa a asiguiente token
                }

                if (this.currentState == 0 && 
                   (charRead == CharacterClassifier.COL_BL || 
                    charRead == CharacterClassifier.COL_TAB || 
                    charRead == CharacterClassifier.COL_SL)) {  //los
                    continue;
                }
               
                this.accumulateCharacter(nextChar);

                //semanticActionMatrix.doSemanticActions(this.currentState, charRead); //CODIFICAR
                this.currentState = TransitionMatrix.getNextState(this.currentState,charRead);

                if (TransitionMatrix.isErrorState(this.currentState)){
                    //El error debio ser regisrado ante spor la accionn semantica
                    this.resetState();//reset para leer el proximo token q puede reconocerse
                    this.clearLexeme();
                }  
                
                // Si alcanzó el estado final validar que se borre uno
                

            } 

 
        }

        return this.tokenReconocido;
    }


    public int getCurrentLine() {
        return currentLine;
    }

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

    public void registerError(int lineError, String msg, char errorChar){
        
        //ErrorLexico error = new ErrorLexico(currentLine,"Caracter Invalido", "No es valido {nextChar}");
        // devuelva el error?
    }
}