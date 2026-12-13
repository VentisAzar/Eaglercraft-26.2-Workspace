package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(Hud.class)
public class ScoreboardMixin {
   @WrapMethod(method = "displayScoreboardSidebar")
   public void wrapScoreboardRender(GuiGraphicsExtractor guiGraphics, Objective objective, Operation<Void> original) {
      NoxesiumConfig config = NoxesiumMod.getInstance().getConfig();
      guiGraphics.noxesium$whileRescaled(GuiElement.SCOREBOARD, () -> {
         int lineCount = objective.getScoreboard().listPlayerScores(objective).size();
         if (lineCount > 15) {
            lineCount = 15;
         }

         int height = lineCount * 9 + 9;
         double scaledHeight = height * config.getScale(GuiElement.SCOREBOARD);
         guiGraphics.pose().translate(0.0F, (float)(-config.scoreboardPosition * (guiGraphics.guiHeight() - scaledHeight) / 2.0));
         original.call(new Object[]{guiGraphics, objective});
      });
   }

   @ModifyConstant(method = "displayScoreboardSidebar", constant = @Constant(intValue = 3, ordinal = 0))
   public int wrapGetWidth(int constant) {
      return 2;
   }

   @WrapOperation(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiHeight()I"))
   public int wrapGetHeight(GuiGraphicsExtractor instance, Operation<Integer> original) {
      return (Integer)original.call(new Object[]{instance}) + 9;
   }
}
