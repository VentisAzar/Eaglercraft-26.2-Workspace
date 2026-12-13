package net.mezzdev.config.file;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.AtomicFiles;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.StagedFile;
import org.jetbrains.annotations.Nullable;

public final class ConfigFileTransaction {
   private ConfigFileTransaction() {
   }

   public static void write(Map<Path, ? extends List<? extends CharSequence>> outputs, Set<Path> requiredAbsentTargets) throws IOException {
      Deque<ConfigFileTransaction.PreparedFile> stagedFiles = new ArrayDeque<>();
      List<ConfigFileTransaction.PreparedFile> committedFiles = new ArrayList<>();
      Set<Path> normalizedTargets = new HashSet<>();
      Set<Path> normalizedRequiredAbsentTargets = new HashSet<>();

      for (Path path : requiredAbsentTargets) {
         normalizedRequiredAbsentTargets.add(normalize(path));
      }

      try {
         for (Entry<Path, ? extends List<? extends CharSequence>> entry : outputs.entrySet()) {
            Path target = normalize(entry.getKey());
            if (!normalizedTargets.add(target)) {
               throw new IllegalArgumentException("A file transaction cannot write the same target more than once: " + target);
            }

            boolean requiredAbsent = normalizedRequiredAbsentTargets.contains(target);
            ConfigFileTransaction.PreparedFile stagedFile = stage(target, (List<? extends CharSequence>)entry.getValue(), requiredAbsent);
            if (stagedFile != null) {
               stagedFiles.add(stagedFile);
            }
         }

         while (!stagedFiles.isEmpty()) {
            ConfigFileTransaction.PreparedFile stagedFile = stagedFiles.getFirst();
            stagedFile.commit();
            committedFiles.add(stagedFile);
            stagedFiles.removeFirst();
         }
      } catch (IOException | RuntimeException | Error failure) {
         rollback(committedFiles, failure);
         throw failure;
      } finally {
         for (ConfigFileTransaction.PreparedFile stagedFile : stagedFiles) {
            stagedFile.cleanup();
         }
      }

      for (ConfigFileTransaction.PreparedFile committedFile : committedFiles) {
         committedFile.cleanup();
      }
   }

   @Nullable
   private static ConfigFileTransaction.PreparedFile stage(Path target, List<? extends CharSequence> contents, boolean requiredAbsent) throws IOException {
      byte[] bytes = ConfigFileUtil.serializeLines(contents);
      if (requiredAbsent && Files.exists(target)) {
         throw new FileAlreadyExistsException(target.toString());
      }

      StagedFile stagedOutput = AtomicFiles.stage(target, bytes, ConfigFileUtil.WRITE_OPTIONS);
      StagedFile rollbackFile = null;

      try {
         if (!requiredAbsent && stagedOutput.isUnchanged()) {
            stagedOutput.close();
            return null;
         }

         if (Files.exists(target)) {
            rollbackFile = AtomicFiles.snapshot(target, ConfigFileUtil.WRITE_OPTIONS);
         }

         return new ConfigFileTransaction.PreparedFile(target, stagedOutput, rollbackFile, requiredAbsent);
      } catch (IOException | RuntimeException | Error failure) {
         try {
            stagedOutput.close();
         } catch (IOException cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
         }

         if (rollbackFile != null) {
            try {
               rollbackFile.close();
            } catch (IOException cleanupFailure) {
               failure.addSuppressed(cleanupFailure);
            }
         }

         throw failure;
      }
   }

   private static Path normalize(Path path) {
      return path.toAbsolutePath().normalize();
   }

   private static void rollback(List<ConfigFileTransaction.PreparedFile> committedFiles, Throwable failure) {
      for (int index = committedFiles.size() - 1; index >= 0; index--) {
         try {
            committedFiles.get(index).rollback();
         } catch (IOException | RuntimeException | Error rollbackFailure) {
            failure.addSuppressed(rollbackFailure);
         }
      }
   }

   private static void closeQuietly(@Nullable StagedFile stagedFile) {
      if (stagedFile != null) {
         try {
            stagedFile.close();
         } catch (IOException var2) {
         }
      }
   }

   private record PreparedFile(Path target, StagedFile stagedOutput, @Nullable StagedFile rollbackFile, boolean requiredAbsent) {
      private void commit() throws IOException {
         if (this.requiredAbsent && Files.exists(this.target)) {
            throw new FileAlreadyExistsException(this.target.toString());
         }

         this.stagedOutput.commit();
      }

      private void rollback() throws IOException {
         if (this.rollbackFile != null) {
            this.rollbackFile.commit();
         } else {
            AtomicFiles.deleteIfExists(this.target);
         }
      }

      private void cleanup() {
         ConfigFileTransaction.closeQuietly(this.stagedOutput);
         ConfigFileTransaction.closeQuietly(this.rollbackFile);
      }
   }
}
