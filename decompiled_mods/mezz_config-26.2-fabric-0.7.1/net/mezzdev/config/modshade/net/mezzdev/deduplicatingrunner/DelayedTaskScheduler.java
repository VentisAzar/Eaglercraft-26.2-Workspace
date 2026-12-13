package net.mezzdev.config.modshade.net.mezzdev.deduplicatingrunner;

import java.time.Duration;
import java.util.concurrent.Future;

public interface DelayedTaskScheduler {
   Future<?> schedule(Runnable var1, Duration var2);
}
