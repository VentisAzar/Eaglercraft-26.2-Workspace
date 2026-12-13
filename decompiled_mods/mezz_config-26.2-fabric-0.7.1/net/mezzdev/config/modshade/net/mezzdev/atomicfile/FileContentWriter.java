package net.mezzdev.config.modshade.net.mezzdev.atomicfile;

import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface FileContentWriter {
   void write(Path var1) throws IOException;
}
