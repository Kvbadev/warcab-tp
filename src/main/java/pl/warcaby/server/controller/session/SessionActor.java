
package pl.warcaby.server.controller.session;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class SessionActor {
    private static final int MAX_QUEUE_SIZE = 256;

    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);
    private final AtomicBoolean accept = new AtomicBoolean(true);
    private final Thread thread;
    private volatile boolean running = true;

    public SessionActor(String sessionId) {
        this.thread = Thread.ofVirtual().name("client-thread-" + sessionId).start(this::runLoop);
    }

    public boolean submit(Runnable task) {
        if (!accept.get()) {
            return false;
        }

        return taskQueue.offer(task);
    }

    public void runLoop() {
        try {
            while (running) {
                Runnable task = taskQueue.take();
                System.out.println("Doing task by " + thread.getName());
                try {
                    task.run();
                } catch (Exception e) {
                    System.out.println("Error in client session thread: " + e.getMessage());
                }
                System.out.println("Task done");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void closeAfter(Runnable finalTask) {
        if (!accept.compareAndSet(true, false)) {
            return;
        }

        Runnable killTask = () -> {
            try {
                if (finalTask != null) {
                    finalTask.run();
                }
            } finally {
                running = false;
            }
        };

        if (!taskQueue.offer(killTask)) {
            taskQueue.clear();
            taskQueue.offer(killTask);
        }
    }

    public void forceClose() {
        accept.set(false);
        running = false;
        taskQueue.clear();
        thread.interrupt();
    }
}
