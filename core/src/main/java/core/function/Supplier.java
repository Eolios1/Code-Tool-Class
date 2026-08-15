package core.function;

public interface Supplier<T> extends java.util.function.Supplier<T>
{
    T getx() throws Exception;

    default T get(){
        try{
            return getx();
        }catch (Exception e){
            return null;
        }
    }
}
