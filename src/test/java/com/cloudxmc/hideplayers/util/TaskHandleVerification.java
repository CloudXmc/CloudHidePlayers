package com.cloudxmc.hideplayers.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class TaskHandleVerification {
    private TaskHandleVerification() { }
    public static void run() throws InterruptedException {
        AtomicInteger cleanup = new AtomicInteger();
        AtomicInteger cancelled = new AtomicInteger();
        TaskHandle early = new TaskHandle(cleanup::incrementAndGet);
        early.finish();
        early.bind(cancelled::incrementAndGet);
        early.finish();
        if (cleanup.get() != 1 || cancelled.get() != 1) throw new AssertionError("completion before bind");
        for (int i = 0; i < 300; i++) {
            AtomicInteger terminal = new AtomicInteger();
            AtomicInteger cancellation = new AtomicInteger();
            TaskHandle handle = new TaskHandle(terminal::incrementAndGet);
            Thread binder = new Thread(() -> handle.bind(cancellation::incrementAndGet));
            Thread closer = new Thread(handle::cancel);
            binder.start(); closer.start(); binder.join(); closer.join();
            if (terminal.get() != 1 || cancellation.get() < 1) throw new AssertionError("bind/cancel race");
        }
    }
}
