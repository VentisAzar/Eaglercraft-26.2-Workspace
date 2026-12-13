package net.fabricmc.fabric.mixin.client.rendering;

import net.fabricmc.fabric.api.client.rendering.v1.InvalidateRenderStateCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.impl.client.rendering.LevelRendererExtensions;
import net.fabricmc.fabric.impl.client.rendering.level.LevelExtractionContextImpl;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelExtractor.class)
public class LevelExtractorMixin implements LevelRendererExtensions {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private LevelRenderState levelRenderState;
   @Shadow
   private @Nullable ClientLevel level;
   @Unique
   private final LevelExtractionContextImpl extractionContext = new LevelExtractionContextImpl();

   @Override
   public void fabric_prepareLevelExtractionContext(DeltaTracker deltaTracker) {
      this.extractionContext
         .prepare(
            this.minecraft.gameRenderer,
            this.minecraft.levelRenderer,
            this.levelRenderState,
            this.level,
            deltaTracker,
            this.minecraft.gameRenderer.mainCamera()
         );
   }

   @Inject(method = "extractBlockOutline", at = @At("RETURN"))
   private void afterBlockOutlineExtraction(Camera camera, LevelRenderState renderStates, CallbackInfo ci) {
      ((LevelExtractionEvents.AfterBlockOutlineExtraction)LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.invoker())
         .afterBlockOutlineExtraction(this.extractionContext, this.minecraft.hitResult);
   }

   @Inject(method = "extract", at = @At("RETURN"))
   private void afterExtractLevel(DeltaTracker deltaTracker, Camera camera, float deltaPartialTick, CallbackInfo ci) {
      ((LevelExtractionEvents.EndExtraction)LevelExtractionEvents.END_EXTRACTION.invoker()).endExtraction(this.extractionContext);
   }

   @Inject(method = "allChanged", at = @At("HEAD"))
   private void onReload(CallbackInfo ci) {
      ((InvalidateRenderStateCallback)InvalidateRenderStateCallback.EVENT.invoker()).onInvalidate();
   }
}
