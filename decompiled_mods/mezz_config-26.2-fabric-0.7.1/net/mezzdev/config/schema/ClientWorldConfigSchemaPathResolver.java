package net.mezzdev.config.schema;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Supplier;
import net.mezzdev.config.util.ErrorUtil;

public record ClientWorldConfigSchemaPathResolver(Path relativeConfigFile, Supplier<Optional<Path>> clientWorldPathSupplier) implements ConfigSchemaPathResolver {
   public ClientWorldConfigSchemaPathResolver {
      relativeConfigFile = ErrorUtil.checkNotNull(relativeConfigFile, "relativeConfigFile");
      clientWorldPathSupplier = ErrorUtil.checkNotNull(clientWorldPathSupplier, "clientWorldPathSupplier");
   }

   @Override
   public Optional<Path> resolvePath() {
      return this.clientWorldPathSupplier.get().map(path -> path.resolve(this.relativeConfigFile).normalize());
   }
}
