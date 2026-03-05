package com.mini.rpc.example;

import com.mini.rpc.client.RpcProxy;
import com.mini.rpc.registry.RegistryClient;
import com.mini.rpc.registry.ServiceDiscovery;

/**
 * 客户端启动入口。
 * 通过注册中心发现服务，使用动态代理进行远程调用。
 */
public class ClientMain {

    public static void main(String[] args) {
        // 1. 创建注册中心客户端
        RegistryClient registryClient = new RegistryClient("127.0.0.1", 8848);

        // 2. 创建服务发现（内置随机负载均衡）
        ServiceDiscovery discovery = new ServiceDiscovery(registryClient);

        // 3. 通过服务发现创建代理工厂
        RpcProxy proxy = new RpcProxy(discovery);

        // 4. 获取远程服务代理
        HelloService helloService = proxy.create(HelloService.class);

        // 5. 像调用本地方法一样使用远程服务
        String greeting = helloService.sayHello("Mini-RPC");
        System.out.println("sayHello 结果: " + greeting);

        int sum = helloService.add(3, 5);
        System.out.println("add 结果: " + sum);

        // 6. 清理资源
        registryClient.close();
    }
}
