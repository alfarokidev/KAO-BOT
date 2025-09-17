package client.network.protocol;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.network.Session;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

public class Decoder extends ByteToMessageDecoder {

    private static final Logger logger = LoggerFactory.getLogger(Decoder.class);

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {

        // Get session for encryption keys
        Session session = ctx.channel().attr(Session.SESSION_KEY).get();
        if (session == null) {
            logger.warn("No session found for channel: {}", ctx.channel().remoteAddress());
            return;
        }

        // Need at least 3 bytes: cmd + 2-byte length
        if (in.readableBytes() < 3) {
            logger.debug("Not enough data to read header, readableBytes: {}", in.readableBytes());
            return;
        }

        // Mark the current position
        in.markReaderIndex();

        // Read command byte
        byte cmd = in.readByte();

        if (session.isSendKeyComplete()) {
            cmd = session.readKey(cmd);

        }

        int size;

        // --- 2. Read length ---
        if (session.isSendKeyComplete()) {
            if (cmd == -51 || cmd == -52 || cmd == -54 || cmd == 126) {
                // needs 4 bytes for length (+ hidden byte if cmd==126)
                int required = (cmd == 126 ? 5 : 4);
                if (in.readableBytes() < required) {
                    in.resetReaderIndex();
                    return;
                }

                if (cmd == 126) {
                    byte hiddenRaw = in.readByte();
                    session.readKey(hiddenRaw); // discard hidden byte 25
                }

                byte b1 = session.readKey(in.readByte());
                byte b2 = session.readKey(in.readByte());
                byte b3 = session.readKey(in.readByte());
                byte b4 = session.readKey(in.readByte());

                size = ((b1 & 0xFF) << 24)
                        | ((b2 & 0xFF) << 16)
                        | ((b3 & 0xFF) << 8)
                        | (b4 & 0xFF);
            } else {
                if (in.readableBytes() < 2) {
                    in.resetReaderIndex();
                    return;
                }

                byte b1 = session.readKey(in.readByte());
                byte b2 = session.readKey(in.readByte());

                size = ((b1 & 0xFF) << 8) | (b2 & 0xFF);
            }
        } else {
            if (in.readableBytes() < 2) {
                in.resetReaderIndex();
                return;
            }
            size = in.readUnsignedShort();
        }

        // Check if we have enough data for the complete message
        if (in.readableBytes() < size) {

            in.resetReaderIndex();
            return;
        }

        // Read the message data
        byte[] data = new byte[size];
        in.readBytes(data);

        // Decrypt data if encryption is active
        if (session.isSendKeyComplete()) {
            logger.debug("Decrypting message data");
            for (int i = 0; i < data.length; i++) {
                data[i] = session.readKey(data[i]);
            }
        }

        // Create and add the message
        Message message = new Message(cmd, data);
        out.add(message);

    }
}
