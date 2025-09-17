package client;

import client.network.Session;
import client.network.handler.GameClientHandler;
import client.network.protocol.Decoder;
import client.network.protocol.Encoder;
import client.world.WorldManager;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GameClient {

    private static final Logger logger = LoggerFactory.getLogger(GameClient.class);

    private final String host;
    private final int port;
    private Channel channel;
    private EventLoopGroup group;

    public GameClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    @SuppressWarnings("deprecation")
    public void start() throws InterruptedException {
        group = new NioEventLoopGroup();

        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(group)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.SO_RCVBUF, 65536)
                    .option(ChannelOption.SO_SNDBUF, 65536)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) {

                            ch.pipeline().addLast(new Decoder());
                            ch.pipeline().addLast(new Encoder());
                            ch.pipeline().addLast(new GameClientHandler());
                        }
                    });

            ChannelFuture future = bootstrap.connect(host, port).sync();

            channel = future.sync().channel();

            // Add shutdown hook for graceful shutdown
            Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));

            // Wait until closed
            channel.closeFuture().sync();

        } finally {
            shutdown();
        }
    }

    public void shutdown() {
        logger.info("Shutting down game client...");

        // Get the current session if it exists
        Session session = null;
        if (channel != null && channel.hasAttr(Session.SESSION_KEY)) {
            session = channel.attr(Session.SESSION_KEY).get();
        }

        // Disconnect the session if it exists
        if (session != null) {
            try {
                session.disconnect();
                logger.info("Session disconnected");
            } catch (Exception e) {
                logger.error("Error disconnecting session: " + e.getMessage(), e);
            }
        }

        // Close the channel
        try {
            if (channel != null && channel.isOpen()) {
                channel.close().sync();
                logger.info("Channel closed");
            }
        } catch (InterruptedException ignored) {
        }

        // Shutdown the event loop group
        if (group != null && !group.isShuttingDown()) {
            try {
                group.shutdownGracefully().sync();
                logger.info("Event loop group shut down");
            } catch (InterruptedException e) {
                logger.error("Error shutting down event loop group: " + e.getMessage(), e);
            }
        }

        // Clear the world manager
        try {
            WorldManager.getInstance().clearWorld();
            logger.info("World manager cleared");
        } catch (Exception e) {
            logger.error("Error clearing world manager: " + e.getMessage(), e);
        }

        logger.info("Game client shutdown complete");
    }

    public static void main(String[] args) throws InterruptedException {

        GameClient client = new GameClient("hsglobal.teamobi.com", 19129);

        // Add a shutdown hook to catch Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutdown hook triggered");
            client.shutdown();
        }));

        try {
            client.start();
        } catch (InterruptedException e) {
            logger.info("Client interrupted, shutting down...");
            client.shutdown();
        }
    }
}