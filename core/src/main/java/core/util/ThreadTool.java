package core.util;

public class ThreadTool {
    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (Exception e){}
    }
}
