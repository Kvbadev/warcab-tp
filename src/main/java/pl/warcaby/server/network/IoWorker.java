package pl.warcaby.server.network;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import pl.warcaby.common.protocol.PacketCodec;

public class IoWorker implements Runnable {
    private final Selector selector;
    private final NetworkListener listener;
    private final Queue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();
    private volatile boolean running = true;

    public IoWorker(NetworkListener listener) throws IOException {
        this.selector = Selector.open();
        this.listener = listener;
    }

    public void register(SocketChannel channel) {
        pendingTasks.offer(() -> {
            try {
                ChannelContext context = new ChannelContext(channel, this);
                SelectionKey key = channel.register(selector, SelectionKey.OP_READ, context);
                context.setSelectionKey(key);
                listener.onConnected(context);
            } catch (ClosedChannelException e) {
                closeQuietly(channel);
            }
        });
        selector.wakeup();
    }

    void requestWrite(SelectionKey key) {
        if (key == null) {
            return;
        }
        pendingTasks.offer(() -> {
            if (key.isValid()) {
                key.interestOps(key.interestOps() | SelectionKey.OP_WRITE);
            }
        });
        selector.wakeup();
    }

    @Override
    public void run() {
        while (running) {
            try {
                processPendingTasks();
                selector.select();

                Iterator<SelectionKey> keys = selector.selectedKeys().iterator();
                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();

                    if (!key.isValid()) {
                        continue;
                    }

                    if (key.isReadable()) {
                        handleRead(key);
                    }

                    if (key.isWritable()) {
                        handleWrite(key);
                    }
                }
            } catch (IOException e) {
                if (running) {
                    System.err.println("Error in IoWroker loop: " + e.getMessage());
                }
            }
        }
        closeSelectorQuietly();
    }

    private void processPendingTasks() {
        Runnable task;
        while ((task = pendingTasks.poll()) != null) {
            task.run();
        }
    }

    private void handleRead(SelectionKey key) {
        ChannelContext context = (ChannelContext) key.attachment();
        SocketChannel channel = context.getChannel();
        ByteBuffer buffer = context.getReadBuffer();

        try {
            int bytesRead = channel.read(buffer);
            if (bytesRead == -1) {
                disconnect(key);
                return;
            }
            if (bytesRead == 0) {
                return;
            }

            buffer.flip();
            byte[] payload;
            while ((payload = PacketCodec.decode(buffer)) != null && payload.length > 0) {
                listener.onPacketReceived(context, payload);
            }
            buffer.compact();
        } catch (IOException | IllegalStateException e) {
            disconnect(key);
        }
    }

    private void handleWrite(SelectionKey key) {
        ChannelContext context = (ChannelContext) key.attachment();
        SocketChannel channel = context.getChannel();
        Queue<ByteBuffer> queue = context.getWriteQueue();

        try {
            ByteBuffer buffer;

            while ((buffer = queue.peek()) != null) {
                channel.write(buffer);
                if (buffer.hasRemaining()) {
                    return;
                }
                queue.poll();
            }
            key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
        } catch (IOException e) {
            disconnect(key);
        }
    }

    private void disconnect(SelectionKey key) {
        ChannelContext context = (ChannelContext) key.attachment();
        key.cancel();
        closeQuietly(context.getChannel());
        listener.onDisconnected(context);
    }

    private void closeQuietly(SocketChannel channel) {
        try {
            channel.close();
        } catch (IOException e) {}
    }

    private void closeSelectorQuietly() {
        try {
            selector.close();
        } catch (IOException e) {}
    }

    public void shutdown() {
        running = false;
        selector.wakeup();
    }
}
