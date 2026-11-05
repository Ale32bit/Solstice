package me.alexdevs.solstice.core;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Queue of work that must run on the server thread at the start of the next tick.
 */
public final class TickQueue {
    private final ConcurrentLinkedQueue<Runnable> queue = new ConcurrentLinkedQueue<>();

    public void add(Runnable runnable) {
        queue.add(runnable);
    }

    public void runAll() {
        Runnable runnable;
        while ((runnable = queue.poll()) != null) {
            runnable.run();
        }
    }
}
