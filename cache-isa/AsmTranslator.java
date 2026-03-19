import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.*;


public class AsmTranslator {
    HashMap<String, Integer> reg = new HashMap<>();
    HashMap<String, String> type = new HashMap<>();
    LinkedHashMap<String, String> instr = new LinkedHashMap<>();
    HashMap<String, Map<String, String>> format = new HashMap<>();
    HashMap<String, String> decodeType = new HashMap<>();
    Memory memory;
    Processor processor;
    int[] registers = new int[32];
    int endOfInstrInd = 0;

    public int getReg(int index) {
        return (index == 0) ? 0 : registers[index];
    }

    public int getReg(String name) {
        int index = reg.get(name);
        return (index == 0) ? 0 : registers[index];
    }

    public void setReg(int index, int value) {
        if (index != 0) {
            registers[index] = value;
        }
    }

    public void setReg(String name, int value) {
        int index = reg.get(name);
        if (index != 0) {
            registers[index] = value;
        }
    }

    public AsmTranslator(Processor proc) {
        processor = proc;
        this.memory = processor.memory;
        reg.put("zero", 0);
        reg.put("ra", 1);
        reg.put("sp", 2);
        reg.put("gp", 3);
        reg.put("tp", 4);
        reg.put("t0", 5);
        reg.put("t1", 6);
        reg.put("t2", 7);
        reg.put("s0", 8);
        reg.put("fp", 8);
        reg.put("s1", 9);
        reg.put("a0", 10);
        reg.put("a1", 11);
        reg.put("a2", 12);
        reg.put("a3", 13);
        reg.put("a4", 14);
        reg.put("a5", 15);
        reg.put("a6", 16);
        reg.put("a7", 17);
        reg.put("s2", 18);
        reg.put("s3", 19);
        reg.put("s4", 20);
        reg.put("s5", 21);
        reg.put("s6", 22);
        reg.put("s7", 23);
        reg.put("s8", 24);
        reg.put("s9", 25);
        reg.put("s10", 26);
        reg.put("s11", 27);
        reg.put("t3", 28);
        reg.put("t4", 29);
        reg.put("t5", 30);
        reg.put("t6", 31);

        // R-type commands (arithmetic and logical operations)
        type.put("add", "R-type");
        type.put("sub", "R-type");
        type.put("sll", "R-type");
        type.put("srl", "R-type");
        type.put("sra", "R-type");
        type.put("and", "R-type");
        type.put("or", "R-type");
        type.put("xor", "R-type");
        type.put("slt", "R-type");
        type.put("sltu", "R-type");
        type.put("mul", "R-type");
        type.put("mulh", "R-type");
        type.put("mulhsu", "R-type");
        type.put("mulhu", "R-type");
        type.put("div", "R-type");
        type.put("divu", "R-type");
        type.put("rem", "R-type");
        type.put("remu", "R-type");

        // I-type commands (immediate operations and loads)
        type.put("fence", "I-type");
        type.put("andi", "I-type");
        type.put("ori", "I-type");
        type.put("xori", "I-type");
        type.put("addi", "I-type");
        type.put("slti", "I-type");
        type.put("sltiu", "I-type");
        type.put("lw", "I-type");
        type.put("lh", "I-type");
        type.put("lb", "I-type");
        type.put("lbu", "I-type");
        type.put("lhu", "I-type");
        type.put("jalr", "I-type");
        type.put("ecall", "I-type");
        type.put("ebreak", "I-type");
        type.put("slli", "I-type");
        type.put("srli", "I-type");
        type.put("srai", "I-type");

        // S-type commands (stores)
        type.put("sw", "S-type");
        type.put("sh", "S-type");
        type.put("sb", "S-type");

        // B-type commands (conditional branches)
        type.put("beq", "B-type");
        type.put("bne", "B-type");
        type.put("blt", "B-type");
        type.put("bge", "B-type");
        type.put("bltu", "B-type");
        type.put("bgeu", "B-type");

        // U-type commands (load upper immediate and address operations)
        type.put("lui", "U-type");
        type.put("auipc", "U-type");

        // J-type commands (unconditional jumps)
        type.put("jal", "J-type");

        // R-type
        format.put("add", Map.of("func7", "0000000", "func3", "000", "opcode", "0110011"));
        format.put("sub", Map.of("func7", "0100000", "func3", "000", "opcode", "0110011"));
        format.put("sll", Map.of("func7", "0000000", "func3", "001", "opcode", "0110011"));
        format.put("srl", Map.of("func7", "0000000", "func3", "101", "opcode", "0110011"));
        format.put("sra", Map.of("func7", "0100000", "func3", "101", "opcode", "0110011"));
        format.put("and", Map.of("func7", "0000000", "func3", "111", "opcode", "0110011"));
        format.put("or", Map.of("func7", "0000000", "func3", "110", "opcode", "0110011"));
        format.put("xor", Map.of("func7", "0000000", "func3", "100", "opcode", "0110011"));
        format.put("slt", Map.of("func7", "0000000", "func3", "010", "opcode", "0110011"));
        format.put("sltu", Map.of("func7", "0000000", "func3", "011", "opcode", "0110011"));
        format.put("mul", Map.of("func7", "0000001", "func3", "000", "opcode", "0110011"));
        format.put("mulh", Map.of("func7", "0000001", "func3", "001", "opcode", "0110011"));
        format.put("mulhsu", Map.of("func7", "0000001", "func3", "010", "opcode", "0110011"));
        format.put("div", Map.of("func7", "0000001", "func3", "100", "opcode", "0110011"));
        format.put("divu", Map.of("func7", "0000001", "func3", "101", "opcode", "0110011"));
        format.put("rem", Map.of("func7", "0000001", "func3", "110", "opcode", "0110011"));
        format.put("remu", Map.of("func7", "0000001", "func3", "111", "opcode", "0110011"));
        format.put("mulhu", Map.of("opcode", "0110011", "func3", "011", "func7", "0000001"));

        decodeType.put("0110011", "R");

        // I-type
        format.put("andi", Map.of("func3", "111", "opcode", "0010011"));
        format.put("ori", Map.of("func3", "110", "opcode", "0010011"));
        format.put("xori", Map.of("func3", "100", "opcode", "0010011"));
        format.put("addi", Map.of("func3", "000", "opcode", "0010011"));
        format.put("slti", Map.of("func3", "010", "opcode", "0010011"));
        format.put("sltiu", Map.of("func3", "011", "opcode", "0010011"));

        format.put("lw", Map.of("func3", "010", "opcode", "0000011"));
        format.put("lh", Map.of("func3", "001", "opcode", "0000011"));
        format.put("lb", Map.of("func3", "000", "opcode", "0000011"));
        format.put("lbu", Map.of("func3", "100", "opcode", "0000011"));
        format.put("lhu", Map.of("func3", "101", "opcode", "0000011"));

        format.put("slli", Map.of("func3", "001", "opcode", "0010011", "func7", "0000000"));
        format.put("srli", Map.of("func3", "101", "opcode", "0010011", "func7", "0000000"));
        format.put("srai", Map.of("func3", "101", "opcode", "0010011", "func7", "0100000"));

        format.put("jalr", Map.of("func3", "000", "opcode", "1100111"));

        format.put("fence", Map.of("func3", "000", "opcode", "0001111"));
        format.put("ecall", Map.of("func3", "000", "opcode", "1110011"));
        format.put("ebreak", Map.of("func3", "000", "opcode", "1110011"));

        decodeType.put("0010011", "I");
        decodeType.put("0000011", "I");
        decodeType.put("1100111", "I1");
        decodeType.put("0001111", "I1");
        decodeType.put("1110011", "I1");

        // S-type
        format.put("sw", Map.of("opcode", "0100011", "func3", "010"));
        format.put("sh", Map.of("opcode", "0100011", "func3", "001"));
        format.put("sb", Map.of("opcode", "0100011", "func3", "000"));

        decodeType.put("0100011", "S");

        // B-type
        format.put("beq", Map.of("opcode", "1100011", "func3", "000"));
        format.put("bne", Map.of("opcode", "1100011", "func3", "001"));
        format.put("blt", Map.of("opcode", "1100011", "func3", "100"));
        format.put("bge", Map.of("opcode", "1100011", "func3", "101"));
        format.put("bltu", Map.of("opcode", "1100011", "func3", "110"));
        format.put("bgeu", Map.of("opcode", "1100011", "func3", "111"));

        decodeType.put("1100011", "B");

        // U - type
        format.put("lui", Map.of("opcode", "0110111"));
        format.put("auipc", Map.of("opcode", "0010111"));

        decodeType.put("0110111", "U");
        decodeType.put("0010111", "U");

        // J - type
        format.put("jal", Map.of("opcode", "1101111"));

        decodeType.put("1101111", "J");
    }

