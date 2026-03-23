package com.minelittlepony.mson.impl;

import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

@FunctionalInterface
public interface LoadWorker<T> {

    CompletableFuture<T> load(Supplier<T> loadFunc, String loadMessage);

    static <T> LoadWorker<T> async(Executor executor, ProfilerFiller profiler) {
        return (loadFunc, loadMessage) -> CompletableFuture.supplyAsync(() -> {
            profiler.push(loadMessage);
            try {
                return loadFunc.get();
            } finally {
                profiler.pop();
            }
        }, executor);
    }

    static <T> LoadWorker<T> sync() {
        return (loadFunc, loadMessage) -> CompletableFuture.completedFuture(loadFunc.get());
    }
}
