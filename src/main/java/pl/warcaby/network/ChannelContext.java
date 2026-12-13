package pl.warcaby.network;

import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.SocketChannel;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ChannelContext {
    private final SocketChannel channel;
    private final IoWorker worker;
    private final ByteBuffer readBuffer = ByteBuffer.allocate(64 * 1024 + 4);
    private final Queue<ByteBuffer> writeQueue = new ConcurrentLinkedQueue<>();
    private volatile SelectionKey selectionKey;
    private volatile String sessionId;

    ChannelContext(SocketChannel channel, IoWorker worker) {
        this.channel = channel;
        this.worker = worker;
    }

    void setSelectionKey(SelectionKey selectionKey) {
        this.selectionKey = selectionKey;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public void send(byte[] payload) {
        ByteBuffer encoded = PacketCodec.encode(payload);
        writeQueue.offer(encoded);
        worker.requestWrite(selectionKey);
    }

    SocketChannel getChannel() {
        return channel;
    }

    ByteBuffer getReadBuffer() {
        return readBuffer;
    }

    Queue<ByteBuffer> getWriteQueue() {
        return writeQueue;
    }
}
