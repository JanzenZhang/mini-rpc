package com.mini.rpc.registry;

import java.io.Serializable;

/**
 * 注册中心请求对象。
 */
public class RegistryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 请求类型 */
    public enum Type {
        /** 注册服务 */
        REGISTER,
        /** 发现服务 */
        DISCOVER,
        /** 注销服务 */
        UNREGISTER
    }

    private Type type;
    private String serviceName;
    private String host;
    private int port;

    public RegistryRequest() {
    }

    public static RegistryRequest register(String serviceName, String host, int port) {
        RegistryRequest req = new RegistryRequest();
        req.type = Type.REGISTER;
        req.serviceName = serviceName;
        req.host = host;
        req.port = port;
        return req;
    }

    public static RegistryRequest discover(String serviceName) {
        RegistryRequest req = new RegistryRequest();
        req.type = Type.DISCOVER;
        req.serviceName = serviceName;
        return req;
    }

    public static RegistryRequest unregister(String serviceName, String host, int port) {
        RegistryRequest req = new RegistryRequest();
        req.type = Type.UNREGISTER;
        req.serviceName = serviceName;
        req.host = host;
        req.port = port;
        return req;
    }

    public Type getType() {
        return type;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    @Override
    public String toString() {
        return "RegistryRequest{type=" + type + ", serviceName='" + serviceName + "'" +
                (type != Type.DISCOVER ? ", address=" + host + ":" + port : "") + "}";
    }
}
