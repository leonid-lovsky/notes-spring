package com.example.notes.user.service.spring;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public record TwiceAtOnce<T>(Callable<T> action) {

    public List<T> outcomes() throws Exception {
        CyclicBarrier barrier = new CyclicBarrier(2);
        Callable<T> actionAtTheBarrier = () -> {
            barrier.await();
            return this.action.call();
        };
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<T> first = executor.submit(actionAtTheBarrier);
            Future<T> second = executor.submit(actionAtTheBarrier);
            return List.of(first.get(), second.get());
        }
    }
}
