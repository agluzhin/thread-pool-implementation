package agluzhin.edu.pool.reject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RejectedPolicy {

    private static final Logger log = LoggerFactory.getLogger(RejectedPolicy.class);

    public static void reject(Runnable task) {
        log.info("Task {} was rejected due to overload!", task);
    }

}
