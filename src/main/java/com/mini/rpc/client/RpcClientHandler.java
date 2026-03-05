package com.mini.rpc.client;

import com.mini.rpc.common.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.util.concurrent.CompletableFuture;

/**
 * 客户端业务处理器：接收服务端返回的 RpcResponse，通过 CompletableFuture 通知调用线程。
 */
public class RpcClientHandler extends SimpleChannelInboundHandler<RpcResponse> {

    private CompletableFuture<RpcResponse> responseFuture;

    /**
     * 设置用于接收响应的 Future 对象。
     * 每次发送请求前调用。
     */
    public void setResponseFuture(CompletableFuture<RpcResponse> future) {
        this.responseFuture = future;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcResponse response) {
        if (responseFuture != null) {
            responseFuture.complete(response);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        if (responseFuture != null) {
            responseFuture.completeExceptionally(cause);
        }
        ctx.close();
    }
}
