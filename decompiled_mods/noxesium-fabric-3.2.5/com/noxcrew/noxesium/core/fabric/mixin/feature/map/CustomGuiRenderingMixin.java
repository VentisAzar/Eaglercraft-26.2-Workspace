package com.noxcrew.noxesium.core.fabric.mixin.feature.map;

import com.noxcrew.noxesium.api.NoxesiumApi;
import com.noxcrew.noxesium.api.registry.NoxesiumRegistries;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.feature.CustomMapUiWidget;
import com.noxcrew.noxesium.core.fabric.feature.qib.QibBehaviorModule;
import java.util.ArrayList;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class CustomGuiRenderingMixin {
   @Shadow
   public abstract DebugScreenOverlay getDebugOverlay();

   @Unique
   private int noxesium$getBaseTextOffset(Font font) {
      return FabricLoader.getInstance().isModLoaded("toggle-sprint-display") ? 9 + 10 : 5;
   }

   @Unique
   private void noxesium$renderTextOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
      Minecraft minecraft = Minecraft.getInstance();
      if (!this.getDebugOverlay().showDebugScreen() && NoxesiumMod.getInstance().getConfig().showGameTimeOverlay) {
         Font font = minecraft.font;
         int lineOffset = 9 + 5;
         int baseOffset = this.noxesium$getBaseTextOffset(font);
         ArrayList<Component> text = new ArrayList<>();
         if (NoxesiumMod.getInstance().getConfig().showGameTimeOverlay) {
            long gameTimeInt = minecraft.level == null ? 0L : minecraft.level.getGameTime();
            double gameTimeShader = ((float)(gameTimeInt % 24000L) + minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / 24000.0;
            text.add(Component.translatable("debug.game_time_overlay", new Object[]{String.format("%.5f", gameTimeShader), (int)(gameTimeShader * 24000.0)}));
         }

         if (NoxesiumMod.getInstance().getConfig().showQibSystemDebugging() && minecraft.player != null) {
            Integer models = NoxesiumApi.getInstance()
               .getFeatureOptional(QibBehaviorModule.class)
               .map(module -> module.getSpatialTree().getModelContents().size())
               .orElse(0);
            text.add(Component.literal("§bEntities in model: §7" + models));
            text.add(
               Component.literal(
                  "§bIn water: " + (minecraft.player.isInWaterOrRain() ? "§aYes" : (minecraft.player.noxesium$hasTridentCoyoteTime() ? "§eGrace" : "§cNo"))
               )
            );
            text.add(Component.literal("§bQib behavior amount: §7" + NoxesiumRegistries.QIB_EFFECTS.getContents().size()));
         }

         if (!text.isEmpty()) {
            graphics.nextStratum();

            for (int index = 0; index < text.size(); index++) {
               Component line = text.get(index);
               int offset = baseOffset + lineOffset * index;
               graphics.fill(3, offset - 2, 6 + font.width(line), offset + 1 + 9, -1873784752);
               graphics.text(font, line, 5, offset, ARGB.color(255, 14737632), false);
            }
         }
      }
   }

   @Inject(method = "extractDemoOverlay", at = @At("HEAD"))
   public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
      CustomMapUiWidget.extract(graphics);
      this.noxesium$renderTextOverlay(graphics, deltaTracker);
   }
}
