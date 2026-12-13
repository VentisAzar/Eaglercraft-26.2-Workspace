package net.mezzdev.config.modshade.net.mezzdev.filewatcher;

import java.io.IOException;
import java.nio.file.ClosedWatchServiceException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

final class FileWatcherThread extends Thread {
   private static final Logger LOGGER = LogManager.getLogger(FileWatcherThread.class);
   private static final Runnable NO_OP = () -> {};
   private static final Kind<?>[] WATCH_EVENT_KINDS = new Kind[]{
      StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.OVERFLOW
   };
   private final WatchService watchService;
   private final Map<Path, List<FileWatcherThread.CallbackRegistration>> callbacks;
   private final Set<Path> directoriesToWatch;
   private final Predicate<Path> isDirectory;
   private final FileWatcherThread.DirectoryRegistrar directoryRegistrar;
   private final LongSupplier currentTimeMillis;
   private final FileWatcherThread.CallbackExecutor callbackExecutor;
   private final FileWatcherThread.FileAttributesReader fileAttributesReader;
   private final long changeSettlingDelayMillis;
   private final long missingDirectoryRetryIntervalMillis;
   private final Map<WatchKey, Path> watchedDirectories = new HashMap<>();
   private final Set<Path> changedPaths = new HashSet<>();
   private final Map<Path, FileWatcherThread.FileSnapshot> lastKnownSnapshots = new HashMap<>();
   private long nextMissingDirectoryRetryTime;
   private boolean shutdown;

   FileWatcherThread(String name, Duration changeSettlingDelay, Duration missingDirectoryRetryInterval) throws IOException {
      this(
         name,
         changeSettlingDelay,
         missingDirectoryRetryInterval,
         FileSystems.getDefault().newWatchService(),
         x$0 -> Files.isDirectory(x$0),
         FileWatcherThread::registerDirectory,
         System::currentTimeMillis,
         FileWatcherThread.ThreadedCallbackExecutor.INSTANCE
      );
   }

   FileWatcherThread(
      String name,
      Duration changeSettlingDelay,
      Duration missingDirectoryRetryInterval,
      WatchService watchService,
      Predicate<Path> isDirectory,
      FileWatcherThread.DirectoryRegistrar directoryRegistrar,
      LongSupplier currentTimeMillis,
      FileWatcherThread.CallbackExecutor callbackExecutor
   ) {
      this(
         name,
         changeSettlingDelay,
         missingDirectoryRetryInterval,
         watchService,
         isDirectory,
         directoryRegistrar,
         currentTimeMillis,
         callbackExecutor,
         FileWatcherThread::readAttributes
      );
   }

   FileWatcherThread(
      String name,
      Duration changeSettlingDelay,
      Duration missingDirectoryRetryInterval,
      WatchService watchService,
      Predicate<Path> isDirectory,
      FileWatcherThread.DirectoryRegistrar directoryRegistrar,
      LongSupplier currentTimeMillis,
      FileWatcherThread.CallbackExecutor callbackExecutor,
      FileWatcherThread.FileAttributesReader fileAttributesReader
   ) {
      super(Objects.requireNonNull(name, "name"));
      this.setDaemon(true);
      this.callbacks = new HashMap<>();
      this.directoriesToWatch = new HashSet<>();
      this.watchService = Objects.requireNonNull(watchService, "watchService");
      this.isDirectory = Objects.requireNonNull(isDirectory, "isDirectory");
      this.directoryRegistrar = Objects.requireNonNull(directoryRegistrar, "directoryRegistrar");
      this.currentTimeMillis = Objects.requireNonNull(currentTimeMillis, "currentTimeMillis");
      this.callbackExecutor = Objects.requireNonNull(callbackExecutor, "callbackExecutor");
      this.fileAttributesReader = Objects.requireNonNull(fileAttributesReader, "fileAttributesReader");
      this.changeSettlingDelayMillis = clampToMillis(changeSettlingDelay, "changeSettlingDelay");
      this.missingDirectoryRetryIntervalMillis = clampToMillis(missingDirectoryRetryInterval, "missingDirectoryRetryInterval");
      this.nextMissingDirectoryRetryTime = currentTimeMillis.getAsLong();
   }

   private static WatchKey registerDirectory(Path directory, WatchService watchService) throws IOException {
      return directory.register(watchService, WATCH_EVENT_KINDS);
   }

   private static BasicFileAttributes readAttributes(Path path) throws IOException {
      return Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
   }

