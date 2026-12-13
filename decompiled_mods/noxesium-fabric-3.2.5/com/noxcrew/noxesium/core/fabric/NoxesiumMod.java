package com.noxcrew.noxesium.core.fabric;

import com.noxcrew.noxesium.api.ClientNoxesiumEntrypoint;
import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.NoxesiumEntrypoint;
import com.noxcrew.noxesium.api.NoxesiumSide;
import com.noxcrew.noxesium.api.feature.sprite.CustomSkullSprite;
import com.noxcrew.noxesium.api.feature.sprite.CustomSpriteRegistry;
import com.noxcrew.noxesium.api.network.NoxesiumNetworking;
import com.noxcrew.noxesium.api.nms.NoxesiumPlatform;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.fabric.feature.CustomServerCreativeItems;
import com.noxcrew.noxesium.core.fabric.feature.NoxesiumKeybinds;
import com.noxcrew.noxesium.core.fabric.network.FabricNoxesiumClientHandshaker;
import com.noxcrew.noxesium.core.fabric.network.FabricNoxesiumServerboundNetworking;
import com.noxcrew.noxesium.core.network.serverbound.ServerboundMouseButtonClickPacket.Button;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class NoxesiumMod implements ClientModInitializer {
   private static NoxesiumMod instance;
   private final NoxesiumConfig config;
   private CustomServerCreativeItems customCreativeItems;
   private NoxesiumKeybinds keybinds;
   public boolean hasCreativeTabChanged = false;
   public Set<Button> sentButtonClicks = new HashSet<>();
   @Nullable
   private FabricNoxesiumClientHandshaker handshaker;
   private final Queue<Runnable> mainThreadTasks = new ConcurrentLinkedQueue<>();

   public static NoxesiumMod getInstance() {
      return instance;
   }

   public NoxesiumMod() {
      instance = this;
      this.config = NoxesiumConfig.load();
      NoxesiumApi.getInstance().setSide(NoxesiumSide.CLIENT);
      NoxesiumPlatform.setInstance(new FabricPlatform());
      NoxesiumNetworking.setInstance(new FabricNoxesiumServerboundNetworking());
   }

   public void onInitializeClient() {
      this.customCreativeItems = new CustomServerCreativeItems();
      this.keybinds = new NoxesiumKeybinds();
      Logger logger = NoxesiumApi.getLogger();
      NoxesiumApi api = NoxesiumApi.getInstance();
      List<EntrypointContainer<ClientNoxesiumEntrypoint>> entrypoints = FabricLoader.getInstance()
         .getEntrypointContainers("noxesium", ClientNoxesiumEntrypoint.class);
      entrypoints.forEach(entrypoint -> ((ClientNoxesiumEntrypoint)entrypoint.getEntrypoint()).preInitialize());
      entrypoints.forEach(entrypoint -> ((ClientNoxesiumEntrypoint)entrypoint.getEntrypoint()).initialize());
      entrypoints.forEach(entrypoint -> api.registerEntrypoint((NoxesiumEntrypoint)entrypoint.getEntrypoint()));
      logger.info("Loaded {} Noxesium entrypoints", api.getAllEntrypoints().size());
      CustomSpriteRegistry.register("skull", CustomSkullSprite::deserialize);
      this.handshaker = new FabricNoxesiumClientHandshaker();
      this.handshaker.register();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)ignored2 -> {
         if (!this.sentButtonClicks.isEmpty()) {
            this.sentButtonClicks.clear();
         }

         Runnable task;
         while ((task = this.mainThreadTasks.poll()) != null) {
            task.run();
         }
      });
   }

   public NoxesiumConfig getConfig() {
      return this.config;
   }

   @Nullable
   public FabricNoxesiumClientHandshaker getHandshaker() {
      return this.handshaker;
   }

   public CustomServerCreativeItems getCustomCreativeItems() {
      return this.customCreativeItems;
   }

   public NoxesiumKeybinds getKeybinds() {
      return this.keybinds;
   }

   public void ensureMain(Runnable runnable) {
      this.mainThreadTasks.add(runnable);
   }
}
