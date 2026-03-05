package com.mini.rpc.common;

import java.io.Serializable;

/**
 * RPC 响应对象，封装远程方法调用的结果或异常。
 */
public class RpcResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 调用返回值 */
    private Object result;

    /** 调用异常信息（如果有） */
    private Exception exception;

    public RpcResponse() {
    }

    /** 构造成功响应 */
    public static RpcResponse success(Object result) {
        RpcResponse response = new RpcResponse();
        response.setResult(result);
        return response;
    }

    /** 构造异常响应 */
    public static RpcResponse error(Exception exception) {
        RpcResponse response = new RpcResponse();
        response.setException(exception);
        return response;
    }

    public boolean hasException() {
        return exception != null;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }

    @Override
    public String toString() {
        if (hasException()) {
            return "RpcResponse{exception=" + exception.getMessage() + '}';
        }
        return "RpcResponse{result=" + result + '}';
    }
}
