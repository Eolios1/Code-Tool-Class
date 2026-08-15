package core.util;

import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MStringUtils {

    public static List<String> split2Line(String text)
    {
        if(StringUtils.isBlank(text)) return Arrays.asList();
        return Arrays.stream(text.split("\\r?\\n|\\r")).map(it->it.trim()).collect(Collectors.toList());
    }

    public static boolean isAllBlank(String... ss)
    {
        return !Arrays.stream(ss)
                .filter(StringUtils::isNotBlank)
                .findFirst().map(it->true).orElse(false);
    }

    // 字符串全数字补0
    public static String stringFillZero(String src, int length) {
        if(StringUtils.isBlank(src)) return "";
        src = src.trim();
        if(StringUtils.isNotBlank(src) && src.length() < length && StringUtils.isNumeric(src)) {
            String temp = String.format("%"+length+"s", src);
            return temp.replace(" ","0");
        }
        return src;
    }

    public static String removeLeftZero(String src) {
        if(StringUtils.isBlank(src)) return "";
        return src.replaceAll("^(0+)", "");
    }

    // 类似字符串1.000转换1
    public static int stringToInt(String src) {
        if(StringUtils.isBlank(src)) return 0;
        return new BigDecimal(StringUtils.isBlank(src)?"0":src).intValue();
    }

    public static String firstCharToLower(String src) {
        //如果字符串str为null和""则返回原数据
        if (StringUtils.isBlank(src)) return src;

        if(src.length() == 1) return src.toLowerCase();

        return src.substring(0,1).toLowerCase() + src.substring(1) ;
    }

    public static String firstCharToUpper(String src) {
        //如果字符串str为null和""则返回原数据
        if (StringUtils.isBlank(src)) return src;

        if(src.length() == 1) return src.toLowerCase();

        return src.substring(0,1).toUpperCase() + src.substring(1) ;
    }

    public static String substring(String v, int beginIndex, int endIndex)
    {
        int min_length = endIndex;
        if(beginIndex >= min_length) return "";
        if(v.length()<min_length){
            return v.substring(beginIndex);
        }
        return v.substring(beginIndex,endIndex);
    }

    public static String substring(String v, int beginIndex)
    {
        if(v.length()<=beginIndex) return "";
        return v.substring(beginIndex);
    }

    public static String laststring(String v, int size)
    {
        if(v.length() < size) return v;
        return v.substring(v.length()-size);
    }

    public static boolean contain(String src, String delimiter, String v)
    {
        if(StringUtils.isBlank(src)) return false;
        return Arrays.stream(src.split(delimiter))
                .filter(it->StringUtils.equals(it,v))
                .findFirst().map(it->true)
                .orElse(false);
    }

    /**
     * 去重双引号
     * @param src 
     * @author  
     * @date 2021/1/5 13:57 
     * @return java.lang.String
     */
    public static String replaceDblQuotationMark(String src){
        return StringUtils.replace(src,"\"","`");
    }

    // 切割并补0
    public static List<String> splitAndFillZero(String str, int length) {
        if (StringUtils.isBlank(str)) {
            return null;
        }
        String[] split = str.split("[,;]");
        List<String> resultList = Lists.newArrayList();
        for (String str1 : split) {
            if (StringUtils.isNotBlank(str1)) {
                str1 = str1.strip();
                if (StringUtils.isNotBlank(str1) && str1.length() < length && StringUtils.isNumeric(str1)) {
                    String temp = String.format("%" + length + "s", str1);
                    resultList.add(temp.replace(" ", "0"));
                } else {
                    resultList.add(str1);
                }
            }
        }
        return resultList;
    }

}
