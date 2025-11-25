package com.dlucaiwen.utils;

import cn.hutool.core.date.StopWatch;
import com.alibaba.excel.ExcelWriter;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dlucaiwen.user.entity.UserEntity;
import com.dlucaiwen.user.mapper.UserEntityMapper;
import com.dlucaiwen.user.service.IUserEntityService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

@SpringBootTest
class ExcelDownloadUtilTest {

    @Resource
    private IUserEntityService userService;

    @Resource
    private UserEntityMapper userMapper;
    private final ExecutorService executorService = Executors.newFixedThreadPool(5);

    @Test
    void writeExcel() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        // 获取 JVM 当前内存状态
        Runtime runtime = Runtime.getRuntime();
        long beforeUsedMemory = runtime.totalMemory() - runtime.freeMemory();
        // 获取数据总量和每页大小
        int pageSize = 100000;
        long totalSize = userService.count();
        // 计算总页数
        int totalPage = (int) ((totalSize + pageSize - 1) / pageSize);
        Long lastId = 0L;
//        List<CompletableFuture<List<UserEntity>>> futureList = new ArrayList<>();
//        final long[] minId = {0};
        try (ExcelWriter excelWriter = ExcelDownloadUtil.createExcelWriter()) {
            for (int i = 0; i < totalPage; i++) {
//                long currentMinId = minId[0];
//                CompletableFuture<List<UserEntity>> future = CompletableFuture.supplyAsync(() -> {
//                    List<UserEntity> users = userService.queryByIdRange(currentMinId, pageSize);
//                    if (!users.isEmpty()) {
//                        minId[0] = users.get(users.size() - 1).getId();
//                    }
//                    return users;
//                }, executorService);
//                futureList.add(future);
                // 使用基于ID的游标分页，避免深度分页问题
                List<UserEntity> users = userService.queryByIdRange(lastId, pageSize);

                if (users.isEmpty()) {
                    break;
                }

                // 立即写入Excel，不缓存所有数据
                ExcelDownloadUtil.writeExcelSheet(excelWriter, i + 1, "Sheet" + (i + 1), users);

                // 更新最后一个ID
                lastId = users.get(users.size() - 1).getId();
            }
//            CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
//            List<List<UserEntity>> allUsers = new ArrayList<>();
//            for (CompletableFuture<List<UserEntity>> future : futureList) {
//                List<UserEntity> users = future.get();
//                allUsers.add(users);
//            }
//            for (int i = 0; i < totalPage; i++) {
//                List<UserEntity> users = allUsers.get(i);
//                ExcelDownloadUtil.writeExcelSheet(excelWriter, i + 1, "Sheet" + (i + 1), users);
//            }
//        } catch (ExecutionException | InterruptedException e) {
//            throw new RuntimeException(e);
        }

        stopWatch.stop();
        long afterUsedMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = afterUsedMemory - beforeUsedMemory;
        System.out.println("导出数据耗时：" + stopWatch.getTotalTimeMillis() + "ms");
        System.out.println("导出数据内存使用：" + memoryUsed / (1024 * 1024) + " MB");
    }

    @Test
    void writeExcel2() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        Runtime runtime = Runtime.getRuntime();
        long beforeUsedMemory = runtime.totalMemory() - runtime.freeMemory();

        int pageSize = 100000;
        long totalSize = userService.count();
        int totalPage = (int) ((totalSize + pageSize - 1) / pageSize);

        try (ExcelWriter excelWriter = ExcelDownloadUtil.createExcelWriter()) {
            // 使用并行流处理，但注意数据库连接池限制
            IntStream.range(0, totalPage)
                    .parallel()
                    .forEach(pageNum -> {
                        Page<UserEntity> page = new Page<>(pageNum, pageSize);
                        List<UserEntity> users = userMapper.selectList(page, null);

                        synchronized (excelWriter) {
                            ExcelDownloadUtil.writeExcelSheet(excelWriter, pageNum + 1,
                                    "Sheet" + (pageNum + 1), users);
                        }

                        // 及时释放内存
                        users.clear();
                    });

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        stopWatch.stop();
        long afterUsedMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryUsed = afterUsedMemory - beforeUsedMemory;
        System.out.println("导出数据耗时：" + stopWatch.getTotalTimeMillis() + "ms");
        System.out.println("导出数据内存使用：" + memoryUsed / (1024 * 1024) + " MB");
    }
}