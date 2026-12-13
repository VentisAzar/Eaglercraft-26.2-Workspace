package net.mezzdev.config.schema;

import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.mezzdev.config.util.ErrorUtil;

public record StaticConfigSchemaPathResolver(Path path) implements ConfigSchemaPathResolver {
   public StaticConfigSchemaPathResolver {
      path = ErrorUtil.checkNotNull(path, "path");
   }

   @Override
   public Optional<Path> resolvePath() {
      return Optional.of(this.path);
   }

   @Override
   public Collection<Path> getPersistentReservationPaths() {
      return List.of(this.path);
   }
}
