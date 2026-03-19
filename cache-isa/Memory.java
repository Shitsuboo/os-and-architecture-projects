public class Memory {
    public final byte[] memory;

    public Memory(int wordCount) {
        memory = new byte[wordCount * 2];
    }

    public int readWord(int address) {
        if (address >= 0 && address + 3 < memory.length) {
            return (memory[address] & 0xFF) | ((memory[address + 1] & 0xFF) << 8) |
                    ((memory[address + 2] & 0xFF) << 16) | ((memory[address + 3] & 0xFF) << 24);
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }

    public short readHalf(int address) {
        if (address >= 0 && address + 1 < memory.length) {
            return (short) ((memory[address] & 0xFF) | ((memory[address + 1] & 0xFF) << 8));
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }

    public byte readByte(int address) {
        if (address >= 0 && address < memory.length) {
            return (byte) (memory[address] & 0xFF);
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }

    public void writeWord(int address, int value) {
        if (address >= 0 && address + 3 < memory.length) {
            memory[address] = (byte) (value & 0xFF);
            memory[address + 1] = (byte) ((value >>> 8) & 0xFF);
            memory[address + 2] = (byte) ((value >>> 16) & 0xFF);
            memory[address + 3] = (byte) ((value >>> 24) & 0xFF);
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }

    public void writeHalf(int address, int value) {
        if (address >= 0 && address + 1 < memory.length) {
            memory[address] = (byte) (value & 0xFF);
            memory[address + 1] = (byte) ((value >>> 8) & 0xFF);
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }

    public void writeByte(int address, int value) {
        if (address >= 0 && address < memory.length) {
            memory[address] = (byte) value;
        } else {
            throw new IndexOutOfBoundsException("Memory index out of bound exception");
        }
    }
}