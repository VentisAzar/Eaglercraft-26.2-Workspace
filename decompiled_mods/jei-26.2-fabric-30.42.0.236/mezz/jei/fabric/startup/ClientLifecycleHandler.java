package mezz.jei.fabric.startup;

import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.common.Internal;
import mezz.jei.common.network.IConnectionToServer;
import mezz.jei.fabric.events.JeiLifecycleEvents;
import mezz.jei.fabric.network.ClientNetworkHandler;
import mezz.jei.fabric.network.ConnectionToServer;
import mezz.jei.gui.config.InternalKeyMappings;
import mezz.jei.library.config.JeiConfigData;
import mezz.jei.library.startup.JeiStarter;
import mezz.jei.library.startup.StartData;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.crafting.RecipeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientLifecycleHandler {
   private static final Logger LOGGER = LogManager.getLogger();
   private final JeiStarter jeiStarter;
   private boolean running;
   private boolean receivedRecipeSync;

   public ClientLifecycleHandler(JeiConfigData configData) {
      IConnectionToServer serverConnection = new ConnectionToServer();
      Internal.setServerConnection(serverConnection);
      InternalKeyMappings keyMappings = new InternalKeyMappings(KeyMappingHelper::registerKeyMapping, Category::register);
      Internal.setKeyMappings(keyMappings);
      ClientNetworkHandler.registerClientPacketHandler(serverConnection);
      List<IModPlugin> plugins = FabricPluginFinder.getModPlugins();
      StartData startData = new StartData(plugins, serverConnection, configData);
      this.jeiStarter = new JeiStarter(startData);
   }

   public void registerEvents() {
      JeiLifecycleEvents.AFTER_RECIPES_UPDATED.register((Runnable)() -> {
         if (!this.receivedRecipeSync) {
            Internal.clearClientRecipes();
         }

         this.receivedRecipeSync = false;
         if (this.running) {
            this.stopJei();
         }

         this.startJei();
      });
      ScreenEvents.AFTER_INIT.register((AfterInit)(minecraft, screen, scaledWidth, scaledHeight) -> {
         if (!this.running && screen instanceof AbstractContainerScreen && minecraft.player != null) {
            LOGGER.error("A Screen is opening but JEI hasn't started yet because the update recipes event didn't happen.");
            this.startJei();
         }
      });
      JeiLifecycleEvents.GAME_STOP.register((Runnable)() -> {
         this.receivedRecipeSync = false;
         this.stopJei();
      });
   }

   public void onRecipesSynchronized(RecipeMap recipes) {
      Internal.setClientSyncedRecipes(recipes);
      this.receivedRecipeSync = true;
   }

   public ResourceManagerReloadListener getReloadListener() {
      return resourceManager -> {
         if (this.running) {
            Minecraft minecraft = Minecraft.getInstance();
            if (!minecraft.isSameThread()) {
               return;
            }

            this.stopJei();
            this.startJei();
         }
      };
   }

   public void restartJei() {
      if (this.running) {
         this.stopJei();
         this.startJei();
      }
   }

   private void startJei() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         LOGGER.error("Failed to start JEI, there is no Minecraft client level.");
      } else if (this.running) {
         LOGGER.error("Failed to start JEI, it is already running.");
      } else {
         this.jeiStarter.start();
         this.running = true;
      }
   }

   private void stopJei() {
      if (this.running) {
         LOGGER.info("Stopping JEI");
         this.jeiStarter.stop();
         this.running = false;
      }
   }
}
