package com.mini.rpc.registry;

import com.mini.rpc.codec.RpcDecoder;
import com.mini.rpc.codec.RpcEncoder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 注册中心服务端：维护服务名 → 地址列表的映射。
 * <p>
 * 处理 REGISTER / DISCOVER / UNREGISTER 请求。
 */
public class RegistryServer {

    private final int port;

    /** 服务名 → 地址集合 */
    private final Map<String, Set<ServiceAddress>> serviceMap = new ConcurrentHashMap<>();

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel serverChannel;

    public RegistryServer(int port) {
        this.port = port;
    }

    /**
     * 注册服务地址。
     */
    public void register(String serviceName, ServiceAddress address) {
        serviceMap.computeIfAbsent(serviceName, k -> new CopyOnWriteArraySet<>()).add(address);
        System.out.println("[Registry] 注册: " + serviceName + " -> " + address);
    }

    /**
     * 注销服务地址。
     */
    public void unregister(String serviceName, ServiceAddress address) {
        Set<ServiceAddress> addresses = serviceMap.get(serviceName);
        if (addresses != null) {
            addresses.remove(address);
            System.out.println("[Registry] 注销: " + serviceName + " -> " + address);
        }
    }

    /**
     * 发现服务的所有地址。
     */
    public List<ServiceAddress> discover(String serviceName) {
        Set<ServiceAddress> addresses = serviceMap.get(serviceName);
        if (addresses == null || addresses.isEmpty()) {
            return Collections.emptyList();
        }
        return new ArrayList<>(addresses);
    }

    /**
     * 启动注册中心（阻塞式）。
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
                            pipeline.addLast("handler", new RegistryServerHandler(RegistryServer.this));
                        }
                    })
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);

            ChannelFuture future = bootstrap.bind(port).sync();
            System.out.println("[Registry] 注册中心启动，监听端口: " + port);

            serverChannel = future.channel();
            serverChannel.closeFuture().sync();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            stop();
        }
    }

    /**
     * 停止注册中心。
     */
    public void stop() {
        if (serverChannel != null) {
            serverChannel.close();
        }
        if (bossGroup != null) {
            bossGroup.shutdownGracefully();
        }
        if (workerGroup != null) {
            workerGroup.shutdownGracefully();
        }
        System.out.println("[Registry] 注册中心已停止");
    }
}
