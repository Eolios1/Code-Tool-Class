package core.util;

import core.ex.ApiException;

/**
 * TODO
 *
 * @author 
 * @version 1.0
 * @date 2020/12/25 15:53
 */
public class AssertUtils {

    public static void isTrue(boolean expression,int code,String message) {
        if(!expression){
            throw new ApiException(code,message);
        }
    }

    public static void isTrue(boolean expression,String message) {
        if(!expression){
            throw new ApiException(SV.ParmNoValidEC,message);
        }
    }

    public static void match(boolean expression,String message) {
        if(expression){
            throw new ApiException(SV.ParmNoValidEC,message);
        }
    }
}
