package tests;

public class Test {


    public void testChar(){
        char c = '@';
        int column = lexer.CharacterClassifier.getCharColumn(c);
        System.out.println("El caracter " +c + "va a la columna: " + column);
        
    }

}
