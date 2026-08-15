package core.util;

import org.apache.commons.lang.StringUtils;

import java.util.HashMap;

/**
 * 正则表达式处理类
 * @Author: wang.meng
 * @Date: 2021/1/9 10:18
 **/
public class RegularExpressionUtils {

    //为了支持可扩展
    public static HashMap<Character, String> map = new HashMap<>();
    static{
        map.put('#',"[0-9]");
        map.put(';',"$|^");
        map.put('*',".*");
        map.put('.',".");
        map.put('?',"[a-zA-Z0-9]");
        map.put('@',"[a-zA-Z]");
        map.put('^',"[0-9A-F]");
        //用户要求新增
        map.put('$',"(?!O|I)[A-Z0-9]");
        map.put('+',"\\+");
        map.put('_',"_");
    }

//    //注册机制
//    public static void register(Character character,String regex){
//        if(character == null){
//            return;
//        }
//        //保护关键字段
//        if(String.valueOf(character).matches("[A-Za-z0-9]")){
//            return;
//        }
//        map.putIfAbsent(character,regex);
//    }

    public static String buildRegularExpression(String simpleMask) {
        if (StringUtils.isBlank(simpleMask)) {
            return null;
        } else {
            StringBuilder buf = new StringBuilder(simpleMask.length());
            buf.append("^");
            for (int i = 0; i < simpleMask.length(); ++i) {
                char c = simpleMask.charAt(i);
                if(map.containsKey(c)){
                    buf.append(map.get(c));
                    continue;
                }
                switch (c) {
                    case '\\' :
                        ++i;
                        if (i >= simpleMask.length()) {
                            buf.append("\\\\");
                            break;
                        } else {
                            c = simpleMask.charAt(i);
                        }
                    default :
                        if (Character.isLetterOrDigit(c)) {
                            buf.append(c);
                        } else {
                            buf.append('\\').append(c);
                        }
                        break;

                }
            }

            buf.append("$");
            return buf.toString();
        }
    }

    public static String buildUnicodeRegularExpression(String simpleMask) {
        if (simpleMask == null) {
            return null;
        } else {
            StringBuilder buf = new StringBuilder(simpleMask.length());
            buf.append("^");

            for (int i = 0; i < simpleMask.length(); ++i) {
                char c = simpleMask.charAt(i);
                int codePoint = simpleMask.codePointAt(i);
                switch (c) {
                    case '#' :
                        buf.append("[\\p{N}*]");
                        break;
                    case '*' :
                        buf.append("[\\p{N}\\p{P}\\p{Z}\\p{L}\\p{M}*]*");
                        break;
                    case '.' :
                        buf.append("[\\p{N}\\p{P}\\p{Z}\\p{L}\\p{M}]");
                        break;
                    case '?' :
                        buf.append("[\\p{N}\\p{P}\\p{Z}\\p{L}\\p{M}*]+");
                        break;
                    case '@' :
                        buf.append("[\\p{L}*]");
                        break;
                    case '\\' :
                        ++i;
                        if (i >= simpleMask.length()) {
                            buf.append("\\\\");
                            break;
                        } else {
                            c = simpleMask.charAt(i);
                        }
                    default :
                        if (Character.isLetterOrDigit(codePoint)) {
                            String str = "\\u00" + Integer.toHexString(codePoint);
                            buf.append(str);
                        } else {
                            buf.append('\\').append(c);
                        }
                }
            }

            buf.append("$");
            return buf.toString();
        }
    }
}
