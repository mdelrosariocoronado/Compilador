package assembler;

public class JumpLabels {
    private int cont = 0;

    public String newLabel(){
        cont++;
        return "Label_"+ cont;
    }
}
