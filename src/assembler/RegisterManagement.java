package assembler;

public class RegisterManagement {
    private String[] regsNames = {"AX", "BX", "CX", "DX"};
    private boolean[] registersUsed = new boolean[4];
    //[0]: AX
    //[1]: BX
    //[2]: CX
    //[3]: DX

    public String getFreeRegs(){
        for (int i = 0; i< registersUsed.length; i++) {
            if (!registersUsed[i]) {
                registersUsed[i]=true;
                return regsNames[i];
            } 
        }
        return null; //todos ocupados, se usaria var auxiliar
    }

    public void freeRegs(String reg){
        for (int i = 0; i< regsNames.length; i++) {
            if (regsNames[i].equalsIgnoreCase(reg)) { //compara dos cadenas de texto sin distincion de mayus y minus. misma longitud y caracteres en la posicion
                registersUsed[i]= false;
                break;
            } 
        }
    }
}
