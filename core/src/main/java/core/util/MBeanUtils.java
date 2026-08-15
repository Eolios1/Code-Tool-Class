package core.util;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 对象拷贝
 * @Author: wang.meng
 * @Date: 2020/4/29 14:28
 * @param: 
 * 
 **/
public class MBeanUtils extends BeanUtils{

    //过滤空值
    public static String[] getNullPropertyNames (Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();

        Set<String> emptyNames = new HashSet<String>();
        for(java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) emptyNames.add(pd.getName());
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }

    public static Object copyPropertiesExcludeNull(Object source, Object target){
        copyProperties(source,target,getNullPropertyNames(source));
        return target;
    }

    public static Map<String, Object> copyBean2Map(Object bean, Map<String, Object> map) {
        final BeanWrapper src = new BeanWrapperImpl(bean);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            if("class".equals(key)) continue;
            Object value = src.getPropertyValue(pd.getName());
            if(value!=null){
                map.put(key,value);
            }
        }
        return map;
    }

    public static Map<String, Object> copyBean2MapSkipException(Object bean, Map<String, Object> map) {
        final BeanWrapper src = new BeanWrapperImpl(bean);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds){
            try {
                String key = pd.getName();
                if ("class".equals(key)) continue;
                Object value = src.getPropertyValue(pd.getName());
                if (value != null) {
                    map.put(key, value);
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return map;
    }

    public static Map<String, Object> copyBean2MapByPreKey(Object bean, Map<String, Object> map, String preKey) {
        final BeanWrapper src = new BeanWrapperImpl(bean);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            if("class".equals(key)) continue;
            Object value = src.getPropertyValue(pd.getName());
            if(value!=null){
                map.put(preKey + "." + key, value);
            }
        }
        return map;
    }

    /**
     * Bean --> Bean
     *
     * @param bean
     * @param obj
     */
    public static Object copyBean2Bean(Object bean, Object obj) {
        Map<String, Object> map = new HashMap<>();
        copyBean2Map(bean, map);
        final BeanWrapper tag = new BeanWrapperImpl(obj);
        java.beans.PropertyDescriptor[] pds = tag.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            if(map.containsKey(key))
            {
                tag.setPropertyValue(key, map.get(key));
            }
        }
        return obj;
    }

    /**
     * Map --> Bean 1: 利用Introspector,PropertyDescriptor实现 Map --> Bean
     *
     * @param map
     * @param obj
     */
    public static Object copyMap2Bean(Map<String, ?> map, Object obj) {
        final BeanWrapper tag = new BeanWrapperImpl(obj);
        java.beans.PropertyDescriptor[] pds = tag.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            if(map.containsKey(key))
            {
                tag.setPropertyValue(key, map.get(key));
            }
        }
        return obj;
    }

    /**
     * @Description:
     * @Author: wang.meng
     * @Date: 2021/2/4 13:18
     * @param: [map, obj]
     * java.lang.Object
     **/
    public static Object copyUnderlineMap2Bean(Map<String, ?> map, Object obj) {
        final BeanWrapper tag = new BeanWrapperImpl(obj);
        java.beans.PropertyDescriptor[] pds = tag.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            key = UnderlineCamelUtils.camelToUnderline(key);
            if(map.containsKey(key))
            {
                if(pd.getPropertyType().equals(java.time.LocalDateTime.class)) {
                    String dateTime = map.get(key).toString();
                    if(StringUtils.isNotBlank(dateTime)) {
                        if (dateTime.contains("/")) {
                            tag.setPropertyValue(pd.getName(), LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
                        } else {
                            tag.setPropertyValue(pd.getName(), LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        }
                    }
                } else {
                    tag.setPropertyValue(pd.getName(), map.get(key));
                }
            }
        }
        return obj;
    }

    public static Object addRecordCopyUnderlineMap2Bean(Map<String, ?> map, Object obj) {
        final BeanWrapper tag = new BeanWrapperImpl(obj);
        java.beans.PropertyDescriptor[] pds = tag.getPropertyDescriptors();
        for(java.beans.PropertyDescriptor pd : pds)
        {
            String key = pd.getName();
            key = UnderlineCamelUtils.addRecordCamelToUnderline(key);
            if(map.containsKey(key))
            {
                if(pd.getPropertyType().equals(java.time.LocalDateTime.class)) {
                    String dateTime = map.get(key).toString();
                    if(StringUtils.isNotBlank(dateTime)) {
                        if (dateTime.contains("/")) {
                            tag.setPropertyValue(pd.getName(), LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss")));
                        } else {
                            tag.setPropertyValue(pd.getName(), LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        }
                    }
                } else {
                    tag.setPropertyValue(pd.getName(), map.get(key));
                }
            }
        }
        return obj;
    }

    public static Map<String, Object> copyMap2Map(Map<String, ?> source, Map<String, Object> target, boolean overwrite)
    {
        for(Map.Entry<String,?> it : source.entrySet()){
            if(overwrite || (!target.containsKey(it.getKey()))){
                target.put(it.getKey(),it.getValue());
            }
        }
        return target;
    }

    public static Map<String, Object> copyMap2Map(Map<String, ?> source, Map<String, Object> target)
    {
        copyMap2Map(source, target, true);
        return target;
    }

    public static Map<String, Object> copyMap2MapByPreKey(Map<String, ?> source, Map<String, Object> target, String preKey)
    {
        for(Map.Entry<String,?> it : source.entrySet()){
            if(!target.containsKey(it.getKey())){
                target.put(preKey + "." + it.getKey(),it.getValue());
            }
        }
        return target;
    }
}
