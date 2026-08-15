package core.util;

import core.function.FunctionWithException;
import core.function.SupplierWithException;
import core.function.VSupplier;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.AtomicDouble;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import org.javatuples.Pair;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * BMetrics
 *
 * @author ZeXin.Chen
 * @since 2022/1/25 17:13
 */
public class BMetrics {
    private static ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(30);
    private static long MIN_TIME_INTERVAL = 100;
    private static long MIN_TIME_WARN_INTERVAL = 1000;//超过这个时间，显示完整参数
    private static Map<String, AtomicDouble> gauges = new ConcurrentHashMap<>();

    public static class BTimer
    {
        private long delay;
        private long starttime;
        private AtomicInteger stopFlag = new AtomicInteger(0);

        private Timer timerNormal = null;
        private Timer timerDelay = null;
        private Timer timerWarn = null;


        private SupplierWithException<Timer> timerNormalFunc = null;
        private SupplierWithException<Timer>  timerDelayFunc = null;
        private SupplierWithException<Timer>  timerWarnFunc = null;

        // 开启延时统计
        private Runnable task = null;
        private ScheduledFuture<?> scheduledFuture = null;

        public BTimer(long delay, String name,List<String> tags, List<String> warnTags){
            this.delay = delay;
            this.starttime = System.currentTimeMillis();

            this.timerNormalFunc = () -> {
                if(this.timerNormal != null) {
                    return this.timerNormal;
                }
                if(delay > 0){
                    List<String> normalTags = tags;
                    normalTags.addAll(Arrays.asList("delay","0"));
                    this.timerNormal = Metrics.timer(name,normalTags.toArray(new String[normalTags.size()]));
                }else{
                    this.timerNormal = Metrics.timer(name,tags.toArray(new String[tags.size()]));
                }
                return this.timerNormal;
            };

            this.timerDelayFunc = () -> {
                if(this.timerDelay != null) {
                    return this.timerDelay;
                }
                List<String> delayTags = tags;
                if(delay>0){
                    delayTags.addAll(Arrays.asList("delay","1"));
                }
                this.timerDelay = Metrics.timer(name,delayTags.toArray(new String[delayTags.size()]));
                return this.timerDelay;
            };

            this.timerWarnFunc = () -> {
                if(this.timerWarn != null) {
                    return this.timerWarn;
                }
                if(delay>0){
                    warnTags.addAll(Arrays.asList("delay","2"));
                }
                this.timerWarn = Metrics.timer(name,warnTags.toArray(new String[warnTags.size()]));
                return this.timerWarn;
            };


            if(delay >0){
                this.task = ()->{
                    long dt = System.currentTimeMillis() - this.starttime;
                    if(dt>MIN_TIME_WARN_INTERVAL){
                        this.timerWarnFunc.get().record(dt, TimeUnit.MILLISECONDS);
                    }else if(dt>MIN_TIME_INTERVAL){
                        this.timerDelayFunc.get().record(dt, TimeUnit.MILLISECONDS);
                    }
                    if(this.stopFlag.get() == 0){
                        this.scheduledFuture = scheduledExecutorService.schedule(()->this.task.run(), delay, TimeUnit.MILLISECONDS);
                    }
                };
                this.scheduledFuture = scheduledExecutorService.schedule(this.task, delay, TimeUnit.MICROSECONDS);
            }
        }

        private void _stop() {
            this.stopFlag.set(1);
            long dt = System.currentTimeMillis() - starttime;
            if(dt>MIN_TIME_WARN_INTERVAL){
                this.timerWarnFunc.get().record(dt, TimeUnit.MILLISECONDS);
            }else if(dt>MIN_TIME_INTERVAL){
                this.timerDelayFunc.get().record(dt, TimeUnit.MILLISECONDS);
            }
            // 开启延时统计时有效
            if (this.scheduledFuture != null) {
                // this.stopFlag.set(1);
                this.scheduledFuture.cancel(false);
            }
        }

        public void stop(){
            for(int i=0;i<10;i++){
                try{
                    this._stop();
                    break;
                }catch (Exception ex){ }
            }
        }
    }

    public static void time(String name, VSupplier func, String ...tags){
        long starttime = System.currentTimeMillis();
        try {
            func.run();
        } catch (Exception e) {
            throw e;
        } finally {
            long dt = System.currentTimeMillis() - starttime;
            if(dt >MIN_TIME_INTERVAL){
                try{
                    Timer timer = Metrics.timer(name,tags);
                    timer.record(dt,TimeUnit.MILLISECONDS);
                }catch (Exception ex){}
            }
        }
    }

    public static void time(long delay, String name, VSupplier func, String ...tags){
        List<String> tagList=Lists.newArrayList(tags);
        BTimer btimer = new BTimer(delay,name,tagList,tagList);
        try{
            func.run();
        } catch (Exception e){
            throw e;
        }finally {
            btimer.stop();
        }
    }

    public static <T>  T time(String name, SupplierWithException<T> func, String ...tags){
        long starttime = System.currentTimeMillis();
        try {
            return func.get();
        } catch (Exception e) {
            throw e;
        } finally {
            long dt = System.currentTimeMillis() - starttime;
            if(dt >MIN_TIME_INTERVAL){
                try{
                    Timer timer = Metrics.timer(name,tags);
                    timer.record(dt,TimeUnit.MILLISECONDS);
                }catch (Exception ex){}
            }
        }
    }

    public static <T> T time(long delay, String name, SupplierWithException<T> func, String ...tags){
        List<String> tagList=Lists.newArrayList(tags);
        BTimer btimer = new BTimer(delay,name,tagList,tagList);
        try{
            return func.get();
        } catch (Exception e){
            throw e;
        }finally {
            btimer.stop();
        }
    }

    public static BTimer timer(String name, String ...tags){
//        new Throwable().getStackTrace()[0].getClassName();
//        new Throwable().getStackTrace()[0].getMethodName();
//        String classname=jp.getTarget().getClass().getSimpleName();
//        String methodname = jp.getSignature().getName();
        List<String> tagList=Lists.newArrayList(tags);
        return new BTimer(0,name,tagList,tagList);
    }

    public static BTimer timer(long delay, String name, String ...tags){
        List<String> tagList=Lists.newArrayList(tags);
        return new BTimer(delay,name,tagList,tagList);
    }
    public static BTimer timer(long delay,String name,List<String> tags,List<String> warnTags){
        return new BTimer(delay,name,tags,warnTags);
    }

    private static String gaugekey(List<Pair<String,String>> tags)
    {
        return tags.stream().sorted(Comparator.comparing(it->it.getValue0()))
                .map(it->it.getValue0()+"#:#"+it.getValue1())
                .collect(Collectors.joining("#;#"));
    }

    private static Tags gaugetags(List<Pair<String,String>> tags)
    {
        List<String> ts =  tags.stream().sorted(Comparator.comparing(it->it.getValue0()))
                .flatMap(it->Arrays.asList(it.getValue0(),it.getValue1()).stream())
                .collect(Collectors.toList());
        return Tags.of(ts.toArray(new String[ts.size()]));
    }

    public static void gauge(String name, List<Pair<String,String>> tags, double v)
    {
        gauges.computeIfAbsent(name+"_#:#_"+gaugekey(tags),keys->{
            return Metrics.gauge(name, gaugetags(tags), new AtomicDouble(0));
        }).set(v);
    }
}