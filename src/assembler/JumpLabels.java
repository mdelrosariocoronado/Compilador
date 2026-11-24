package assembler;

import java.util.ArrayList;
import java.util.List;

public class JumpLabels {
    private int cont = 0;
    private int tempIntCont = 0;
    private int tempDoubleCont = 0;
    private final List<String> tempInts = new ArrayList<>();
    private final List<String> tempDoubles = new ArrayList<>();

    public String newLabel() {
        cont++;
        return "Label_" + cont;
    }

    public String newTempInt() {
        tempIntCont++;
        String name = "@aux_arg_int_" + tempIntCont;
        tempInts.add(name);
        return name;
    }

    public String newTempDouble() {
        tempDoubleCont++;
        String name = "@aux_arg_double_" + tempDoubleCont;
        tempDoubles.add(name);
        return name;
    }

    public String generateTempDeclarations() {
        StringBuilder sb = new StringBuilder();
        for (String t : tempInts) {
            sb.append("    " + t + " DW ?\n");
        }
        for (String t : tempDoubles) {
            sb.append("    " + t + " REAL8 ?\n");
        }
        return sb.toString();
    }
}
