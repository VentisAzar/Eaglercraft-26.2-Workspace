package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.contextualbar.ContextualBar;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
abstract class HudMixin {
   @Shadow
   @Final
   private Minecraft minecraft;

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractCameraOverlays(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapMiscOverlays(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.MISC_OVERLAYS)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractCrosshair(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapCrosshair(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.CROSSHAIR)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;extractHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
      )
   )
   private void wrapSpectatorMenu(
      SpectatorGui instance, GuiGraphicsExtractor graphics, Operation<Void> renderVanilla, @Local(argsOnly = true) DeltaTracker deltaTracker
   ) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.SPECTATOR_MENU)
         .extractRenderState(graphics, deltaTracker, (ctx, var3x) -> renderVanilla.call(new Object[]{instance, ctx}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapHotbar(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.HOTBAR)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractPlayerHealth",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractArmor(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIII)V"
      )
   )
   private void wrapArmorBar(GuiGraphicsExtractor graphics, Player player, int i, int j, int k, int x, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.ARMOR_BAR)
         .extractRenderState(graphics, this.minecraft.getDeltaTracker(), (ctx, var7x) -> renderVanilla.call(new Object[]{ctx, player, i, j, k, x}));
   }

   @WrapOperation(
      method = "extractPlayerHealth",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractHearts(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V"
      )
   )
   private void wrapHealthBar(
      Hud instance,
      GuiGraphicsExtractor graphics,
      Player player,
      int x,
      int y,
      int lines,
      int regeneratingHeartIndex,
      float maxHealth,
      int lastHealth,
      int health,
      int absorption,
      boolean blinking,
      Operation<Void> renderVanilla
   ) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.HEALTH_BAR)
         .extractRenderState(
            graphics,
            this.minecraft.getDeltaTracker(),
            (ctx, var13x) -> renderVanilla.call(
               new Object[]{instance, ctx, player, x, y, lines, regeneratingHeartIndex, maxHealth, lastHealth, health, absorption, blinking}
            )
         );
   }

   @WrapOperation(
      method = "extractPlayerHealth",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractFood(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;II)V"
      )
   )
   private void wrapFoodBar(Hud instance, GuiGraphicsExtractor graphics, Player player, int top, int right, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.FOOD_BAR)
         .extractRenderState(graphics, this.minecraft.getDeltaTracker(), (ctx, var6x) -> renderVanilla.call(new Object[]{instance, ctx, player, top, right}));
   }

   @WrapOperation(
      method = "extractPlayerHealth",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractAirBubbles(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/entity/player/Player;III)V"
      )
   )
   private void wrapAirBar(Hud instance, GuiGraphicsExtractor graphics, Player player, int heartCount, int top, int left, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.AIR_BAR)
         .extractRenderState(
            graphics, this.minecraft.getDeltaTracker(), (ctx, var7x) -> renderVanilla.call(new Object[]{instance, ctx, player, heartCount, top, left})
         );
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractVehicleHealth(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
   )
   private void wrapMountHealth(Hud instance, GuiGraphicsExtractor graphics, Operation<Void> renderVanilla, @Local(argsOnly = true) DeltaTracker deltaTracker) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.MOUNT_HEALTH)
         .extractRenderState(graphics, deltaTracker, (ctx, var3x) -> renderVanilla.call(new Object[]{instance, ctx}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapExtractInfoBar(ContextualBar instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.INFO_BAR)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractExperienceLevel(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;I)V"
      )
   )
   private void wrapExperienceLevel(
      GuiGraphicsExtractor graphics, Font font, int level, Operation<Void> renderVanilla, @Local(argsOnly = true) DeltaTracker deltaTracker
   ) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.EXPERIENCE_LEVEL)
         .extractRenderState(graphics, deltaTracker, (ctx, var4x) -> renderVanilla.call(new Object[]{ctx, font, level}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
   )
   private void wrapHeldItemTooltip(
      Hud instance, GuiGraphicsExtractor graphics, Operation<Void> renderVanilla, @Local(argsOnly = true) DeltaTracker deltaTracker
   ) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.HELD_ITEM_TOOLTIP)
         .extractRenderState(graphics, deltaTracker, (ctx, var3x) -> renderVanilla.call(new Object[]{instance, ctx}));
   }

   @WrapOperation(
      method = "extractHotbarAndDecorations",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;extractAction(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
      )
   )
   private void wrapExtractSpectatorGui(
      SpectatorGui instance, GuiGraphicsExtractor graphics, Operation<Void> renderVanilla, @Local(argsOnly = true) DeltaTracker deltaTracker
   ) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.SPECTATOR_TOOLTIP)
         .extractRenderState(graphics, deltaTracker, (ctx, var3x) -> renderVanilla.call(new Object[]{instance, ctx}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractEffects(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapMobEffectOverlay(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.MOB_EFFECTS)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractBossOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapBossHealthOverlay(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.BOSS_BAR)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractSleepOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapSleepOverlay(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.SLEEP)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractDemoOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapDemoTimer(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.DEMO_TIMER)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapScoreboardSidebar(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.SCOREBOARD)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractOverlayMessage(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapOverlayMessage(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.OVERLAY_MESSAGE)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractTitle(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapTitleAndSubtitle(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.TITLE_AND_SUBTITLE)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractChat(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapChat(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.CHAT)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }

   @WrapOperation(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Hud;extractTabList(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V"
      )
   )
   private void wrapPlayerList(Hud instance, GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> renderVanilla) {
      HudElementRegistryImpl.getRoot(VanillaHudElements.PLAYER_LIST)
         .extractRenderState(graphics, deltaTracker, (ctx, dt) -> renderVanilla.call(new Object[]{instance, ctx, dt}));
   }
}
