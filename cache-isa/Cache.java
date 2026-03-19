public interface Cache {
    int mem = 1<<18;
    void write(int address);
    void read(int address);
    void evict(int setIndex);
    boolean checkInCache(int address);
}