    public ArrayList<String> parseInputInstr(String input) throws IOException {
        ArrayList<String> arrayInstr = new ArrayList<>();
        try (Reader reader = new FileReader(input)) {
            StringBuilder token = new StringBuilder();
            StringBuilder instr = new StringBuilder();
            int chInt;

            while ((chInt = reader.read()) != -1) {
                char ch = (char) chInt;

                if (Character.isWhitespace(ch) || ch == ',') {
                    if (!token.isEmpty()) {
                        String tokenStr = token.toString();
                        if (format.containsKey(tokenStr)) {
                            if (!instr.isEmpty()) {
                                arrayInstr.add(instr.toString().trim());
                                instr.setLength(0);
                            }
                            instr.append(tokenStr);
                        } else {
                            if (!instr.isEmpty()) {
                                instr.append(" ");
                            }
                            instr.append(tokenStr);
                        }
                        token.setLength(0);
                    }
                } else {
                    token.append(ch);
                }
            }
            if (!token.isEmpty()) {
                if (!instr.isEmpty()) {
                    instr.append(" ");
                }
                instr.append(token);
            }
            if (!instr.isEmpty()) {
                arrayInstr.add(instr.toString().trim());
            }
        }
        return arrayInstr;
    }


    public void startSimulation() {
        setPC(0x10000);
        int pointer = getPC();
        while (pointer < endOfInstrInd && pointer >= 0x10000) {
            String instr = this.instr.get(extend(Integer.toBinaryString(processor.read(pointer, 4)), 32));
            execute(instr.split(" "));
            if (getPC() < 0x10000 || getPC() > endOfInstrInd) {
                break;
            }
            if (!instr.contains("jal") && !instr.contains("jalr")) {
                if ((!instr.contains("beq") && !instr.contains("bne") && !instr.contains("blt") &&
                        !instr.contains("bge") && !instr.contains("bltu") && !instr.contains("bgeu")) || pointer == getPC()) {
                    setPC(pointer + 4);
                }
            }
            pointer = getPC();
        }
    }

