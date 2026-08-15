package core.util;

import org.javatuples.Quartet;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 时间处理类
 * @Author: wang.meng
 * @Date: 2021/1/9 10:18
 **/
public class TimeUtils {

    /**
     * 获取增加小时后的时间
     * @Author: wang.meng
     * @Date: 2021/1/9 10:23
     * @param: localDateTime 原时间
     * @param: addHour 增加小时数
     * java.time.LocalDateTime
     **/
    public static LocalDateTime getTimeByAddHours(LocalDateTime localDateTime, BigDecimal addHours) {
        // 把小时转换为秒（考虑可能是两位小数的时间）
        long addSeconds = addHours.multiply(new BigDecimal(60*60)).longValue();

        return localDateTime.plusSeconds(addSeconds);
    }

    /**
     * 获取两个时间相差
     * @Author: wang.meng
     * @Date: 2021/2/14 10:56
     * @param: [sourceDateTime, targetDateTime]
     * org.javatuples.Quartet<java.lang.Long,java.lang.Long,java.lang.Long,java.lang.Long>
     **/
    public static Quartet<Long, Long, Long, Long> getTimeDiff(LocalDateTime sourceDateTime, LocalDateTime targetDateTime) {
        Duration duration = Duration.between(sourceDateTime, targetDateTime);
        long days = duration.toDays(); //相差的天数
        long hours = duration.toHours();//相差的小时数
        long minutes = duration.toMinutes();//相差的分钟数
        long seconds = duration.toSeconds();//相差秒数

        return Quartet.with(days, hours, minutes, seconds);
    }
}
