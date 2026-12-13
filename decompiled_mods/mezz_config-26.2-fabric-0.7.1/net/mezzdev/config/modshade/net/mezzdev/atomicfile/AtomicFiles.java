package net.mezzdev.config.modshade.net.mezzdev.atomicfile;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Objects;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal.FileIo;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal.FilePermissions;

public final class AtomicFiles {
   private AtomicFiles() {
   }

   public static void write(Path target, byte[] bytes) throws IOException {
      write(target, bytes, WriteOptions.DEFAULT);
   }

   public static void write(Path target, byte[] bytes, WriteOptions options) throws IOException {
      Objects.requireNonNull(bytes, "bytes");
      writeForced(target, temporaryFile -> FileIo.write(temporaryFile, bytes, options.retryTimeout()), options);
   }

   public static void write(Path target, FileContentWriter writer) throws IOException {
      write(target, writer, WriteOptions.DEFAULT);
   }

   public static void write(Path target, FileContentWriter writer, WriteOptions options) throws IOException {
      Objects.requireNonNull(writer, "writer");
      writeForced(target, temporaryFile -> {
         writer.write(temporaryFile);
         FileIo.force(temporaryFile, options.retryTimeout());
      }, options);
   }

   private static void writeForced(Path target, FileContentWriter writer, WriteOptions options) throws IOException {
      try (StagedFile staged = stageForced(target, writer, options)) {
         staged.commit();
      }
   }

   private static StagedFile stageForced(Path target, FileContentWriter writer, WriteOptions options) throws IOException {
      Objects.requireNonNull(options, "options");
      Path absoluteTarget = absoluteTarget(target);
      Path parent = absoluteTarget.getParent();
      FilePermissions permissions = FilePermissions.capture(absoluteTarget, options.permissionPolicy(), options.retryTimeout());
      FileIo.prepareParent(parent, options);
      Path temporaryFile = FileIo.retry(parent, options.retryTimeout(), () -> Files.createTempFile(parent, ".atomic-file-", ".tmp"));

      try {
         writer.write(temporaryFile);
         permissions.apply(temporaryFile);
         return new StagedFile(temporaryFile, absoluteTarget, options);
      } catch (IOException | RuntimeException | Error failure) {
         FileIo.cleanup(temporaryFile, failure, options.retryTimeout());
         throw failure;
      }
   }

   private static Path absoluteTarget(Path target) {
      Path absoluteTarget = target.toAbsolutePath();
      if (absoluteTarget.getParent() == null) {
         throw new IllegalArgumentException("Target must have a parent directory: " + target);
      } else {
         return absoluteTarget;
      }
   }

   public static void copy(Path source, Path target) throws IOException {
      copy(source, target, WriteOptions.DEFAULT);
   }

   public static void copy(Path source, Path target, WriteOptions options) throws IOException {
      Objects.requireNonNull(source, "source");
      writeForced(target, temporaryFile -> FileIo.copy(source, temporaryFile, options.retryTimeout()), options);
   }

   public static StagedFile stage(Path target, byte[] bytes) throws IOException {
      return stage(target, bytes, WriteOptions.DEFAULT);
   }

   public static StagedFile stage(Path target, byte[] bytes, WriteOptions options) throws IOException {
      Objects.requireNonNull(bytes, "bytes");
      return stageForced(target, temporaryFile -> FileIo.write(temporaryFile, bytes, options.retryTimeout()), options);
   }

   public static StagedFile stageCopy(Path source, Path target) throws IOException {
      return stageCopy(source, target, WriteOptions.DEFAULT);
   }

   public static StagedFile stageCopy(Path source, Path target, WriteOptions options, CopyOption... copyOptions) throws IOException {
      Objects.requireNonNull(source, "source");
      Objects.requireNonNull(copyOptions, "copyOptions");

      for (CopyOption option : copyOptions) {
         Objects.requireNonNull(option, "copyOption");
         if (option != StandardCopyOption.COPY_ATTRIBUTES) {
            throw new IllegalArgumentException("Unsupported staging copy option: " + option);
         }
      }

      boolean copyAttributes = copyOptions.length != 0;
      return stageForced(target, temporaryFile -> FileIo.copy(source, temporaryFile, options.retryTimeout(), copyAttributes), options);
   }

   public static StagedFile snapshot(Path target) throws IOException {
      return snapshot(target, WriteOptions.DEFAULT);
   }

   public static StagedFile snapshot(Path target, WriteOptions options) throws IOException {
      return stageCopy(target, target, options, StandardCopyOption.COPY_ATTRIBUTES);
   }

   public static void moveReplace(Path source, Path target) throws IOException {
      moveReplace(source, target, WriteOptions.DEFAULT.atomicMovePolicy(), WriteOptions.DEFAULT.retryTimeout());
   }

   public static void moveReplace(Path source, Path target, AtomicMovePolicy policy, Duration retryTimeout) throws IOException {
      FileIo.moveReplace(Objects.requireNonNull(source, "source"), Objects.requireNonNull(target, "target"), policy, retryTimeout);
   }

   public static boolean deleteIfExists(Path path) throws IOException {
      return deleteIfExists(path, WriteOptions.DEFAULT.retryTimeout());
   }

   public static boolean deleteIfExists(Path path, Duration retryTimeout) throws IOException {
      return FileIo.deleteIfExists(Objects.requireNonNull(path, "path"), retryTimeout);
   }

   public static long mismatch(Path first, Path second) throws IOException {
      return mismatch(first, second, WriteOptions.DEFAULT.retryTimeout());
   }

   public static long mismatch(Path first, Path second, Duration retryTimeout) throws IOException {
      Objects.requireNonNull(first, "first");
      Objects.requireNonNull(second, "second");
      return FileIo.retry(first, retryTimeout, () -> Files.mismatch(first, second));
   }
}
