package agluzhin.edu.pool.demo;

import agluzhin.edu.pool.executor.CustomThreadPoolExecutor;
import agluzhin.edu.pool.interfaces.executor.CustomExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        CustomExecutor pool = new CustomThreadPoolExecutor(
                2,
                4,
                5,
                5,
                TimeUnit.SECONDS,
                1
        );

        for (int i = 0; i < 15; i++) {
            int id = i;
            pool.execute(() -> {
                log.info("Task {} was started", id);
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {}
                log.info("Task {} was finished", id);
            });
        }
        Thread.sleep(10000);
        pool.shutdown();
    }

}
