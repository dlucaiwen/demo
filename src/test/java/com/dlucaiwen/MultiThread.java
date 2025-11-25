package com.dlucaiwen;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@SpringBootTest
public class MultiThread {
    @Test
    /**
     * CountDownLatch 模式实现
     */
    public void CountDownLatchTest() {
        try {
            ExecutorService executorService = Executors.newFixedThreadPool(5);
            CountDownLatch countDownLatch = new CountDownLatch(10);
            List<Integer> results = Collections.synchronizedList(new ArrayList<>());

            // 提交任务
            for (int i = 0; i < 10; i++) {
                executorService.submit(() -> {
                    try {
                        results.add(1);
                    } finally {
                        countDownLatch.countDown();
                    }
                });
            }
            // 主线程等待
            boolean await = countDownLatch.await(1, TimeUnit.SECONDS);
            if (await) {
                System.out.println("results: " + Arrays.toString(results.toArray(new Integer[0])));
            } else {
                System.out.println("任务未完成");
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * CompletableFuture 模式实现
     * 推荐使用
     */
    @Test

    public void CompletableFutureTest() {
        List<CompletableFuture<Integer>> futureList = new ArrayList<>();
        ExecutorService executorService = Executors.newFixedThreadPool(5);

        // 提交任务
        for (int i = 0; i < 10; i++) {
            futureList.add(CompletableFuture.supplyAsync(() -> 1, executorService));
        }
        // 组合所有任务
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0]));
        // 收集结果
        CompletableFuture<List<Integer>> allResults = allFutures.thenApply(v ->
                futureList.stream().map(CompletableFuture::join).collect(Collectors.toList())
        );
        // 处理结果（同步）
        allResults.thenAccept(results -> results.forEach(System.out::println));
        // 处理结果（异步）
        allResults.thenAcceptAsync(results -> results.forEach(System.out::println));
    }

    /**
     * Future 模式实现
     */
    @Test

    public void FutureTest() {
        List<Future<Integer>> futureList = new ArrayList<>();
        ExecutorService executorService = Executors.newFixedThreadPool(5);
        for (int i = 0; i < 10; i++) {
            futureList.add(
                    executorService.submit(() -> 1)
            );
        }

        for (Future<Integer> future : futureList) {
            try {
                Integer i = future.get(1, TimeUnit.SECONDS);
                System.out.println("future.isDone() = " + i);
            } catch (InterruptedException | ExecutionException | TimeoutException e) {
                throw new RuntimeException(e);
            }

        }
    }
    @Test
    public void SemaphoreTest() {

    }
}
