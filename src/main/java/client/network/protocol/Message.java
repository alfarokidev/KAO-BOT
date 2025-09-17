package client.network.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;

public class Message {

    public byte cmd;
    private ByteBuf buffer;

    // Constructor for writing (creating new GameMessage)
    public Message(int cmd) {
        this.cmd = (byte) cmd;
        this.buffer = Unpooled.buffer();
    }

    // Constructor for reading (parsing existing GameMessage)
    public Message(byte cmd, byte[] data) {
        this.cmd = cmd;
        this.buffer = Unpooled.wrappedBuffer(data);
    }

    // Constructor for reading with ByteBuf directly
    public Message(byte cmd, ByteBuf data) {
        this.cmd = cmd;
        this.buffer = data;
    }

    // Get ByteBuf for writing operations (equivalent to writer())
    public ByteBuf writer() {
        return buffer;
    }

    // Get ByteBuf for reading operations (equivalent to reader())
    public ByteBuf reader() {
        return buffer;
    }

    // Get the raw data as byte array (equivalent to getData())
    public byte[] getData() {
        byte[] data = new byte[buffer.readableBytes()];
        buffer.getBytes(buffer.readerIndex(), data);
        return data;
    }

    // Get the complete GameMessage (cmd + data) as byte array
    public byte[] getCompleteGameMessage() {
        byte[] data = new byte[1 + buffer.readableBytes()];
        data[0] = cmd;
        buffer.getBytes(buffer.readerIndex(), data, 1, buffer.readableBytes());
        return data;
    }

    // Get the ByteBuf directly
    public ByteBuf getBuffer() {
        return buffer;
    }

    // Utility methods for buffer state
    public boolean hasReadableBytes() {
        return buffer.readableBytes() > 0;
    }

    public int readableBytes() {
        return buffer.readableBytes();
    }

    public int writableBytes() {
        return buffer.writableBytes();
    }

    public void resetReaderIndex() {
        buffer.readerIndex(0);
    }

    public void resetWriterIndex() {
        buffer.writerIndex(0);
    }

    public void clear() {
        buffer.clear();
    }

    // Cleanup resources (equivalent to cleanup())
    public void cleanup() {
        if (buffer != null && buffer.refCnt() > 0) {
            buffer.release();
        }
    }

    // Convenience methods for writing
    public Message writeByte(int value) {
        buffer.writeByte(value);
        return this;
    }

    public Message writeShort(int value) {
        buffer.writeShort(value);
        return this;
    }

    public Message writeInt(int value) {
        buffer.writeInt(value);
        return this;
    }

    public Message writeLong(long value) {
        buffer.writeLong(value);
        return this;
    }

    public Message writeFloat(float value) {
        buffer.writeFloat(value);
        return this;
    }

    public Message writeDouble(double value) {
        buffer.writeDouble(value);
        return this;
    }

    public Message writeBytes(byte[] data) {
        buffer.writeBytes(data);
        return this;
    }

    public Message writeBytes(ByteBuf src) {
        buffer.writeBytes(src);
        return this;
    }

    public Message writeUTF(String s) {

        byte[] utfBytes = s.getBytes(StandardCharsets.UTF_8);
        if (utfBytes.length > 65535) {
            throw new IllegalArgumentException("UTF string too long: " + utfBytes.length + " bytes");
        }
        buffer.writeShort(utfBytes.length);
        buffer.writeBytes(utfBytes);
        return this;
    }

    // DataInputStream-compatible reading methods
    public byte readByte() {
        return buffer.readByte();
    }

    public boolean readBoolean() {
        return buffer.readBoolean();
    }

    public short readShort() {
        return buffer.readShort();
    }

    public char readChar() {
        return buffer.readChar();
    }

    public int readInt() {
        return buffer.readInt();
    }

    public long readLong() {
        return buffer.readLong();
    }

    public float readFloat() {
        return buffer.readFloat();
    }

    public double readDouble() {
        return buffer.readDouble();
    }

    public int readUnsignedByte() {
        return buffer.readUnsignedByte();
    }

    public int readUnsignedShort() {
        return buffer.readUnsignedShort();
    }

    public void readFully(byte[] b) {
        buffer.readBytes(b);
    }

    public void readFully(byte[] b, int off, int len) {
        buffer.readBytes(b, off, len);
    }

    public String readLine() {
        // DataInputStream.readLine() implementation (deprecated but for compatibility)
        StringBuilder sb = new StringBuilder();
        while (buffer.readableBytes() > 0) {
            byte b = buffer.readByte();
            if (b == '\n') {
                break;
            } else if (b == '\r') {
                if (buffer.readableBytes() > 0) {
                    byte next = buffer.getByte(buffer.readerIndex());
                    if (next == '\n') {
                        buffer.readByte(); // consume the \n
                    }
                }
                break;
            } else {
                sb.append((char) (b & 0xFF));
            }
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    public String readUTF() {
        // DataInputStream.readUTF() compatible implementation
        int length = buffer.readUnsignedShort();
        if (length == 0) {
            return "";
        }
        byte[] utfBytes = new byte[length];
        buffer.readBytes(utfBytes);
        return new String(utfBytes, StandardCharsets.UTF_8);
    }

    public int skipBytes(int n) {
        int skipped = Math.min(n, buffer.readableBytes());
        buffer.skipBytes(skipped);
        return skipped;
    }

    public void readBytes(byte[] dst) {
        buffer.readBytes(dst);
    }

    public byte[] readBytes(int length) {
        byte[] data = new byte[length];
        buffer.readBytes(data);
        return data;
    }

    public ByteBuf readBytes(int length, ByteBuf dst) {
        return buffer.readBytes(dst, length);
    }

    // Methods for non-advancing reads (peek operations)
    public byte getByte(int index) {
        return buffer.getByte(index);
    }

    public short getShort(int index) {
        return buffer.getShort(index);
    }

    public int getInt(int index) {
        return buffer.getInt(index);
    }

    public long getLong(int index) {
        return buffer.getLong(index);
    }

    // Methods for non-advancing writes (set operations)
    public Message setByte(int index, int value) {
        buffer.setByte(index, value);
        return this;
    }

    public Message setShort(int index, int value) {
        buffer.setShort(index, value);
        return this;
    }

    public Message setInt(int index, int value) {
        buffer.setInt(index, value);
        return this;
    }

    public Message setLong(int index, long value) {
        buffer.setLong(index, value);
        return this;
    }
}
