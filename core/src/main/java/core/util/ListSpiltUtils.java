package core.util;

import org.apache.commons.collections4.ListUtils;

import java.util.List;

public class ListSpiltUtils {

    /**
     * @param list 需要分割的数据
     * @param size 每组数据大小
     * @return
     */
    public static <T> List<List<T>> spilt(List<T> list, int size) {

        return ListUtils.partition(list, size);
    }
}
