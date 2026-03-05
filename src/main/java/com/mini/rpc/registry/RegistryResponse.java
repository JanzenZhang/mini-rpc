package com.mini.rpc.registry;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 注册中心响应对象。
 */
public class RegistryResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private List<ServiceAddress> addresses;

    public RegistryResponse() {
    }

    public static RegistryResponse ok(String message) {
        RegistryResponse resp = new RegistryResponse();
        resp.success = true;
        resp.message = message;
        resp.addresses = Collections.emptyList();
        return resp;
    }

    public static RegistryResponse ok(String message, List<ServiceAddress> addresses) {
        RegistryResponse resp = new RegistryResponse();
        resp.success = true;
        resp.message = message;
        resp.addresses = addresses;
        return resp;
    }

    public static RegistryResponse fail(String message) {
        RegistryResponse resp = new RegistryResponse();
        resp.success = false;
        resp.message = message;
        resp.addresses = Collections.emptyList();
        return resp;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<ServiceAddress> getAddresses() {
        return addresses;
    }

    @Override
    public String toString() {
        return "RegistryResponse{success=" + success + ", message='" + message + "'" +
                ", addresses=" + addresses + "}";
    }
}