    public void loadProgram(String fileName, String out) throws IOException {
        int countOfInstr = 0;

        try (FileOutputStream writer = new FileOutputStream(out)) {
            for (String instr : parseInputInstr(fileName)) {
                countOfInstr++;
                String bimComm = translate(instr.split(" "));

                String[] str = generateHexOutput(bimComm).split(" ");

                List<String> list = new ArrayList<>(Arrays.asList(str));
                Collections.reverse(list);
                for (String bite : list) {
                    byte byteValue = (byte) (Integer.parseInt(bite, 16) & 0xFF);
                    memory.writeByte(getPC(), byteValue);
                    setPC(getPC() + 1);
                    writer.write(byteValue);
                }

                this.instr.put(extend(Integer.toBinaryString(memory.readWord(getPC() - 4)), 32), instr);
            }
        }
        setPC(0x10000);
        setReg("ra", getPC() + countOfInstr * 4);
        endOfInstrInd = getReg("ra");
    }

    public void loadProgram(String fileName) throws IOException {
        int countOfInstr = 0;

        for (String instr : parseInputInstr(fileName)) {
            countOfInstr++;
            String bimComm = translate(instr.split(" "));
            String[] str = generateHexOutput(bimComm).split(" ");
            List<String> list = new ArrayList<>(Arrays.asList(str));
            Collections.reverse(list);

            for (String bite : list) {
                byte byteValue = (byte) (Integer.parseInt(bite, 16) & 0xFF);
                memory.writeByte(getPC(), byteValue);
                setPC(getPC() + 1);
            }
            this.instr.put(extend(Integer.toBinaryString(memory.readWord(getPC() - 4)), 32), instr);
        }
        setPC(0x10000);
        setReg("ra", getPC() + countOfInstr * 4);
        endOfInstrInd = getReg("ra");
    }

