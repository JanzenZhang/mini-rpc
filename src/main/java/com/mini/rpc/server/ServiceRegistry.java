package com.mini.rpc.server;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 服务注册表：维护 "接口全限定名 → 服务实现对象" 的映射。
 */
public class ServiceRegistry {

    /** 接口名 → 实现实例 */
    private final Map<String, Object> serviceMap = new ConcurrentHashMap<>();

    /**
     * 注册服务实现。
     *
     * @param serviceInterface 服务接口 Class
     * @param impl             服务实现对象
     */
    public void register(Class<?> serviceInterface, Object impl) {
        String key = serviceInterface.getName();
        serviceMap.put(key, impl);
        System.out.println("[Registry] 注册服务: " + key + " -> " + impl.getClass().getSimpleName());
    }

    /**
     * 根据接口名查找服务实现。
     *
     * @param interfaceName 接口全限定名
     * @return 服务实现对象，未找到则返回 null
     */
    public Object lookup(String interfaceName) {
        return serviceMap.get(interfaceName);
    }

    /**
     * 获取所有已注册的服务接口名。
     *
     * @return 服务接口名集合
     */
    public Set<String> getServiceNames() {
        return serviceMap.keySet();
    }
}
