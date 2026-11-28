package com.latticespace.app.application.viewmodel;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
/** Schedules only this scope's callbacks; cancellation never clears another owner's handler queue. */
public final class HandlerMainDispatcher implements MainDispatcher {
    private final Handler handler = new Handler(Looper.getMainLooper());
    @Override public boolean isMainThread(){return Looper.myLooper()==Looper.getMainLooper();}
    @Override public long now(){return SystemClock.elapsedRealtime();}
    @Override public void execute(Runnable work){handler.post(work);}
    @Override public Cancellation schedule(Runnable work,long delayMillis){handler.postDelayed(work,delayMillis);return ()->handler.removeCallbacks(work);}
}
