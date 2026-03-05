package com.mini.rpc.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;

/**
 * RPC 编码器：将 Java 对象序列化后写入 Netty ByteBuf。
 * <p>
 * 协议格式：[4字节长度头] + [序列化字节数据]
 */
public class RpcEncoder extends MessageToByteEncoder<Object> {

    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, ByteBuf out) throws Exception {
        // Java 序列化
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(msg);
            oos.flush();
        }
        byte[] data = baos.toByteArray();

        // 写入长度头 + 数据体
        out.writeInt(data.length);
        out.writeBytes(data);
    }
}
