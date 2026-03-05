package com.mini.rpc.client;

import com.mini.rpc.codec.RpcDecoder;
import com.mini.rpc.codec.RpcEncoder;
import com.mini.rpc.common.RpcRequest;
import com.mini.rpc.common.RpcResponse;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Netty 的 RPC 客户端。
 * <p>
 * 每次 send() 创建新连接（短连接模式），发送请求后等待响应返回。
 */
public class RpcClient {

    private final String host;
    private final int port;
    private final EventLoopGroup group;

    public RpcClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.group = new NioEventLoopGroup();
    }

    /**
     * 发送 RPC 请求并同步等待响应。
     *
     * @param request RPC 请求对象
     * @return RPC 响应对象
     * @throws Exception 连接、序列化或超时异常
     */
    public RpcResponse send(RpcRequest request) throws Exception {
        CompletableFuture<RpcResponse> responseFuture = new CompletableFuture<>();
        RpcClientHandler clientHandler = new RpcClientHandler();
        clientHandler.setResponseFuture(responseFuture);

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
                        pipeline.addLast("handler", clientHandler);
                    }
                });

        // 建立连接
        Channel channel = bootstrap.connect(host, port).sync().channel();

        // 发送请求
        channel.writeAndFlush(request);

        // 等待响应（超时 10 秒）
        RpcResponse response = responseFuture.get(10, TimeUnit.SECONDS);

        // 关闭连接
        channel.close();

        return response;
    }

    /**
     * 关闭客户端，释放 Netty 资源。
     */
    public void close() {
        group.shutdownGracefully();
    }
}
