/*
package com.a2z.ttms.services;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import androidx.work.impl.utils.futures.SettableFuture;
import androidx.work.impl.WorkerWrapper;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.Future;

public class MyDeferrableWorker extends ListenableWorker implements DeferredWorker {

    public MyDeferrableWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public ListenableFuture<Result> startWork() {
        SettableFuture<Result> future = SettableFuture.create();

        // Perform your background work here
        // Use future.set(Result.success()) or future.set(Result.failure()) to set the result

        return future;
    }

    @NonNull
    @Override
    public Future<Result> startWorkForBroadcast(@NonNull String action, @NonNull WorkerParameters workerParameters) {
        return startWork();
    }
}
*/
