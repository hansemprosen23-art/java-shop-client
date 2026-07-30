package com.javashop.common.net;

import com.javashop.common.enums.ResponseStatus;
import java.io.Serializable;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private ResponseStatus status;
    private String message;
    private Object data;

    public Response(ResponseStatus status, String message, Object data) {
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public static Response success(Object data) {
        return new Response(ResponseStatus.SUCCESS, "Success", data);
    }
    
    public static Response success(String msg, Object data) {
        return new Response(ResponseStatus.SUCCESS, msg, data);
    }

    public static Response fail(String message) {
        return new Response(ResponseStatus.FAIL, message, null);
    }
    
    public static Response error(String message) {
        return new Response(ResponseStatus.ERROR, message, null);
    }

    public ResponseStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public Object getData() { return data; }
    
    public boolean isSuccess() {
        return status == ResponseStatus.SUCCESS;
    }
}
