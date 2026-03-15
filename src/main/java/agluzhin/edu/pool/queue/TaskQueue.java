package agluzhin.edu.pool.queue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class TaskQueue {

    private static final Logger log = LoggerFactory.getLogger(TaskQueue.class);

    private final BlockingQueue<Runnable> queue;

    public TaskQueue(int capacity) {
        this.queue = new LinkedBlockingQueue<>(capacity);
    }

    public boolean offer(Runnable task) {
        boolean accepted = queue.offer(task);

        if (accepted) {
            log.info("Task was added: {}", task);
        }
        return accepted;
    }

    public Runnable poll(long timeout, TimeUnit unit) throws InterruptedException {
        Runnable task = queue.poll(timeout, unit);

        if (task != null) {
            log.info("Task was retrieved: {}", task);
        }
        return task;
    }

    public int size() {
        return queue.size();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

}
