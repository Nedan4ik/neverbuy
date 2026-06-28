package ru.nedan.neverbuy.inst;

import ru.nedan.neverbuy.util.Counter;

public record Counters() {
    private static final Counter updateCounter = new Counter();
    private static final Counter buyCounter = new Counter();
    private static final Counter autoSellCounter = new Counter();

    public static Counter updateCounter() {
        return updateCounter;
    }

    public static Counter buyCounter() {
        return buyCounter;
    }

    public static Counter autoSellCounter() {
        return autoSellCounter;
    }
}
