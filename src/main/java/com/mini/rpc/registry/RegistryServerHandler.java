package com.mini.rpc.registry;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.util.List;

/**
 * 注册中心业务处理器：处理 REGISTER / DISCOVER / UNREGISTER 请求。
 */
public class RegistryServerHandler extends SimpleChannelInboundHandler<RegistryRequest> {

    private final RegistryServer registryServer;

    public RegistryServerHandler(RegistryServer registryServer) {
        this.registryServer = registryServer;
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RegistryRequest request) {
        System.out.println("[Registry] 收到请求: " + request);

        RegistryResponse response;

        switch (request.getType()) {
            case REGISTER:
                registryServer.register(
                        request.getServiceName(),
                        new ServiceAddress(request.getHost(), request.getPort()));
                response = RegistryResponse.ok("注册成功");
                break;

            case DISCOVER:
                List<ServiceAddress> addresses = registryServer.discover(request.getServiceName());
                if (addresses.isEmpty()) {
                    response = RegistryResponse.fail("未找到服务: " + request.getServiceName());
                } else {
                    response = RegistryResponse.ok("发现 " + addresses.size() + " 个服务实例", addresses);
                }
                break;

            case UNREGISTER:
                registryServer.unregister(
                        request.getServiceName(),
                        new ServiceAddress(request.getHost(), request.getPort()));
                response = RegistryResponse.ok("注销成功");
                break;

            default:
                response = RegistryResponse.fail("未知请求类型");
        }

        ctx.writeAndFlush(response);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.err.println("[Registry] 通道异常: " + cause.getMessage());
        ctx.close();
    }
}
