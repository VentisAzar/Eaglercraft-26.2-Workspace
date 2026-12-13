package net.raphimc.immediatelyfast.fabric;

import java.nio.file.Path;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.raphimc.immediatelyfast.service.PlatformService;

public class FabricPlatformService implements PlatformService {
   @Override
   public Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public Optional<String> getModVersion(String id) {
      return FabricLoader.getInstance().getModContainer(id).map(m -> m.getMetadata().getVersion().getFriendlyString());
   }
}
