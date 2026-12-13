package bl4ckscor3.mod.snowundertrees;

import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public class FabricClientEntrypoint implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigScreenFactoryRegistry.INSTANCE.register("snowundertrees", ConfigurationScreen::new);
   }
}
