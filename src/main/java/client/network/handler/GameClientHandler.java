package client.network.handler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.network.Session;
import client.network.protocol.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class GameClientHandler extends ChannelInboundHandlerAdapter {

    private final Logger logger = LoggerFactory.getLogger(GameClientHandler.class);
    private Session session;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {

        session = new Session(ctx.channel());
        session.init();

        ctx.channel().attr(Session.SESSION_KEY).set(session);

        ctx.writeAndFlush(new Message(-40));

        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        logger.info("Disconnected from server");
        System.out.println("Channel inactive, disconnecting session...");

        if (session != null) {
            session.disconnect();
        }

        super.channelInactive(ctx);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (session != null && msg instanceof Message) {
            session.handleMessage((Message) msg);
        } else {
            ctx.fireChannelRead(msg);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        logger.error("Error in client handler", cause);
        ctx.close();
    }
}
