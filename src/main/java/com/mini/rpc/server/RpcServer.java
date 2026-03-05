package com.mini.rpc.server;

import com.mini.rpc.codec.RpcDecoder;
import com.mini.rpc.codec.RpcEncoder;
import com.mini.rpc.registry.RegistryClient;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

import java.util.Set;

/**
 * 基于 Netty 的 RPC 服务端。
 * <p>
 * 支持两种模式：
 * <ul>
 * <li>独立模式：不连接注册中心</li>
 * <li>注册模式：启动时自动向注册中心注册所有服务，停止时自动注销</li>
 * </ul>
 */
public class RpcServer {

    private final int port;
    private final ServiceRegistry registry;

    /** 注册中心地址（可选） */
    private String registryHost;
    private int registryPort;
    private RegistryClient registryClient;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;

    /**
     * 构造 RPC 服务端（独立模式，不连接注册中心）。
     */
    public RpcServer(int port, ServiceRegistry registry) {
        this.port = port;
        this.registry = registry;
    }

    /**
     * 构造 RPC 服务端（注册模式，启动时自动注册到注册中心）。
     */
    public RpcServer(int port, ServiceRegistry registry, String registryHost, int registryPort) {
        this.port = port;
        this.registry = registry;
        this.registryHost = registryHost;
        this.registryPort = registryPort;
    }

    /**
     * 启动 RPC 服务端（阻塞至服务端关闭）。
     */
    public void start() {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast("decoder", new RpcDecoder());
                            pipeline.addLast("encoder", new RpcEncoder());
                            pipeline.addLast("handler", new RpcServerHandler(registry));
                        }
                    })
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);

            ChannelFuture future = bootstrap.bind(port).sync();
            System.out.println("[RpcServer] 服务端启动，监听端口: " + port);

            // 向注册中心注册所有服务
            registerToRegistry();

            serverChannel = future.channel();
            serverChannel.closeFuture().sync();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[RpcServer] 启动被中断: " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * 停止 RPC 服务端，注销服务并释放资源。
     */
    public void stop() {
        // 从注册中心注销
        unregisterFromRegistry();

        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        if (registryClient != null) {
            registryClient.close();
        }
        System.out.println("[RpcServer] 服务端已停止");
    }

    /**
     * 向注册中心注册所有本地服务。
     */
    private void registerToRegistry() {
        if (registryHost == null) {
            return;
        }
        registryClient = new RegistryClient(registryHost, registryPort);
        Set<String> serviceNames = registry.getServiceNames();
        for (String serviceName : serviceNames) {
            registryClient.register(serviceName, "127.0.0.1", port);
        }
    }

    /**
     * 从注册中心注销所有本地服务。
     */
    private void unregisterFromRegistry() {
        if (registryClient == null) {
            return;
        }
        Set<String> serviceNames = registry.getServiceNames();
        for (String serviceName : serviceNames) {
            try {
                registryClient.unregister(serviceName, "127.0.0.1", port);
            } catch (Exception e) {
                System.err.println("[RpcServer] 注销失败: " + serviceName + " - " + e.getMessage());
            }
        }
    }
}
