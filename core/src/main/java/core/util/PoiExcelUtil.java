package core.util;


import com.alibaba.fastjson.JSONObject;
import core.ex.ApiException;
import lombok.Data;
import lombok.SneakyThrows;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.javatuples.Pair;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class PoiExcelUtil {
    public final static ThreadLocal<File> threadLocal = new ThreadLocal();


    @Data
    static public class CellParam {
        Cell cell;
        String name;
        Object value;
    }

    //导出Excel，不使用转换函数
    public static void export(HttpServletResponse response, List<?> objects, List<Pair<String, String>> titles, String name) {
        export(response, titles, objects, name, null);
    }

    //将表格生成过程和文件传输过程分离：为了处理一个Excel多个sheet页的情况/邮件发送
    public static void export(HSSFWorkbook wb, List<Pair<String, String>> titles, List<?> objects, String sheetName, Function<Object, Map<String, String>> funTran) {
        try {
            HSSFSheet sheet = wb.createSheet(sheetName);
            HSSFCellStyle style = wb.createCellStyle();

            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                HSSFRow row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        }
    }

    //将表格生成过程和文件传输过程分离：为了处理一个Excel多个sheet页的情况/邮件发送
    public static void exportX(SXSSFWorkbook wb, List<Pair<String, String>> titles, List<?> objects, String sheetName, Function<Object, Map<String, String>> funTran) {
        try {
            SXSSFSheet sheet = wb.createSheet(null == sheetName ? "sheet1" : sheetName);
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class || objects.get(i).getClass() == LinkedHashMap.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        }
    }

    /**
     * 将表格生成过程和文件传输过程分离
     * 指定列相同数据合并居中
     * centerColList 需要合并的列
     * <p>
     * 小批量数据使用 ，大批量数据性能待验证
     * <p>
     * 支持 LIST <T>
     */
    public static void exportCenter(SXSSFWorkbook wb, List<Pair<String, String>> titles, List<String> centerColList
            , List<?> objects, String sheetName, Function<Object, Map<String, String>> funTran) {
        try {
            SXSSFSheet sheet = wb.createSheet(null == sheetName ? "sheet1" : sheetName);

            Map<String, String> tempRowMap = centerColList.stream().collect(Collectors.toMap(it -> it, it -> ""));
            Map<String, Integer> startRowMap = centerColList.stream().collect(Collectors.toMap(it -> it, it -> 1));

            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                Object object = objects.get(i);
                try {
                    row = insertRowReturn(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);

                    for (int j = 0; j < titles.size(); j++) {
                        String title = titles.get(j).getValue1();
                        if (centerColList.contains(title)) {
                            if (!tempRowMap.get(title).equalsIgnoreCase(String.valueOf(row.getCell(j)))) {
                                if (i != 0 && !String.valueOf(startRowMap.get(title)).equals(String.valueOf(i))) {
                                    CellRangeAddress region = new CellRangeAddress(startRowMap.get(title), i, j, j);
                                    sheet.addMergedRegion(region);
                                }
                                startRowMap.put(title, i + 1);
                                tempRowMap.put(title, String.valueOf(row.getCell(j)));
                            } else if (String.valueOf(i + 1).equalsIgnoreCase(String.valueOf(objects.size()))) {
                                CellRangeAddress region = new CellRangeAddress(startRowMap.get(title), i + 1, j, j);
                                sheet.addMergedRegion(region);
                            }
                        }
                    }
                } catch (Exception e) {
                    throw new ApiException(SV.CommonEC, e.getMessage());
                }
            }
        } catch (Exception e) {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        }
    }


    //设置偏移量：为了处理需要在一个sheet页写多个数据集
    public static void exportByPosition(SXSSFWorkbook wb, SXSSFSheet sheet, List<Pair<String, String>> titles,
                                        List<?> objects, int position) {
        try {
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(position);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + position + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class || objects.get(i).getClass() == LinkedHashMap.class) {
                    insertRow(titles, (Map) objects.get(i), null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        }
    }

    //忽略表头
    public static void exportNoFirstRow(SXSSFWorkbook wb, List<Pair<String, String>> titles, List<?> objects, String sheetName,
                                        Function<Object, Map<String, String>> funTran, List<CellRangeAddress> addressList) {

        try {
            SXSSFSheet sheet = wb.createSheet(null == sheetName ? "sheet1" : sheetName);
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class || objects.get(i).getClass() == LinkedHashMap.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
            addressList.forEach(it -> sheet.addMergedRegion(it));
        } catch (Exception e) {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException(e);
        }
    }

    @SneakyThrows
    public static byte[] mailBytes(HSSFWorkbook wb) {//用于邮件发送
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            wb.write(out);
            return out.toByteArray();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @SneakyThrows
    public static byte[] mailBytes(SXSSFWorkbook wb) {//用于邮件发送
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            wb.write(out);
            return out.toByteArray();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @SneakyThrows
    public static byte[] mailBytes(XSSFWorkbook wb) {//用于邮件发送
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            wb.write(out);
            return out.toByteArray();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void transferExcel(HttpServletResponse response, HSSFWorkbook wb, String name) {

        String fileName = String.format("%s%s.xls", name, System.currentTimeMillis());
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            wb.write(os);
            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void transferExcelX(HttpServletResponse response, SXSSFWorkbook wb, String name) {

        String fileName = String.format("%s%s.xls", name, System.currentTimeMillis());
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            wb.write(os);
            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * excel导出
     * @param response 响应值
     * @param titles 表字段
     * @param objects 数据源
     * @param name 表名称
     * @param funTran 字段替换Map
     */
    public static void export(HttpServletResponse response, List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xlsx", name, System.currentTimeMillis());
        SXSSFWorkbook wb = null;
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            wb = new SXSSFWorkbook();
            Sheet sheet = wb.createSheet("Sheet1");
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                // modify by huang.hd at 2023.05.10 只要是 Map 基类就ok
                if (objects.get(i) instanceof Map) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * excel导出
     * @param response 响应值
     * @param titles 表字段
     * @param objects 数据源
     * @param name 表名称
     * @param funTran 字段替换Map
     */
    public static void exportOee(HttpServletResponse response, List<Pair<String, String>> en_titles, List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xlsx", name, System.currentTimeMillis());
        SXSSFWorkbook wb = null;
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            wb = new SXSSFWorkbook();
            Sheet sheet = wb.createSheet("Sheet1");
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < en_titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(en_titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            Row twoRow = sheet.createRow(1);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = twoRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 2);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    static void asyncExport(String name, Workbook wb, OutputStream os) {
        String tempPath = name + ".xlsx";
        File file = new File(tempPath);
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            try (OutputStream outputStream = new FileOutputStream(file)) {
                wb.write(bos);
                bos.writeTo(outputStream);
            }
            bos.writeTo(os);
            bos.flush();
            os.flush();
        }catch (IOException e){
            threadLocal.set(file);
            e.fillInStackTrace();
        }
    }


    public static void exportTemplete(HttpServletResponse response, List<Pair<String, String>> titles, String name) {

        String fileName = String.format("%s_templete.xls", name);
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            HSSFSheet sheet = wb.createSheet("Sheet1");
            HSSFCellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @SneakyThrows
    public static void exportTemplate(HttpServletResponse response, String name, List<Pair<String, String>> titles, List<Pair<String, String>> requiredTitles, List<String> notes, List<?> demos) {
        String fileName = String.format("%s_template.xls", name);
        HSSFWorkbook wb = new HSSFWorkbook();
        // 写文件流
        try (OutputStream os = response.getOutputStream()) {
            HSSFSheet sheet = wb.createSheet("Sheet1");

            HSSFCellStyle titleStyle = wb.createCellStyle();
            titleStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            titleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            titleStyle.setWrapText(true);

            HSSFFont redFont = wb.createFont();
            redFont.setColor(IndexedColors.RED.index);

            HSSFCellStyle redTitleStyle = wb.createCellStyle();
            redTitleStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            redTitleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            redTitleStyle.setWrapText(true);
            redTitleStyle.setFont(redFont);

            int rowNumber = 0;
            // 必填要用红字
            List<String> requiredTitleList = CollectionUtils.isNotEmpty(requiredTitles) ? requiredTitles.stream().map(Pair::getValue0).collect(Collectors.toList()) : new ArrayList<>();
            // 创建 title row
            HSSFRow titleRow = sheet.createRow(rowNumber++);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = titleRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());// ApiModelProperty.value
                cell.setCellStyle(requiredTitleList.contains(titles.get(i).getValue0()) ? redTitleStyle : titleStyle);
            }

            // 创建 demo row
            if (CollectionUtils.isNotEmpty(demos)) {
                HSSFRow demoRow;
                Map<String, String> demoMap;
                for (int i = 0; i < demos.size() && titles.size() > 0; i++) {
                    demoRow = sheet.createRow(rowNumber++);
                    demoMap = BeanUtils.describe(demos.get(i));
                    for (int j = 0; j < titles.size(); j++) {
                        // bean 转 map，再通过get-key获得属性值
                        demoRow.createCell(j).setCellValue(demoMap.get(titles.get(j).getValue1()));
                    }
                }
            }

            // 创建 note row
            if (CollectionUtils.isNotEmpty(notes)) {
                rowNumber += 2;// 空2行出来
                HSSFRow noteRow;
                for (String note : notes) {
                    noteRow = sheet.createRow(rowNumber++);
                    noteRow.createCell(0).setCellValue(note);
                }
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //适用数据行数多余65536的表格
    public static void exportMulti(HttpServletResponse response, List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xls", name, System.currentTimeMillis());
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            if (objects.size() > 50000) {//上限是65536
                for (int i = 0; i <= objects.size() / 50000; i++) {
                    if (objects.size() - i * 50000 <= 50000) {
                        exportPart(titles, objects.subList(i * 50000, objects.size()), funTran, wb, "sheet" + (i + 1));
                        break;
                    }
                    exportPart(titles, objects.subList(i * 50000, (i + 1) * 50000), funTran, wb, "sheet" + (i + 1));
                }
            } else {
                exportPart(titles, objects, funTran, wb, "sheet1");
            }
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static void exportPart(List<Pair<String, String>> titles, List<?> objects, Function<Object, Map<String, String>> funTran, HSSFWorkbook wb, String sheet1) {

        HSSFSheet sheet = wb.createSheet(sheet1);
        HSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);
        //创建表头
        HSSFRow firstRow = sheet.createRow(0);
        for (int i = 0; i < titles.size(); i++) {
            HSSFCell cell = firstRow.createCell(i);
            cell.setCellValue(titles.get(i).getValue0());
            cell.setCellStyle(style);
        }
        //插入数据
        for (int i = 0; i < objects.size(); i++) {
            HSSFRow row = sheet.createRow(i + 1);
            if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
            } else {
                Object object = objects.get(i);
                try {
                    if (BeanUtils.describe(object).containsKey("empty")) {//这个方法转bean可能会失败，返回一个size为1，key为empty的对象
                        insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                    } else {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    }
                } catch (Exception e) {
                    throw new ApiException(SV.CommonEC, e.getMessage());
                }
            }
        }
    }

    private static String dateTime() {

        LocalDateTime localDateTime = LocalDateTime.now();
        StringBuilder sb = new StringBuilder();
        sb.append(localDateTime.getYear());
        sb.append(localDateTime.getMonthValue());
        sb.append(localDateTime.getDayOfMonth());
        sb.append(localDateTime.getHour());
        sb.append(localDateTime.getMinute());
        sb.append(localDateTime.getMinute());
        return sb.toString();
    }

    public static void exportXT(HttpServletResponse response, String name, String sheetName, List<Pair<String, String>> titles, List<?> objects, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xls", name, dateTime());
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            if (objects.size() > 50000) {//上限是65536
                for (int i = 0; i <= objects.size() / 50000; i++) {
                    if (objects.size() - i * 50000 <= 50000) {
                        exportPart(titles, objects.subList(i * 50000, objects.size()), funTran, wb, sheetName + (i + 1));
                        break;
                    }
                    exportPart(titles, objects.subList(i * 50000, (i + 1) * 50000), funTran, wb, sheetName + (i + 1));
                }
            } else {
                exportPart(titles, objects, funTran, wb, sheetName);
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //用于导出指定时间格式，指定sheetname的Excel
    public static void exportXT(HttpServletResponse response, List<Pair<String, String>> titles, List<?> objects,
                                String sheetName, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xlsx", name, dateTime());
        SXSSFWorkbook wb = new SXSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            SXSSFSheet sheet = wb.createSheet(sheetName);
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }

            fileName = new String(fileName.getBytes("UTF-8"), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void exportX(HttpServletResponse response, List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xlsx", name, System.currentTimeMillis());
        SXSSFWorkbook wb = new SXSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            SXSSFSheet sheet = wb.createSheet("Sheet1");
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }

            fileName = new String(fileName.getBytes("UTF-8"), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @SneakyThrows
    public static void exportMulti(HttpServletResponse response, String excelName, List<String> sheetNames, Map<String, List<Pair<String, String>>> sheetTitles, Map<String, List<?>> sheetObjects, Map<String, Function<Object, Map<String, String>>> sheetFunTrans) {

        String fileName = String.format("%s%s.xlsx", excelName, System.currentTimeMillis());
        SXSSFWorkbook wb = new SXSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            sheetNames.forEach(sheetName -> {
                SXSSFSheet sheet = wb.createSheet(sheetName);
                Row firstRow = sheet.createRow(0);
                List<Pair<String, String>> titles = Optional.ofNullable(sheetTitles).map(it -> it.get(sheetName)).orElse(Arrays.asList());
                if (titles == null) return;
                for (int i = 0; i < titles.size(); i++) {
                    Cell cell = firstRow.createCell(i);
                    cell.setCellValue(titles.get(i).getValue0());
                    cell.setCellStyle(style);
                }
                List<?> objects = Optional.ofNullable(sheetObjects).map(it -> it.get(sheetName)).orElse(null);
                if (objects == null) return;
                Function<Object, Map<String, String>> funTran = Optional.ofNullable(sheetFunTrans).map(it -> it.get(sheetName)).orElse(null);
                for (int i = 0; i < objects.size(); i++) {
                    Row row = sheet.createRow(i + 1);
                    if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                        insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                    } else {
                        Object object = objects.get(i);
                        try {
                            insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                        } catch (Exception e) {
                            throw new ApiException(SV.CommonEC, e.getMessage());
                        }
                    }
                }
            });
            fileName = new String(fileName.getBytes("UTF-8"), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(excelName,wb,os);
//            wb.write(os);
//            os.flush();
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @SneakyThrows
    public static byte[] exportXls(List<Pair<String, String>> titles, List<?> objects, String sheetName, Function<Object, Map<String, String>> funTran) {

        HSSFWorkbook wb = new HSSFWorkbook();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            HSSFSheet sheet = wb.createSheet(StringUtils.isEmpty(sheetName) ? "Sheet1" : sheetName);
            HSSFCellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                HSSFRow row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }

            wb.write(out);
            return out.toByteArray();
        } finally {
            try {
                wb.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //读取本地Excel，指定第一行为表头
    public static <T> List<T> readExcel(String filePath, Function<List<String>, T> funTran) {

        return readExcel(filePath, funTran, true);
    }

    public static <T> List<T> readExcel(String filePath, Function<List<String>, T> funTran, boolean isFirstTitle) {

        exist(filePath);
        Workbook wb = null;
        try (FileInputStream fis = new FileInputStream(filePath)) {
            wb = getWorkbook(filePath, fis);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", filePath));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", filePath));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle);
            return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //读取上传Excel，指定第一行为表头
    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran) {

        return readExcel(file, funTran, true);
    }

    //读取上传Excel，指定第一行为表头，指定总列数
    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, int colQty) {

        return readExcel(file, funTran, true, colQty);
    }

    public static <T> List<T> readExcel(MultipartFile file, Predicate<List<String>> predicate, Function<List<String>, T> funTran, int colQty) {

        return readExcel(file, predicate, funTran, true, colQty);
    }

    //读取上传Excel，指定第一行为表头，指定不能为空的列
    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, int colQty, List<Integer> needsColNos) {

        return readExcel(file, funTran, true, colQty, needsColNos);
    }

    //读取上传Excel,判断表头是否正确
    public static <T> List<T> readExcel(MultipartFile file, Predicate<List<String>> predicate, Function<List<String>, T> funTran, List<String> titles, int colQty) {

        return readExcel(file, predicate, funTran, false, titles, colQty);
    }

    //读取上传Excel，指定第一行为表头，指定数字格式化列
    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, int colQty, List<Integer> needsColNos, Map<Integer, String> numFormatMap) {

        return readExcel(file, funTran, true, colQty, needsColNos, numFormatMap);
    }

    //读取上传Excel指定Sheet的所有数据行
    public static List<List<String>> readExcelSheetData(MultipartFile file, int sheetIndex) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(sheetIndex);
            if (sheet == null)
                throw new RuntimeException(String.format("获取Excel第%d个Sheet失败[%s]", sheetIndex, fileName));
            List<List<String>> lists = getSheetData(sheet, false);
            return lists;
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, boolean isFirstTitle) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle);
            return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, boolean isFirstTitle, int colQty) {

        return readExcel(file, it -> true, funTran, isFirstTitle, colQty);
    }

    public static <T> List<T> readExcel(MultipartFile file, Predicate<List<String>> predicate, Function<List<String>, T> funTran, boolean isFirstTitle, int colQty) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle, colQty);
            return lists.stream().filter(predicate).map(l -> funTran.apply(l)).filter(l -> l != null).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
//            return Collections.EMPTY_LIST;
            throw new RuntimeException(e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, boolean isFirstTitle, int colQty, List<Integer> needCols) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle, colQty);
            if (needCols != null && needCols.size() > 0) {
                lists = lists.stream().filter(it -> needCols.stream().map(index -> it.get(index)).allMatch(str -> StringUtils.isNotBlank(str))).collect(Collectors.toList());
            }
            return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static <T> List<T> readExcel(MultipartFile file, Function<List<String>, T> funTran, boolean isFirstTitle, int colQty, List<Integer> needCols, Map<Integer, String> numFormatMap) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle, colQty, numFormatMap);
            if (needCols != null && needCols.size() > 0) {
                lists = lists.stream().filter(it -> needCols.stream().map(index -> it.get(index)).allMatch(str -> StringUtils.isNotEmpty(str))).collect(Collectors.toList());
            }
            return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //判断导入数据所用模板是否与规定模板相同
    public static <T> List<T> readExcel(MultipartFile file, Predicate<List<String>> predicate, Function<List<String>, T> funTran, boolean isFirstTitle, List<String> titles, int colQty) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetFullData(sheet, isFirstTitle, colQty);
            if (!isFirstTitle) {
                if (titles != null && titles.size() > 0) {
                    List<String> names = lists.get(0);
                    if (names.size() != titles.size()) {
                        throw new RuntimeException("导入模板列数不对，请确保模板正确");
                    }
                    for (int i = 0; i < names.size(); i++) {
                        if (!StringUtils.equals(names.get(i), titles.get(i))) {
                            throw new RuntimeException("导入表头" + names.get(i) + " 与规定表头 " + titles.get(i) + " 模板不匹配，请确保模板正确");
                        }
                    }
                }
                lists = lists.subList(1, lists.size());
            }
            if (predicate == null) {
                return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
            } else {
                return lists.stream().filter(predicate).map(l -> funTran.apply(l)).collect(Collectors.toList());
            }
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    //向excel写入一行数据(将单元格对象交给调用者处理)
    private static void insertRow(List<Pair<String, String>> titles, Map<String, ?> oragin, Map<String, String> tran, Row row, Function<CellParam, CellParam> operaCellFunc) {

        CellParam cellParam = new CellParam();
        for (int i = 0; i < titles.size(); i++) {
            String name = titles.get(i).getValue1();
            Cell cell = row.createCell(i);
            if (tran != null) {
                cell.setCellValue(tran.containsKey(name) ? tran.get(name) : Optional.ofNullable(oragin.get(name)).map(it -> it.toString()).orElse(""));
            } else {
                cell.setCellValue(Optional.ofNullable(oragin.get(name)).map(it -> it.toString()).orElse(""));
            }
            // 外部根据业务逻辑操作cell，比如指定某列格式为数字格式需求
            if (operaCellFunc != null) {
                cellParam.setName(name);
                cellParam.setCell(cell);
                cellParam.setValue(oragin.get(name));
                operaCellFunc.apply(cellParam);
            }
        }
    }

    //向excel写入一行数据
    private static void insertRow(List<Pair<String, String>> titles, Map<String, ?> oragin, Map<String, String> tran, Row row) {
        insertRow(titles, oragin, tran, row, null);
    }

    /**
     * 返回row值
     */
    private static Row insertRowReturn(List<Pair<String, String>> titles, Map<String, ?> oragin, Map<String, String> tran, Row row) {

        for (int i = 0; i < titles.size(); i++) {
            String name = titles.get(i).getValue1();
            if (tran != null) {
                row.createCell(i).setCellValue(tran.containsKey(name) ? tran.get(name) : Optional.ofNullable(oragin.get(name)).map(it -> it.toString()).orElse(""));
            } else {
                row.createCell(i).setCellValue(Optional.ofNullable(oragin.get(name)).map(it -> it.toString()).orElse(""));
            }
        }
        return row;
    }

    //判断文件是否存在
    private static void exist(String filePath) {

        File excel = new File(filePath);
        if (!excel.exists()) {
            throw new RuntimeException(String.format("文件[%s]不存在", filePath));
        }
    }

    //判断文件类型，获取工作簿
    private static Workbook getWorkbook(String filePath, InputStream is) {

        final String EXCEL2003 = "xls";
        final String EXCEL2007 = "xlsx";
        String fileType = filePath.substring(filePath.lastIndexOf(".") + 1);
        try {
            switch (fileType) {
                case EXCEL2003:
                    return new HSSFWorkbook(is);
                case EXCEL2007:
                    return new XSSFWorkbook(is);
                default:
                    return null;
            }
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        }
    }

    //读取Sheet中数据
    private static List<List<String>> getSheetData(Sheet sheet, boolean isFirstTitle) {
        //第一行是否为表头、是否读取
        int startRowIndex = isFirstTitle ? sheet.getFirstRowNum() + 1 : sheet.getFirstRowNum();
        int endRowIndex = sheet.getLastRowNum();
        List<List<String>> lists = new ArrayList<>();
        for (int i = startRowIndex; i <= endRowIndex; i++) {
            if (sheet.getRow(i) == null) continue; //空行跳过
            ArrayList<String> list = new ArrayList<>();
//            for (Cell cell : sheet.getRow(i)) {
//                list.add(getCellValue(cell));
//            }
            int colQty = sheet.getRow(i).getPhysicalNumberOfCells();
            for (int j = 0; j < colQty; j++) {
                Cell cell = sheet.getRow(i).getCell(j);
                if (cell == null) {
                    list.add("");
                } else {
                    list.add(getCellValue(cell));
                }
            }
            if (list.size() > 0) lists.add(list); //未读到数据行跳过
        }
        return lists;
    }

    //读取Sheet中数据空行不跳过
    private static List<List<String>> getSheetData(Sheet sheet, boolean isFirstTitle, int colQty) {
        //第一行是否为表头、是否读取
        int startRowIndex = isFirstTitle ? sheet.getFirstRowNum() + 1 : sheet.getFirstRowNum();
        int endRowIndex = sheet.getLastRowNum();
        List<List<String>> lists = new ArrayList<>();
        for (int i = startRowIndex; i <= endRowIndex; i++) {
//            if(sheet.getRow(i) == null) continue; //空行跳过
            Row row = sheet.getRow(i);
            if (isEmptyRow(row)) continue;
            ArrayList<String> list = new ArrayList<>();
            for (int j = 0; j < colQty; j++) {
                Cell cell = row.getCell(j);
                if (cell == null) {
                    list.add("");
                } else {
                    boolean isMerge = isMergedRegion(sheet, i, cell.getColumnIndex());
                    //判断是否具有合并单元格,兼容合并列
                    if (isMerge) {
                        String rs = getMergedRegionValue(sheet, row.getRowNum(), cell.getColumnIndex());
                        list.add(rs);
                    } else {
                        list.add(getCellValue(cell));
                    }
                }
            }
            if (list.size() > 0) lists.add(list); //未读到数据行跳过
        }
        return lists;
    }

    /**
     * 判断指定的单元格是否是合并单元格
     *
     * @param sheet
     * @param row    行下标
     * @param column 列下标
     * @return
     */
    public static boolean isMergedRegion(Sheet sheet, int row, int column) {
        int sheetMergeCount = sheet.getNumMergedRegions();
        for (int i = 0; i < sheetMergeCount; i++) {
            CellRangeAddress range = sheet.getMergedRegion(i);
            int firstColumn = range.getFirstColumn();
            int lastColumn = range.getLastColumn();
            int firstRow = range.getFirstRow();
            int lastRow = range.getLastRow();
            if (row >= firstRow && row <= lastRow) {
                if (column >= firstColumn && column <= lastColumn) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 获取合并单元格的值
     *
     * @param sheet
     * @param row
     * @param column
     * @return
     */
    public static String getMergedRegionValue(Sheet sheet, int row, int column) {
        int sheetMergeCount = sheet.getNumMergedRegions();
        for (int i = 0; i < sheetMergeCount; i++) {
            CellRangeAddress ca = sheet.getMergedRegion(i);
            int firstColumn = ca.getFirstColumn();
            int lastColumn = ca.getLastColumn();
            int firstRow = ca.getFirstRow();
            int lastRow = ca.getLastRow();
            if (row >= firstRow && row <= lastRow) {
                if (column >= firstColumn && column <= lastColumn) {
                    Row fRow = sheet.getRow(firstRow);
                    Cell fCell = fRow.getCell(firstColumn);
                    return getCellValue(fCell);
                }
            }
        }

        return null;
    }

    //读取Sheet中数据
    private static List<List<String>> getSheetFullData(Sheet sheet, boolean isFirstTitle, int colQty) {
        //第一行是否为表头、是否读取
        int startRowIndex = isFirstTitle ? sheet.getFirstRowNum() + 1 : sheet.getFirstRowNum();
        int endRowIndex = sheet.getLastRowNum();
        List<List<String>> lists = new ArrayList<>();
        for (int i = startRowIndex; i <= endRowIndex; i++) {
//            if(sheet.getRow(i) == null) continue; //空行跳过
            Row row = sheet.getRow(i);
            //if(isEmptyRow(row)) continue;
            ArrayList<String> list = new ArrayList<>();
            for (int j = 0; j < colQty; j++) {
                if (row == null || row.toString().isEmpty()) {
                    list.add("");
                    continue;
                }
                Cell cell = row.getCell(j);
                if (cell == null) {
                    list.add("");
                } else {
                    list.add(getCellValue(cell));
                }
            }
            if (list.size() > 0) lists.add(list); //未读到数据行跳过
        }
        return lists;
    }

    //根据格式返回单元格字符串值
    private static String getCellValue(Cell cell) {

        switch (cell.getCellType()) {
            case NUMERIC: // 数字
                //如果为时间格式的内容
                if (DateUtil.isCellDateFormatted(cell)) {
                    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    return df.format(DateUtil.getLocalDateTime(cell.getNumericCellValue()));
                } else {
//                    return new DecimalFormat("0").format(cell.getNumericCellValue());
                    return new DecimalFormat("#.######").format(cell.getNumericCellValue());
//                    return String.valueOf(cell.getNumericCellValue());
                }
            case STRING: // 字符串
                return cell.getStringCellValue().trim();
            case BOOLEAN: // Boolean
                return String.valueOf(cell.getBooleanCellValue()).toUpperCase();
            case FORMULA: // 公式
//                return cell.getCellFormula();
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (IllegalStateException e) {
                    return String.valueOf(cell.getRichStringCellValue());
                }
            case BLANK: // 空值
            case ERROR: // 错误
            default:
                return "";
        }
    }

    //读取Sheet中数据
    private static List<List<String>> getSheetData(Sheet sheet, boolean isFirstTitle, int colQty, Map<Integer, String> numFormatMap) {
        //第一行是否为表头、是否读取
        int startRowIndex = isFirstTitle ? sheet.getFirstRowNum() + 1 : sheet.getFirstRowNum();
        int endRowIndex = sheet.getLastRowNum();
        List<List<String>> lists = new ArrayList<>();
        for (int i = startRowIndex; i <= endRowIndex; i++) {
//            if(sheet.getRow(i) == null) continue; //空行跳过
            Row row = sheet.getRow(i);
            if (isEmptyRow(row)) continue;
            ArrayList<String> list = new ArrayList<>();
            for (int j = 0; j < colQty; j++) {
                Cell cell = row.getCell(j);
                if (cell == null) {
                    list.add("");
                } else {
                    String numFormat = (numFormatMap == null || numFormatMap.get(j) == null) ? "0" : numFormatMap.get(j);
                    list.add(getCellValue(cell, numFormat));
                }
            }
            if (list.size() > 0) lists.add(list); //未读到数据行跳过
        }
        return lists;
    }

    //根据格式返回单元格字符串值
    private static String getCellValue(Cell cell, String numFormat) {

        switch (cell.getCellType()) {
            case NUMERIC: // 数字
                //如果为时间格式的内容
                if (DateUtil.isCellDateFormatted(cell)) {
                    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    return df.format(DateUtil.getLocalDateTime(cell.getNumericCellValue()));
                } else {
                    return new DecimalFormat(numFormat).format(cell.getNumericCellValue());
//                    return String.valueOf(cell.getNumericCellValue());
                }
            case STRING: // 字符串
                return cell.getStringCellValue().trim();
            case BOOLEAN: // Boolean
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: // 公式
//                return cell.getCellFormula();
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (IllegalStateException e) {
                    return String.valueOf(cell.getRichStringCellValue());
                }
            case BLANK: // 空值
            case ERROR: // 错误
            default:
                return "";
        }
    }

    public static boolean isEmptyRow(Row row) {

        if (row == null || row.toString().isEmpty()) {
            return true;
        } else {
            Iterator<Cell> it = row.iterator();
            boolean isEmpty = true;
            while (it.hasNext()) {
                Cell cell = it.next();
                if (cell.getCellType() != CellType.BLANK) {
                    isEmpty = false;
                    break;
                }
            }
            return isEmpty;
        }
    }

    /**
     * 自定义模板下载 只有表头没有数据
     *
     * @param response
     * @param titles
     * @param name
     * @Auther xu.weiJie
     */
    public static void exportTemplate(HttpServletResponse response, List<String> titles, String name) {

        String fileName = String.format("%s.xls", name);
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            HSSFSheet sheet = wb.createSheet("Sheet1");
            HSSFCellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i));
                cell.setCellStyle(style);
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            wb.write(os);
            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 自定义模板下载 只有表头没有数据  表头特殊字段标红
     *
     * @param response
     * @param titles       表格字段
     * @param name         文件名
     * @param MarkedTitles 标红字段
     * @param NoteTitles   注解字段
     * @Auther zsw
     */
    public static void exportTemplate2(HttpServletResponse response, List<String> titles, String name, List<String> MarkedTitles, List<String> NoteTitles) {

        String fileName = String.format("%s.xls", name);
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            HSSFSheet sheet = wb.createSheet("Sheet1");
            HSSFDataFormat dataFormat = wb.createDataFormat();
            HSSFCellStyle textStyle = wb.createCellStyle();
            textStyle.setDataFormat(dataFormat.getFormat("@"));
            HSSFCellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillBackgroundColor(IndexedColors.RED.index);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);

            HSSFCellStyle style2 = wb.createCellStyle();
            style2.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style2.setFillBackgroundColor(IndexedColors.RED.index);
            style2.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style2.setWrapText(true);
            HSSFFont font = wb.createFont();
            font.setColor(IndexedColors.RED.index);

            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i));
                if (MarkedTitles.contains(titles.get(i))) {
                    style2.setFont(font);
                    cell.setCellStyle(style2);
                } else {
                    cell.setCellStyle(style);
                }
                sheet.setDefaultColumnStyle(i, textStyle);
            }

            for (int i = 0; i < NoteTitles.size(); i++) {
                HSSFRow row = sheet.createRow(i + 2);
                HSSFCell cell = row.createCell(0);
                if (i == 1) {
                    HSSFRichTextString richString = new HSSFRichTextString(NoteTitles.get(i));
                    richString.applyFont(2, 6, font);
                    cell.setCellValue(richString);
                } else if (i == NoteTitles.size() - 1) {
                    cell.setCellValue(NoteTitles.get(i));

                    HSSFCellStyle styleEnd = wb.createCellStyle();
                    HSSFFont fontEnd = wb.createFont();
                    fontEnd.setFontHeightInPoints((short) 10);//设置字体大小
                    fontEnd.setBold(true);//粗体显示
                    fontEnd.setColor(IndexedColors.RED.index);
                    styleEnd.setFont(fontEnd);
                    cell.setCellStyle(styleEnd);
                } else {
                    cell.setCellValue(NoteTitles.get(i));
                }

            }


            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            wb.write(os);
            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 自定义模板下载 只有表头没有数据  表头特殊字段标红   固定列下拉取值
     *
     * @param response
     * @param titles         表格字段
     * @param name           文件名
     * @param MarkedTitles   标红字段
     * @param NoteTitles     注解字段
     * @param constraintList 下拉取值的集合
     * @param startCol       开始列
     * @param name
     */
    public static void exportTemplate3(HttpServletResponse response, List<String> titles, String name, List<String> MarkedTitles, List<String> NoteTitles, List<String> constraintList, int startCol) {

        String fileName = String.format("%s.xls", name);
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            HSSFSheet sheet = wb.createSheet("Sheet1");
            HSSFCellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillBackgroundColor(IndexedColors.RED.index);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);

            HSSFCellStyle style2 = wb.createCellStyle();
            style2.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style2.setFillBackgroundColor(IndexedColors.RED.index);
            style2.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style2.setWrapText(true);
            HSSFFont font = wb.createFont();
            font.setColor(IndexedColors.RED.index);


            wb.createSheet("Sheet2");
            Map<String, List<String>> constraintMap = new HashMap<>();
            constraintMap.put("Sheet2", constraintList);
            constraintMap.entrySet().stream().forEach(x -> {
                String key = x.getKey();
                List<String> value = x.getValue();
                //获取key对应的隐藏sheet页
                Sheet hideSheet = wb.getSheet(key);
                //写入约束数据
                //    addDataToSheet(value, hideSheet);
                for (int i = 0; i < value.size(); i++) {
                    Row row = hideSheet.createRow(i);
                    Cell cell = row.createCell(0);
                    cell.setCellValue(value.get(i));
                }
                DVConstraint constraint = DVConstraint.createFormulaListConstraint("Sheet2" + "!$A$1:$A" + value.size());
                HSSFRow row = null;
                HSSFCell cell = null;
                CellRangeAddressList addressList = null;
                HSSFDataValidation validation = null;

                // 循环指定单元格下拉数据
                for (int i = 1; i <= 1000; i++) {
                    row = (HSSFRow) sheet.createRow(i);
                    cell = row.createCell(startCol);
                    //  cell.setCellStyle(style5);

                    addressList = new CellRangeAddressList(i, i, startCol, startCol);
                    validation = new HSSFDataValidation(addressList, constraint);
                    sheet.addValidationData(validation);
                }
            });
            //设置列为隐藏
            int hiddenIndex = wb.getSheetIndex("Sheet2");
            if (!wb.isSheetHidden(hiddenIndex)) {
                wb.setSheetHidden(hiddenIndex, true);
            }

            //创建表头
            HSSFRow firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                HSSFCell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i));
                if (MarkedTitles.contains(titles.get(i))) {
                    style2.setFont(font);
                    cell.setCellStyle(style2);
                } else {
                    cell.setCellStyle(style);
                }
            }

            for (int i = 0; i < NoteTitles.size(); i++) {
                HSSFRow row = sheet.createRow(i + 2);
                HSSFCell cell = row.createCell(0);
                if (i == 1) {
                    HSSFRichTextString richString = new HSSFRichTextString(NoteTitles.get(i));
                    richString.applyFont(2, 6, font);
                    cell.setCellValue(richString);
                } else if (i == NoteTitles.size() - 1) {
                    cell.setCellValue(NoteTitles.get(i));

                    HSSFCellStyle styleEnd = wb.createCellStyle();
                    HSSFFont fontEnd = wb.createFont();
                    fontEnd.setFontHeightInPoints((short) 10);//设置字体大小
                    fontEnd.setBold(true);//粗体显示
                    fontEnd.setColor(IndexedColors.RED.index);
                    styleEnd.setFont(fontEnd);
                    cell.setCellStyle(styleEnd);
                } else {
                    cell.setCellValue(NoteTitles.get(i));
                }
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 自定义数据导入，表头可能会更新
     *
     * @param file
     * @param isFirstTitle
     * @param titles
     * @param colQty
     * @return
     * @Auther xu.weiJie
     */
    //判断导入数据所用模板是否与规定模板是否匹配或者过期
    public static List<List<String>> CustomReadExcel(MultipartFile file, boolean isFirstTitle, List<String> titles, int colQty) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle, colQty);
            if (!isFirstTitle) {
                if (titles != null && titles.size() > 0) {
                    List<String> names = lists.get(0);
                    if (names.size() != titles.size()) {
                        throw new RuntimeException("导入模板列数不对，请确保模板正确");
                    }
                    for (int i = 0; i < names.size(); i++) {
                        if (!StringUtils.equals(names.get(i), titles.get(i))) {
                            throw new RuntimeException("模板不匹配或者模板已过期，请下载最新模板");
                        }
                    }
                }
                return lists.subList(1, lists.size());
            }
            //return lists.stream().map(l -> funTran.apply(l)).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return null;
    }

    //多Sheet生成，表头在第五行 该方法仅用于 CQA滞留超时邮件发送
    public static void exportCqa(HSSFWorkbook wb, List<Pair<String, String>> titles, List<?> objects, String sheetName, Function<Object, Map<String, String>> funTran, String searchTime, String checkInStation, String checkOutStation) {
        HSSFSheet sheet = wb.createSheet(sheetName);
        HSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);
        sheet.setColumnWidth(0, 20 * 256);
        sheet.setColumnWidth(1, 20 * 256);
        sheet.setColumnWidth(2, 20 * 256);
        //输入基础数据
        HSSFRow row0 = sheet.createRow(0);
        HSSFCell cell1 = row0.createCell(0);
        cell1.setCellValue("查询时间");
        cell1 = row0.createCell(1);
        cell1.setCellValue(searchTime);
        HSSFRow row1 = sheet.createRow(1);
        cell1 = row1.createCell(0);
        cell1.setCellValue("Input工站");
        cell1 = row1.createCell(1);
        cell1.setCellValue(checkInStation);
        HSSFRow row2 = sheet.createRow(2);
        cell1 = row2.createCell(0);
        cell1.setCellValue("Output工站");
        cell1 = row2.createCell(1);
        cell1.setCellValue(checkOutStation);
        //创建表头
        HSSFRow firstRow = sheet.createRow(4);
        for (int i = 0; i < titles.size(); i++) {
            HSSFCell cell = firstRow.createCell(i);
            cell.setCellValue(titles.get(i).getValue0());
            cell.setCellStyle(style);
        }
        //插入数据
        for (int i = 0; i < objects.size(); i++) {
            HSSFRow row = sheet.createRow(i + 5);
            if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
            } else {
                Object object = objects.get(i);
                try {
                    insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                } catch (Exception e) {
                    throw new ApiException(SV.CommonEC, e.getMessage());
                }
            }
        }

    }

    //修改指定列导出时为数值类型 该方法仅用于IOS查询报表
    //适用数据行数多余65536的表格
    public static void exportIos(HttpServletResponse response, List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {

        String fileName = String.format("%s%s.xls", name, System.currentTimeMillis());
        HSSFWorkbook wb = new HSSFWorkbook();
        //写文件流
        try (OutputStream os = response.getOutputStream()) {
            if (objects.size() > 50000) {//上限是65536
                for (int i = 0; i <= objects.size() / 50000; i++) {
                    if (objects.size() - i * 50000 <= 50000) {
                        exportPart(titles, objects.subList(i * 50000, objects.size()), funTran, wb, "sheet" + (i + 1));
                        break;
                    }
                    exportPart(titles, objects.subList(i * 50000, (i + 1) * 50000), funTran, wb, "sheet" + (i + 1));
                }
            } else {
                exportPart(titles, objects, funTran, wb, "sheet1");
            }

            //修改指定列为数值类型
            HSSFSheet sheet = wb.getSheetAt(0);
            int totalRows = sheet.getPhysicalNumberOfRows();
            int totalCells = 0;
            if (totalRows > 1 && sheet.getRow(0) != null) {
                totalCells = sheet.getRow(0).getPhysicalNumberOfCells();
            }
            for (int r = 1; r < totalRows; r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                for (int c = 0; c < totalCells; c++) {
                    Cell cell = row.getCell(c);
                    if (null != cell) {
                        if (c >= 6 && c <= 22) {
                            String str = cell.getStringCellValue();
                            Pattern pattern = Pattern.compile("^-?[0-9]+");
                            if (pattern.matcher(str).matches()) {
                                cell.setCellValue(Double.parseDouble(str));
                            }
                        }
                    }
                }
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            response.setContentType("application/msexcel");
            response.setHeader("Content-disposition", String.format("attachment;filename=%s", fileName));
            asyncExport(name,wb,os);
//
//            wb.write(os);
//            os.flush();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static <T> Set<T> readExcelSet(MultipartFile file, Predicate<List<String>> predicate, Function<List<String>, T> funTran, boolean isFirstTitle, int colQty) {
        Workbook wb = null;
        try (InputStream is = file.getInputStream()) {
            String fileName = file.getOriginalFilename();
            wb = getWorkbook(fileName, is);
            if (wb == null) throw new RuntimeException(String.format("获取Excel工作簿失败[%s]", fileName));
            //默认读取第一个Sheet
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) throw new RuntimeException(String.format("获取Excel第一个Sheet失败[%s]", fileName));
            List<List<String>> lists = getSheetData(sheet, isFirstTitle, colQty);
            return lists.stream().filter(predicate).map(l -> funTran.apply(l)).filter(l -> l != null).collect(Collectors.toSet());
        } catch (Exception e) {
//            e.printStackTrace();
//            return Collections.EMPTY_LIST;
            throw new RuntimeException(e.getMessage());
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static ArrayList<ArrayList<String>> readExcel(MultipartFile file) {

        ArrayList<ArrayList<String>> row = new ArrayList<>();
        //获取文件名称
        String fileName = file.getOriginalFilename();
        System.out.println(fileName);
        Workbook wb = null;
        try {
            //获取输入流
            InputStream in = file.getInputStream();
            //判断excel版本
            if (judgeExcelEdition(fileName)) {
                wb = new XSSFWorkbook(in);
            } else {
                wb = new HSSFWorkbook(in);
            }
            //获取第一张工作表
            Sheet sheet = wb.getSheetAt(0);
            //从第二行开始获取 getLastRowNum
            System.out.println(sheet.getLastRowNum());
            System.out.println(sheet.getPhysicalNumberOfRows());
            int pdRow = sheet.getRow(0).getPhysicalNumberOfCells();  //判断第一列有多少数据
            for (int i = 0; i < sheet.getPhysicalNumberOfRows(); i++) {
                //循环获取工作表的每一行
                Row sheetRow = sheet.getRow(i);
                //循环获取每一列
                ArrayList<String> cell = new ArrayList<>();
                for (int j = 0; j < pdRow; j++) {   //
                    //将每一个单元格的值装入列集合
                    if (sheetRow != null) {
                        Cell tempCell = sheetRow.getCell(j);
                        if (null == tempCell) {
                            cell.add("");
                        } else {
                            tempCell.setCellType(CellType.STRING);
                            cell.add(tempCell.getStringCellValue());
                        }
                    }
                }
                //将装有每一列的集合装入大集合
                row.add(cell);

                //关闭资源
                wb.close();
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            System.out.println("===================未找到文件======================");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("===================上传失败======================");
        } finally {
            if (wb != null) {
                try {
                    wb.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return row;
    }

    private static boolean judgeExcelEdition(String fileName) {
        if (fileName.matches("^.+\\.(?i)(xls)$")) {
            return false;
        } else {
            return true;
        }
    }


    /**
     * 检查表头
     * @param importHeaders 数据表头
     * @param headerArr 比较表头
     * @return 异常信息
     */
    public static String checkHeaders(List<String> importHeaders, String[] headerArr) {
        List<String> headers = Arrays.asList(headerArr);
        if (importHeaders.size() != headers.size()) {
            return "表头不是" + headers.size() + "列!";
        }
        for (int i = 0; i < headerArr.length; i++) {
            if (!importHeaders.get(i).equalsIgnoreCase(headers.get(i))) {
                return "表头第" + i + "列是" + importHeaders.get(i) + ", 不是" + headers.get(i) + "!";
            }
        }
        return null;
    }


    /**
     * 封装获取导出表EXCEL字段
     *
     * @param tables tables
     * @return List<Pair<String, String>>
     */
    public static List<Pair<String, String>> getTableList(String[][] tables){
        List<Pair<String, String>> pairList = new ArrayList<>();
        for (int i = 0; i < tables[0].length; i++) {
            pairList.add(Pair.with(tables[0][i], tables[1][i]));
        }
        return pairList;
    }


    /**
     * 导出，将单元格对象交给外部处理
     *
     * @param titles
     * @param objects
     * @param file
     * @param funTran
     * @param operaCellFunc 外部处理单元格回调
     */
    public static void export(List<Pair<String, String>> titles, List<?> objects, File file, Function<Object, Map<String, String>> funTran, Function<CellParam, CellParam> operaCellFunc) {
        Workbook wb = new SXSSFWorkbook();
        Sheet sheet = wb.createSheet("Sheet1");
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setWrapText(true);
        //创建表头
        Row firstRow = sheet.createRow(0);
        for (int i = 0; i < titles.size(); i++) {
            Cell cell = firstRow.createCell(i);
            cell.setCellValue(titles.get(i).getValue0());
            cell.setCellStyle(style);
        }
        //插入数据
        for (int i = 0; i < objects.size(); i++) {
            Row row = sheet.createRow(i + 1);
//            System.out.println(objects.get(i).getClass());
            if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class || objects.get(i).getClass() == JSONObject.class) {
                insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row, operaCellFunc);
            } else {
                Object object = objects.get(i);
                try {
                    insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row, operaCellFunc);
                } catch (Exception e) {
                    throw new ApiException(SV.CommonEC, e.getMessage());
                }
            }
        }

        //写文件流
        try {
            OutputStream outputStream = new FileOutputStream(file);
            wb.write(outputStream);
            wb.close();
            outputStream.close();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        }
    }
    /**
     * @Author: sun.shouqiang
     * @Date: 2022/12/13 16:14
     * @Description: 常用的导出方法不能发邮件，稍稍改了一下，配合emailUtil.sendAttachedMail()方法使用
     * @return byte[]
     */
    public static byte[] exportStream(List<Pair<String, String>> titles, List<?> objects, String name, Function<Object, Map<String, String>> funTran) {
        ByteArrayOutputStream baos  = new ByteArrayOutputStream();
        String fileName = String.format("%s.xlsx", name);
        SXSSFWorkbook wb =new SXSSFWorkbook();
        //写文件流
        try {
            Sheet sheet = wb.createSheet("Sheet1");
            CellStyle style = wb.createCellStyle();
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(true);
            //创建表头
            Row firstRow = sheet.createRow(0);
            for (int i = 0; i < titles.size(); i++) {
                Cell cell = firstRow.createCell(i);
                cell.setCellValue(titles.get(i).getValue0());
                cell.setCellStyle(style);
            }
            //插入数据
            for (int i = 0; i < objects.size(); i++) {
                Row row = sheet.createRow(i + 1);
                if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                    insertRow(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row);
                } else {
                    Object object = objects.get(i);
                    try {
                        insertRow(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row);
                    } catch (Exception e) {
                        throw new ApiException(SV.CommonEC, e.getMessage());
                    }
                }
            }
            fileName = new String(fileName.getBytes(), "ISO8859-1");
            wb.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        }finally {
            try {
                wb.close();
                baos.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    /**
     * @Author: li.zeyu
     * @Date: 2023/03/16
     * @Description: 获取导出excel的文件字节流，可以创建多个sheet，配合emailUtil.sendAttachedMail()方法使用
     * @Param List<List<Pair<String, String>>> titlesList 二维的titles
     * @Param List<List<?>>objectsList 二维的值
     * @Param List<String> sheetName 每个sheet的名字
     * @return byte[]
     */
    public static byte[] exportDoubleStream(List<List<Pair<String, String>>> titlesList, List<List<?>>objectsList,String name,List<String> sheetName, Function<Object, Map<String, String>> funTran, Map<String, CellStyle> cellStyleHashMap) {
        ByteArrayOutputStream baos  = new ByteArrayOutputStream();
        String fileName = String.format("%s.xlsx", name);
        SXSSFWorkbook wb =new SXSSFWorkbook();
        //写文件流
        try {
            for (int j = 0; j < titlesList.size() ;j++){
                List<Pair<String, String>> titles = titlesList.get(j);
                List<?> objects = objectsList.get(j);
                Sheet sheet = wb.createSheet(sheetName.get(j));
                CellStyle style = wb.createCellStyle();
                style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                style.setWrapText(true);
                //创建表头
                Row firstRow = sheet.createRow(0);
                for (int i = 0; i < titles.size(); i++) {
                    Cell cell = firstRow.createCell(i);
                    cell.setCellValue(titles.get(i).getValue0());
                    cell.setCellStyle(style);
                }
                //插入数据
                for (int i = 0; i < objects.size(); i++) {
                    Row row = sheet.createRow(i + 1);
                    if (objects.get(i).getClass() == HashMap.class || objects.get(i).getClass() == Map.class) {
                        insertRowWithCellType(titles, (Map) objects.get(i), funTran != null ? funTran.apply(objects.get(i)) : null, row, cellStyleHashMap);
                    } else {
                        Object object = objects.get(i);
                        try {
                            insertRowWithCellType(titles, BeanUtils.describe(object), funTran != null ? funTran.apply(object) : null, row, cellStyleHashMap);
                        } catch (Exception e) {
                            throw new ApiException(SV.CommonEC, e.getMessage());
                        }
                    }
                }
            }

            fileName = new String(fileName.getBytes(), "ISO8859-1");
            wb.write(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, e.getMessage());
        }finally {
            try {
                wb.close();
                baos.flush();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    //向excel写入一行数据
    private static void insertRowWithCellType(List<Pair<String, String>> titles, Map<String, ?> oragin, Map<String, String> tran, Row row, Map<String, CellStyle> cellStyleHashMap) {
        insertRowWithCellType(titles, oragin, tran, row, null, cellStyleHashMap);
    }

    //向excel写入一行数据(将单元格对象交给调用者处理)
    private static void insertRowWithCellType(List<Pair<String, String>> titles, Map<String, ?> origin, Map<String, String> tran, Row row, Function<CellParam, CellParam> operaCellFunc, Map<String, CellStyle> cellStyleHashMap) {

        CellParam cellParam = new CellParam();
        Workbook wb = row.getSheet().getWorkbook();

        for (int i = 0; i < titles.size(); i++) {
            String name = titles.get(i).getValue1();
            Cell cell = row.createCell(i);
            Object value = null;
            if (tran != null) {
                value = tran.containsKey(name) ? tran.get(name) : origin.get(name);
            } else {
                value = origin.get(name);
            }
            if(cellStyleHashMap!=null){
                CellStyle cellStyle = null;
                if(value instanceof Double){
                    if(cellStyleHashMap.containsKey("Double")){
                        cellStyle = cellStyleHashMap.get("Double");
                    }else{
                        cellStyle = wb.createCellStyle();
                        cellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.0"));
                        cellStyleHashMap.put("Double",cellStyle);
                    }
                    cell.setCellValue((Double)value);
                    cell.setCellStyle(cellStyle);
                }else if(value instanceof Float){
                    String key = "Float";
                    if(cellStyleHashMap.containsKey(key)){
                        cellStyle = cellStyleHashMap.get(key);
                    }else{
                        cellStyle = wb.createCellStyle();
                        cellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0.00"));
                        cellStyleHashMap.put(key,cellStyle);
                    }
                    cell.setCellValue((Float)value);
                    cell.setCellType(CellType.NUMERIC);
                    cell.setCellStyle(cellStyle);
                }else if(value instanceof Integer){
                    String key = "Integer";
                    if(cellStyleHashMap.containsKey(key)){
                        cellStyle = cellStyleHashMap.get(key);
                    }else{
                        cellStyle = wb.createCellStyle();
                        cellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0"));
                        cellStyleHashMap.put(key,cellStyle);
                    }
                    cell.setCellValue((Integer)value);
                    cell.setCellType(CellType.NUMERIC);
                    cell.setCellStyle(cellStyle);
                }else if(value instanceof Long){
                    String key = "Long";
                    if(cellStyleHashMap.containsKey(key)){
                        cellStyle = cellStyleHashMap.get(key);
                    }else{
                        cellStyle = wb.createCellStyle();
                        cellStyle.setDataFormat(HSSFDataFormat.getBuiltinFormat("0"));
                        cellStyleHashMap.put(key,cellStyle);
                    }
                    cell.setCellValue((Long)value);
                    cell.setCellType(CellType.NUMERIC);
                    cell.setCellStyle(cellStyle);
                }else if(value instanceof String){//LSU
                    if(name.contains("Ratio")||name.contains("Plan")){
                        cellStyle = wb.createCellStyle();
                        cellStyle.setDataFormat(wb.createDataFormat().getFormat("0.0%"));
                        String s = ((String) value).substring(0, ((String) value).indexOf("%"));
                        cell.setCellValue(Double.parseDouble(s)/100);
//                        cell.setCellType(CellType.NUMERIC);
                        cell.setCellStyle(cellStyle);
                    }else{
                        cell.setCellValue(value==null?"":String.valueOf(value));
                    }
                }else{
                    cell.setCellValue(value==null?"":String.valueOf(value));
                }
            }else{
                cell.setCellValue(value==null?"":String.valueOf(value));
            }

            // 外部根据业务逻辑操作cell，比如指定某列格式为数字格式需求
            if (operaCellFunc != null) {
                cellParam.setName(name);
                cellParam.setCell(cell);
                cellParam.setValue(origin.get(name));
                operaCellFunc.apply(cellParam);
            }
        }
    }


}
