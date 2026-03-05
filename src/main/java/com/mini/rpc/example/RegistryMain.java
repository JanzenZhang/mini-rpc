package com.mini.rpc.example;

import com.mini.rpc.registry.RegistryServer;

/**
 * 注册中心启动入口。
 * 默认监听端口 8848。
 */
public class RegistryMain {

    public static void main(String[] args) {
        int port = 8848;
        RegistryServer registryServer = new RegistryServer(port);
        registryServer.start();
    }
}
