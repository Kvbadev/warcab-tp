package pl.warcaby.server.network;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import pl.warcaby.common.protocol.PacketCodec;

public class IoWorker implements Runnable {
    private final Selector selector;
    private final NetworkListener listener;
    private final Queue<Runnable> pendingTasks = new ConcurrentLinkedQueue<>();
    private final AtomicBoolean running = new AtomicBoolean(true);

    public IoWorker(NetworkListener listener) throws IOException {
        this.selector = Selector.open();
        this.listener = listener;
    }

    public void register(SocketChannel channel) {
        if (!running.get()) {
            closeQuietly(channel);
            return;
        }
        pendingTasks.offer(() -> {
            if (!running.get()) {
                closeQuietly(channel);
                return;
            }
            try {
                ChannelContext context = new ChannelContext(channel, this);
                SelectionKey key = channel.register(selector, SelectionKey.OP_READ, context);
                context.setSelectionKey(key);
                listener.onConnected(context);
            } catch (ClosedChannelException e) {
                System.err.println("Error while connecting in IoWorker: " + e.getMessage());
                closeQuietly(channel);
            }
        });
        selector.wakeup();
    }

    void requestWrite(SelectionKey key) {
        if (key == null || !running.get()) {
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
        try {
            while (running.get()) {
                try {
                    processPendingTasks();
                    if (!running.get()) {
                        return;
                    }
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

                        if (key.isValid() && key.isWritable()) {
                            handleWrite(key);
                        }
                    }
                } catch (IOException e) {
                    if (running.get()) {
                        System.err.println("Error in IoWorker loop: " + e.getMessage());
                    }
                }
            }
        } finally {
            cleanupOnShutdown();
        }
    }

    private void processPendingTasks() {
        Runnable task;
        while ((task = pendingTasks.poll()) != null) {
            try {
                task.run();
            } catch (Exception e) {
                System.err.println("Error executing IoWorker task: " + e.getMessage());
            }
        }
    }

    private void handleRead(SelectionKey key) {
        if (!key.isValid()) {
            return;
        }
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
                if (!buffer.hasRemaining()) {
                    disconnect(key);
                }
                return;
            }

            buffer.flip();
            byte[] payload;
            while ((payload = PacketCodec.decode(buffer)) != null && payload.length > 0) {
                listener.onPacketReceived(context, payload);
            }
            buffer.compact();
        } catch (IOException | IllegalStateException e) {
            System.err.println("Error while reading from socket: " + e.getClass().getSimpleName() + " : " + e.getMessage());
            disconnect(key);
        }
    }

    private void handleWrite(SelectionKey key) {
        if (!key.isValid()) {
            return;
        }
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
        } catch (IOException | CancelledKeyException e) {
            disconnect(key);
        }
    }

    private void disconnect(SelectionKey key) {
        if (!key.isValid()) {
            return;
        }
        ChannelContext context = (ChannelContext) key.attachment();
        key.cancel();
        context.getWriteQueue().clear();
        closeQuietly(context.getChannel());
        listener.onDisconnected(context);
    }

    private void cleanupOnShutdown() {
        for (SelectionKey key : selector.keys()) {
            disconnect(key);
        }
        try {
            selector.close();
        } catch (IOException e) {}
    }

    private void closeQuietly(SocketChannel channel) {
        try {
            channel.close();
        } catch (IOException e) {}
    }

    public void shutdown() {
        if (running.compareAndSet(true, false)) {
            selector.wakeup();
        }
    }
}
