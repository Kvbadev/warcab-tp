
package pl.warcaby.server.controller.session;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SessionActor {
    private static final int MAX_QUEUE_SIZE = 256;

    private final BlockingQueue<Runnable> taskQueue = new LinkedBlockingQueue<>(MAX_QUEUE_SIZE);
    private final AtomicBoolean accept = new AtomicBoolean(true);
    private final Thread thread;
    private volatile boolean running = true;

    private SessionActor(String sessionId) {
        this.thread = Thread.ofVirtual().name("client-thread-" + sessionId).unstarted(this::runLoop);
    }

    public static SessionActor start(String sessionId) {
        SessionActor actor = new SessionActor(sessionId);
        actor.thread.start();
        return actor;
    }

    public boolean submit(Runnable task) {
        if (!accept.get()) {
            return false;
        }
        return taskQueue.offer(task);
    }

    private void runLoop() {
        try {
            while (running) {
                Runnable task = taskQueue.take();
                try {
                    task.run();
                } catch (Exception e) {
                    System.out.println("Error in " + thread.getName() + ": " + e.getMessage());
                }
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
            if (!taskQueue.offer(killTask)) {
                running = false;
                thread.interrupt();
            }
        }
    }

    public void forceClose() {
        accept.set(false);
        running = false;
        taskQueue.clear();
        thread.interrupt();
    }
}
