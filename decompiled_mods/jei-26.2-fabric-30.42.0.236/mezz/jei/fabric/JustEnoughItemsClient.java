package mezz.jei.fabric;

import mezz.jei.common.Internal;
import mezz.jei.common.gui.JeiGuiColors;
import mezz.jei.common.util.MinecraftLocaleSupplier;
import mezz.jei.common.util.Translator;
import mezz.jei.fabric.chat.JeiChatEventHandler;
import mezz.jei.fabric.chat.JeiInternalShowCommand;
import mezz.jei.fabric.events.JeiLifecycleEvents;
import mezz.jei.fabric.plugins.fabric.FabricGuiPlugin;
import mezz.jei.fabric.startup.ClientLifecycleHandler;
import mezz.jei.library.config.JeiConfigData;
import mezz.jei.library.config.JeiConfigRegistration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.crafting.RecipeMap;

public class JustEnoughItemsClient implements ClientModInitializer {
   public void onInitializeClient() {
      Translator.setLocaleSupplier(new MinecraftLocaleSupplier());
      JeiConfigData configData = JeiConfigRegistration.register();
      ClientLifecycleHandler clientLifecycleHandler = new ClientLifecycleHandler(configData);
      ClientRecipeSynchronizedEvent.EVENT.register((ClientRecipeSynchronizedEvent)(minecraft, synchronizedRecipes) -> {
         RecipeMap recipes = RecipeMap.create(synchronizedRecipes.recipes());
         clientLifecycleHandler.onRecipesSynchronized(recipes);
      });
      Internal.setRestartJeiRunnable(clientLifecycleHandler::restartJei);
      JeiChatEventHandler.register();
      JeiInternalShowCommand.register();
      JeiLifecycleEvents.REGISTER_RESOURCE_RELOAD_LISTENER
         .register(
            (JeiLifecycleEvents.RegisterResourceReloadListener)(resourceManager, textureManager) -> {
               ClientLifecycleEvents.CLIENT_STARTED
                  .register(
                     (ClientStarted)event -> {
                        clientLifecycleHandler.registerEvents();
                        ResourceLoader.get(PackType.SERVER_DATA)
                           .registerReloadListener(Identifier.fromNamespaceAndPath("jei", "lifecycle"), clientLifecycleHandler.getReloadListener());
                        ResourceLoader.get(PackType.CLIENT_RESOURCES)
                           .registerReloadListener(Identifier.fromNamespaceAndPath("jei", "resources_reload"), this.createReloadListener());
                     }
                  );
               ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)event -> Internal.onClientStopping());
            }
         );
   }

   public ResourceManagerReloadListener createReloadListener() {
      return resourceManager -> {
         JeiGuiColors.onResourceManagerReload(resourceManager);
         FabricGuiPlugin.getResourceReloadHandler().ifPresent(r -> r.onResourceManagerReload(resourceManager));
      };
   }
}
