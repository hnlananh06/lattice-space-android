package com.latticespace.app.application.viewmodel;
/** Main queue, monotonic clock and cancellable scheduling seam; no wall-clock sleeps in tests. */
public interface MainDispatcher {
    interface Cancellation { void cancel(); }
    boolean isMainThread();
    long now();
    void execute(Runnable work);
    Cancellation schedule(Runnable work, long delayMillis);
}
