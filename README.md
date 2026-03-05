# Mini-RPC

一个基于 Java 和 Netty 实现的简易且高性能的 RPC 框架，支持自定义协议编解码、JDK 动态代理、以及基于独立注册中心的服务注册与发现功能。

## 核心特性

- **高性能网络传输**: 基于 Netty 4.1 的 NIO Reactor 模型 (Boss/Worker 线程组)。
- **透明的远程调用**: 基于 JDK 动态代理，客户端调用远程服务就像调用本地方法一样自然。
- **自定义编解码器**: 采用"长度前缀(4字节) + 序列化字节流"的处理方式，有效解决 TCP 粘包/半包问题。
- **服务注册与发现**: 提供独立的基于 Netty 的 Registry Server。
- **动态寻址与负载均衡**: 客户端支持通过服务注册中心动态拉取可用实例列表，并使用**随机负载均衡**策略选择实例。
- **自动生命周期管理**: 服务提供者在启动时自动向注册中心注册，JVM 关闭时自动注销。

## 整体架构

```mermaid
graph TB
    subgraph 注册中心
        RS["RegistryServer :8848"]
    end
    subgraph Provider
        RPC["RpcServer :9090"]
        SR["ServiceRegistry"]
        Impl["HelloServiceImpl"]
    end
    subgraph Consumer
        RP["RpcProxy"]
        SD["ServiceDiscovery<br>(随机负载均衡)"]
    end

    RPC -- "1. REGISTER<br>(启动时)" --> RS
    SD -- "2. DISCOVER<br>(调用前)" --> RS
    RS -- "3. 地址列表<br>[127.0.0.1:9090]" --> SD
    SD --> RP
    RP -- "4. RPC 调用" --> RPC
    RPC --> SR --> Impl
```

### 通信协议

由于底层的 TCP 面向字节流，所以需要自定义协议来划分消息边界。

```
+---------------+-------------------------------+
| Length (4B)   | Serialized Payload (N Bytes)  |
+---------------+-------------------------------+
```

- **Length**: 4个字节的整数，表示有效载荷的字节长度。
- **Payload**: Java 原生序列化（`ObjectOutputStream`）后的字节流，如 `RpcRequest`, `RpcResponse`, `RegistryRequest` 或 `RegistryResponse`。

## 快速开始

### 1. 编译项目

本项目使用 Maven 构建，并附带了 Maven Wrapper，无需在全局安装 Maven 即可进行编译和测试。

```bash
# 运行全部集成测试
./mvnw clean test

# 编译项目
./mvnw clean compile
```

### 2. 运行示例程序

项目内置了三个入口类，展示了完整的服务注册、服务提供和消费者调用的生命周期。

**第一步：启动注册中心**

监听在默认端口 `8848` 上，提供服务注册和发现能力。

```bash
./mvnw exec:java -Dexec.mainClass="com.mini.rpc.example.RegistryMain"
```

*预期输出：*

```text
[Registry] 注册中心启动，监听端口: 8848
```

**第二步：启动服务提供者 (Provider)**

将实现 `HelloService` 的实例注册到本地 `ServiceRegistry`，然后启动 `RpcServer` 并自动上报给注册中心。

```bash
./mvnw exec:java -Dexec.mainClass="com.mini.rpc.example.ServerMain"
```

*预期输出（Provider 侧）：*

```text
[Registry] 注册服务: com.mini.rpc.example.HelloService -> HelloServiceImpl
[RpcServer] 服务端启动，监听端口: 9090
```

*预期输出（Registry 侧）：*

```text
[Registry] 收到请求: RegistryRequest{type=REGISTER, serviceName='com.mini.rpc.example.HelloService', address=127.0.0.1:9090}
[Registry] 注册: com.mini.rpc.example.HelloService -> 127.0.0.1:9090
```

**第三步：启动服务消费者 (Consumer)**

Consumer 通过 `RegistryClient` 从注册中心拉取服务地址，通过动态代理将本地方法调用转变为远程 RPC 调用。

```bash
./mvnw exec:java -Dexec.mainClass="com.mini.rpc.example.ClientMain"
```

*预期输出（Consumer 侧）：*

```text
[Discovery] com.mini.rpc.example.HelloService -> 127.0.0.1:9090 (共 1 个实例)
sayHello 结果: Hello, Mini-RPC!
[Discovery] com.mini.rpc.example.HelloService -> 127.0.0.1:9090 (共 1 个实例)
add 结果: 8
```

*预期输出（Provider 侧）：*

```text
[RpcServer] 收到请求: RpcRequest{interfaceName='com.mini.rpc.example.HelloService', methodName='sayHello', parameterTypes=[class java.lang.String], parameters=[Mini-RPC]}
[RpcServer] 收到请求: RpcRequest{interfaceName='com.mini.rpc.example.HelloService', methodName='add', parameterTypes=[int, int], parameters=[3, 5]}
```

## 测试覆盖率

在 `src/test/java/com/mini/rpc/RpcIntegrationTest.java` 中包含全面的端到端集成测试，覆盖了以下场景：

1. **直连模式**: 不依赖注册中心，直接连接指定的 Provider IP 和端口。
2. **服务发现模式**: 通过 Registry Server 获取 Provider 列表并请求。
3. **并发/多次调用**: 验证服务端和客户端在连续多次请求时的稳定性。
4. **特殊数据处理**: 验证负数、中文字符的传输和计算是否准确。
5. **服务注销**: 验证 Server 停止后自动发送 UNREGISTER 协议，保证注册中心的一致性。
