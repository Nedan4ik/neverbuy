package ru.nedan.neverbuy.util;

public class Counter {
    private long lastMS;

    public Counter() {
        reset();
    }

    public void reset() {
        lastMS = System.currentTimeMillis();
    }

    public boolean elapsed(long ms) {
        return System.currentTimeMillis() - lastMS >= ms;
    }

}
