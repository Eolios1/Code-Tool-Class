package core.function;

import core.ex.ApiException;

public interface  ConsumerWithException<T> extends java.util.function.Consumer<T> {

    void acceptx(T t) throws Exception;

    default void accept(T t){
        try{
            acceptx(t);
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
