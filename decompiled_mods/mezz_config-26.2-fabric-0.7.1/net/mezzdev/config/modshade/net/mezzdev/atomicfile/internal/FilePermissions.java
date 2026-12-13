package net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal;

import java.io.Closeable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.PermissionPolicy;

@FunctionalInterface
public interface FilePermissions {
   static Closeable allowDelete(Path path) throws IOException {
      DosFileAttributeView dos = Files.getFileAttributeView(path, DosFileAttributeView.class);

      boolean readOnly;
      try {
         readOnly = dos != null && dos.readAttributes().isReadOnly();
      } catch (NoSuchFileException missing) {
         return () -> {};
      }

      if (readOnly) {
         dos.setReadOnly(false);
         return () -> {
            try {
               dos.setReadOnly(true);
            } catch (NoSuchFileException var2x) {
            }
         };
      } else {
         return () -> {};
      }
   }

   static void forceCopiedFile(Path path, Duration timeout) throws IOException {
      try (Closeable ignored = allowWrite(path)) {
         FileIo.force(path, timeout);
      }
   }

   private static Closeable allowWrite(Path path) throws IOException {
      PosixFileAttributeView posix = Files.getFileAttributeView(path, PosixFileAttributeView.class);
      if (posix != null) {
         Set<PosixFilePermission> original = Set.copyOf(posix.readAttributes().permissions());
         if (!original.contains(PosixFilePermission.OWNER_WRITE)) {
            Set<PosixFilePermission> writable = new HashSet<>(original);
            writable.add(PosixFilePermission.OWNER_WRITE);
            posix.setPermissions(writable);
            return () -> posix.setPermissions(original);
         }
      } else {
         DosFileAttributeView dos = Files.getFileAttributeView(path, DosFileAttributeView.class);
         if (dos != null && dos.readAttributes().isReadOnly()) {
            dos.setReadOnly(false);
            return () -> dos.setReadOnly(true);
         }
      }

      return () -> {};
   }

   void apply(Path var1) throws IOException;

   static FilePermissions capture(Path target, PermissionPolicy policy, Duration timeout) throws IOException {
      if (policy == PermissionPolicy.USE_STAGING_PERMISSIONS) {
         return staging -> {};
      }

      BasicFileAttributes attributes;
      try {
         attributes = FileIo.retry(target, timeout, () -> Files.readAttributes(target, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS));
      } catch (NoSuchFileException missing) {
         return staging -> {};
      }

      if (!attributes.isRegularFile()) {
         throw new IOException("Cannot preserve permissions of a non-regular target: " + target);
      } else if (policy == PermissionPolicy.PRESERVE_POSIX_PERMISSIONS) {
         Set<PosixFilePermission> permissions = FileIo.retry(
            target, timeout, () -> Set.copyOf(view(target, PosixFileAttributeView.class).readAttributes().permissions())
         );
         return staging -> FileIo.retry(staging, timeout, () -> {
            view(staging, PosixFileAttributeView.class).setPermissions(permissions);
            return staging;
         });
      } else {
         List<AclEntry> acl = FileIo.retry(target, timeout, () -> List.copyOf(view(target, AclFileAttributeView.class).getAcl()));
         return staging -> FileIo.retry(staging, timeout, () -> {
            view(staging, AclFileAttributeView.class).setAcl(acl);
            return staging;
         });
      }
   }

   private static <V extends FileAttributeView> V view(Path path, Class<V> type) throws IOException {
      V view = Files.getFileAttributeView(path, type, LinkOption.NOFOLLOW_LINKS);
      if (view == null) {
         throw new IOException("Filesystem does not support " + type.getSimpleName() + ": " + path);
      } else {
         return view;
      }
   }
}