    public String translate(String[] instr) {
        String op = instr[0];
        String type = this.type.get(op);
        return switch (type) {
            case "R-type" -> rTypeTranslator(op, instr[1], instr[2], instr[3]);
            case "I-type" -> {
                if (format.get(op).get("opcode").equals("0000011") ||
                        format.get(op).get("opcode").equals("1100111")) {
                    yield iTypeTranslator(op, instr[1], instr[3], parseString(instr[2]));
                } else if (op.equals("fence")) {
                    if (instr.length == 3) {
                        String pred = instr[1];
                        String succ = instr[2];
                        int predVal = 0;
                        int succVal = 0;

                        if (pred.contains("i")) {
                            predVal |= 0b1000;
                        }
                        if (pred.contains("o")) {
                            predVal |= 0b0100;
                        }
                        if (pred.contains("r")) {
                            predVal |= 0b0010;
                        }
                        if (pred.contains("w")) {
                            predVal |= 0b0001;
                        }
                        if (succ.contains("i")) {
                            succVal |= 0b1000;
                        }
                        if (succ.contains("o")) {
                            succVal |= 0b0100;
                        }
                        if (succ.contains("r")) {
                            succVal |= 0b0010;
                        }
                        if (succ.contains("w")) {
                            succVal |= 0b0001;
                        }

                        String P = extend(Integer.toBinaryString(predVal), 4);
                        String S = extend(Integer.toBinaryString(succVal), 4);
                        String opcode = format.get("fence").get("opcode");
                        String func3 = format.get("fence").get("func3");
                        String start = "0000";
                        String rs1 = "00000";
                        String rd = "00000";
                        yield start + P + S + rs1 + func3 + rd + opcode;
                    } else {
                        String P = "0000";
                        String S = "0000";
                        String opcode = format.get("fence").get("opcode");
                        String func3 = format.get("fence").get("func3");
                        String start = "0000";
                        String rs1 = "00000";
                        String rd = "00000";
                        yield start + P + S + rs1 + func3 + rd + opcode;
                    }
                } else if (op.equals("ecall")) {
                    yield "00000000000000000000000001110011";
                } else if (op.equals("ebreak")) {
                    yield "00000000000000000000000011110011";
                } else {
                    yield iTypeTranslator(op, instr[1], instr[2], parseString(instr[3]));
                }
            }
            case "S-type" -> sTypeTranslator(op, instr[1], instr[3], parseString(instr[2]));
            case "B-type" -> bTypeTranslator(op, instr[1], instr[2], parseString(instr[3]));
            case "U-type" -> uTypeTranslator(op, instr[1], parseString(instr[2]));
            case "J-type" -> jTypeTranslator(op, instr[1], parseString(instr[2]));
            default -> "";
        };
    }

    public int parseString(String input) {
        if (input == null || input.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }
        input = input.toLowerCase();
        boolean isNegative = input.startsWith("-");
        String processedInput = isNegative ? input.substring(1) : input;

        try {
            int result;
            if (processedInput.startsWith("0b")) {
                result = Integer.parseInt(processedInput.substring(2), 2);
            } else if (processedInput.startsWith("0x")) {
                result = Integer.parseInt(processedInput.substring(2), 16);
            } else {
                result = Integer.parseInt(processedInput);
            }
            return isNegative ? -result : result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format: " + input, e);
        }
    }


    public String rTypeTranslator(String op, String rd, String rs1, String rs2) {
        String func7 = format.get(op).get("func7");
        String func3 = format.get(op).get("func3");
        String opcode = format.get(op).get("opcode");
        rs1 = extend(getRegVal(rs1), 5);
        rs2 = extend(getRegVal(rs2), 5);
        rd = extend(getRegVal(rd), 5);
        return func7 + rs2 + rs1 + func3 + rd + opcode;
    }

