import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        String input = "";
        String output = "std";

        if (args.length != 4) {
            input = args[1];
        } else {
            for (int i = 0; i < args.length; i++) {
                if ("--asm".equals(args[i]) && i + 1 < args.length) {
                    input = args[i + 1];
                } else if ("--bin".equals(args[i]) && i + 1 < args.length) {
                    output = args[i + 1];
                }
            }
        }

        AsmTranslator translator = new AsmTranslator(new Processor(new LRUCache(), new Memory(100000000)));
        AsmTranslator translatorBit = new AsmTranslator(new Processor(new bitPLRUCache(), new Memory(100000000)));

        if (!output.equals("std")) {
            translator.loadProgram(input, output);
            translatorBit.loadProgram(input, output);
        } else {
            translator.loadProgram(input);
            translatorBit.loadProgram(input);
        }
        translator.startSimulation();
        translatorBit.startSimulation();

        int dataHit = translator.processor.cacheHitData;
        int dataMiss = translator.processor.cacheMissData;
        int instHit = translator.processor.cacheHitInstr;
        int instMiss = translator.processor.cacheMissInstr;

        int allDataReq = dataMiss + dataHit;
        int allInstrReq = instHit + instMiss;

        int dataHitBit = translatorBit.processor.cacheHitData;
        int dataMissBit = translatorBit.processor.cacheMissData;
        int instHitBit = translatorBit.processor.cacheHitInstr;
        int instMissBit = translatorBit.processor.cacheMissInstr;

        int allDataReqBit = dataMissBit + dataHitBit;
        int allInstrReqBit = instHitBit + instMissBit;

        double lruTotalHitRate = (double) (dataHit + instHit) / (allDataReq + allInstrReq) * 100;
        double lruInstHitRate = (double) instHit / allInstrReq * 100;
        double lruDataHitRate = (double) dataHit / allDataReq * 100;

        double plruTotalHitRate = (double) (dataHitBit + instHitBit) / (allDataReqBit + allInstrReqBit) * 100;
        double plruInstHitRate = (double) instHitBit / allInstrReqBit * 100;
        double plruDataHitRate = (double) dataHitBit / allDataReqBit * 100;

        System.out.printf("replacement\thit rate\thit rate (inst)\thit rate (data)%n");
        System.out.printf("        LRU\t%3.5f%%\t%3.5f%%\t%3.5f%%\n", lruTotalHitRate, lruInstHitRate, lruDataHitRate);
        System.out.printf("       pLRU\t%3.5f%%\t%3.5f%%\t%3.5f%%\n", plruTotalHitRate, plruInstHitRate, plruDataHitRate);
    }
}
