package core.function;

public interface Predicate<T> extends java.util.function.Predicate<T>
{
    boolean testx(T t)  throws Exception;

    default boolean test(T t)
    {
        try{
            return testx(t);
        } catch (Exception e) {
            return false;
        }
    }
}
