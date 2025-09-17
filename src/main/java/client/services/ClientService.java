package client.services;

import client.network.Session;
import client.network.protocol.Command;
import client.network.protocol.Message;

public class ClientService {

    private static ClientService instance;

    public static ClientService getInstance() {
        if (instance == null) {
            instance = new ClientService();
            return instance;
        }
        return instance;
    }

    public void login(Session session, String user, String pass) {
        Message m = new Message(1);

        m.writeUTF(user)
                .writeUTF(pass)
                .writeUTF("version")
                .writeUTF("0")
                .writeUTF("0")
                .writeUTF("0")
                .writeByte(1)
                .writeByte(0) // zoomlevel
                .writeInt(-1)
                .writeByte(-1)
                .writeByte(0)
                .writeByte(-1)
                .writeByte(1)
                .writeByte(0)
                .writeShort(-1)
                .writeUTF("com.knightage");

        session.send(m);
    }

    public void selectCharacter(Session session, int index) {
        session.send(new Message(Command.SELECT_CHAR).writeByte(0).writeInt(index));
    }

    public void saveRmsServer(Session session, int type, int id, byte[] data) {
        Message msg = new Message(Command.SAVE_RMS_SERVER);
        msg.writeByte(type);
        msg.writeByte(id);
        int size = data != null ? data.length : 0;
        msg.writeShort(size);
        for (int i = 0; i < size; i++) {
            msg.writeByte(data[i]);
        }

        session.send(msg);
    }

    public void move(Session session, int x, int y) {
        Message msg = new Message(Command.OBJECT_MOVE);
        msg.writeShort(x);
        msg.writeShort(y);
        session.send(msg);
    }

}
