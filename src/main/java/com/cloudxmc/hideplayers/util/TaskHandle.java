package com.cloudxmc.hideplayers.util;

import java.util.concurrent.atomic.AtomicBoolean;

/** 先登记再绑定底层任务，兼容异步任务在句柄返回前已执行完的情况。 */
final class TaskHandle {
    private final AtomicBoolean finished = new AtomicBoolean();
    private final Runnable onFinish;
    private volatile Runnable cancellation;

    TaskHandle(Runnable onFinish) { this.onFinish = onFinish; }

    void bind(Runnable cancellation) {
        this.cancellation = cancellation;
        if (finished.get()) cancellation.run();
    }

    boolean finished() { return finished.get(); }

    void finish() {
        if (finished.compareAndSet(false, true)) onFinish.run();
    }

    void cancel() {
        finish();
        Runnable action = cancellation;
        if (action != null) action.run();
    }
}
