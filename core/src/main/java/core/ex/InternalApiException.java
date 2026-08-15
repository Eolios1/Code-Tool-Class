package core.ex;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper=false)
public class InternalApiException extends RuntimeException {
    // 用于微服务内部异常传递
    private int code;
    private String message;
}
