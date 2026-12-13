package dev.architectury.event.fabric;

import dev.architectury.event.events.client.ClientCommandRegistrationEvent;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientLevelRenderEvent;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientScreenInputEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.client.ClientTooltipEvent;
import dev.architectury.event.events.common.ChunkEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndLevelTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartLevelTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents.EndExtraction;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterOpaqueTerrain;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterSolidFeatures;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterTranslucentFeatures;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.AfterTranslucentTerrain;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.CollectSubmits;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents.EndMain;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterBackground;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.Remove;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.AfterCharType;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.AllowCharType;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
public final class ClientEventHandlerImpl {
   private ClientEventHandlerImpl() {
   }

   public static void registerClient() {
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)instance -> ClientLifecycleEvent.CLIENT_STARTED.invoker().stateChanged(instance));
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)instance -> ClientLifecycleEvent.CLIENT_STOPPING.invoker().stateChanged(instance));
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)instance -> ClientTickEvent.CLIENT_PRE.invoker().tick(instance));
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)instance -> ClientTickEvent.CLIENT_POST.invoker().tick(instance));
      ClientTickEvents.START_LEVEL_TICK.register((StartLevelTick)instance -> ClientTickEvent.CLIENT_LEVEL_PRE.invoker().tick(instance));
      ClientTickEvents.END_LEVEL_TICK.register((EndLevelTick)instance -> ClientTickEvent.CLIENT_LEVEL_POST.invoker().tick(instance));
      ItemTooltipCallback.EVENT
         .register(
            (ItemTooltipCallback)(itemStack, tooltipContext, tooltipFlag, list) -> ClientTooltipEvent.ITEM
               .invoker()
               .append(itemStack, list, tooltipContext, tooltipFlag)
         );
      HudElementRegistry.addLast(
         Identifier.fromNamespaceAndPath("architectury", "render_hud"),
         (graphics, tickDelta) -> ClientGuiEvent.RENDER_HUD.invoker().renderHud(graphics, tickDelta)
      );
      ClientCommandRegistrationCallback.EVENT
         .register((ClientCommandRegistrationCallback)(dispatcher, access) -> ClientCommandRegistrationEvent.EVENT.invoker().register(dispatcher, access));
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(minecraft, screen, scaledWidth, scaledHeight) -> {
               ScreenKeyboardEvents.allowCharType(screen)
                  .register((AllowCharType)(parent, event) -> ClientScreenInputEvent.CHAR_TYPED_PRE.invoker().charTyped(minecraft, parent, event).isEmpty());
               ScreenKeyboardEvents.afterCharType(screen)
                  .register((AfterCharType)(parent, event) -> ClientScreenInputEvent.CHAR_TYPED_POST.invoker().charTyped(minecraft, parent, event));
               ScreenEvents.afterBackground(screen)
                  .register(
                     (AfterBackground)(parent, graphics, mouseX, mouseY, tickProgress) -> ClientGuiEvent.RENDER_BACKGROUND
                        .invoker()
                        .render(parent, graphics, mouseX, mouseY, tickProgress)
                  );
               ScreenEvents.remove(screen).register((Remove)parent -> ClientGuiEvent.SCREEN_CLOSING.invoker().closing(parent));
            }
         );
      ClientChunkEvents.CHUNK_LOAD.register((Load)(level, chunk) -> ChunkEvent.LOAD.invoker().load(chunk, level, false));
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(level, chunk) -> ChunkEvent.UNLOAD.invoker().unload(chunk, level));
      ClientEntityEvents.ENTITY_UNLOAD
         .register(
            (net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Unload)(entity, level) -> EntityEvent.REMOVE.invoker().remove(entity, level)
         );
      ClientPreAttackCallback.EVENT
         .register(
            (ClientPreAttackCallback)(client, player, clickCount) -> InteractionEvent.CLIENT_PRE_ATTACK.invoker().preAttack(player, clickCount).isFalse()
         );
      LevelRenderEvents.END_EXTRACTION
         .register((EndExtraction)context -> ClientLevelRenderEvent.END_EXTRACTION.invoker().extract(new LevelExtractionContextImpl(context)));
      LevelRenderEvents.AFTER_OPAQUE_TERRAIN
         .register((AfterOpaqueTerrain)context -> ClientLevelRenderEvent.AFTER_OPAQUE_BLOCKS.invoker().render(new LevelRenderContextImpl(context)));
      LevelRenderEvents.COLLECT_SUBMITS
         .register((CollectSubmits)context -> ClientLevelRenderEvent.COLLECT_SUBMITS.invoker().collectSubmits(new LevelSubmitContextImpl(context)));
      LevelRenderEvents.AFTER_SOLID_FEATURES
         .register((AfterSolidFeatures)context -> ClientLevelRenderEvent.AFTER_OPAQUE_FEATURES.invoker().render(new LevelSubmitContextImpl(context)));
      LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES
         .register((AfterTranslucentFeatures)context -> ClientLevelRenderEvent.AFTER_TRANSLUCENT_FEATURES.invoker().render(new LevelSubmitContextImpl(context)));
      LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN
         .register((AfterTranslucentTerrain)context -> ClientLevelRenderEvent.AFTER_TRANSLUCENT_BLOCKS.invoker().render(new LevelSubmitContextImpl(context)));
      LevelRenderEvents.END_MAIN
         .register((EndMain)context -> ClientLevelRenderEvent.AFTER_TRANSLUCENT_PARTICLES.invoker().render(new LevelSubmitContextImpl(context)));
   }
}
