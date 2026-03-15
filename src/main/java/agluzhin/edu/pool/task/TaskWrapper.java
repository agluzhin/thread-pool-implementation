package agluzhin.edu.pool.task;

import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;

public class TaskWrapper<T> extends FutureTask<T> {

    public TaskWrapper(Callable<T> callable) {
        super(callable);
    }

}
