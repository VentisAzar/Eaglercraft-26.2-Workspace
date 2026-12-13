package net.mezzdev.config.modshade.net.mezzdev.atomicfile;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import net.mezzdev.config.modshade.net.mezzdev.atomicfile.internal.FileIo;

public final class StagedFile implements AutoCloseable {
   private final Path path;
   private final Path target;
   private final WriteOptions options;
   private boolean closed;

   StagedFile(Path path, Path target, WriteOptions options) {
      this.path = path;
      this.target = target;
      this.options = options;
   }

   public Path path() {
      return this.path;
   }

   public boolean isUnchanged() throws IOException {
      this.ensureOpen();

      try {
         return AtomicFiles.mismatch(this.path, this.target, this.options.retryTimeout()) == -1L;
      } catch (NoSuchFileException missing) {
         return false;
      }
   }

   public void commit() throws IOException {
      this.ensureOpen();
      FileIo.moveReplace(this.path, this.target, this.options.atomicMovePolicy(), this.options.retryTimeout());
      this.closed = true;
   }

   @Override
   public void close() throws IOException {
      if (!this.closed) {
         FileIo.deleteStagedFile(this.path, this.options.retryTimeout());
         this.closed = true;
      }
   }

   private void ensureOpen() {
      if (this.closed) {
         throw new IllegalStateException("Staged file has been committed or closed: " + this.path);
      }
   }
}
