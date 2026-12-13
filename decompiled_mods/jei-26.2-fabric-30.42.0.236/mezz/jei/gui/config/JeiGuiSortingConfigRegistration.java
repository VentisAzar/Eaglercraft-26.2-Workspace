package mezz.jei.gui.config;

import java.nio.file.Path;
import java.util.UUID;
import mezz.jei.common.platform.Services;
import net.mezzdev.config.api.Configs;
import net.mezzdev.config.api.IConfigRegistration;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

public final class JeiGuiSortingConfigRegistration {
   private static @Nullable JeiGuiSortingConfigData sortingConfigData;

   private JeiGuiSortingConfigRegistration() {
   }

   public static JeiGuiSortingConfigData get() {
      if (sortingConfigData == null) {
         sortingConfigData = register();
      }

      return sortingConfigData;
   }

   private static JeiGuiSortingConfigData register() {
      IConfigRegistration registration = Configs.forMod("jei");
      Path jeiConfigDirectory = Services.PLATFORM.getConfigHelper().createJeiConfigDir();
      Minecraft minecraft = Minecraft.getInstance();
      UUID profileId = null;
      if (minecraft != null) {
         profileId = minecraft.getUser().getProfileId();
      }

      return new JeiGuiSortingConfigData(
         ModNameSortingConfig.create(registration, jeiConfigDirectory, profileId),
         IngredientTypeSortingConfig.create(registration, jeiConfigDirectory, profileId)
      );
   }
}
