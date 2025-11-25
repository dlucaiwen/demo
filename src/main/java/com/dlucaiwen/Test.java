package com.dlucaiwen;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.dlucaiwen.entity.ImageResource;
import com.dlucaiwen.enums.ImageCategoryEnum;
import com.dlucaiwen.utils.OkHttpUtil;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
public class Test {

//    public static void main(String[] args) {
//        test01();
//
//        test02();
//

    //        test03();
//    }


    public static void main(String[] args) throws Exception {

    }

    private static void testOkHttpUtil() {
        List<ImageResource> imageList = new ArrayList<>();
        int searchCount = 12;
        String pexelsApiKey = "tBxEPaYOptA3LlRglSlDYg9HteWPoXqc1apAT9oILowsXUvYJ87WQzUi";
        String PEXELS_API_URL = "https://api.pexels.com/v1/search";
        Scanner scanner = new Scanner(System.in);
        String query = scanner.nextLine();
        // 调用 API，注意释放资源
//        try (HttpResponse response = HttpRequest.get(PEXELS_API_URL)
//                .header("Authorization",pexelsApiKey )
//                .form("query", query)
//                .form("per_page", searchCount)
//                .form("page", 1)
//                .execute()) {
//            if (response.isOk()) {
//                JSONObject result = JSONUtil.parseObj(response.body());
//                JSONArray photos = result.getJSONArray("photos");
//                for (int i = 0; i < photos.size(); i++) {
//                    JSONObject photo = photos.getJSONObject(i);
//                    JSONObject src = photo.getJSONObject("src");
//                    imageList.add(ImageResource.builder()
//                            .category(ImageCategoryEnum.CONTENT)
//                            .description(photo.getStr("alt", query))
//                            .url(src.getStr("medium"))
//                            .build());
//                }
//            }
//        } catch (Exception e) {
//            log.error("Pexels API 调用失败: {}", e.getMessage(), e);
//        }
        Map<String, String> header = new HashMap<>();
        header.put("Authorization", pexelsApiKey);
        Map<String, String> queries = new HashMap<>();
        queries.put("query", query);
        queries.put("per_page", String.valueOf(searchCount));
        queries.put("page", "1");
        String response = OkHttpUtil.get(PEXELS_API_URL, header, queries);
        // 解析响应
        if (response != null && !response.isEmpty()) {
            JSONObject result = new JSONObject(response);
            JSONArray photos = result.getJSONArray("photos");
            if (photos != null) {
                for (int i = 0; i < photos.size(); i++) {
                    JSONObject photo = photos.getJSONObject(i);
                    JSONObject src = photo.getJSONObject("src");
                    imageList.add(ImageResource.builder()
                            .category(ImageCategoryEnum.CONTENT)
                            .description(photo.getStr("alt", query))
                            .url(src.getStr("medium"))
                            .build());
                }
            }
        }
        System.out.println(imageList);
    }

    private static void f(Integer a) {

        //反射修改值
        try {

            Class<?> clazz = a.getClass().getSuperclass();
            Field field = clazz.getDeclaredField("value");
            field.setAccessible(true);
            field.set(a, 2);
        } catch (Exception e) {
        }
    }


    /**
     * CountDownLatch 模式实现
     */
    private static void test03() {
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
    private static void test02() {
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
    private static void test01() {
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

    static class LRUCache {
        private final int capacity;
        private final Map<Integer, Integer> cache = new LinkedHashMap<>();

        public LRUCache(int capacity) {
            this.capacity = capacity;
        }

        public int get(int key) {
            Integer value = cache.remove(key);
            if (value != null) {
                cache.put(key, value);
                return value;
            }
            return -1;
        }

        public void put(int key, int value) {
            if (cache.remove(key) != null) {
                cache.put(key, value);
                return;
            }
            if (cache.size() >= capacity) {
                cache.remove(cache.keySet().iterator().next());
                cache.put(key, value);
            }
        }
    }

}
