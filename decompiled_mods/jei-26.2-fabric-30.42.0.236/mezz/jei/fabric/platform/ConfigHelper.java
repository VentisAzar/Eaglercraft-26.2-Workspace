package mezz.jei.fabric.platform;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Optional;
import mezz.jei.common.platform.IPlatformConfigHelper;
import mezz.jei.gui.config.JeiConfigGuiPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

public class ConfigHelper implements IPlatformConfigHelper {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final String MOD_MENU_MOD_ID = "modmenu";
   private static final String MEZZ_CONFIG_GUI_MOD_ID = "mezz_config_gui";

   @Override
   public Path getModConfigDir() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public Optional<Screen> getConfigScreen(String modId, @Nullable Screen parent) {
      if ("jei".equals(modId) && FabricLoader.getInstance().isModLoaded("mezz_config_gui")) {
         Optional<Screen> screen = JeiConfigGuiPlugin.createScreen(parent);
         if (screen.isPresent()) {
            return screen;
         }
      }

      return FabricLoader.getInstance().isModLoaded("modmenu") ? getModMenuConfigScreen(modId, parent) : Optional.empty();
   }

   private static Optional<Screen> getModMenuConfigScreen(String modId, @Nullable Screen parent) {
      try {
         Class<?> modMenuClass = Class.forName("com.terraformersmc.modmenu.ModMenu");
         Method getConfigScreen = modMenuClass.getMethod("getConfigScreen", String.class, Screen.class);
         return getConfigScreen.invoke(null, modId, parent) instanceof Screen configScreen ? Optional.of(configScreen) : Optional.empty();
      } catch (ReflectiveOperationException | LinkageError e) {
         LOGGER.error("Failed to load the Mod Menu config screen:", e);
         return Optional.empty();
      }
   }
}
