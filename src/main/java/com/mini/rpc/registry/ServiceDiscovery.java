package com.mini.rpc.registry;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 服务发现：从注册中心查询服务地址，并通过随机负载均衡选择一个实例。
 */
public class ServiceDiscovery {

    private final RegistryClient registryClient;

    public ServiceDiscovery(RegistryClient registryClient) {
        this.registryClient = registryClient;
    }

    /**
     * 发现一个服务实例地址（随机负载均衡）。
     *
     * @param serviceName 服务接口全限定名
     * @return 选中的服务地址
     * @throws RuntimeException 如果没有可用的服务实例
     */
    public ServiceAddress discover(String serviceName) {
        List<ServiceAddress> addresses = registryClient.discover(serviceName);

        if (addresses == null || addresses.isEmpty()) {
            throw new RuntimeException("无可用服务实例: " + serviceName);
        }

        // 随机负载均衡
        if (addresses.size() == 1) {
            return addresses.get(0);
        }
        int index = ThreadLocalRandom.current().nextInt(addresses.size());
        ServiceAddress selected = addresses.get(index);
        System.out.println("[Discovery] " + serviceName + " -> " + selected +
                " (共 " + addresses.size() + " 个实例)");
        return selected;
    }
}
