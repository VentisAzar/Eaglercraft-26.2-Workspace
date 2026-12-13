package dev.architectury.platform.client;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.platform.Mod;
import dev.architectury.platform.client.fabric.ConfigurationScreenRegistryImpl;
import net.minecraft.client.gui.screens.Screen;

public class ConfigurationScreenRegistry {
   @ExpectPlatform
   @Transformed
   public static void register(Mod mod, ConfigurationScreenRegistry.ConfigurationScreenProvider provider) {
      ConfigurationScreenRegistryImpl.register(mod, provider);
   }

   @FunctionalInterface
   public interface ConfigurationScreenProvider {
      Screen provide(Screen var1);
   }
}
