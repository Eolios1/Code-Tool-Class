package core.function;

import core.ex.ApiException;

public interface VSupplier {
    void runx() throws Exception;
    default void run(){
        try{
            runx();
        } catch (ApiException e){
            throw e;
        } catch (RuntimeException e){
            throw e;
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
