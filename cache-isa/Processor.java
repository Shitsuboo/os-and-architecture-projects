public class Processor {
    public final Memory memory;
    private final Cache cache;
    private int pc = Integer.parseInt("10000", 16);

    public int cacheHitData = 0;
    public int cacheHitInstr = 0;
    public int cacheMissData = 0;
    public int cacheMissInstr = 0;


    public Processor(Cache cache, Memory mem) {
        this.memory = mem;
        this.cache = cache;
    }

    // 1 - word 2 - short 3 - byte
    public int read(int address, int mode) {
        int result = 0;

        if (cache.checkInCache(address)) {
            if (mode != 4) {
                cacheHitData++;
            } else {
                cacheHitInstr++;
            }
        } else {
            cache.read(address);
            if (mode != 4) {
                cacheMissData++;
            } else {
                cacheMissInstr++;
            }
        }

        if (mode == 1) {
            result = memory.readWord(address);
        } else if (mode == 2) {
            result = Short.toUnsignedInt(memory.readHalf(address));
        } else if (mode == 3) {
            result = Byte.toUnsignedInt(memory.readByte(address));
        } else if (mode == 4) {
            result = memory.readWord(address);
        }
        return result;
    }

    public void write(int address, int value, int mode) {
        if (cache.checkInCache(address)) {
            if (mode != 4) {
                cacheHitData++;
            } else {
                cacheHitInstr++;
            }
        } else {
            cache.write(address);
            if (mode != 4) {
                cacheMissData++;
            } else {
                cacheMissInstr++;
            }
        }
    }

    public int getPc() {
        return pc;
    }

    public void setPc(int pc) {
        this.pc = pc;
    }
}