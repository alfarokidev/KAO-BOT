package client.network.protocol;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.network.Session;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class Encoder extends MessageToByteEncoder<Message> {

    private static final Logger logger = LoggerFactory.getLogger(Encoder.class);

    @Override
    protected void encode(ChannelHandlerContext ctx, Message msg, ByteBuf out) throws Exception {
        // Get session for encryption keys
        Session session = ctx.channel().attr(Session.SESSION_KEY).get();
        if (session == null) {
            logger.warn("No session found for channel: {}", ctx.channel().remoteAddress());
            return;
        }

        byte cmd = msg.cmd;
        byte[] data = msg.getData();
        int length = data.length;

        // write command
        out.writeByte(session.isSendKeyComplete() ? session.writeKey(cmd) : cmd);

        // Encrypt and write message length
        if (session.isSendKeyComplete()) {
            out.writeByte(session.writeKey((byte) (length >> 8)));
            out.writeByte(session.writeKey((byte) (length & 0xFF)));
        } else {
            out.writeShort(length);
        }

        // Encrypt and write message data
        if (session.isSendKeyComplete()) {

            for (byte b : data) {
                out.writeByte(session.writeKey(b));
            }
        } else {
            out.writeBytes(data);
        }

    }
}
