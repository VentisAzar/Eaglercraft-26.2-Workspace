package net.mezzdev.config.registration;

import java.nio.file.Path;
import java.util.Optional;

public interface ConfigPhysicalSideProvider {
   Path getConfigRoot();

   boolean isPhysicalClient();

   boolean isDevelopmentEnvironment();

   Optional<Path> getClientWorldPath(Path var1);

   boolean hasTranslation(String var1);

   String translate(String var1, Object... var2);
}
