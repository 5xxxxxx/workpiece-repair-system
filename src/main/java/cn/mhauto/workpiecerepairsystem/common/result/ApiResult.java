package cn.mhauto.workpiecerepairsystem.common.result;

import cn.mhauto.workpiecerepairsystem.common.enmus.HttpStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class ApiResult<T> implements Serializable {

    /**
     * 状态码
     */
    @Schema(description = "状态码")
    private int code;

    /**
     * 响应信息
     */
    @Schema(description = "返回消息")
    private String msg;

    /**
     * 接口响应时携带的数据
     */
    @Schema(description = "承载数据")
    private T data;

    /**
     * 接口是否处理成功
     */
    @Schema(description = "是否处理成功")
    private Boolean success;

    public static ApiResult<String> ok(String message) {
        return build(HttpStatus.HTTP_OK, message, Boolean.TRUE, null);
    }

    public static <T> ApiResult<T> success(String message) {
        return build(HttpStatus.HTTP_OK, message, Boolean.TRUE, null);
    }

    public static <T> ApiResult<T> ok(T data, String message) {
        return build(HttpStatus.HTTP_OK,
                message,
                Boolean.TRUE,
                data);
    }


    private static <T> ApiResult<T> build(Integer code, String msg, Boolean success, T data) {
        ApiResult<T> ret = new ApiResult<>();
        ret.setCode(code);
        ret.setSuccess(success);
        ret.setMsg(msg);
        ret.setData(data);
        return ret;
    }


    public static <T> ApiResult<T> error(Integer code, String message) {
        return build(code, message, Boolean.TRUE, null);
    }
}