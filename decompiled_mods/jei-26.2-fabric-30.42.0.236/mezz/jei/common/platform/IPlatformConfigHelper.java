package mezz.jei.common.platform;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

public interface IPlatformConfigHelper {
   Path getModConfigDir();

   Optional<Screen> getConfigScreen(String var1, @Nullable Screen var2);

   default Path createJeiConfigDir() {
      Path configDir = this.getModConfigDir().resolve("jei");

      try {
         Files.createDirectories(configDir);
         return configDir;
      } catch (IOException e) {
         throw new RuntimeException("Unable to create JEI config directory: " + configDir, e);
      }
   }
}