    public String iTypeTranslator(String op, String rd, String rs1, int var) {
        rd = extend(getRegVal(rd), 5);
        rs1 = extend(getRegVal(rs1), 5);
        String code;
        if (op.equals("slli") || op.equals("srli") || op.equals("srai")) {
            String func3 = format.get(op).get("func3");
            String opcode = format.get(op).get("opcode");
            String func7 = format.get(op).get("func7");
            String shamt = extend(Integer.toBinaryString(var), 5);
            code = func7 + shamt + rs1 + func3 + rd + opcode;
        } else {
            String func3 = format.get(op).get("func3");
            String opcode = format.get(op).get("opcode");
            String imm = extend(Integer.toBinaryString(var), 12);
            code = imm + rs1 + func3 + rd + opcode;
        }
        return code;
    }

    public String sTypeTranslator(String op, String rs2, String base, int var) {
        String func3 = format.get(op).get("func3");
        String opcode = format.get(op).get("opcode");
        rs2 = extend(getRegVal(rs2), 5);
        base = extend(getRegVal(base), 5);
        String imm = extend(Integer.toBinaryString(var), 12);
        String imm11_5 = imm.substring(0, 7);
        String imm4_0 = imm.substring(7, 12);
        return imm11_5 + rs2 + base + func3 + imm4_0 + opcode;
    }


    public String bTypeTranslator(String op, String rs1, String rs2, int var) {
        String func3 = format.get(op).get("func3");
        String opcode = format.get(op).get("opcode");
        rs1 = extend(getRegVal(rs1), 5);
        rs2 = extend(getRegVal(rs2), 5);
        String imm = extend(Integer.toBinaryString(var), 13);
        String imm12 = imm.substring(0, 1);
        String imm10_5 = imm.substring(2, 8);
        String imm4_1 = imm.substring(8, 12);
        String imm11 = imm.substring(1, 2);
        return imm12 + imm10_5 + rs2 + rs1 + func3 + imm4_1 + imm11 + opcode;
    }

    public String uTypeTranslator(String op, String rd, int imm) {
        String opcode = format.get(op).get("opcode");
        rd = extend(getRegVal(rd), 5);
        String im = extend(Integer.toBinaryString(imm), 20);
        return im + rd + opcode;
    }

    public String jTypeTranslator(String op, String rd, int imm) {
        String opcode = format.get(op).get("opcode");
        rd = extend(getRegVal(rd), 5);
        String im = extend(Integer.toBinaryString(imm), 21);
        String im_20 = im.substring(0, 1);
        String im_19_12 = im.substring(1, 9);
        String im_11 = im.substring(9, 10);
        String im_10_1 = im.substring(10, 20);
        return im_20 + im_10_1 + im_11 + im_19_12 + rd + opcode;
    }

    public String generateHexOutput(String code) {
        StringBuilder result = new StringBuilder();
        int val1, val2;
        for (int i = 0; i < code.length(); i += 8) {
            val1 = Integer.parseInt(code.substring(i, i + 4), 2);
            val2 = Integer.parseInt(code.substring(i + 4, i + 8), 2);
            result.append(Integer.toHexString(val1)).append(Integer.toHexString(val2)).append(" ");
        }
        return (result.toString().trim());
    }

    public String extend(String val, int size) {
        int howMuch = size - val.length();
        return (howMuch > 0) ? ("0".repeat(howMuch) + val) : val.substring(Math.abs(howMuch));
    }

    public String getRegVal(String reg) {
        return Integer.toBinaryString(this.reg.get(reg));
    }

    public int regToInt(String reg) {
        return Integer.parseInt(reg, 2);
    }

// реализация команд
// R-type

    public void add(String rd, String rs1, String rs2) {
        int result = getReg(rs1) + getReg(rs2);
        setReg(rd, result);
    }

    public void sub(String rd, String rs1, String rs2) {
        int result = getReg(rs1) - getReg(rs2);
        setReg(rd, result);
    }

    public void sll(String rd, String rs1, String rs2) {
        int result = getReg(rs1) << getReg(rs2);
        setReg(rd, result);
    }

    public void srl(String rd, String rs1, String rs2) {
        int result = getReg(rs1) >>> getReg(rs2);
        setReg(rd, result);
    }

    public void sra(String rd, String rs1, String rs2) {
        int result = getReg(rs1) >> getReg(rs2);
        setReg(rd, result);
    }

    public void and(String rd, String rs1, String rs2) {
        int result = getReg(rs1) & getReg(rs2);
        setReg(rd, result);
    }

