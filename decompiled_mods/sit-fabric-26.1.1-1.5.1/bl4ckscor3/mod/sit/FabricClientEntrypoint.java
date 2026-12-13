package bl4ckscor3.mod.sit;

import fuzs.forgeconfigapiport.fabric.api.v5.client.ConfigScreenFactoryRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public class FabricClientEntrypoint implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigScreenFactoryRegistry.INSTANCE.register("sit", ConfigurationScreen::new);
      SitClient.registerRenderer(EntityRenderers::register);
   }
}
