package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;

public interface SchedulerMultiWorkerSupport {
   void createWorkers(int number, @NonNull SchedulerMultiWorkerSupport.WorkerCallback callback);

   interface WorkerCallback {
      void onWorker(int index, @NonNull Scheduler.Worker worker);
   }
}
