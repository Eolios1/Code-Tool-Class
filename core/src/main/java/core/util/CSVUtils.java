package core.util;

import lombok.SneakyThrows;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections.CollectionUtils;
import org.javatuples.Pair;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CSVUtils {

    private final static String CSV_COLUMN_SEPARATOR = ",";
    private final static String CSV_COLUMN_TABLE = "\t";
    private final static String CSV_ROW_SEPARATOR = "\r\n";
    private final static String CSV_FORMAT = "csv";

    /**
     * 导出CSV文件
     * @param response
     * @param titles
     * @param objects 支持bean或者HashMap
     * @param funTran
     * @param fileName
     */
    @SneakyThrows
    public static void exportCsv(HttpServletResponse response,List<Pair<String, String>> headers, List<Pair<String, String>> titles, List<?> objects, Function<Object, Map<String, String>> funTran, String fileName) {
        StringBuffer sb = new StringBuffer();
        //文件名
        String name = String.format("%s.%s", fileName, CSV_FORMAT);
        //表头
        if(headers != null && headers.size()>0) {
            String txt = headers.stream().map(it -> it.getValue0()).collect(Collectors.joining(CSV_COLUMN_SEPARATOR));
            sb.append(txt).append(CSV_ROW_SEPARATOR);
        }
        String header = titles.stream().map(it -> it.getValue0()).collect(Collectors.joining(CSV_COLUMN_SEPARATOR));
        sb.append(header).append(CSV_ROW_SEPARATOR);
        //具体数据
        List<String> keys = titles.stream().map(it -> it.getValue1()).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(objects)) {
            objects.stream().filter(it -> it != null).forEach(it -> {
                try {
                    Map<String, String> tranMap = funTran != null ? funTran.apply(it) : null;
                    Class cls = it.getClass();
                    Type type = cls.getGenericSuperclass();
                    Map<?, ?> map = type.toString().startsWith(HashMap.class.getTypeName()) || type.toString().startsWith(Map.class.getTypeName()) ? (Map<?, ?>) it : BeanUtils.describe((Object) it);
                    String row = keys.stream().map(key -> {
                        String field = Optional.ofNullable(tranMap).map(t -> t.containsKey(key)).orElse(false) ? tranMap.get(key) : Optional.ofNullable(map.get(key)).map(val -> val.toString()).orElse("");
                        //处理英文双引号和逗号
                        return Optional.ofNullable(field).map(s -> s.replaceAll("\"", "\"\"")).filter(s -> s.contains(",")).map(s -> String.format("\"%s\"", s)).orElse(field.replaceAll("\"", "\"\""));
                    }).collect(Collectors.joining(CSV_COLUMN_TABLE+CSV_COLUMN_SEPARATOR));
                    sb.append(row).append(CSV_ROW_SEPARATOR);
                } catch (Exception ex) {
                    throw new RuntimeException(ex.getMessage());
                }
            });
        }

        try(OutputStream os = response.getOutputStream()){
            try(OutputStreamWriter osw = new OutputStreamWriter(os, "UTF-8")) {
                response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name, "UTF-8"));
                response.setContentType("application/csv;charset=UTF-8");
                response.setCharacterEncoding("UTF-8");
                osw.write(new String(new byte[] { (byte) 0xEF, (byte) 0xBB,(byte) 0xBF }));
                osw.write(sb.toString());
                osw.flush();
            }
            os.flush();
        }
    }

    /**
     * 生成csv文件并根据路径存放
     * @param filePath 文件存放路径
     * @param headers
     * @param titles
     * @param objects
     * @param funTran
     * @param fileName
     */
    @SneakyThrows
    public static void createCsv(String filePath,List<Pair<String, String>> headers, List<Pair<String, String>> titles, List<?> objects, Function<Object, Map<String, String>> funTran, String fileName,boolean isShow) {
        StringBuffer sb = new StringBuffer();
        //文件名
        String name = String.format("%s.%s", fileName, CSV_FORMAT);
        //表头
        if(headers != null && headers.size()>0) {
            String txt = headers.stream().map(it -> it.getValue0()).collect(Collectors.joining(CSV_COLUMN_SEPARATOR));
            sb.append(txt).append(CSV_ROW_SEPARATOR);
        }
        if(isShow) {
            String header = titles.stream().map(it -> it.getValue0()).collect(Collectors.joining(CSV_COLUMN_SEPARATOR));
            sb.append(header).append(CSV_ROW_SEPARATOR);
        }
        //具体数据
        List<String> keys = titles.stream().map(it -> it.getValue1()).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(objects)) {
            objects.stream().filter(it -> it != null).forEach(it -> {
                try {
                    Map<String, String> tranMap = funTran != null ? funTran.apply(it) : null;
                    Class cls = it.getClass();
                    Type type = cls.getGenericSuperclass();
                    Map<?, ?> map = type.toString().startsWith(HashMap.class.getTypeName()) || type.toString().startsWith(Map.class.getTypeName()) ? (Map<?, ?>) it : BeanUtils.describe((Object) it);
                    String row = keys.stream().map(key -> {
                        String field = Optional.ofNullable(tranMap).map(t -> t.containsKey(key)).orElse(false) ? tranMap.get(key) : Optional.ofNullable(map.get(key)).map(val -> val.toString()).orElse("");
                        //处理英文双引号和逗号
                        return Optional.ofNullable(field).map(s -> s.replaceAll("\"", "\"\"")).filter(s -> s.contains(",")).map(s -> String.format("\"%s\"", s)).orElse(field.replaceAll("\"", "\"\""));
                    }).collect(Collectors.joining(CSV_COLUMN_TABLE+CSV_COLUMN_SEPARATOR));
                    sb.append(row).append(CSV_ROW_SEPARATOR);
                } catch (Exception ex) {
                    throw new RuntimeException(ex.getMessage());
                }
            });
        }
        File dir = new File(filePath);
        if(!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(filePath+name);
        FileOutputStream fos = new FileOutputStream(file);
        try(OutputStream os = new FileOutputStream(file)){
            try(OutputStreamWriter osw = new OutputStreamWriter(os, "UTF-8")) {
                osw.write(new String(new byte[] { (byte) 0xEF, (byte) 0xBB,(byte) 0xBF }));
                osw.write(sb.toString());
                osw.flush();
            }
            os.flush();
        }
    }

    @SneakyThrows
    public static <T> List<T> readCsv(MultipartFile file, Function<List<String>, T> funTran, boolean isFirstTitle, int colNum) {
        try (InputStream is = file.getInputStream()) {
            try(InputStreamReader isr = new InputStreamReader(is)) {
                try(BufferedReader br = new BufferedReader(isr)) {
                    Stream<String> lines = isFirstTitle ? br.lines().skip(1) : br.lines();
                    List<List<String>> list = lines.map(it -> Arrays.asList(it.split(","))).filter(it -> it.size()==colNum).collect(Collectors.toList());
                    return list.stream().map(it -> funTran.apply(it)).collect(Collectors.toList());
                }
            }
        }
    }

    /**
     * 根据文件路径删除文件
     * @param filePath
     * @return
     */
    public static boolean deleteDir(String filePath) {
        File file = new File(filePath);
        return deleteDir(file);
    }
    private static boolean deleteDir(File dir) {
        if (dir.isDirectory()) {
            String[] children = dir.list();
            //递归删除目录中的子目录下
            for (int i=0; i<children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
        }
        // 目录此时为空，可以删除
        return deleteFile(dir);
    }

    private static boolean deleteFile(File file) {
        int i = 0;
        for(; i<20 && !file.delete(); i++) {
            try {
                System.gc();
                Thread.sleep(50);
            }
            catch (InterruptedException e) {}
        }
        return i<20;
    }

}
