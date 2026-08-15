package core.function;

import core.ex.ApiException;

public interface FunctionWithException <T, R> extends java.util.function.Function<T, R>{
    R applyx(T t) throws Exception;

    default R apply(T t)
    {
        try{
            return applyx(t);
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
