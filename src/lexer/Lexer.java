package lexer;

import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;
import model.Token;
import lexer.actions.SemanticAction;

public class Lexer{
    private final PushbackReader input;
    private final StringBuilder lexemeBuffer;

    private int currentState;
    private int currentLine;     

    private Token recognizedToken;

    //Constructor
    public Lexer(String filePath) throws IOException {
        FileReader reader = new FileReader(filePath);
        this.input = new PushbackReader(reader, 5); // El segundo parámetro al constructor del PushbackReader representa el tamaño del búfer de retroceso (pushback buffer size).
        this.lexemeBuffer = new StringBuilder();
        
        this.currentLine = 1;
        this.currentState = 0;

        this.recognizedToken = null;
    }

    public Token getNextToken() throws IOException {
        this.recognizedToken = null;

        while(this.recognizedToken == null){
            this.resetState();
            this.clearLexeme();

            while (!TransitionMatrix.isFinalState(this.currentState) && !TransitionMatrix.isErrorState(this.currentState)) {
                
                int nextSymbol = this.input.read(); // Devuelve el caracter leido como un int

                // Control de fin del archivo (EOF): (pushbackreader devuelve -1 al final)
                if (nextSymbol == -1) {
                    if (this.lexemeBuffer.length() == 0) {
                        return null;    // Termino el archivo y no hay nada en el buffer de lexema
                    }
                    nextSymbol = 32;    // Remplaza el simbolo por " " para ir al estado final y procesar el lexema acumulado. 
                }

                char nextChar = (char) nextSymbol; //casteo el numero ascii de nextSymbol a un char
                int charColumn = CharacterClassifier.getCharColumn(nextChar);

                // Control de alfabeto/caracter inválido
                if (charColumn == CharacterClassifier.INVALID) {
                    this.reportError("Caracter no reconocido por el alfabeto: '" + nextChar + "'");
                    this.resetState();
                    this.clearLexeme();
                    break; // Aborta el token actual y pasa al siguiente
                }

                // Ejecutar acción semántica
                SemanticAction action = SemanticActionMatrix.getAction(this.currentState, charColumn);
                if (action != null) {
                    Token token = action.doSemanticActions(nextChar, this);
                    if (token != null) {
                        this.recognizedToken = token; // Se reconoció un token válido
                    }
                }

                // Transición de estado
                this.currentState = TransitionMatrix.getNextState(this.currentState, charColumn);

                // Si la acción semántica entregó un token, salimos del bucle interno
                if (this.recognizedToken != null) {
                    break;
                }
            } 
        }
        
        return this.recognizedToken;
    }

    // --- Métodos de gestión del Buffer ---
    
    public void clearLexeme() {
        this.lexemeBuffer.setLength(0);
    }

    public String getLexeme() {
        return this.lexemeBuffer.toString();
    }
    
    public void setLexeme(String lexeme) {
        this.lexemeBuffer.setLength(0);
        this.lexemeBuffer.append(lexeme);
    }

    public void addCharToLexeme(char c) {
        this.lexemeBuffer.append(c);
    }

    // --- Métodos de Estado y Líneas ---
    
    public void resetState(){
        this.currentState = 0;
    }

    public int getCurrentLine() {
        return this.currentLine;
    }

    public void increaseCurrentLine(){
        this.currentLine++;
    }

    // --- Gestión de Pushback ---

    public void unread(char c) {
        try {
            this.input.unread(c);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- Reporte de Mensajes ---

    public void reportError(String description) {
        System.err.println("Línea " + this.currentLine + ": " + description);
    }

    public void reportWarning(String description) {
        System.out.println("Línea " + this.currentLine + ": Warning:  " + description);
    }
    
    // public void registerError(int lineError, String msg, char errorChar){
        
    //     //ErrorLexico error = new ErrorLexico(currentLine,"Caracter Invalido", "No es valido {nextChar}");
    //     // devuelva el error?
    // }

}