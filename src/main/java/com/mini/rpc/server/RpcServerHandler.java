package com.mini.rpc.server;

import com.mini.rpc.common.RpcRequest;
import com.mini.rpc.common.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.lang.reflect.Method;

/**
 * 服务端业务处理器：接收 RpcRequest，通过反射调用服务实现，返回 RpcResponse。
 */
public class RpcServerHandler extends SimpleChannelInboundHandler<RpcRequest> {

    private final ServiceRegistry registry;

    public RpcServerHandler(ServiceRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcRequest request) {
        System.out.println("[RpcServer] 收到请求: " + request);

        RpcResponse response;

        // 1. 查找服务实现
        Object serviceImpl = registry.lookup(request.getInterfaceName());
        if (serviceImpl == null) {
            response = RpcResponse.error(
                    new RuntimeException("未找到服务: " + request.getInterfaceName()));
        } else {
            try {
                // 2. 反射调用目标方法
                Method method = serviceImpl.getClass().getMethod(
                        request.getMethodName(), request.getParameterTypes());
                Object result = method.invoke(serviceImpl, request.getParameters());
                response = RpcResponse.success(result);
            } catch (Exception e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                response = RpcResponse.error(
                        new RuntimeException("调用异常: " + cause.getMessage()));
            }
        }

        // 3. 写回响应
        ctx.writeAndFlush(response);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.err.println("[RpcServer] 通道异常: " + cause.getMessage());
        ctx.close();
    }
}
