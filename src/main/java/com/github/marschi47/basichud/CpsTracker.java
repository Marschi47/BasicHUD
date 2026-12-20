package com.github.marschi47.basichud;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class CpsTracker {

    // final cps count
    public static int leftCps = 0;
    public static int rightCps = 0;

    private static final int BUFFER_SIZE = 256;
    private static final long ONE_SECOND_NANOS = 1_000_000_000L;
    private static final long[] lClicks = new long[BUFFER_SIZE];
    private static final long[] rClicks = new long[BUFFER_SIZE];
    private static int lHead = 0;
    private static int lTail = 0;
    private static int lCount = 0;
    private static int rHead = 0;
    private static int rTail = 0;
    private static int rCount = 0;

    public static void recordLeftClick() {
        long now = System.nanoTime();
        pruneLeft(now);
        if (lCount == BUFFER_SIZE) {
            lHead = (lHead + 1) % BUFFER_SIZE;
            lCount--;
        }
        lClicks[lTail] = now;
        lTail = (lTail + 1) % BUFFER_SIZE;
        lCount++;
        leftCps = lCount;
    }

    public static void recordRightClick() {
        long now = System.nanoTime();
        pruneRight(now);
        if (rCount == BUFFER_SIZE) {
            rHead = (rHead + 1) % BUFFER_SIZE;
            rCount--;
        }
        rClicks[rTail] = now;
        rTail = (rTail + 1) % BUFFER_SIZE;
        rCount++;
        rightCps = rCount;
    }

    private static void pruneLeft(long now) {
        while (lCount > 0 && now - lClicks[lHead] > ONE_SECOND_NANOS) {
            lHead = (lHead + 1) % BUFFER_SIZE;
            lCount--;
        }
    }

    private static void pruneRight(long now) {
        while (rCount > 0 && now - rClicks[rHead] > ONE_SECOND_NANOS) {
            rHead = (rHead + 1) % BUFFER_SIZE;
            rCount--;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            long now = System.nanoTime();

            // older than 1 sec gets removed
            pruneLeft(now);
            pruneRight(now);

            // set final count
            leftCps = lCount;
            rightCps = rCount;
        }
    }
}