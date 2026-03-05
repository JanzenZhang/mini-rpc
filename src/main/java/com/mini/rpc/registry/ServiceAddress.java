package com.mini.rpc.registry;

import java.io.Serializable;
import java.util.Objects;

/**
 * 服务地址：封装服务提供者的 host 和 port。
 */
public class ServiceAddress implements Serializable {

    private static final long serialVersionUID = 1L;

    private String host;
    private int port;

    public ServiceAddress() {
    }

    public ServiceAddress(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ServiceAddress that = (ServiceAddress) o;
        return port == that.port && Objects.equals(host, that.host);
    }

    @Override
    public int hashCode() {
        return Objects.hash(host, port);
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }
}
