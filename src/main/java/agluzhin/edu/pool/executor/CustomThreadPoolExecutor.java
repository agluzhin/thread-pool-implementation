package agluzhin.edu.pool.executor;

import agluzhin.edu.pool.interfaces.executor.CustomExecutor;
import agluzhin.edu.pool.queue.TaskQueue;
import agluzhin.edu.pool.reject.RejectedPolicy;
import agluzhin.edu.pool.task.TaskWrapper;
import agluzhin.edu.pool.thread.CustomThreadFactory;
import agluzhin.edu.pool.worker.Worker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomThreadPoolExecutor implements CustomExecutor {

    private static final Logger log = LoggerFactory.getLogger(CustomThreadPoolExecutor.class);

    private final int corePoolSize;
    private final int maxPoolSize;
    private final int queueSize;

    private final long keepAliveTime;
    private final TimeUnit timeUnit;

    private final int minSpareThreads;

    private final List<Worker> workers = new ArrayList<>();
    private final List<TaskQueue> queues = new ArrayList<>();

    private final AtomicInteger rrIndex = new AtomicInteger();

    private final ThreadFactory threadFactory;

    private volatile boolean shutdown = false;

    public CustomThreadPoolExecutor(
            int corePoolSize,
            int maxPoolSize,
            int queueSize,
            long keepAliveTime,
            TimeUnit timeUnit,
            int minSpareThreads
    ) {
        this.corePoolSize = corePoolSize;
        this.maxPoolSize = maxPoolSize;
        this.queueSize = queueSize;
        this.keepAliveTime = keepAliveTime;
        this.timeUnit = timeUnit;
        this.minSpareThreads = minSpareThreads;
        this.threadFactory = new CustomThreadFactory("MyPool");

        for (int i = 0; i < corePoolSize; i++) {
            createWorker();
        }
    }

    @Override
    public void execute(Runnable command) {
        final TaskQueue queue = nextQueue();
        final boolean offered = queue.offer(command);

        if (shutdown) {
            throw new RejectedExecutionException();
        }
        if (!offered) {
            RejectedPolicy.reject(command);
            return;
        }
        log.info("Task was accepted into queue: {}", command);
        ensureSpareThreads();
    }

    private TaskQueue nextQueue() {
        final int index = Math.abs(rrIndex.getAndIncrement() % queues.size());

        return queues.get(index);
    }

    private void createWorker() {
        final TaskQueue queue = new TaskQueue(queueSize);
        final Worker worker = new Worker(queue, this);

        queues.add(queue);
        workers.add(worker);
        Thread thread = threadFactory.newThread(worker);
        thread.start();
    }

    private void ensureSpareThreads() {
        if (workers.size() < minSpareThreads && workers.size() < maxPoolSize) {
            createWorker();
        }
    }

    public boolean shouldTerminateWorker() {
        return workers.size() > corePoolSize;
    }

    public boolean isShutdown() {
        return shutdown;
    }

    public long getKeepAliveTime() {
        return keepAliveTime;
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    @Override
    public <T> Future<T> submit(Callable<T> callable) {
        final TaskWrapper<T> task = new TaskWrapper<>(callable);

        execute(task);
        return task;
    }

    @Override
    public void shutdown() {
        shutdown = true;
        log.info("Shutdown was initiated");
    }

    @Override
    public void shutdownNow() {
        shutdown = true;
        workers.forEach(Worker::stop);
        log.info("Shutdown was forced");
    }

}
