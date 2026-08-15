package core.function;

import core.ex.ApiException;

public interface SupplierWithException<T> extends java.util.function.Supplier<T>{

    T getx() throws Exception;

    default T get(){
        try{
            return getx();
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
