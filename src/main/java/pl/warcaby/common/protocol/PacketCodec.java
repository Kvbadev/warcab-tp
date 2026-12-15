package pl.warcaby.common.protocol;

import java.nio.ByteBuffer;

public final class PacketCodec {
    public static final int HEADER_SIZE = Integer.BYTES;
    public static final int MAX_PACKET_SIZE = 64 * 1024;

    private PacketCodec() {}

    public static ByteBuffer encode(byte[] payload) {
        if (payload.length > MAX_PACKET_SIZE) {
            throw new IllegalArgumentException();
        }
        ByteBuffer buffer = ByteBuffer.allocate(HEADER_SIZE + payload.length);
        buffer.putInt(payload.length);
        buffer.put(payload);
        buffer.flip();
        return buffer;
    }

    public static byte[] decode(ByteBuffer readBuffer) {
        if (readBuffer.remaining() < HEADER_SIZE) {
            return new byte[0];
        }

        readBuffer.mark();
        int length = readBuffer.getInt();

        if (length <= 0 || length > MAX_PACKET_SIZE) {
            throw new IllegalStateException();
        }

        if (readBuffer.remaining() < length) {
            readBuffer.reset();
            return new byte[0];
        }

        byte[] payload = new byte[length];
        readBuffer.get(payload);
        return payload;
    }
}
