package com.dlucaiwen.utils;

import cn.hutool.core.util.URLUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.dlucaiwen.user.entity.UserEntity;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import java.io.OutputStream;
import java.util.List;

/**
 * 文件下载工具类
 *
 * @author XueJian
 * @date 2020/8/5 21:45
 */
@Slf4j
public class ExcelDownloadUtil {

    public static ExcelWriter createExcelWriter(HttpServletResponse response, OutputStream out, String fileName) {
        response.reset();
        response.setContentType("application/form-data;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLUtil.encode(fileName));
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
        return EasyExcel.write(out).build();
    }

    public static void writeExcelSheet(ExcelWriter excelWriter, Integer sheetNum, String sheetName,
                                       List<List<String>> head, List<List<Object>> data) {
        WriteSheet writeSheet = EasyExcel.writerSheet(sheetNum, sheetName).head(head).build();
        excelWriter.write(data, writeSheet);
    }

    public static ExcelWriter createExcelWriter() {
        String pathName = "F:\\demo\\src\\main\\resources\\user.xlsx";
        return EasyExcel.write(pathName).build();
    }

    public static <T> void writeExcelSheet(ExcelWriter excelWriter, Integer sheetNum, String sheetName, List<T> data) {
        WriteSheet writeSheet = EasyExcel.writerSheet(sheetNum, sheetName).build();
        excelWriter.write(data, writeSheet);
    }
}
