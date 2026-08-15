package core.algorithm;

import lombok.Data;

import java.util.*;

/**
 * @description:
 * @author: 
 * @time: 2022/4/10 0:04
 */
public class DsfUtils {
    //构建邻接表   使用的是String故使用Map若是转换为int 使用数组更佳
    public static List<List<String>> getAllRoad(String start, String end, List<Line> datas) {
        Map<String, List<String>> ljb = new HashMap<>(6);
        for (Line line : datas) {
            if (ljb.containsKey(line.start)) {
                ljb.get(line.start).add(line.end);
            } else {
                List<String> li = new ArrayList<>();
                li.add(line.end);
                ljb.put(line.start, li);
            }
        }
        Set<String> hs= new HashSet<>();//已达缓存
        List<List<String>> result = new ArrayList<>();//全路径记录
        List<String> re = new ArrayList<>();//已达节点记录
        res(result, ljb,re, start, end,hs);
        return result;
    }

    private static  void res(List<List<String>> result,Map<String, List<String>> ljb,List<String> re,String start,String end,Set<String> has) {
        if(has.contains(start)) {//即已经到达过 对应环状结构
            return;
        }
        if(start.equals(end)) {//即匹配到节点
            List<String> res = new ArrayList<>();
            res.addAll(re);
            res.add(start);
            result.add(res);
            return;
        }

        re.add(start);//记录状态
        has.add(start);

        if(ljb.containsKey(start)) {//继续向下递归调用
            for(String str :ljb.get(start)) {
                res(result, ljb,re, str, end, has);
            }
        }
        re.remove(re.size() - 1);//退出还原状态
        has.remove(start);//同时需要清楚已达标记
    }

    @Data
    public static class Line {
        public String start;
        public String end;
        public Line(String start,String end) {
            this.start=start;
            this.end=end;
        }
    }

}



