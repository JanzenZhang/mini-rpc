package com.mini.rpc.client;

import com.mini.rpc.common.RpcRequest;
import com.mini.rpc.common.RpcResponse;
import com.mini.rpc.registry.ServiceAddress;
import com.mini.rpc.registry.ServiceDiscovery;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * RPC 动态代理工厂：为服务接口生成代理对象，将方法调用透明地转换为远程 RPC 调用。
 * <p>
 * 支持两种模式：
 * <ul>
 * <li>直连模式：传入固定的 {@link RpcClient}</li>
 * <li>发现模式：传入 {@link ServiceDiscovery}，每次调用动态发现服务地址</li>
 * </ul>
 */
public class RpcProxy {

    private final RpcClient fixedClient;
    private final ServiceDiscovery serviceDiscovery;

    /**
     * 直连模式：使用固定的 RpcClient。
     */
    public RpcProxy(RpcClient client) {
        this.fixedClient = client;
        this.serviceDiscovery = null;
    }

    /**
     * 发现模式：通过 ServiceDiscovery 动态发现服务地址。
     */
    public RpcProxy(ServiceDiscovery serviceDiscovery) {
        this.fixedClient = null;
        this.serviceDiscovery = serviceDiscovery;
    }

    /**
     * 创建指定服务接口的代理对象。
     */
    @SuppressWarnings("unchecked")
    public <T> T create(Class<T> serviceInterface) {
        return (T) Proxy.newProxyInstance(
                serviceInterface.getClassLoader(),
                new Class<?>[] { serviceInterface },
                new RpcInvocationHandler(serviceInterface));
    }

    /**
     * 动态代理的 InvocationHandler 实现。
     */
    private class RpcInvocationHandler implements InvocationHandler {

        private final Class<?> serviceInterface;

        RpcInvocationHandler(Class<?> serviceInterface) {
            this.serviceInterface = serviceInterface;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            // 跳过 Object 自身方法
            if (method.getDeclaringClass() == Object.class) {
                return method.invoke(this, args);
            }

            // 构建 RPC 请求
            RpcRequest request = new RpcRequest(
                    serviceInterface.getName(),
                    method.getName(),
                    method.getParameterTypes(),
                    args);

            // 获取客户端（直连或通过服务发现）
            RpcClient client;
            boolean shouldClose = false;

            if (fixedClient != null) {
                client = fixedClient;
            } else {
                // 通过服务发现获取地址，创建临时客户端
                ServiceAddress address = serviceDiscovery.discover(serviceInterface.getName());
                client = new RpcClient(address.getHost(), address.getPort());
                shouldClose = true;
            }

            try {
                // 发送请求并获取响应
                RpcResponse response = client.send(request);

                if (response.hasException()) {
                    throw response.getException();
                }
                return response.getResult();
            } finally {
                if (shouldClose) {
                    client.close();
                }
            }
        }
    }
}
