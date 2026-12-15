package pl.warcaby.server.network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.concurrent.atomic.AtomicInteger;

public class NetworkServer implements AutoCloseable {
    private final int port;
    private final IoWorker[] workers;
    private final AtomicInteger nextWorkerIndex = new AtomicInteger(0);
    private volatile boolean running = true;
    private Selector acceptSelector;
    private ServerSocketChannel serverChannel;

    public NetworkServer(int port, int workerCount, NetworkListener listener) throws IOException {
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
    
        while (running) {
            acceptSelector.select();
            var keys = acceptSelector.selectedKeys().iterator();

            while (keys.hasNext()) {
                SelectionKey key = keys.next();
                keys.remove();

                if (key.isValid() && key.isAcceptable()) {
                    SocketChannel clientChannel = serverChannel.accept();
                    if (clientChannel != null) {
                        clientChannel.configureBlocking(false);
                        clientChannel.socket().setTcpNoDelay(true);
                        selectNextWorker().register(clientChannel);
                    }
                }
            }
        }
    }

    private IoWorker selectNextWorker() {
        int index = Math.abs(nextWorkerIndex.getAndIncrement() % workers.length);
        return workers[index];
    }

    @Override
    public void close() {
        running = false;
        if (acceptSelector != null) {
            acceptSelector.wakeup();
        }
        for (IoWorker worker : workers) {
            worker.shutdown();
        }
        try {
            if (serverChannel != null) {
                serverChannel.close();
            }
            if (acceptSelector != null) {
                acceptSelector.close();
            }
        } catch (IOException e) {}
    }
}