    public void or(String rd, String rs1, String rs2) {
        int result = getReg(rs1) | getReg(rs2);
        setReg(rd, result);
    }

    public void xor(String rd, String rs1, String rs2) {
        int result = getReg(rs1) ^ getReg(rs2);
        setReg(rd, result);
    }

    public void slt(String rd, String rs1, String rs2) {
        boolean result = getReg(rs1) < getReg(rs2);
        setReg(rd, result ? 1 : 0);
    }

    public void sltu(String rd, String rs1, String rs2) {
        long const1 = Integer.toUnsignedLong(getReg(rs1));
        long const2 = Integer.toUnsignedLong(getReg(rs2));
        setReg(rd, const1 < const2 ? 1 : 0);
    }

    public void mul(String rd, String rs1, String rs2) {
        int result = getReg(rs1) * getReg(rs2);
        setReg(rd, result);
    }

    public void mulh(String rd, String rs1, String rs2) {
        long result = (long) getReg(rs1) * getReg(rs2);
        int highBits = (int) (result >> 32);
        setReg(rd, highBits);
    }

    public void mulhsu(String rd, String rs1, String rs2) {
        long signedVal = getReg(rs1);
        long unsignedVal = Integer.toUnsignedLong(getReg(rs2));
        long result = signedVal * unsignedVal;
        int highBits = (int) (result >> 32);
        setReg(rd, highBits);
    }

    public void mulhu(String rd, String rs1, String rs2) {
        long unsignedVal1 = Integer.toUnsignedLong(getReg(rs1));
        long unsignedVal2 = Integer.toUnsignedLong(getReg(rs2));
        long result = unsignedVal1 * unsignedVal2;
        int highBits = (int) (result >> 32);
        setReg(rd, highBits);
    }

    public void div(String rd, String rs1, String rs2) {
        int divisor = getReg(rs2);
        if (divisor == 0 || (divisor == -1 && getReg(rs1) == Integer.MIN_VALUE)) {
            setReg(rd, -1);
        } else {
            int result = getReg(rs1) / divisor;
            setReg(rd, result);
        }
    }

    public void divu(String rd, String rs1, String rs2) {
        int dividend = getReg(rs1);
        int divisor = getReg(rs2);
        if (getReg(rs2) == 0 || (getReg(rs2) == -1 && getReg(rs1) == Integer.MIN_VALUE)) {
            setReg(rd, 0xFFFFFFFF);
        } else {
            int result = Integer.divideUnsigned(dividend, divisor);
            setReg(rd, result);
        }
    }

    public void rem(String rd, String rs1, String rs2) {
        int divisor = getReg(rs2);
        if (divisor == 0 || (divisor == -1 && getReg(rs1) == Integer.MIN_VALUE)) {
            setReg(rd, getReg(rs1));
        } else {
            int result = getReg(rs1) % divisor;
            setReg(rd, result);
        }
    }

    public void remu(String rd, String rs1, String rs2) {
        int dividend = getReg(rs1);
        int divisor = getReg(rs2);
        if (divisor == 0 || (divisor == -1 && getReg(rs1) == Integer.MIN_VALUE)) {
            setReg(rd, dividend);
        } else {
            int result = Integer.remainderUnsigned(dividend, divisor);
            setReg(rd, result);
        }
    }

    // I-type
    public void fence() {
        // NOP
    }

    public void andi(String rd, String rs1, int var) {
        int result = getReg(rs1) & var;
        setReg(rd, result);
    }

    public void ori(String rd, String rs1, int var) {
        int result = getReg(rs1) | var;
        setReg(rd, result);
    }

    public void xori(String rd, String rs1, int var) {
        int result = getReg(rs1) ^ var;
        setReg(rd, result);
    }

    public void addi(String rd, String rs1, int imm) {
        int result = getReg(rs1) + imm;
        setReg(rd, result);
    }

    public void slti(String rd, String rs1, int var) {
        int result = getReg(rs1) < var ? 1 : 0;
        setReg(rd, result);
    }

    public void sltiu(String rd, String rs1, int var) {
        long unsignedRs1 = Integer.toUnsignedLong(getReg(rs1));
        long unsignedVar = Integer.toUnsignedLong(var);
        int result = unsignedRs1 < unsignedVar ? 1 : 0;
        setReg(rd, result);
    }

