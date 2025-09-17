package client.network;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import client.entity.Player;
import client.features.autocombat.AutoCombat;
import client.features.autocombat.CombatConfig;
import client.network.handler.MessageHandler;
import client.network.protocol.Message;
import client.services.ClientService;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;

public class Session {

    private final Logger logger = LoggerFactory.getLogger(Session.class);

    private final Channel channel;
    public static final AttributeKey<Session> SESSION_KEY = AttributeKey.valueOf("session");

    private MessageHandler handler;

    private AutoCombat autoCombat;

    private byte[] keys;
    private boolean sendKeyComplete = false;
    private byte curR = 0;
    private byte curW = 0;

    private Player player;

    public Session(Channel channel) {
        this.channel = channel;
    }

    public void init() {
        this.handler = new MessageHandler(this);
        this.player = new Player(-1, "unnamed", 50, 50);
        this.player.setSession(this);
        this.autoCombat = new AutoCombat(this, new CombatConfig());
    }

    public void handleMessage(Message msg) throws Exception {
        if (msg.cmd == -40) {
            handleKeys(msg);
            channel.writeAndFlush(new Message(61));
            ClientService.getInstance().login(this, "vb@g.m", "123456");
            return;
        }

        handler.onMessage(msg);

    }

    public byte readKey(final byte b) {
        byte curRC = this.curR;
        this.curR = (byte) (curR + 1);
        final byte i = (byte) ((keys[curRC] & 0xFF) ^ (b & 0xFF));
        if (this.curR >= keys.length) {
            this.curR %= (byte) keys.length;
        }
        return i;
    }

    public byte writeKey(final byte b) {
        byte curWC = this.curW;
        this.curW = (byte) (curW + 1);
        final byte i = (byte) ((keys[curWC] & 0xFF) ^ (b & 0xFF));
        if (this.curW >= keys.length) {
            this.curW %= (byte) keys.length;
        }
        return i;
    }

    public void handleKeys(Message msg) {
        keys = new byte[msg.readByte()];

        for (int i = 0; i < keys.length; i++) {
            keys[i] = msg.readByte();
        }

        for (int j = 0; j < keys.length - 1; j++) {
            keys[j + 1] = (byte) (keys[j + 1] ^ keys[j]);
        }

        sendKeyComplete = true;

        logger.info("Keys installed");
    }

    public boolean isSendKeyComplete() {
        return sendKeyComplete;
    }

    public void send(Message msg) {
        if (channel != null && channel.isActive()) {
            channel.writeAndFlush(msg);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public void disconnect() {

        // Close channel
        try {
            if (channel != null && channel.isOpen()) {
                System.out.println("Closing channel...");
                channel.close().sync();
                System.out.println("Channel closed");
            }
        } catch (InterruptedException e) {
            System.err.println("Error closing channel: " + e.getMessage());
        }

        System.out.println("Session disconnected");
    }

    public AutoCombat getAutoCombat() {
        return autoCombat;
    }
}
