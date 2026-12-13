package net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.AtomicMovePolicy;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.ParentDirectoryPolicy;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.WriteOptions;

public final class FileIo {
   private static final long INITIAL_RETRY_DELAY_NANOS = TimeUnit.MILLISECONDS.toNanos(50L);
   private static final long MAX_RETRY_DELAY_NANOS = TimeUnit.MILLISECONDS.toNanos(800L);

   private FileIo() {
   }

   public static void moveReplace(Path source, Path target, AtomicMovePolicy policy, Duration retryTimeout) throws IOException {
      Objects.requireNonNull(policy, "policy");

      try {
         retry(source, retryTimeout, () -> Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING));
      } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException unsupported) {
         if (policy == AtomicMovePolicy.REQUIRE_ATOMIC) {
            throw unsupported;
         }

         try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
         } catch (IOException failure) {
            failure.addSuppressed(unsupported);
            throw failure;
         }
      }

      Path sourceParent = source.toAbsolutePath().getParent();
      Path targetParent = target.toAbsolutePath().getParent();
      if (targetParent != null) {
         forceDirectory(targetParent);
      }

      if (sourceParent != null && !sourceParent.equals(targetParent)) {
         forceDirectory(sourceParent);
      }
   }

   public static boolean deleteIfExists(Path path, Duration retryTimeout) throws IOException {
      return retry(path, retryTimeout, () -> Files.deleteIfExists(path));
   }

   public static boolean deleteStagedFile(Path path, Duration retryTimeout) throws IOException {
      return retry(path, retryTimeout, () -> {
         try (Closeable ignored = FilePermissions.allowDelete(path)) {
            return Files.deleteIfExists(path);
         } catch (NoSuchFileException missing) {
            return false;
         }
      });
   }

   public static void write(Path temporaryFile, byte[] bytes) throws IOException {
      write(temporaryFile, bytes, WriteOptions.DEFAULT.retryTimeout());
   }

   public static void write(Path temporaryFile, byte[] bytes, Duration timeout) throws IOException {
      retry(temporaryFile, timeout, () -> {
         try (FileChannel channel = FileChannel.open(temporaryFile, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);

            while (buffer.hasRemaining()) {
               channel.write(buffer);
            }

            channel.force(true);
         }

         return temporaryFile;
      });
   }

   public static void copy(Path source, Path temporaryFile, Duration timeout) throws IOException {
      copy(source, temporaryFile, timeout, false);
   }

   public static void copy(Path source, Path temporaryFile, Duration timeout, boolean copyAttributes) throws IOException {
      if (copyAttributes) {
         retry(temporaryFile, timeout, () -> {
            try (Closeable ignored = FilePermissions.allowDelete(temporaryFile)) {
               Files.copy(source, temporaryFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
               FilePermissions.forceCopiedFile(temporaryFile, timeout);
            }

            return temporaryFile;
         });
      } else {
         retry(temporaryFile, timeout, () -> {
            try (
               InputStream input = Files.newInputStream(source);
               FileChannel channel = FileChannel.open(temporaryFile, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
            ) {
               input.transferTo(Channels.newOutputStream(channel));
               channel.force(true);
            }

            return temporaryFile;
         });
      }
   }

   public static void force(Path path, Duration timeout) throws IOException {
      retry(path, timeout, () -> {
         try (FileChannel channel = FileChannel.open(path, StandardOpenOption.WRITE)) {
            channel.force(true);
         }

         return path;
      });
   }

   public static void prepareParent(Path directory, WriteOptions options) throws IOException {
      if (options.parentDirectoryPolicy() != ParentDirectoryPolicy.REQUIRE_EXISTING) {
         ArrayList<Path> missing = new ArrayList<>();

         for (Path path = directory; path != null && Files.notExists(path); path = path.getParent()) {
            missing.add(path);
         }

         retry(directory, options.retryTimeout(), () -> Files.createDirectories(directory));

         for (Path path : missing) {
            Path parent = path.getParent();
            if (parent != null) {
               forceDirectory(parent);
            }
         }
      }
   }

   private static void forceDirectory(Path directory) {
      if (directory.getFileSystem() == FileSystems.getDefault() && !FileSystems.getDefault().getSeparator().equals("\\")) {
         try (FileChannel channel = FileChannel.open(directory, StandardOpenOption.READ)) {
            channel.force(true);
         } catch (IOException | UnsupportedOperationException | SecurityException var6) {
         }
      }
   }

   public static void cleanup(Path path, Throwable failure, Duration timeout) {
      try {
         deleteStagedFile(path, timeout);
      } catch (IOException | RuntimeException | Error cleanupFailure) {
         failure.addSuppressed(cleanupFailure);
      }
   }

   public static <T> T retry(Path path, Duration timeout, FileIo.IoOperation<T> operation) throws IOException {
      long budget = retryNanos(timeout);
      long started = System.nanoTime();
      long delay = INITIAL_RETRY_DELAY_NANOS;

      while (true) {
         try {
            return operation.run();
         } catch (FileSystemException failure) {
            long remaining = budget - (System.nanoTime() - started);
            if (remaining <= 0L || !isRetryableFailure(path, failure)) {
               throw failure;
            }

            try {
               TimeUnit.NANOSECONDS.sleep(Math.min(delay, remaining));
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               InterruptedIOException aborted = new InterruptedIOException("Interrupted while accessing " + path);
               aborted.initCause(interrupted);
               aborted.addSuppressed(failure);
               throw aborted;
            }

            delay = Math.min(delay * 2L, MAX_RETRY_DELAY_NANOS);
         }
      }
   }

   public static long retryNanos(Duration timeout) {
      Objects.requireNonNull(timeout, "retryTimeout");
      if (timeout.isNegative()) {
         throw new IllegalArgumentException("Retry timeout must not be negative");
      }

      try {
         return timeout.toNanos();
      } catch (ArithmeticException tooLarge) {
         throw new IllegalArgumentException("Retry timeout must fit in nanoseconds", tooLarge);
      }
   }

   private static boolean isRetryableFailure(Path path, FileSystemException failure) {
      return FileSystems.getDefault().getSeparator().equals("\\")
         && path.getFileSystem() == FileSystems.getDefault()
         && (failure instanceof AccessDeniedException || failure.getClass() == FileSystemException.class);
   }

   @FunctionalInterface
   public interface IoOperation<T> {
      T run() throws IOException;
   }
}