    public void lw(String rd, String rs1, int offset) {
        int address = getReg(rs1) + offset;
        int value = processor.read(address, 1);
        setReg(rd, value);
    }

    public void lh(String rd, String rs1, int offset) {
        int address = getReg(rs1) + offset;
        int value = processor.read(address, 2);
        setReg(rd, value);
    }

    public void lb(String rd, String rs1, int offset) {
        int address = getReg(rs1) + offset;
        int value = processor.read(address, 3);
        setReg(rd, value);
    }

    public void lbu(String rd, String rs1, int offset) {
        int address = getReg(rs1) + offset;
        int value = processor.read(address, 3);
        setReg(rd, value);
    }

    public void lhu(String rd, String rs1, int offset) {
        int address = getReg(rs1) + offset;
        int value = processor.read(address, 2);
        setReg(rd, value);
    }

    // JALR: Безусловный переход по адресу
    public void jalr(String rd, String rs1, int offset) {
        int targetAddress = (getReg(rs1) + offset) & ~1;
        int returnAddress = getPC() + 4;
        setReg(rd, returnAddress);
        setPC(targetAddress);
    }

    // ECALL: Системный вызов
    public void ecall() {
        // NOP
    }

    // EBREAK: Прерывание отладки
    public void ebreak() {
        // NOP
    }

    public void slli(String rd, String rs1, int shamt) {
        int result = getReg(rs1) << shamt;
        setReg(rd, result);
    }

    public void srli(String rd, String rs1, int shamt) {
        int result = getReg(rs1) >>> shamt;
        setReg(rd, result);
    }

    public void srai(String rd, String rs1, int shamt) {
        int result = getReg(rs1) >> shamt;
        setReg(rd, result);
    }

    // S-type
    public void sw(String rs1, String rs2, int offset) {
        int address = getReg(rs2) + offset;
        int value = getReg(rs1);
        processor.write(address, value, 1);
    }

    public void sh(String rs1, String rs2, int offset) {
        int address = getReg(rs2) + offset;
        int value = getReg(rs1);
        processor.write(address, value, 2);
    }

    public void sb(String rs1, String rs2, int offset) {
        int address = getReg(rs2) + offset;
        int value = getReg(rs1);
        processor.write(address, value, 3);
    }

    // B-type
    public void beq(String rs1, String rs2, int offset) {
        if (getReg(rs1) == getReg(rs2)) {
            setPC(getPC() + offset);
        }
    }

    public void bne(String rs1, String rs2, int offset) {
        if (getReg(rs1) != getReg(rs2)) {
            setPC(getPC() + offset);
        }
    }

    public void blt(String rs1, String rs2, int offset) {
        if (getReg(rs1) < getReg(rs2)) {
            setPC(getPC() + offset);
        }
    }

    public void bge(String rs1, String rs2, int offset) {
        if (getReg(rs1) >= getReg(rs2)) {
            setPC(getPC() + offset);
        }
    }

    public void bltu(String rs1, String rs2, int offset) {
        if (Integer.compareUnsigned(getReg(rs1), getReg(rs2)) < 0) {
            setPC(getPC() + offset);
        }
    }

    public void bgeu(String rs1, String rs2, int offset) {
        if (Integer.compareUnsigned(getReg(rs1), getReg(rs2)) >= 0) {
            setPC(getPC() + offset);
        }
    }

    // U-type
    public void lui(String rd, int imm) {
        int value = imm << 12;
        setReg(rd, value);
    }

    public void auipc(String rd, int imm) {
        int value = getPC() + (imm << 12);
        setReg(rd, value);
    }

    // J-type
    public void jal(String rd, int offset) {
        int returnAddress = getPC() + 4;
        setReg(rd, returnAddress);
        setPC(getPC() + offset);
    }

    public int getPC() {
        return processor.getPc();
    }

    public void setPC(int value) {
        processor.setPc(value);
    }

