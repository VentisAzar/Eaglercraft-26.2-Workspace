package com.noxcrew.noxesium.core.fabric.mixin.feature.scale;

import com.noxcrew.noxesium.core.fabric.NoxesiumMod;
import com.noxcrew.noxesium.core.fabric.config.NoxesiumConfig;
import com.noxcrew.noxesium.core.fabric.feature.ScalingExtension;
import com.noxcrew.noxesium.core.feature.GuiElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExt implements ScalingExtension {
   @Shadow
   @Final
   private Matrix3x2fStack pose;

   @Override
   public void noxesium$whileRescaled(GuiElement element, Runnable function) {
      NoxesiumConfig config = NoxesiumMod.getInstance().getConfig();
      float scale = (float)config.getScale(element);
      this.pose.pushMatrix();
      this.pose.scale(scale);
      Minecraft.getInstance().getWindow().noxesium$whileRescaled(element, function);
      this.pose.popMatrix();
   }
}
