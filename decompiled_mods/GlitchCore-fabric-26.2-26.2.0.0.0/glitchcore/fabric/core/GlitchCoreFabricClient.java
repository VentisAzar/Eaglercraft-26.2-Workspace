package glitchcore.fabric.core;

import glitchcore.event.EventManager;
import glitchcore.event.client.ItemTooltipEvent;
import glitchcore.event.client.RegisterColorsEvent;
import glitchcore.event.client.RegisterLayerDefinitionsEvent;
import glitchcore.event.client.RegisterParticleSpritesEvent;
import glitchcore.event.client.RegisterRenderersEvent;
import glitchcore.event.player.PlayerInteractEvent;
import glitchcore.fabric.GlitchCoreInitializer;
import java.util.function.BiConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.Block;

public class GlitchCoreFabricClient implements ClientModInitializer {
   public void onInitializeClient() {
      ItemTooltipCallback.EVENT.register((ItemTooltipCallback)(stack, context, type, lines) -> {
         LocalPlayer player = Minecraft.getInstance().player;
         EventManager.fire(new ItemTooltipEvent(player, stack, lines));
      });
      UseBlockCallback.EVENT.register((UseBlockCallback)(player, world, hand, hitResult) -> {
         PlayerInteractEvent.UseBlock event = new PlayerInteractEvent.UseBlock(player, hand, hitResult);
         EventManager.fire(event);
         return (InteractionResult)(event.isCancelled() ? event.getCancelResult() : InteractionResult.PASS);
      });
      FabricLoader.getInstance().getEntrypointContainers("glitchcore", GlitchCoreInitializer.class).forEach(entrypoint -> {
         GlitchCoreInitializer initializer = (GlitchCoreInitializer)entrypoint.getEntrypoint();
         initializer.onInitializeClient();
      });
      EventManager.fire(new RegisterLayerDefinitionsEvent());
      EventManager.fire(new RegisterRenderersEvent());
      EventManager.fire(new RegisterColorsEvent.Block((x$0, xva$1) -> BlockColorRegistry.register(x$0, new Block[]{xva$1})));
      BiConsumer<ParticleType, RegisterParticleSpritesEvent.SpriteParticleRegistration> particleSpriteRegisterFunc = (type, registration) -> ParticleProviderRegistry.getInstance()
         .register(type, registration::create);
      EventManager.fire(new RegisterParticleSpritesEvent(particleSpriteRegisterFunc));
   }
}