    public void execute(String[] parts) {
        String opcode = parts[0];
        String rd, rs1, rs2;
        int immediate;
        switch (opcode) {
            // R-Type инструкции
            case "add":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                add(rd, rs1, rs2);
                break;
            case "sub":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                sub(rd, rs1, rs2);
                break;
            case "sll":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                sll(rd, rs1, rs2);
                break;
            case "srl":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                srl(rd, rs1, rs2);
                break;
            case "sra":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                sra(rd, rs1, rs2);
                break;
            case "and":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                and(rd, rs1, rs2);
                break;
            case "or":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                or(rd, rs1, rs2);
                break;
            case "xor":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                xor(rd, rs1, rs2);
                break;
            case "slt":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                slt(rd, rs1, rs2);
                break;
            case "sltu":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                sltu(rd, rs1, rs2);
                break;
            case "mul":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                mul(rd, rs1, rs2);
                break;
            case "mulh":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                mulh(rd, rs1, rs2);
                break;
            case "mulhsu":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                mulhsu(rd, rs1, rs2);
                break;
            case "div":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                div(rd, rs1, rs2);
                break;
            case "divu":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                divu(rd, rs1, rs2);
                break;
            case "rem":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                rem(rd, rs1, rs2);
                break;
            case "remu":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                remu(rd, rs1, rs2);
                break;
            case "mulhu":
                rd = parts[1];
                rs1 = parts[2];
                rs2 = parts[3];
                mulhu(rd, rs1, rs2);
                break;

            // I-Type инструкции
            case "andi":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                andi(rd, rs1, immediate);
                break;
            case "ori":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                ori(rd, rs1, immediate);
                break;
            case "xori":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                xori(rd, rs1, immediate);
                break;
            case "addi":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                addi(rd, rs1, immediate);
                break;
            case "slti":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                slti(rd, rs1, immediate);
                break;
            case "sltiu":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                sltiu(rd, rs1, immediate);
                break;
            case "lw":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                lw(rd, rs1, immediate);
                break;
            case "lh":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                lh(rd, rs1, immediate);
                break;
            case "lb":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                lb(rd, rs1, immediate);
                break;
            case "lbu":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                lbu(rd, rs1, immediate);
                break;
            case "lhu":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                lhu(rd, rs1, immediate);
                break;
            case "slli":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                slli(rd, rs1, immediate);
                break;
            case "srli":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                srli(rd, rs1, immediate);
                break;
            case "srai":
                rd = parts[1];
                rs1 = parts[2];
                immediate = parseString(parts[3]);
                srai(rd, rs1, immediate);
                break;
            case "jalr":
                rd = parts[1];
                rs1 = parts[3];
                immediate = parseString(parts[2]);
                jalr(rd, rs1, immediate);
                break;

            // S-Type инструкции
            case "sw":
                rs2 = parts[3];
                rs1 = parts[1];
                immediate = parseString(parts[2]);
                sw(rs1, rs2, immediate);
                break;
            case "sh":
                rs2 = parts[3];
                rs1 = parts[1];
                immediate = parseString(parts[2]);
                sh(rs1, rs2, immediate);
                break;
            case "sb":
                rs2 = parts[3];
                rs1 = parts[1];
                immediate = parseString(parts[2]);
                sb(rs1, rs2, immediate);
                break;

            // B-Type инструкции
            case "beq":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                beq(rs1, rs2, immediate);
                break;
            case "bne":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                bne(rs1, rs2, immediate);
                break;
            case "blt":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                blt(rs1, rs2, immediate);
                break;
            case "bge":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                bge(rs1, rs2, immediate);
                break;
            case "bltu":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                bltu(rs1, rs2, immediate);
                break;
            case "bgeu":
                rs1 = parts[1];
                rs2 = parts[2];
                immediate = parseString(parts[3]);
                bgeu(rs1, rs2, immediate);
                break;

            // U-Type инструкции
            case "lui":
                rd = parts[1];
                immediate = parseString(parts[2]);
                lui(rd, immediate);
                break;
            case "auipc":
                rd = parts[1];
                immediate = parseString(parts[2]);
                auipc(rd, immediate);
                break;

            // J-Type инструкции
            case "jal":
                rd = parts[1];
                immediate = parseString(parts[2]);
                jal(rd, immediate);
                break;

            // Системные вызовы
            case "ecall":
                ecall();
                break;
            case "ebreak":
                ebreak();
                break;
            case "fence":
                fence();
                break;
            default:
                throw new IllegalArgumentException("Unknown instruction: " + opcode);
        }
    }
}