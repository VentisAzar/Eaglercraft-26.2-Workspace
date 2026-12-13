package dev.isxander.controlify.neoforge.platform.client;

import dev.isxander.controlify.neoforge.platform.VanillaKeyMappingHolder;
import dev.isxander.controlify.platform.client.CreativeTabHelper;
import dev.isxander.controlify.platform.client.HudRenderLayer;
import dev.isxander.controlify.platform.client.PlatformClientUtilImpl;
import dev.isxander.controlify.platform.client.events.DisconnectedEvent;
import dev.isxander.controlify.platform.client.events.LifecycleEvent;
import dev.isxander.controlify.platform.client.events.ScreenRenderEvent;
import dev.isxander.controlify.platform.client.events.TickEvent;
import dev.isxander.controlify.platform.client.resource.ControlifyReloadListener;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.core.Holder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.tags.TagKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

public class NeoforgePlatformClientImpl implements PlatformClientUtilImpl {
   @Nullable
   private Collection<KeyMapping> moddedKeyMappings;

   @Override
   public void registerClientTickStarted(TickEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onTick(Minecraft.getInstance()));
   }

   @Override
   public void registerClientTickEnded(TickEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onTick(Minecraft.getInstance()));
   }

   @Override
   public void registerClientStopping(LifecycleEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onLifecycle(Minecraft.getInstance()));
   }

   @Override
   public void registerClientDisconnected(DisconnectedEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onDisconnected(Minecraft.getInstance()));
   }

   @Override
   public void registerClientTagsUpdated(LifecycleEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onLifecycle(Minecraft.getInstance()));
   }

   @Override
   public void registerAssetReloadListener(ControlifyReloadListener reloadListener) {
      this.getModEventBus().addListener(e -> e.addListener(reloadListener.getReloadId(), reloadListener));
   }

   @Override
   public void registerBuiltinResourcePack(Identifier id, Component displayName) {
      Identifier packLocation = id.withPrefix("resourcepacks/");
      this.getModEventBus().addListener(e -> e.addPackFinders(packLocation, PackType.CLIENT_RESOURCES, displayName, PackSource.BUILT_IN, false, Position.TOP));
   }

   @Override
   public void addHudLayer(Identifier id, HudRenderLayer renderLayer) {
      this.getModEventBus().addListener(RegisterGuiLayersEvent.class, e -> e.registerAboveAll(id, renderLayer::render));
   }

   @Override
   public void registerPostScreenRender(ScreenRenderEvent event) {
      NeoForge.EVENT_BUS.addListener(e -> event.onRender(e.getScreen(), e.getGuiGraphics(), e.getMouseX(), e.getMouseY(), e.getPartialTick()));
   }

   @Override
   public Collection<KeyMapping> getModdedKeyMappings() {
      if (this.moddedKeyMappings == null) {
         this.moddedKeyMappings = this.calculateModdedKeyMappings();
      }

      return this.moddedKeyMappings;
   }

   private Collection<KeyMapping> calculateModdedKeyMappings() {
      Options options = Minecraft.getInstance().options;
      KeyMapping[] vanillaAndModded = options.keyMappings;
      List<KeyMapping> vanillaOnly = Arrays.asList(((VanillaKeyMappingHolder)options).controlify$getVanillaKeys());
      return Arrays.stream(vanillaAndModded).filter(key -> !vanillaOnly.contains(key)).toList();
   }

   @Override
   public <I, O> void setupClientsideHandshake(
      Identifier handshakeId,
      StreamCodec<FriendlyByteBuf, I> clientBoundCodec,
      StreamCodec<FriendlyByteBuf, O> serverBoundCodec,
      Function<I, O> handshakeHandler
   ) {
   }

   @Override
   public CreativeTabHelper createCreativeTabHelper(CreativeModeInventoryScreen creativeScreen) {
      return new NeoforgeCreativeTabHelper(creativeScreen);
   }

   @Nullable
   @Override
   public ScreenRectangle peekScissorStack(GuiGraphicsExtractor graphics) {
      return graphics.peekScissorStack();
   }

   @Override
   public void submitGuiElement(GuiGraphicsExtractor graphics, GuiElementRenderState guiElement) {
      graphics.submitGuiElementRenderState(guiElement);
   }

   @Override
   public <T> boolean isInWithLocalFallback(TagKey<T> tagKey, Holder<T> holder) {
      return holder.is(tagKey);
   }

   private IEventBus getModEventBus() {
      return ModLoadingContext.get().getActiveContainer().getEventBus();
   }
}
