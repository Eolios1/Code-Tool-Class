package core.function;

import core.ex.ApiException;

public interface PredicateWithException <T> extends java.util.function.Predicate<T>{
    boolean testx(T t)  throws Exception;

    default boolean test(T t)
    {
        try{
            return testx(t);
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

}
