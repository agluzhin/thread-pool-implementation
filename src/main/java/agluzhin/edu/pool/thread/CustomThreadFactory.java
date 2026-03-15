package agluzhin.edu.pool.thread;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class CustomThreadFactory implements ThreadFactory {

    private static final Logger log = LoggerFactory.getLogger(CustomThreadFactory.class);

    private final String poolName;
    private final AtomicInteger counter = new AtomicInteger();

    public CustomThreadFactory(String poolName) {
        this.poolName = poolName;
    }

    @Override
    public Thread newThread(Runnable r) {
        String name = poolName + "-worker-" + counter.incrementAndGet();
        log.info("Creating new thread: {}", name);

        return new Thread(r, name);
    }

}
