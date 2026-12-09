package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Java concurrency examples\n");

        example1ThreadAndRunnable();
        example2ExecutorService();
        example3RaceConditionAndSynchronized();
        example4CompletableFuture();
        example5BlockingQueueProducerConsumer();
    }

    /*
     * Example 1. Thread and Runnable.
     *
     * A Thread is a separate thread of execution.
     * A Runnable represents a task for the thread to run.
     *
     * start() starts a new thread.
     * join() makes the main thread wait for the worker to finish.
     */
    private static void example1ThreadAndRunnable() throws InterruptedException {
        printTitle("1. Thread + Runnable");

        Runnable task = () -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println(Thread.currentThread().getName() + " is running step " + i);
                sleep(300);
            }
        };

        Thread worker = new Thread(task, "worker-thread");

        worker.start();
        worker.join();

        System.out.println("The main thread waited for worker-thread to finish\n");
    }

    /*
     * Example 2. ExecutorService.
     *
     * A thread pool can reuse worker threads across tasks.
     *
     * Executors.newFixedThreadPool(2) creates a pool with two worker threads.
     * submit(...) sends a task to the pool.
     * Future.get() waits for the task result.
     */
    private static void example2ExecutorService() throws Exception {
        printTitle("2. ExecutorService");

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<Integer> result1 = executor.submit(() -> heavyCalculation(10));
        Future<Integer> result2 = executor.submit(() -> heavyCalculation(20));

        System.out.println("First task result: " + result1.get());
        System.out.println("Second task result: " + result2.get());

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.SECONDS);

        System.out.println();
    }

    /*
     * Example 3. Race conditions and synchronized.
     *
     * Concurrent updates to a shared counter can cause a race condition
     * and lead to lost increments.
     *
     * An increment reads the value, adds one, and writes it back.
     * Those steps are separate operations.
     *
     * Synchronizing increment() lets only one thread at a time execute
     * the method on the same Counter instance.
     */
    private static void example3RaceConditionAndSynchronized() throws InterruptedException {
        printTitle("3. synchronized counter");

        Counter counter = new Counter();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            Thread thread = new Thread(() -> {
                for (int j = 0; j < 1_000; j++) {
                    counter.increment();
                }
            }, "counter-worker-" + i);

            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }

        System.out.println("Expected value: 5000");
        System.out.println("Actual value: " + counter.getValue());
        System.out.println();
    }

    /*
     * Example 4. CompletableFuture.
     *
     * CompletableFuture lets you start an asynchronous operation
     * and define what to do with its result.
     *
     * supplyAsync(...) starts the computation on another thread.
     * thenApply(...) transforms the result.
     * thenAccept(...) uses the result, for example by printing it.
     * join() waits for the entire chain to complete.
     */
    private static void example4CompletableFuture() {
        printTitle("4. CompletableFuture");

        CompletableFuture<Void> future = CompletableFuture
                .supplyAsync(() -> {
                    sleep(500);
                    return "data from an asynchronous task";
                })
                .thenApply(String::toUpperCase)
                .thenAccept(result -> System.out.println("Result: " + result));

        future.join();
        System.out.println();
    }

    /*
     * Example 5. The producer-consumer pattern with BlockingQueue.
     *
     * A BlockingQueue lets one thread produce items for another thread
     * to process.
     *
     * put(...) adds an item and waits for space if the queue is full.
     * take(...) removes an item and waits for one if the queue is empty.
     *
     * The queue handles waiting so that neither thread has to poll it.
     */
    private static void example5BlockingQueueProducerConsumer() throws InterruptedException {
        printTitle("5. BlockingQueue producer-consumer");

        BlockingQueue<String> queue = new ArrayBlockingQueue<>(2);

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                String item = "item-" + i;
                try {
                    queue.put(item);
                    System.out.println("Producer created: " + item);
                    sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            try {
                queue.put("STOP");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");

        Thread consumer = new Thread(() -> {
            try {
                while (true) {
                    String item = queue.take();

                    if ("STOP".equals(item)) {
                        System.out.println("Consumer received STOP and is exiting");
                        return;
                    }

                    System.out.println("Consumer processed: " + item);
                    sleep(500);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println();
    }

    private static int heavyCalculation(int value) {
        sleep(500);
        System.out.println(Thread.currentThread().getName() + " is calculating the square of " + value);
        return value * value;
    }

    private static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void printTitle(String title) {
        System.out.println("=".repeat(60));
        System.out.println(title);
        System.out.println("=".repeat(60));
    }

    private static class Counter {
        private int value;

        synchronized void increment() {
            value++;
        }

        int getValue() {
            return value;
        }
    }
}
