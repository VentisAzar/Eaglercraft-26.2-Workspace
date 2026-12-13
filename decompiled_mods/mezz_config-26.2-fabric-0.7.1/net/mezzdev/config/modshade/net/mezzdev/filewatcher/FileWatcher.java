package net.mezzdev.config.modshade.net.mezzdev.filewatcher;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;

public final class FileWatcher implements AutoCloseable {
   private static final Runnable NO_OP = () -> {};
   public static final Duration DEFAULT_CHANGE_SETTLING_DELAY = Duration.ofMillis(500L);
   public static final Duration DEFAULT_MISSING_DIRECTORY_RETRY_INTERVAL = Duration.ofMinutes(1L);
   private final FileWatcher.Watcher watcher;
   private boolean started;
   private boolean closed;

   public FileWatcher(String threadName) throws FileWatcherUnavailableException {
      this(Objects.requireNonNull(threadName, "threadName"), DEFAULT_CHANGE_SETTLING_DELAY, DEFAULT_MISSING_DIRECTORY_RETRY_INTERVAL);
   }

   public FileWatcher(String threadName, Duration changeSettlingDelay, Duration missingDirectoryRetryInterval) throws FileWatcherUnavailableException {
      this(threadName, changeSettlingDelay, missingDirectoryRetryInterval, FileWatcherThread::new);
   }

   FileWatcher(String threadName, Duration changeSettlingDelay, Duration missingDirectoryRetryInterval, FileWatcher.WatcherFactory watcherFactory) throws FileWatcherUnavailableException {
      this(
         createWatcher(
            Objects.requireNonNull(threadName, "threadName"),
            clampDurationToMillis(changeSettlingDelay, "changeSettlingDelay"),
            clampDurationToMillis(missingDirectoryRetryInterval, "missingDirectoryRetryInterval"),
            Objects.requireNonNull(watcherFactory, "watcherFactory")
         )
      );
   }

   FileWatcher(FileWatcher.Watcher watcher) {
      this.watcher = Objects.requireNonNull(watcher, "watcher");
   }

   private static FileWatcher.Watcher createWatcher(
      String threadName, Duration changeSettlingDelay, Duration missingDirectoryRetryInterval, FileWatcher.WatcherFactory watcherFactory
   ) throws FileWatcherUnavailableException {
      try {
         return createThreadWatcher(threadName, changeSettlingDelay, missingDirectoryRetryInterval, watcherFactory);
      } catch (UnsupportedOperationException | IOException e) {
         throw new FileWatcherUnavailableException(
            "Unable to create a file watcher for the default filesystem. Handle FileWatcherUnavailableException to support platforms without a usable file watcher.",
            e
         );
      }
   }

   private static FileWatcher.Watcher createThreadWatcher(
      String threadName, Duration changeSettlingDelay, Duration missingDirectoryRetryInterval, FileWatcher.WatcherFactory watcherFactory
   ) throws IOException {
      return new FileWatcher.ThreadWatcher(watcherFactory.create(threadName, changeSettlingDelay, missingDirectoryRetryInterval));
   }

   private static Duration clampDurationToMillis(Duration duration, String name) {
      Objects.requireNonNull(duration, name);
      if (!duration.isNegative() && !duration.isZero()) {
         try {
            return Duration.ofMillis(Math.max(1L, duration.toMillis()));
         } catch (ArithmeticException e) {
            return Duration.ofMillis(Long.MAX_VALUE);
         }
      } else {
         return Duration.ofMillis(1L);
      }
   }

   public synchronized Runnable addCallback(Path path, Runnable callback) {
      Objects.requireNonNull(path, "path");
      Objects.requireNonNull(callback, "callback");
      return this.closed ? NO_OP : this.watcher.addCallback(path, callback);
   }

   public synchronized void start() {
      if (!this.closed && !this.started) {
         this.started = true;
         this.watcher.start();
      }
   }

   @Override
   public synchronized void close() {
      if (!this.closed) {
         this.closed = true;
         this.watcher.shutdown();
      }
   }

   private record ThreadWatcher(FileWatcherThread thread) implements FileWatcher.Watcher {
      private ThreadWatcher {
         Objects.requireNonNull(thread, "thread");
      }

      @Override
      public Runnable addCallback(Path path, Runnable callback) {
         return this.thread.addCallback(path, callback);
      }

      @Override
      public void start() {
         this.thread.start();
      }

      @Override
      public void shutdown() {
         this.thread.shutdown();
      }
   }

   interface Watcher {
      Runnable addCallback(Path var1, Runnable var2);

      void start();

      void shutdown();
   }

   @FunctionalInterface
   interface WatcherFactory {
      FileWatcherThread create(String var1, Duration var2, Duration var3) throws IOException;
   }
}
