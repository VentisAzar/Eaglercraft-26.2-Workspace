package net.mezzdev.config.file;

import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.AtomicFiles;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.AtomicMovePolicy;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.StagedFile;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.WriteOptions;
import org.jetbrains.annotations.Nullable;

public final class ConfigFileUtil {
   public static final int MAX_BACKUPS = 5;
   static final WriteOptions WRITE_OPTIONS = WriteOptions.DEFAULT.withAtomicMovePolicy(AtomicMovePolicy.ALLOW_NON_ATOMIC);

   private ConfigFileUtil() {
   }

   public static void writeUsingTempFile(Path path, List<? extends CharSequence> lines) throws IOException {
      writeUsingTempFileAndGetFingerprint(path, lines);
   }

   static String writeUsingTempFileAndGetFingerprint(Path path, List<? extends CharSequence> lines) throws IOException {
      return writeUsingTempFileAndGetFingerprint(path, lines, null);
   }

   static String writeUsingTempFileAndGetFingerprint(Path path, List<? extends CharSequence> lines, @Nullable String loadedFingerprint) throws IOException {
      byte[] bytes = serializeLines(lines);
      MessageDigest digest = ConfigFileReader.newFingerprintDigest();
      digest.update(bytes);
      String fingerprint = ConfigFileReader.finishFingerprint(digest);
      boolean unchanged;
      if (loadedFingerprint == null) {
         unchanged = hasSameContents(path, bytes);
      } else {
         unchanged = fingerprint.equals(loadedFingerprint);
      }

      if (unchanged) {
         return fingerprint;
      }

      AtomicFiles.write(path, bytes, WRITE_OPTIONS);
      return fingerprint;
   }

   static byte[] serializeLines(List<? extends CharSequence> lines) throws IOException {
      validateReadableContents(lines);
      ByteArrayOutputStream output = new ByteArrayOutputStream();

      try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8))) {
         for (CharSequence line : lines) {
            writer.append(line);
            writer.newLine();
         }
      }

      return output.toByteArray();
   }

   private static boolean hasSameContents(Path path, byte[] bytes) {
      try (InputStream input = Files.newInputStream(path)) {
         return Arrays.equals(bytes, input.readNBytes(bytes.length + 1));
      } catch (IOException ignored) {
         return false;
      }
   }

   public static void validateReadableContents(List<? extends CharSequence> lines) {
      if (lines.size() > 100000) {
         throw excessiveLineCount();
      }

      int lineSeparatorBytes = System.lineSeparator().getBytes(StandardCharsets.UTF_8).length;
      long totalLines = lines.size();
      long totalBytes = 0L;

      for (CharSequence line : lines) {
         totalLines += countEmbeddedLineSeparators(line);
         if (totalLines > 100000L) {
            throw excessiveLineCount();
         }

         totalBytes += line.toString().getBytes(StandardCharsets.UTF_8).length + lineSeparatorBytes;
         if (totalBytes > 4194304L) {
            throw new IllegalArgumentException("Serialized config file exceeds the maximum supported size of 4194304 bytes.");
         }
      }
   }

   private static long countEmbeddedLineSeparators(CharSequence line) {
      long count = 0L;

      for (int index = 0; index < line.length(); index++) {
         char character = line.charAt(index);
         if (character == '\r') {
            count++;
            if (index + 1 < line.length() && line.charAt(index + 1) == '\n') {
               index++;
            }
         } else if (character == '\n') {
            count++;
         }
      }

      return count;
   }

   private static IllegalArgumentException excessiveLineCount() {
      return new IllegalArgumentException("Serialized config file exceeds the maximum supported line count of 100000.");
   }

   public static void moveAtomicReplace(Path source, Path target) throws IOException {
      AtomicFiles.moveReplace(source, target, WRITE_OPTIONS.atomicMovePolicy(), WRITE_OPTIONS.retryTimeout());
   }

   public static Path backUpFile(Path path, int maxBackups) throws IOException {
      if (maxBackups < 1) {
         throw new IllegalArgumentException("maxBackups must be positive.");
      }

      Path newestBackup = getBackupPath(path, 1);
      if (Files.exists(newestBackup) && AtomicFiles.mismatch(path, newestBackup) == -1L) {
         return newestBackup;
      }

      try (StagedFile stagedBackup = AtomicFiles.stageCopy(path, newestBackup, WRITE_OPTIONS, StandardCopyOption.COPY_ATTRIBUTES)) {
         for (int index = maxBackups; index > 1; index--) {
            Path previous = getBackupPath(path, index - 1);
            if (Files.exists(previous)) {
               moveAtomicReplace(previous, getBackupPath(path, index));
            }
         }

         stagedBackup.commit();
         return newestBackup;
      }
   }

   public static Path backUpFile(Path path) throws IOException {
      return backUpFile(path, 5);
   }

   public static Path getBackupPath(Path path, int index) {
      return path.resolveSibling(path.getFileName() + ".bak." + index);
   }
}
