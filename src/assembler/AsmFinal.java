package assembler;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class AsmFinal {
    
    private StringBuilder buffer = new StringBuilder();

    public AsmFinal append(String text){
        this.buffer.append(text);
        return this;
    }

    public void enterLine(String line){
        this.buffer.append(line).append("\n");
    }

    public void enterIndented (String instruction){
        this.buffer.append("    ").append(instruction).append("\n");
    }


    public void saveAsmFile( String path){
        File file = new File(path);
        try {
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))){
                    writer.print(this.buffer.toString());
                }
                System.out.println("[INFO] El codigo ASSEMBLER se guardo en: " + path);
        } catch (IOException e){
        System.out.println("[ERROR] No se pudo guardar el .asm: "+ e.getMessage());
        }
    }

    @Override 
    public String toString(){
        return this.buffer.toString();
    }

    public void clear(){
        this.buffer.setLength(0);
    }

}
