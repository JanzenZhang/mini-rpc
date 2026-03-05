package com.mini.rpc.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.io.ByteArrayInputStream;
import java.io.ObjectInputStream;
import java.util.List;

/**
 * RPC 解码器：从 Netty ByteBuf 中读取长度前缀数据并反序列化为 Java 对象。
 * <p>
 * 协议格式：[4字节长度头] + [序列化字节数据]
 */
public class RpcDecoder extends ByteToMessageDecoder {

    /** 长度头占用的字节数 */
    private static final int LENGTH_FIELD_SIZE = 4;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 可读字节不足以读取长度头，等待更多数据
        if (in.readableBytes() < LENGTH_FIELD_SIZE) {
            return;
        }

        // 标记当前读取位置，以便数据不完整时回退
        in.markReaderIndex();

        int dataLength = in.readInt();

        // 数据体尚未完全到达，回退等待
        if (in.readableBytes() < dataLength) {
            in.resetReaderIndex();
            return;
        }

        // 读取数据体并反序列化
        byte[] data = new byte[dataLength];
        in.readBytes(data);

        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
            Object obj = ois.readObject();
            out.add(obj);
        }
    }
}
