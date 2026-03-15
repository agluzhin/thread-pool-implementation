package agluzhin.edu.pool.worker;

import agluzhin.edu.pool.executor.CustomThreadPoolExecutor;
import agluzhin.edu.pool.queue.TaskQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Worker implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Worker.class);

    private final TaskQueue queue;
    private final CustomThreadPoolExecutor pool;

    private volatile boolean running = true;

    public Worker(TaskQueue queue, CustomThreadPoolExecutor pool) {
        this.queue = queue;
        this.pool = pool;
    }

    @Override
    public void run() {
        final String name = Thread.currentThread().getName();

        while (running) {
            try {
                Runnable task = queue.poll(
                        pool.getKeepAliveTime(),
                        pool.getTimeUnit()
                );
                if (task == null) {
                    if (pool.shouldTerminateWorker()) {
                        log.info("{} idle timeout, stopping.", name);
                        break;
                    }
                    continue;
                }
                if (pool.isShutdown()) {
                    break;
                }
                log.info("{} executes {}", name, task);
                task.run();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        log.info("{} was terminated.", name);
    }

    public void stop() {
        running = false;
    }

}
