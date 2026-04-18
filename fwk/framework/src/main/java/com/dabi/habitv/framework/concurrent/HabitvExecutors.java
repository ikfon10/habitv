package com.dabi.habitv.framework.concurrent;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Small helpers for background work: named threads and consistent daemon policy.
 *
 * <p>Prefer these helpers over raw {@code new Thread(...)} so pool and jstack
 * names stay meaningful (see modernization plan P2.5).</p>
 */
public final class HabitvExecutors {

    private HabitvExecutors() {}

    /**
     * Creates a thread with a fixed name prefix and incrementing suffix, e.g. {@code tray-ui-1}.
     */
    public static ThreadFactory namedDaemonFactory(final String prefix) {
        final AtomicInteger seq = new AtomicInteger(1);
        return task -> newThread(task, prefix + seq.getAndIncrement(), true);
    }

    /**
     * Builds a thread; caller may call {@link Thread#start()}.
     *
     * @param daemon use {@code false} for work that must finish before the JVM can exit (e.g. JavaFX {@code Task})
     */
    public static Thread newThread(final Runnable task, final String name, final boolean daemon) {
        final Thread t = new Thread(task, name);
        t.setDaemon(daemon);
        return t;
    }
}
