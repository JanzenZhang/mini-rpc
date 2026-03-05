package com.mini.rpc.common;

import java.io.Serializable;
import java.util.Arrays;

/**
 * RPC 请求对象，封装一次远程方法调用所需的全部信息。
 */
public class RpcRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 服务接口全限定名 */
    private String interfaceName;

    /** 方法名 */
    private String methodName;

    /** 参数类型数组 */
    private Class<?>[] parameterTypes;

    /** 参数值数组 */
    private Object[] parameters;

    public RpcRequest() {
    }

    public RpcRequest(String interfaceName, String methodName,
                      Class<?>[] parameterTypes, Object[] parameters) {
        this.interfaceName = interfaceName;
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.parameters = parameters;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Class<?>[] getParameterTypes() {
        return parameterTypes;
    }

    public void setParameterTypes(Class<?>[] parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    public Object[] getParameters() {
        return parameters;
    }

    public void setParameters(Object[] parameters) {
        this.parameters = parameters;
    }

    @Override
    public String toString() {
        return "RpcRequest{" +
                "interfaceName='" + interfaceName + '\'' +
                ", methodName='" + methodName + '\'' +
                ", parameterTypes=" + Arrays.toString(parameterTypes) +
                ", parameters=" + Arrays.toString(parameters) +
                '}';
    }
}
