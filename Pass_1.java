import java.io.*;
import java.util.*;

class MnemonicTable {
    public String mnemonic;
    public String opcode;
    public int num;

    public MnemonicTable(String mnemonic, String opcode, int num) {
        this.mnemonic = mnemonic;
        this.opcode = opcode;
        this.num = num;
    }
}

public class Pass_1 {

    Map<String, MnemonicTable> is = new Hashtable<>();
    ArrayList<String> symtab = new ArrayList<>();
    ArrayList<Integer> symaddr = new ArrayList<>();
    ArrayList<String> littab = new ArrayList<>();
    ArrayList<Integer> litaddr = new ArrayList<>();
    ArrayList<Integer> pooltab = new ArrayList<>();
    int LC = 0;

    public void createIS() {
        is.put("STOP", new MnemonicTable("STOP", "00", 0));
        is.put("ADD", new MnemonicTable("ADD", "01", 0));
        is.put("SUB", new MnemonicTable("SUB", "02", 0));
        is.put("MULT", new MnemonicTable("MULT", "03", 0));
        is.put("MOVER", new MnemonicTable("MOVER", "04", 0));
        is.put("MOVEM", new MnemonicTable("MOVEM", "05", 0));
        is.put("COMP", new MnemonicTable("COMP", "06", 0));
        is.put("BC", new MnemonicTable("BC", "07", 0));
        is.put("DIV", new MnemonicTable("DIV", "08", 0));
        is.put("READ", new MnemonicTable("READ", "09", 0));
        is.put("PRINT", new MnemonicTable("PRINT", "10", 0));
    }

    public void generateIC() throws Exception {
        BufferedWriter wr = new BufferedWriter(new FileWriter("ic.txt"));
        BufferedReader br = new BufferedReader(new FileReader("input.asm"));
        String line;

        pooltab.add(0, 0);
        wr.write("---------------------\n  Intermediate Code\n---------------------\n");

        while ((line = br.readLine()) != null) {
            String[] split = line.trim().split("\\s+");
            if (split.length == 0) continue;

            // LABEL HANDLING
            if (split[0].length() > 0 && !is.containsKey(split[0]) &&
                !split[0].equals("START") && !split[0].equals("END")) {
                if (!symtab.contains(split[0])) {
                    symtab.add(split[0]);
                    symaddr.add(LC);
                } else {
                    int index = symtab.indexOf(split[0]);
                    symaddr.set(index, LC);
                }
            }

            // DIRECTIVES
            if (split.length > 1 && split[1].equals("START")) {
                LC = Integer.parseInt(split[2]);
                wr.write("(AD,01)(C," + split[2] + ")\n");
            } else if (split.length > 1 && split[1].equals("ORIGIN")) {
                LC = getAddress(split[2]);
            } else if (split.length > 1 && split[1].equals("EQU")) {
                int addr = getAddress(split[2]);
                if (!symtab.contains(split[0])) {
                    symtab.add(split[0]);
                    symaddr.add(addr);
                } else {
                    symaddr.set(symtab.indexOf(split[0]), addr);
                }
            } else if (split.length > 1 && (split[1].equals("LTORG") || split[1].equals("END"))) {
                for (int i = pooltab.get(pooltab.size() - 1); i < littab.size(); i++) {
                    if (litaddr.get(i) == 0) {
                        litaddr.set(i, LC);
                        LC++;
                    }
                }
                if (split[1].equals("LTORG")) {
                    pooltab.add(littab.size());
                    wr.write("(AD,05)\n");
                } else {
                    wr.write("(AD,04)\n");
                }
            } else if (split.length > 1 && split[1].equals("DS")) {
                LC += Integer.parseInt(split[2]);
                wr.write("(DL,01)(C," + split[2] + ")\n");
            } else if (split.length > 1 && split[1].equals("DC")) {
                LC++;
                wr.write("(DL,02)(C," + split[2].replace("'", "") + ")\n");
            } else if (split.length > 1 && is.containsKey(split[1])) {
                wr.write("(IS," + is.get(split[1]).opcode + ") ");
                // Register
                if (split.length > 2) {
                    String reg = split[2].replace(",", "");
                    switch (reg) {
                        case "AREG": wr.write("(1) "); break;
                        case "BREG": wr.write("(2) "); break;
                        case "CREG": wr.write("(3) "); break;
                        case "DREG": wr.write("(4) "); break;
                        default:
                            if (!symtab.contains(reg)) {
                                symtab.add(reg);
                                symaddr.add(0);
                            }
                            wr.write("(S," + symtab.indexOf(reg) + ") ");
                    }
                }

                // Operand (literal or symbol)
                if (split.length > 3) {
                    String operand = split[3];
                    if (operand.contains("=")) {
                        String norm = operand.replace("=", "").replace("'", "");
                        if (!littab.contains(norm)) {
                            littab.add(norm);
                            litaddr.add(0);
                        }
                        wr.write("(L," + littab.indexOf(norm) + ")");
                    } else {
                        if (!symtab.contains(operand)) {
                            symtab.add(operand);
                            symaddr.add(0);
                        }
                        wr.write("(S," + symtab.indexOf(operand) + ")");
                    }
                }
                wr.write("\n");
                LC++;
            }
        }

        wr.flush();
        wr.close();
        br.close();

        writeTable("sym.txt", "Symbol", symtab, symaddr);
        writeTable("lit.txt", "Literal", littab, litaddr);
        writePoolTable();

        // Console Output
        System.out.println("✅ Pass 1 Assembler executed successfully!");
        System.out.println("Generated files:");
        System.out.println(" - ic.txt (Intermediate Code)");
        System.out.println(" - sym.txt (Symbol Table)");
        System.out.println(" - lit.txt (Literal Table)");
        System.out.println(" - pool.txt (Pool Table)");
    }

    private int getAddress(String str) {
        int temp = 0;
        if (str.contains("+")) {
            String[] sp = str.split("\\+");
            temp = symaddr.get(symtab.indexOf(sp[0])) + Integer.parseInt(sp[1]);
        } else if (str.contains("-")) {
            String[] sp = str.split("\\-");
            temp = symaddr.get(symtab.indexOf(sp[0])) - Integer.parseInt(sp[1]);
        } else if (symtab.contains(str)) {
            temp = symaddr.get(symtab.indexOf(str));
        }
        return temp;
    }

    private void writeTable(String file, String title, ArrayList<String> names, ArrayList<Integer> addrs) throws IOException {
        BufferedWriter out = new BufferedWriter(new FileWriter(file));
        out.write("-------------------\n   " + title + " Table\n-------------------\nName    Address\n");
        for (int i = 0; i < names.size(); i++) {
            out.write(names.get(i) + "      " + addrs.get(i) + "\n");
        }
        out.close();
    }

    private void writePoolTable() throws IOException {
        BufferedWriter br3 = new BufferedWriter(new FileWriter("pool.txt"));
        br3.write("-----------------------------\n     Pool Table\n-----------------------------\nPool Index   Literal Index\n");
        for (int i = 0; i < pooltab.size(); i++) {
            br3.write("   " + i + "              " + pooltab.get(i) + "\n");
        }
        br3.close();
    }

    public static void main(String[] args) throws Exception {
        Pass_1 p = new Pass_1();
        p.createIS();
        p.generateIC();
    }
}
