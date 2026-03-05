package com.mini.rpc.example;

import com.mini.rpc.server.RpcServer;
import com.mini.rpc.server.ServiceRegistry;

/**
 * 服务端启动入口。
 * 注册服务并启动 RPC 服务端，同时向注册中心注册。
 */
public class ServerMain {

    public static void main(String[] args) {
        // 1. 创建本地服务注册表
        ServiceRegistry registry = new ServiceRegistry();

        // 2. 注册服务实现
        registry.register(HelloService.class, new HelloServiceImpl());

        // 3. 创建并启动 RPC 服务端（端口 9090，连接注册中心 127.0.0.1:8848）
        RpcServer server = new RpcServer(9090, registry, "127.0.0.1", 8848);
        server.start();
    }
}
