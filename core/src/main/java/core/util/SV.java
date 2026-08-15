package core.util;

//静态变量类
public class SV {

    //通用REST返回值字段或值
    public static final String ResultFail="FAIL";
    public static final String ResultPass="PASS";
    public static final String ResultKey="RESULT";
    public static final String ResultMessageKey="MESSAGE";
    public static final String ResultCode="CODE";
    public static final String ResultData="DATA";
    public static final String ResultTips="TIPS";
    public static final String ResultCount="COUNT";
    public static final String ResultTotal="TOTAL";
    public static final String ResultPassMsg="操作成功";
    public static final String ResultFailMsg="操作失败";

    public static final String ResultServerErrorMsg="服务端异常";

    public static final String LoginFailWithWrongPwd = "账号或密码有误";

    //异常代码
    public static final int CommonEC = -1; //通用异常代码
    public static final int ParmNoValidEC = 0; //参数校验异常
    public static final int NOT_FOUND = 404; //参数校验异常

    public static final int ServerEC = 10; //服务端异常
    
    public static final boolean StressTest = false;
}
