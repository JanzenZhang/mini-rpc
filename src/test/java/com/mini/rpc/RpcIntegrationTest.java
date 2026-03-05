package com.mini.rpc;

import com.mini.rpc.client.RpcClient;
import com.mini.rpc.client.RpcProxy;
import com.mini.rpc.example.HelloService;
import com.mini.rpc.example.HelloServiceImpl;
import com.mini.rpc.registry.*;
import com.mini.rpc.server.RpcServer;
import com.mini.rpc.server.ServiceRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RPC 框架集成测试（包含注册中心）。
 */
public class RpcIntegrationTest {

    private static final int REGISTRY_PORT = 18848;
    private static final int RPC_PORT = 19090;

    private static RegistryServer registryServer;
    private static RpcServer rpcServer;

    @BeforeAll
    static void startAll() throws InterruptedException {
        // 1. 启动注册中心
        registryServer = new RegistryServer(REGISTRY_PORT);
        Thread registryThread = new Thread(() -> registryServer.start(), "registry-test");
        registryThread.setDaemon(true);
        registryThread.start();
        Thread.sleep(1000);

        // 2. 注册服务
        ServiceRegistry registry = new ServiceRegistry();
        registry.register(HelloService.class, new HelloServiceImpl());

        // 3. 启动 RPC 服务端（连接注册中心）
        rpcServer = new RpcServer(RPC_PORT, registry, "127.0.0.1", REGISTRY_PORT);
        Thread rpcThread = new Thread(() -> rpcServer.start(), "rpc-server-test");
        rpcThread.setDaemon(true);
        rpcThread.start();
        Thread.sleep(1000);
    }

    @AfterAll
    static void stopAll() {
        if (rpcServer != null)
            rpcServer.stop();
        if (registryServer != null)
            registryServer.stop();
    }

    // ==================== 直连模式测试 ====================

    @Test
    void testDirectConnect_sayHello() {
        RpcClient client = new RpcClient("127.0.0.1", RPC_PORT);
        RpcProxy proxy = new RpcProxy(client);
        HelloService service = proxy.create(HelloService.class);

        assertEquals("Hello, JUnit!", service.sayHello("JUnit"));
        client.close();
    }

    @Test
    void testDirectConnect_add() {
        RpcClient client = new RpcClient("127.0.0.1", RPC_PORT);
        RpcProxy proxy = new RpcProxy(client);
        HelloService service = proxy.create(HelloService.class);

        assertEquals(8, service.add(3, 5));
        client.close();
    }

    // ==================== 服务发现模式测试 ====================

    @Test
    void testDiscovery_sayHello() {
        RegistryClient registryClient = new RegistryClient("127.0.0.1", REGISTRY_PORT);
        ServiceDiscovery discovery = new ServiceDiscovery(registryClient);
        RpcProxy proxy = new RpcProxy(discovery);
        HelloService service = proxy.create(HelloService.class);

        assertEquals("Hello, 世界!", service.sayHello("世界"));
        registryClient.close();
    }

    @Test
    void testDiscovery_add() {
        RegistryClient registryClient = new RegistryClient("127.0.0.1", REGISTRY_PORT);
        ServiceDiscovery discovery = new ServiceDiscovery(registryClient);
        RpcProxy proxy = new RpcProxy(discovery);
        HelloService service = proxy.create(HelloService.class);

        assertEquals(10, service.add(-10, 20));
        registryClient.close();
    }

    @Test
    void testDiscovery_multipleCalls() {
        RegistryClient registryClient = new RegistryClient("127.0.0.1", REGISTRY_PORT);
        ServiceDiscovery discovery = new ServiceDiscovery(registryClient);
        RpcProxy proxy = new RpcProxy(discovery);
        HelloService service = proxy.create(HelloService.class);

        for (int i = 0; i < 10; i++) {
            assertEquals("Hello, User" + i + "!", service.sayHello("User" + i));
        }
        registryClient.close();
    }

    // ==================== 注册中心功能测试 ====================

    @Test
    void testRegistryDiscover() {
        RegistryClient registryClient = new RegistryClient("127.0.0.1", REGISTRY_PORT);
        List<ServiceAddress> addresses = registryClient.discover(HelloService.class.getName());

        assertFalse(addresses.isEmpty(), "应至少有一个服务实例");
        ServiceAddress addr = addresses.get(0);
        assertEquals("127.0.0.1", addr.getHost());
        assertEquals(RPC_PORT, addr.getPort());
        registryClient.close();
    }
}
