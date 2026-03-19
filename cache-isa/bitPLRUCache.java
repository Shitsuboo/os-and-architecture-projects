import java.util.HashMap;

public class bitPLRUCache implements Cache {
    public final int ADDR_LEN = 18;
    public final int CACHE_INDEX_LEN = 3;
    public final int CACHE_LINE_SIZE = 64;
    public final int CACHE_LINE_COUNT = 32;
    public final int MEM_SIZE = 1 << ADDR_LEN;
    public final int CACHE_SIZE = CACHE_LINE_SIZE * CACHE_LINE_COUNT;
    public final int CACHE_SETS = 1 << CACHE_INDEX_LEN;
    public final int CACHE_WAY = CACHE_LINE_COUNT / CACHE_SETS;
    public final int CACHE_OFFSET_LEN = (int) (Math.log(CACHE_LINE_SIZE) / Math.log(2));
    public final int CACHE_TAG_LEN = ADDR_LEN - CACHE_INDEX_LEN - CACHE_OFFSET_LEN;

    public HashMap<Integer, CacheLine[]> sets = new HashMap<>();

    public bitPLRUCache() {
        for (int i = 0; i < CACHE_SETS; i++) {
            CacheLine[] set = new CacheLine[CACHE_WAY];
            for (int j = 0; j < CACHE_WAY; j++) {
                set[j] = new CacheLine();
            }
            sets.put(i, set);
        }
    }

    public static class CacheLine {
        int tag = -1;
        boolean valid = false;
        int mruBit = 0;
        boolean dirty = false;
        byte[] line = new byte[64];
    }

    public boolean checkInCache(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);

        for (CacheLine line : sets.get(setIndex)) {
            if (tag == line.tag) {
                return true;
            }
        }
        return false;
    }

    public boolean isAllBitsOne(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        CacheLine[] set = sets.get(setIndex);

        for (CacheLine line : set) {
            if (line.mruBit == 0) {
                return false;
            }
        }
        return true;
    }

    public void setMruBitsZero(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);
        CacheLine[] set = sets.get(setIndex);

        for (CacheLine line : set) {
            if (tag != line.tag) {
                line.mruBit = 0;
            }
        }
    }

    public void write(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);
        CacheLine[] set = sets.get(setIndex);

        for (CacheLine line : set) {
            if (line.valid && line.tag == tag) {
                line.mruBit = 1;
                line.dirty = true;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }

        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.mruBit = 1;
                line.dirty = true;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }
        evict(setIndex);

        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.mruBit = 1;
                line.dirty = true;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }
    }

    public void read(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);

        CacheLine[] set = sets.get(setIndex);

        for (CacheLine line : set) {
            if (line.valid && line.tag == tag) {
                line.mruBit = 1;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }
        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.mruBit = 1;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }
        evict(setIndex);
        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.mruBit = 1;
                if (isAllBitsOne(address)) {
                    setMruBitsZero(address);
                }
                return;
            }
        }
    }

    public void evict(int setIndex) {
        CacheLine[] set = sets.get(setIndex);
        int evictIndex = 0;
        for (int i = 0; i < set.length; i++) {
            if (set[i].mruBit == 0) {
                evictIndex = i;
                break;
            }
        }

        // write-back
        if (set[evictIndex].line.equals(true)) {
            // Записываем обратно в память
        }

        set[evictIndex].valid = false;
        set[evictIndex].tag = -1;
        set[evictIndex].mruBit = 0;
        set[evictIndex].dirty = false;
    }
}
