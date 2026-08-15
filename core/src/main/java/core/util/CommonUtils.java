package core.util;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.*;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
/**
 * 获取远程IP
 *
 * @author 
 * @version 1.0
 * @date 2021/1/27 19:08
 */
public class CommonUtils {

    public static String getRemoteIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String ip=request.getHeader("X-Forwarded-For");
        if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)){
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if(ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)){
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public static String getRemoteIp() {
        HttpServletRequest request = getRequest();
        return getRemoteIp(request);
    }

    public static HttpServletRequest getRequest() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(requestAttributes == null)
            return null;
        HttpServletRequest request = requestAttributes.getRequest();
        return request;
    }

    public static HttpServletResponse getResponse() {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if(requestAttributes == null)
            return null;
        HttpServletResponse response = requestAttributes.getResponse();
        return response;
    }

    /**
     * 获取本地的ip地址作为
     */
    public static String getLocalIP(String defaultIp) {
        String ip = defaultIp;
        try {
            ip = InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            e.printStackTrace();
        }
        return ip;
    }

    /**
     * 获取真实ip地址 通过阿帕奇代理的也能获取到真实ip
     *
     * @param request
     * @return
     */
    public static String getRealIp(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public static String getLocalIp(){
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            NetworkInterface networkInterface;
            Enumeration<InetAddress> inetAddresses;
            InetAddress addr;
            String ip;
            while (networkInterfaces.hasMoreElements()) {
                networkInterface = networkInterfaces.nextElement();
                inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    addr = inetAddresses.nextElement();
                    if (!addr.isLoopbackAddress() && addr.isSiteLocalAddress() && !addr.isAnyLocalAddress()) {
                        ip = addr.getHostAddress();
                        if(StringUtils.isNotBlank(ip)){
                            if(!ip.equals("127.0.0.1")){
                                return ip;
                            }
                        }
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 填充字符串
     * @param resource
     * @param digit
     * @param character
     * @author 
     * @date 2021/6/2 14:37
     * @return java.lang.String
     */
    public static String fillCharacter(String resource,Integer digit,Character character){

        if(character == null){
            character = '0';
        }
        if(resource == null){
            return resource;
        }
        if(resource.length() >= digit){
            return resource;
        }
        String prefix = StringUtils.repeat(String.valueOf(character),(digit - resource.length()));
        return prefix + resource;

    }

    public static List<String> split(String value, String seperator) {
        if(StringUtils.isBlank(value)){
            return Lists.newArrayList();
        }
        return Arrays.asList(value.split(seperator)).stream().map(it->StringUtils.trimToEmpty(it))
                .filter(it->StringUtils.isNotBlank(it)).collect(Collectors.toList());
    }

    public static Map<String,String> parse(String value,String sperator){
        List<String> keyValues = split(value,sperator);
        Map<String,String> maps = Maps.newHashMap();
        keyValues.stream().forEach(it->{
            String[] keyValue = StringUtils.split(it,"=");
            if(keyValue.length >= 2){
                maps.put(keyValue[0],keyValue[1]);
            }
        });
        return maps;
    }

    public static <T,R> List<R> batchQuery(List<T> rowData , Integer batchSize , Function<List<T>,List<R>> function){
        int batchQty = batchSize == null ? 500 : batchSize;
        List<List<T>> snArrays = Lists.partition(rowData,batchQty);
        return snArrays.parallelStream().flatMap(it-> function.apply(it).stream()).collect(Collectors.toList());
    }
}
