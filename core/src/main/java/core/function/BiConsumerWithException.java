package core.function;

import core.ex.ApiException;

public interface BiConsumerWithException<T, U> extends java.util.function.BiConsumer<T, U> {
    void acceptx(T t, U u) throws Exception;
    default void accept(T t, U u){
        try{
            acceptx(t,u);
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
