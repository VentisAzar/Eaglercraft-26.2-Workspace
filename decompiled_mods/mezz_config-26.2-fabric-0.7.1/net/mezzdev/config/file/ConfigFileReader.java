package net.mezzdev.config.file;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

public final class ConfigFileReader {
   public static final int MAX_FILE_BYTES = 4194304;
   public static final int MAX_FILE_LINES = 100000;

   private ConfigFileReader() {
   }

   public static ConfigFileReader.Contents read(Path path) throws IOException, ConfigFileReader.MalformedFileException {
      BasicFileAttributes attributes = Files.readAttributes(path, BasicFileAttributes.class);
      if (attributes.size() > 4194304L) {
         throw new ConfigFileReader.MalformedFileException(
            "file exceeds the maximum supported size of %s bytes (actual size: %s)".formatted(4194304, attributes.size()),
            "size:%s;modified:%s".formatted(attributes.size(), attributes.lastModifiedTime().toMillis())
         );
      }

      byte[] bytes;
      try (InputStream input = Files.newInputStream(path)) {
         bytes = input.readNBytes(4194305);
      }

      String fingerprint = hash(bytes);
      if (bytes.length > 4194304) {
         throw new ConfigFileReader.MalformedFileException("file grew beyond the maximum supported size of 4194304 bytes while it was read", fingerprint);
      }

      String decoded;
      try {
         decoded = StandardCharsets.UTF_8
            .newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes))
            .toString();
      } catch (CharacterCodingException e) {
         throw new ConfigFileReader.MalformedFileException("file is not valid UTF-8", fingerprint);
      }

      List<String> lines = decoded.lines().limit(100001L).toList();
      if (lines.size() > 100000) {
         throw new ConfigFileReader.MalformedFileException("file exceeds the maximum supported line count of 100000", fingerprint);
      } else {
         return new ConfigFileReader.Contents(lines, fingerprint);
      }
   }

   private static String hash(byte[] bytes) {
      MessageDigest digest = newFingerprintDigest();
      digest.update(bytes);
      return finishFingerprint(digest);
   }

   static MessageDigest newFingerprintDigest() {
      try {
         return MessageDigest.getInstance("SHA-256");
      } catch (NoSuchAlgorithmException e) {
         throw new IllegalStateException("SHA-256 is not available.", e);
      }
   }

   static String finishFingerprint(MessageDigest digest) {
      return HexFormat.of().formatHex(digest.digest());
   }

   public record Contents(List<String> lines, String fingerprint) {
      public Contents {
         lines = List.copyOf(lines);
      }
   }

   public static final class MalformedFileException extends Exception {
      private final String fingerprint;

      private MalformedFileException(String message, String fingerprint) {
         super(message);
         this.fingerprint = fingerprint;
      }

      public String fingerprint() {
         return this.fingerprint;
      }
   }
}
