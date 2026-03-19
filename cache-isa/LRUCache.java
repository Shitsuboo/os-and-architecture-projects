import java.util.HashMap;

public class LRUCache implements Cache {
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

    private int currentTime = 0;

    public LRUCache() {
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
        int age = 0;
        boolean dirty = false;
        byte[] line = new byte[64];
    }

    public boolean checkInCache(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);
        for (CacheLine line : sets.get(setIndex)) {
            if (tag == line.tag && line.valid) {
                return true;
            }
        }
        return false;
    }

    public void write(int address) {
        int setIndex = (address >> CACHE_OFFSET_LEN) & ((1 << CACHE_INDEX_LEN) - 1);
        int tag = address >> (CACHE_OFFSET_LEN + CACHE_INDEX_LEN);
        CacheLine[] set = sets.get(setIndex);
        for (CacheLine line : set) {
            if (line.valid && line.tag == tag) {
                line.age = currentTime++;
                line.dirty = true;
                return;
            }
        }
        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.age = currentTime++;
                line.dirty = true;
                return;
            }
        }
        evict(setIndex);

        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.age = currentTime++;
                line.dirty = true;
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
                line.age = currentTime++;
                return;
            }
        }
        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.age = currentTime++;
                return;
            }
        }
        evict(setIndex);
        for (CacheLine line : set) {
            if (!line.valid) {
                line.valid = true;
                line.tag = tag;
                line.age = currentTime++;
                return;
            }
        }
    }

    public void evict(int setIndex) {
        CacheLine[] set = sets.get(setIndex);
        int lruIndex = 0;
        int minAge = Integer.MAX_VALUE;
        for (int i = 0; i < set.length; i++) {
            if (set[i].age < minAge) {
                minAge = set[i].age;
                lruIndex = i;
            }
        }

        // write-back
        if (set[lruIndex].line.equals(true)) {
            // Записываем обратно в память
        }

        set[lruIndex].valid = false;
        set[lruIndex].tag = -1;
        set[lruIndex].age = 0;
        set[lruIndex].dirty = false;
    }
}
