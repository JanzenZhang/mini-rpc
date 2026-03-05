package com.mini.rpc.registry;

import com.mini.rpc.codec.RpcDecoder;
import com.mini.rpc.codec.RpcEncoder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 注册中心客户端：封装与注册中心的通信。
 */
public class RegistryClient {

    private final String registryHost;
    private final int registryPort;
    private final EventLoopGroup group;

    public RegistryClient(String registryHost, int registryPort) {
        this.registryHost = registryHost;
        this.registryPort = registryPort;
        this.group = new NioEventLoopGroup();
    }

    /**
     * 注册服务到注册中心。
     */
    public void register(String serviceName, String host, int port) {
        RegistryRequest request = RegistryRequest.register(serviceName, host, port);
        RegistryResponse response = send(request);
        System.out.println("[RegistryClient] 注册结果: " + response.getMessage());
    }

    /**
     * 从注册中心发现服务地址列表。
     */
    public List<ServiceAddress> discover(String serviceName) {
        RegistryRequest request = RegistryRequest.discover(serviceName);
        RegistryResponse response = send(request);
        return response.getAddresses();
    }

    /**
     * 从注册中心注销服务。
     */
    public void unregister(String serviceName, String host, int port) {
        RegistryRequest request = RegistryRequest.unregister(serviceName, host, port);
        RegistryResponse response = send(request);
        System.out.println("[RegistryClient] 注销结果: " + response.getMessage());
    }

    /**
     * 发送请求到注册中心并等待响应。
     */
    private RegistryResponse send(RegistryRequest request) {
        CompletableFuture<RegistryResponse> future = new CompletableFuture<>();

        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast("decoder", new RpcDecoder());
                            pipeline.addLast("encoder", new RpcEncoder());
                            pipeline.addLast("handler", new SimpleChannelInboundHandler<RegistryResponse>() {
                                @Override
                                protected void channelRead0(ChannelHandlerContext ctx, RegistryResponse response) {
                                    future.complete(response);
                                }

                                @Override
                                public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
                                    future.completeExceptionally(cause);
                                    ctx.close();
                                }
                            });
                        }
                    });

            Channel channel = bootstrap.connect(registryHost, registryPort).sync().channel();
            channel.writeAndFlush(request);

            RegistryResponse response = future.get(10, TimeUnit.SECONDS);
            channel.close();
            return response;
        } catch (Exception e) {
            throw new RuntimeException("注册中心通信失败: " + e.getMessage(), e);
        }
    }

    /**
     * 关闭客户端资源。
     */
    public void close() {
        group.shutdownGracefully();
    }
}
