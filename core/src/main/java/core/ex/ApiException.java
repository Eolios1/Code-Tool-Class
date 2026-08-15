package core.ex;

//传递给前端外部的异常
public class ApiException extends RuntimeException {
    private final int code; //错误代码

    public ApiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public ApiException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
