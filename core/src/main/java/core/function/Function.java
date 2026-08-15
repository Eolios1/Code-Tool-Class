package core.function;

public interface Function<T, R> extends java.util.function.Function<T, R>{
    R applyx(T t) throws Exception;

    default R apply(T t)
    {
        try{
            return applyx(t);
        }catch (Exception e){
            return null;
        }
    }
}