   private static long clampToMillis(Duration duration, String name) {
      Objects.requireNonNull(duration, name);
      if (!duration.isNegative() && !duration.isZero()) {
         try {
            return Math.max(1L, duration.toMillis());
         } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
         }
      } else {
         return 1L;
      }
   }

   private static long saturatingAdd(long value, long positiveIncrement) {
      long result = value + positiveIncrement;
      return result < value ? Long.MAX_VALUE : result;
   }

   synchronized Runnable addCallback(Path path, Runnable callback) {
      Path absolutePath = Objects.requireNonNull(path, "path").toAbsolutePath().normalize();
      Path directory = absolutePath.getParent();
      if (directory == null) {
         throw new IllegalArgumentException("Watched path must have a parent directory: " + path);
      }

      FileWatcherThread.CallbackRegistration registration = new FileWatcherThread.CallbackRegistration(Objects.requireNonNull(callback, "callback"));
      if (this.shutdown) {
         return NO_OP;
      }

      List<FileWatcherThread.CallbackRegistration> pathCallbacks = this.callbacks.computeIfAbsent(absolutePath, ignored -> {
         this.rememberSnapshot(absolutePath);
         return new ArrayList<>();
      });
      pathCallbacks.add(registration);
      if (this.directoriesToWatch.add(directory)) {
         this.nextMissingDirectoryRetryTime = this.currentTimeMillis.getAsLong();
      }

      AtomicBoolean unsubscribed = new AtomicBoolean();
      return () -> {
         if (unsubscribed.compareAndSet(false, true)) {
            this.removeCallback(absolutePath, registration);
         }
      };
   }

   private synchronized void removeCallback(Path path, FileWatcherThread.CallbackRegistration registration) {
      List<FileWatcherThread.CallbackRegistration> pathCallbacks = this.callbacks.get(path);
      if (pathCallbacks != null && pathCallbacks.removeIf(pathCallback -> pathCallback == registration)) {
         if (pathCallbacks.isEmpty()) {
            this.callbacks.remove(path);
            this.changedPaths.remove(path);
            this.lastKnownSnapshots.remove(path);
            Path directory = Objects.requireNonNull(path.getParent());
            boolean directoryStillUsed = this.callbacks.keySet().stream().anyMatch(callbackPath -> directory.equals(callbackPath.getParent()));
            if (!directoryStillUsed) {
               this.directoriesToWatch.remove(directory);
               this.watchedDirectories.entrySet().removeIf(entry -> {
                  if (directory.equals(entry.getValue())) {
                     entry.getKey().cancel();
                     return true;
                  } else {
                     return false;
                  }
               });
            }
         }
      }
   }

   @Override
   public void run() {
      try (this.watchService) {
         while (!Thread.currentThread().isInterrupted()) {
            this.runIteration();
         }
      } catch (InterruptedException ignored) {
         LOGGER.info("FileWatcher was interrupted, stopping.");
         Thread.currentThread().interrupt();
      } catch (ClosedWatchServiceException ignored) {
         LOGGER.info("FileWatcher was closed, stopping.");
      } catch (IOException e) {
         LOGGER.error("FileWatcher encountered an unhandled IOException, stopping.", e);
      } finally {
         synchronized (this) {
            this.shutdown = true;
            this.clearRegistrations();
         }
      }
   }

   synchronized void shutdown() {
      if (!this.shutdown) {
         this.shutdown = true;
         this.clearRegistrations();
         this.interrupt();

         try {
            this.watchService.close();
         } catch (IOException e) {
            LOGGER.debug("Failed to close FileWatcher watch service.", e);
         }
      }
   }

   private void clearRegistrations() {
      this.callbacks.clear();
      this.directoriesToWatch.clear();
      this.changedPaths.clear();
      this.lastKnownSnapshots.clear();
      this.watchedDirectories.keySet().forEach(WatchKey::cancel);
      this.watchedDirectories.clear();
   }

   void runIteration() throws InterruptedException {
      long time = this.currentTimeMillis.getAsLong();
      if (time >= this.nextMissingDirectoryRetryTime) {
         this.nextMissingDirectoryRetryTime = saturatingAdd(time, this.missingDirectoryRetryIntervalMillis);
         this.watchDirectories();
      }

      WatchKey watchKey = this.watchService.poll(this.changeSettlingDelayMillis, TimeUnit.MILLISECONDS);
      if (watchKey != null) {
         this.pollWatchKey(watchKey);
      } else {
         this.notifyChanges();
      }
   }

   private synchronized void pollWatchKey(WatchKey watchKey) throws InterruptedException {
      Path watchedDirectory = this.watchedDirectories.get(watchKey);
      if (watchedDirectory != null) {
         List<WatchEvent<?>> events = watchKey.pollEvents();
         boolean shouldCheckDirectoriesAfterEvents = false;

         for (WatchEvent<?> event : events) {
            if (Thread.currentThread().isInterrupted()) {
               throw new InterruptedException();
            }

            if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
               this.checkWatchedFilesInDirectoryForChanges(watchedDirectory);
               shouldCheckDirectoriesAfterEvents = true;
               break;
            }

            if (event.context() instanceof Path eventPath) {
               shouldCheckDirectoriesAfterEvents = true;
               Path fullPath = watchedDirectory.resolve(eventPath).toAbsolutePath().normalize();
               if (this.callbacks.containsKey(fullPath)) {
                  this.changedPaths.add(fullPath);
                  this.rememberSnapshot(fullPath);
               }
            }
         }

         if (!watchKey.reset()) {
            LOGGER.info("Failed to re-watch directory {}. It may have been deleted.", watchedDirectory);
            this.watchedDirectories.remove(watchKey);
         }

         if (shouldCheckDirectoriesAfterEvents) {
            this.nextMissingDirectoryRetryTime = this.currentTimeMillis.getAsLong();
         }
      }
   }

   private void checkWatchedFilesInDirectoryForChanges(Path watchedDirectory) {
      for (Path path : this.callbacks.keySet()) {
         if (path.getParent().equals(watchedDirectory) && this.rememberSnapshot(path)) {
            this.changedPaths.add(path);
         }
      }
   }

   private boolean rememberSnapshot(Path path) {
      FileWatcherThread.FileSnapshot previousSnapshot = this.lastKnownSnapshots.get(path);

      FileWatcherThread.FileSnapshot currentSnapshot;
      try {
         currentSnapshot = FileWatcherThread.FileSnapshot.read(path, this.fileAttributesReader);
      } catch (IOException e) {
         LOGGER.debug("Unable to read file metadata for {}, treating it as changed.", path, e);
         this.lastKnownSnapshots.remove(path);
         return true;
      }

      this.lastKnownSnapshots.put(path, currentSnapshot);
      return !currentSnapshot.equals(previousSnapshot);
   }

   private synchronized void notifyChanges() {
      if (!this.changedPaths.isEmpty()) {
         LOGGER.debug("Detected changes in files:\n{}", this.changedPaths.stream().map(Path::toString).collect(Collectors.joining("\n")));
         List<Runnable> runnables = this.changedPaths
            .stream()
            .map(this.callbacks::get)
            .filter(Objects::nonNull)
            .flatMap(Collection::stream)
            .map(FileWatcherThread.CallbackRegistration::callback)
            .toList();
         this.changedPaths.clear();
         this.callbackExecutor.execute(runnables);
      }
   }

   private synchronized void watchDirectories() {
      for (Path directory : this.directoriesToWatch) {
         if (Thread.currentThread().isInterrupted()) {
            return;
         }

         if (!this.isWatched(directory) && this.isDirectory.test(directory) && this.watchDirectory(directory)) {
            this.checkWatchedFilesInDirectoryForChanges(directory);
         }
      }
   }

   private boolean isWatched(Path directory) {
      return this.watchedDirectories.containsValue(directory);
   }

   private boolean watchDirectory(Path directory) {
      try {
         WatchKey key = this.directoryRegistrar.register(directory, this.watchService);
         this.watchedDirectories.put(key, directory);
         return true;
      } catch (IOException e) {
         LOGGER.error("Failed to watch directory: {}", directory, e);
         return false;
      }
   }

   @FunctionalInterface
   interface CallbackExecutor {
      void execute(List<Runnable> var1);
   }

   private record CallbackRegistration(Runnable callback) {
      private CallbackRegistration {
         Objects.requireNonNull(callback, "callback");
      }
   }

   private static class CallbackRunner extends Thread {
      private final List<Runnable> runnables;

      CallbackRunner(List<Runnable> runnables) {
         super("FileWatcher Callback Runner");
         this.setDaemon(false);
         this.runnables = List.copyOf(runnables);
      }

      @Override
      public void run() {
         this.runnables.forEach(runnable -> {
            try {
               runnable.run();
            } catch (RuntimeException e) {
               FileWatcherThread.LOGGER.error("FileWatcher callback failed.", e);
            }
         });
      }
   }

   @FunctionalInterface
   interface DirectoryRegistrar {
      WatchKey register(Path var1, WatchService var2) throws IOException;
   }

   @FunctionalInterface
   interface FileAttributesReader {
      BasicFileAttributes read(Path var1) throws IOException;
   }

   private record FileSnapshot(
      boolean exists,
      boolean regularFile,
      boolean directory,
      boolean symbolicLink,
      long size,
      FileTime lastModifiedTime,
      FileTime creationTime,
      @Nullable Object fileKey
   ) {
      private static final FileTime MISSING_FILE_TIME = FileTime.fromMillis(0L);
      private static final FileWatcherThread.FileSnapshot MISSING = new FileWatcherThread.FileSnapshot(
         false, false, false, false, -1L, MISSING_FILE_TIME, MISSING_FILE_TIME, null
      );

      private static FileWatcherThread.FileSnapshot read(Path path, FileWatcherThread.FileAttributesReader fileAttributesReader) throws IOException {
         try {
            BasicFileAttributes attributes = fileAttributesReader.read(path);
            return new FileWatcherThread.FileSnapshot(
               true,
               attributes.isRegularFile(),
               attributes.isDirectory(),
               attributes.isSymbolicLink(),
               attributes.size(),
               attributes.lastModifiedTime(),
               attributes.creationTime(),
               attributes.fileKey()
            );
         } catch (NoSuchFileException e) {
            return MISSING;
         }
      }
   }

   private enum ThreadedCallbackExecutor implements FileWatcherThread.CallbackExecutor {
      INSTANCE;

      @Override
      public void execute(List<Runnable> runnables) {
         Thread runThread = new FileWatcherThread.CallbackRunner(runnables);
         runThread.start();
      }
   }
}
