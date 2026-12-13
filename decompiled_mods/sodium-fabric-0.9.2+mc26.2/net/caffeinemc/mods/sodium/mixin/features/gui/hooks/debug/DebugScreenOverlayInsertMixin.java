package net.caffeinemc.mods.sodium.mixin.features.gui.hooks.debug;

import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2LongArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMap.Entry;
import java.util.List;
import net.caffeinemc.mods.sodium.client.SodiumClientMod;
import net.caffeinemc.mods.sodium.client.util.FrameTimeStatistics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
public class DebugScreenOverlayInsertMixin {
   @Inject(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;extractLines(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/util/List;Z)V",
         ordinal = 0
      )
   )
   private void sodium$insertFpsPercentiles(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(ordinal = 0) List<String> leftLines) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.debugEntries.isCurrentlyEnabled(SodiumClientMod.SODIUM_FPS_PERCENTILES)) {
         Reference2LongArrayMap<FrameTimeStatistics.Percentile> results = FrameTimeStatistics.INSTANCE.get();
         if (results != null && !results.isEmpty()) {
            int insertAt = 0;

            for (int i = 0; i < leftLines.size(); i++) {
               String line = leftLines.get(i);
               if (line != null && line.contains(" fps T:")) {
                  insertAt = i + 1;
                  break;
               }
            }

            StringBuilder sb = new StringBuilder();
            ObjectIterator var13 = results.reference2LongEntrySet().iterator();

            while (var13.hasNext()) {
               Entry<FrameTimeStatistics.Percentile> entry = (Entry<FrameTimeStatistics.Percentile>)var13.next();
               if (!sb.isEmpty()) {
                  sb.append(' ');
               }

               long ns = entry.getLongValue();
               sb.append(ChatFormatting.GRAY)
                  .append(((FrameTimeStatistics.Percentile)entry.getKey()).name())
                  .append('=')
                  .append(ChatFormatting.RESET)
                  .append(sodium$nanosToFps(ns));
            }

            sb.append(ChatFormatting.GRAY).append(" fps");
            leftLines.add(insertAt, sb.toString());
         }
      }
   }

   @Unique
   private static long sodium$nanosToFps(long ns) {
      return ns > 0L ? Math.round(1.0E9 / ns) : 0L;
   }
}
