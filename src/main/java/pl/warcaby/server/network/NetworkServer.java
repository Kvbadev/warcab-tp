package pl.warcaby.server.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class NetworkServer implements AutoCloseable {
    private final int port;
    private final IoWorker[] workers;
    private final AtomicInteger nextWorkerIndex = new AtomicInteger(0);
    private final AtomicBoolean running = new AtomicBoolean(true);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    private Selector acceptSelector;
    private ServerSocketChannel serverChannel;

    public NetworkServer(int port, int workerCount, NetworkListener listener) throws IOException {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Invalid port: " + port);
        }
        if (workerCount < 1) {
            throw new IllegalArgumentException("Invalid workers number: " + workerCount + ". Must be at least 1");
        }
        this.port = port;
        this.workers = new IoWorker[workerCount];
        for (int i = 0; i < workerCount; i++) {
            this.workers[i] = new IoWorker(listener);
        }
    }

    public void start() throws IOException {
        for (int i = 0; i < workers.length; i++) {
            Thread workerThread = new Thread(workers[i], "io-worker-" + i);
            workerThread.start();
        }

        serverChannel = ServerSocketChannel.open();
        acceptSelector = Selector.open();

        serverChannel.configureBlocking(false);
        serverChannel.bind(new InetSocketAddress(port));
        serverChannel.register(acceptSelector, SelectionKey.OP_ACCEPT);
    
        System.out.println("Server active on port " + port);
    
        try {
            while (running.get()) {
                acceptSelector.select();
                var keys = acceptSelector.selectedKeys().iterator();
    
                while (keys.hasNext()) {
                    SelectionKey key = keys.next();
                    keys.remove();
    
                    if (key.isValid() && key.isAcceptable()) {
                        acceptClient();
                    }
                }
            }
        } catch (ClosedSelectorException e) {
        } finally {
            close();
        }
    }

    private void acceptClient() {
        SocketChannel clientChannel = null;
        try {
            clientChannel = serverChannel.accept();
            if (clientChannel != null) {
                System.out.println("ACcepeted socket from " + clientChannel.getRemoteAddress());
                clientChannel.configureBlocking(false);
                clientChannel.socket().setTcpNoDelay(true);
                selectNextWorker().register(clientChannel);
            }
        } catch (IOException e) {
            System.err.println("Failed to accept client " + e.getMessage());
            e.printStackTrace();
            closeQuietly(clientChannel);
        }
    }

    private IoWorker selectNextWorker() {
        int index = Math.abs(nextWorkerIndex.getAndIncrement() % workers.length);
        return workers[index];
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return;
        }
        running.set(false);
        if (acceptSelector != null) {
            acceptSelector.wakeup();
        }
        for (IoWorker worker : workers) {
            worker.shutdown();
        }
        closeQuietly(serverChannel);
        try {
            if (acceptSelector != null) {
                acceptSelector.close();
            }
        } catch (IOException e) {}
    }

    private void closeQuietly(SocketChannel channel) {
        if (channel != null) {
            try {
                System.out.println("Closing client" + channel.getRemoteAddress());
                channel.close();
            } catch (IOException e) {}
        }
    }
    
    private void closeQuietly(ServerSocketChannel channel) {
        if (channel != null) {
            try {
                channel.close();
            } catch (IOException e) {}
        }
    }
}
